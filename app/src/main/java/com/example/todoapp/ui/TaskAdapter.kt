package com.example.todoapp.ui

import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.BackgroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.R
import com.example.todoapp.data.TaskEntity
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private var list: MutableList<TaskEntity>,
    val onClick: (TaskEntity) -> Unit,
    val onCheck: (TaskEntity) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    private var highlightQuery: String = ""

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: CardView = v.findViewById(R.id.card)
        val title: TextView = v.findViewById(R.id.title)
        val desc: TextView = v.findViewById(R.id.desc)
        val time: TextView = v.findViewById(R.id.time)
        val check: CheckBox = v.findViewById(R.id.check)
        val badge: TextView = v.findViewById(R.id.badge)
        val priorityDot: View = v.findViewById(R.id.priorityDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val task = list[position]

        holder.title.text = highlight(task.title)
        holder.desc.text = highlight(task.description)

        holder.time.text = SimpleDateFormat("MMM dd • HH:mm", Locale.getDefault())
            .format(Date(task.timestamp))

        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = task.isFinished

        val gradient = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            when (task.priority) {
                0 -> intArrayOf(0xFF93C5FD.toInt(), 0xFF60A5FA.toInt())
                1 -> intArrayOf(0xFFFDE68A.toInt(), 0xFFFACC15.toInt())
                else -> intArrayOf(0xFFFCA5A5.toInt(), 0xFFEF4444.toInt())
            }
        )
        gradient.cornerRadius = 16f

        holder.card.background = gradient

        updateFinishedState(holder, task.priority, task.isFinished)

        holder.card.setOnClickListener { onClick(task) }

        holder.check.setOnCheckedChangeListener { _, checked ->
            updateFinishedState(holder, task.priority, checked)
            onCheck(task.copy(isFinished = checked))
        }
    }

    override fun getItemCount() = list.size

    fun update(newList: List<TaskEntity>, query: String = "") {
        val newQuery = query.lowercase(Locale.getDefault())
        val queryChanged = highlightQuery != newQuery
        highlightQuery = newQuery

        val sortedList = newList.sortedBy { it.isFinished }

        if (queryChanged || list.size != sortedList.size) {
            list = sortedList.toMutableList()
            notifyDataSetChanged()
            return
        }

        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = list.size
            override fun getNewListSize() = sortedList.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                list[oldPos].id == sortedList[newPos].id

            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                list[oldPos] == sortedList[newPos]
        })
        list = sortedList.toMutableList()
        diff.dispatchUpdatesTo(this)
    }

    fun removeAt(pos: Int): TaskEntity {
        val task = list.removeAt(pos)
        notifyItemRemoved(pos)
        return task
    }

    private fun updateFinishedState(holder: VH, priority: Int, finished: Boolean) {
        holder.card.alpha = if (finished) 0.6f else 1f

        holder.title.paintFlags =
            if (finished)
                holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            else
                holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

        holder.desc.visibility = if (finished) View.GONE else View.VISIBLE
        holder.badge.visibility = if (finished) View.VISIBLE else View.GONE

        val priorityColor = when (priority) {
            0 -> 0xFF3B82F6.toInt()   // Low: Blue
            1 -> 0xFFFACC15.toInt()   // Medium: Yellow
            else -> 0xFFEF4444.toInt() // High: Red
        }

        val drawable = holder.priorityDot.background as GradientDrawable
        drawable.setColor(if (finished) 0xFF9CA3AF.toInt() else priorityColor)
    }

    private fun highlight(text: String): SpannableString {
        val spannable = SpannableString(text)
        if (highlightQuery.isEmpty()) return spannable

        val lower = text.lowercase(Locale.getDefault())
        var start = lower.indexOf(highlightQuery)
        while (start >= 0) {
            spannable.setSpan(
                BackgroundColorSpan(0xFF39FF14.toInt()),
                start,
                start + highlightQuery.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            start = lower.indexOf(highlightQuery, start + highlightQuery.length)
        }
        return spannable
    }
}