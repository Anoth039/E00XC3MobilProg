package com.example.todoapp

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.example.todoapp.data.AppDatabase
import com.example.todoapp.data.TaskEntity
import com.example.todoapp.ui.AddEditDialog
import com.example.todoapp.ui.TaskAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: TaskAdapter
    private var deletedTask: TaskEntity? = null
    private lateinit var emptyText: TextView
    private lateinit var noSearchText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.get(this)

        adapter = TaskAdapter(
            db.taskDao().getAll().toMutableList(),
            onClick = { showDialog(it) },
            onCheck = { task ->
                db.taskDao().update(task)
                val searchView = findViewById<SearchView>(R.id.search)
                val query = searchView.query.toString().trim()

                val filteredTasks = if (query.isEmpty()) {
                    db.taskDao().getAll()
                } else {
                    db.taskDao().search(query)
                }

                adapter.update(filteredTasks, query)
            }
        )

        val rv = findViewById<RecyclerView>(R.id.recycler)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        (rv.itemAnimator as? SimpleItemAnimator)
            ?.supportsChangeAnimations = false

        emptyText = findViewById(R.id.emptyText)
        noSearchText = findViewById(R.id.noSearchText)

        val searchView = findViewById<SearchView>(R.id.search)
        val searchEditText = searchView.findViewById<EditText>(
            androidx.appcompat.R.id.search_src_text
        )
        searchEditText.hint = "Search..."
        searchEditText.setTextColor(0xFFFFFFFF.toInt())
        searchEditText.setHintTextColor(0xFFD1D5DB.toInt())

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?) = false
            override fun onQueryTextChange(q: String?): Boolean {
                val query = q?.trim().orEmpty()
                val results = if (query.isEmpty()) {
                    db.taskDao().getAll()
                } else {
                    db.taskDao().getAll().filter {
                        it.title.contains(query, ignoreCase = true) ||
                                (!it.isFinished && it.description.contains(query, ignoreCase = true))
                    }
                }

                adapter.update(results, query)

                fadeVisibility(emptyText, results.isEmpty() && query.isEmpty())
                fadeVisibility(noSearchText, results.isEmpty() && query.isNotEmpty())

                return true
            }
        })

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return

                deletedTask = adapter.removeAt(pos)
                db.taskDao().delete(deletedTask!!)

                reload()

                Snackbar.make(rv, "Task deleted", Snackbar.LENGTH_LONG)
                    .setAction("UNDO") {
                        db.taskDao().insert(deletedTask!!)
                        reload()
                    }
                    .show()
            }
        }).attachToRecyclerView(rv)

        findViewById<FloatingActionButton>(R.id.fab).setOnClickListener {
            showDialog(null)
        }

        reload()
    }

    private fun reload() {
        val tasks = db.taskDao().getAll()
        adapter.update(tasks)

        fadeVisibility(emptyText, tasks.isEmpty())
        fadeVisibility(noSearchText, false)
    }

    private fun showDialog(task: TaskEntity?) {
        if (task?.isFinished == true) {
            Toast.makeText(this, "Completed tasks cannot be edited", Toast.LENGTH_SHORT).show()
            return
        }
        AddEditDialog(this, task) { newTask ->
            if (task == null) {
                db.taskDao().insert(newTask)
                Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show()
            } else {
                db.taskDao().update(newTask)
                Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show()
            }
            reload()
        }.show()
    }

    private fun fadeVisibility(view: View, visible: Boolean) {
        view.animate().cancel()
        view.animate()
            .alpha(if (visible) 1f else 0f)
            .setDuration(250)
            .withStartAction { if (visible) view.visibility = View.VISIBLE }
            .withEndAction { if (!visible) view.visibility = View.GONE }
            .start()
    }
}