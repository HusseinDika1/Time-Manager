package com.example.tasksmangements

import android.annotation.SuppressLint
import android.app.PendingIntent.getActivity
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.tasksmangements.R
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.days


class TaskItemAdapter : RecyclerView.Adapter<TaskItemAdapter.TaskItemViewHolder>() {
    var data = listOf<Task>()
    var viewdate: Long = 0
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    fun removeItem(position: Int) {
        val removedItem = data[position]
        data = data.filterIndexed { index, _ -> index != position }
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, data.size)
    }


    override fun getItemCount() = data.size
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int)
            : TaskItemViewHolder = TaskItemViewHolder.inflateFrom(parent)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: TaskItemViewHolder, position: Int) {
        val item = data[position]
        val viewdatee = viewdate
        holder.bind(item, viewdatee, position, this)
    }

    class TaskItemViewHolder(val rootView: CardView) : RecyclerView.ViewHolder(rootView) {

        val taskName = rootView.findViewById<TextView>(R.id.task_name)
        val taskDone = rootView.findViewById<CheckBox>(R.id.task_done)
        val currentStartDateTime = rootView.findViewById<TextView>(R.id.current_start_datetime)
        val currentEndDateTime = rootView.findViewById<TextView>(R.id.current_end_datetime)


        companion object {
            fun inflateFrom(parent: ViewGroup): TaskItemViewHolder {
                val layoutInflater = LayoutInflater.from(parent.context)
                val view = layoutInflater
                    .inflate(R.layout.task_item, parent, false) as CardView


                return TaskItemViewHolder(view)
            }
        }

        @SuppressLint("NewApi")
        fun convertTimestampToGMTDate(timestamp: Long): String {
            val formatter = DateTimeFormatter.ofPattern("HH:mm a")
                .withZone(ZoneId.of("UTC"))  // Set to GMT+0
            return formatter.format(Instant.ofEpochMilli(timestamp))
        }


        @RequiresApi(Build.VERSION_CODES.O)
        fun bind(item: Task, viewdatee: Long, position: Int, adapter: TaskItemAdapter) {

            val dao: TaskDao = TaskDatabase.getInstance(rootView.context).taskDao
            val taskId = item.taskId
            val task = Task(taskId, item.taskName, taskDone.isChecked)
            val viewModel = TasksViewModel(dao)
            taskName.text = item.taskName
            taskDone.isChecked = item.taskDone

            if (taskDone.isChecked) {
                taskDone.setBackgroundColor(Color.GREEN)

                println("task id: " + taskId)
            } else {
                taskDone.setBackgroundColor(Color.RED)
            }

            var dail: DailyTask
            val viewdateee = Instant.ofEpochMilli(viewdatee)
                .atZone(ZoneId.systemDefault()) // Use the system default timezone
                .toLocalDate().dayOfYear
            if (item.taskStartDate < 86400000 && viewdatee > 86400000) {
                (rootView.context as AppCompatActivity).lifecycleScope.launch {
                    dail = viewModel.selectdailbyid(taskId, viewdateee.toLong())

//                        println("moudi")
//                        println("moudi")
//                        println("moudi")
//                        println(viewdateee)


                    taskDone.isChecked = dail.done

                    if (viewdatee + item.taskStartDate - ZonedDateTime.now().offset.totalSeconds * 1000 > System.currentTimeMillis() && taskId == dail.taskId) {

                        taskDone.backgroundTintList =
                            rootView.context.getColorStateList(R.color.yellow)
                        taskDone.isEnabled = false
                        taskDone.isClickable = false
                    }
                    if (dail.done) {
                        taskDone.setBackgroundColor(Color.GREEN)
                        if (viewdatee + 86400000 < System.currentTimeMillis()) {
                            taskDone.backgroundTintList =
                                rootView.context.getColorStateList(R.color.greenwhite)
                            taskDone.isEnabled = false
                            taskDone.isClickable = false
                        }
                    } else
                        if (viewdatee + 86400000 < System.currentTimeMillis()) {
                            taskDone.backgroundTintList =
                                rootView.context.getColorStateList(R.color.redwhite)
                            taskDone.isEnabled = false
                            taskDone.isClickable = false
                        }
                    taskDone.setOnClickListener()
                    {
                        dail.done = taskDone.isChecked
                        viewModel.updateedone(dail)
                        println("test 2")
                        if (dail.done) {
                            taskDone.setBackgroundColor(Color.GREEN)
                        } else {
                            taskDone.setBackgroundColor(Color.RED)
                        }
                    }


                }
            }


            if (viewdatee < 86400000 || (item.taskStartDate > 86400000
                        && (item.taskStartDate > System.currentTimeMillis() + ZonedDateTime.now().offset.totalSeconds * 1000 || viewdatee > item.taskStartDate))
            ) {
                taskDone.isEnabled = false
                taskDone.isClickable = false
                if (taskDone.isChecked) {

                    taskDone.backgroundTintList =
                        rootView.context.getColorStateList(R.color.greenwhite)
                } else {
                    taskDone.backgroundTintList =
                        rootView.context.getColorStateList(R.color.redwhite)
                }
            }

            if (item.taskStartDate - ZonedDateTime.now().offset.totalSeconds * 1000 > System.currentTimeMillis()) {

                taskDone.backgroundTintList =
                    rootView.context.getColorStateList(R.color.yellow)
                taskDone.isEnabled = false
                taskDone.isClickable = false
            }


            val button_close = rootView.findViewById<Button>(R.id.button_close)

            currentStartDateTime.text = convertTimestampToGMTDate(item.taskStartDate).toString()
            currentEndDateTime.text = convertTimestampToGMTDate(item.taskEndDate).toString()



            println("curreunt date: " + System.currentTimeMillis())
            println("start date: " + (item.taskStartDate / (1000 * 60 * 60 * 24) * 1000 * 60 * 60 * 24 + 1000 * 60 * 60 * 24))

            if (item.taskStartDate / (1000 * 60 * 60 * 24) * 1000 * 60 * 60 * 24 + 1000 * 60 * 60 * 24 + viewdatee < System.currentTimeMillis() &&
                viewdatee > 86400000 || (
                        item.taskStartDate > 86400000 &&
                                (item.taskStartDate + 1000 * 60 * 60 * 0) / (1000 * 60 * 60 * 24) * 1000 * 60 * 60 * 24 + 1000 * 60 * 60 * 24 < System.currentTimeMillis())
            ) {

                button_close.isClickable = false
                button_close.backgroundTintList =
                    rootView.context.getColorStateList(R.color.redwhite)
                button_close.isEnabled = false
                taskDone.isEnabled = false
                if (taskDone.isChecked) {
                    taskDone.backgroundTintList =
                        rootView.context.getColorStateList(R.color.greenwhite)
                } else {
                    taskDone.backgroundTintList =
                        rootView.context.getColorStateList(R.color.redwhite)
                }
            }

            if (item.taskStartDate < 86400000 && viewdatee > 86400000) {
                taskName.text = taskName.text.toString() + "(Daily)"

                button_close.isClickable = false
                button_close.backgroundTintList =
                    rootView.context.getColorStateList(R.color.redwhite)
                button_close.isEnabled = false

            }

            if (button_close.isEnabled) {
                taskName.isClickable = true
                taskName.isEnabled = true
                taskName.backgroundTintList =
                    rootView.context.getColorStateList(R.color.white)
            }

            button_close.setOnClickListener() {
                val task = Task(taskId, item.taskName, taskDone.isChecked)
                if (viewdatee < 86400000) {
                    viewModel.deleteDailyTask(taskId)
                }
                viewModel.deleteClose(task)
                Toast.makeText(rootView.context, "Task deleted", Toast.LENGTH_SHORT).show()

                adapter.removeItem(position)

            }

            if (item.taskStartDate > 86400000) {

                println("non_dail Task : " + item.taskName)
                taskDone.setOnClickListener() {

                    val task = Task(
                        taskId,
                        item.taskName,
                        taskDone.isChecked,
                        item.taskStartDate,
                        item.taskEndDate
                    )
                    viewModel.updateDone(task)
                    if (taskDone.isChecked) {
                        taskDone.setBackgroundColor(Color.GREEN)
                    } else {
                        taskDone.setBackgroundColor(Color.RED)
                    }
                }
            }

        }

    }
}