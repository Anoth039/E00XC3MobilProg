package com.example.todoapp.ui

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.example.todoapp.R
import com.example.todoapp.data.TaskEntity

class AddEditDialog(
    ctx: Context,
    private val task: TaskEntity?,
    val onSave: (TaskEntity) -> Unit
) : Dialog(ctx) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window?.setBackgroundDrawableResource(android.R.color.transparent)

        setContentView(R.layout.dialog_task)

        setCancelable(false)
        setCanceledOnTouchOutside(false)

        val params = window?.attributes
        params?.width = (context.resources.displayMetrics.widthPixels * 0.9).toInt()
        params?.dimAmount = 0.5f
        window?.attributes = params
        window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)

        val titleInput = findViewById<EditText>(R.id.titleInput)
        val descInput = findViewById<EditText>(R.id.descInput)
        val prioritySpinner = findViewById<Spinner>(R.id.prioritySpinner)
        val saveButton = findViewById<Button>(R.id.save)
        val cancelButton = findViewById<Button>(R.id.cancel)

        val priorityAdapter = object : ArrayAdapter<String>(
            context,
            android.R.layout.simple_spinner_item,
            listOf("Low", "Medium", "High")
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(0xFFFFFFFF.toInt())
                return v
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getDropDownView(position, convertView, parent) as TextView
                v.setTextColor(0xFFFFFFFF.toInt())
                return v
            }
        }

        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        prioritySpinner.adapter = priorityAdapter
        prioritySpinner.setPopupBackgroundResource(R.drawable.spinner_popup_bg)

        task?.let {
            titleInput.setText(it.title)
            descInput.setText(it.description)
            prioritySpinner.setSelection(it.priority)
        }

        val dialogTitle = findViewById<TextView>(R.id.dialogTitle)
        dialogTitle.text = if (task == null) "Add Task" else "Modify Task"

        cancelButton.setOnClickListener { dismiss() }

        saveButton.setOnClickListener {
            val titleText = titleInput.text.toString().trim()
            val descText = descInput.text.toString().trim()

            if (titleText.isEmpty() || descText.isEmpty()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            onSave(
                TaskEntity(
                    id = task?.id ?: 0,
                    title = titleText,
                    description = descText,
                    priority = prioritySpinner.selectedItemPosition,
                    timestamp = task?.timestamp ?: System.currentTimeMillis(),
                    isFinished = task?.isFinished ?: false
                )
            )
            dismiss()
        }
    }
}