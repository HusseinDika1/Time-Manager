package com.example.myproject1

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity.ALARM_SERVICE
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import com.example.tasksmangements.R
import com.example.tasksmangements.Task
import com.example.tasksmangements.TaskDao
import com.example.tasksmangements.TaskDatabase
import com.example.tasksmangements.TasksViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

class MainFragment : Fragment() {


    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_main, container, false)
        var dateDayy = MainFragmentArgs.fromBundle(requireArguments()).dateDay


        val button_addTask = view.findViewById<Button>(R.id.button_addTask)
        val startTimePicker = view.findViewById<TimePicker>(R.id.startTimePicker)
        val endTimePicker = view.findViewById<TimePicker>(R.id.endTimePicker)
        val takenTimePicker = view.findViewById<TimePicker>(R.id.takenTimePicker)

        val radio1 = view.findViewById<RadioButton>(R.id.radioButton1)
        val radio2 = view.findViewById<RadioButton>(R.id.radioButton2)


        val TVDate = view.findViewById<TextView>(R.id.TVDate)
        val TVDate3 = view.findViewById<TextView>(R.id.TVDate3)



        TVDate.text = dateDayy

        val dao: TaskDao = TaskDatabase.getInstance(requireContext()).taskDao
        val viewModel = TasksViewModel(dao)

        val edittextMessage = view.findViewById<EditText>(R.id.editText_message)


        if (dateDayy.equals("01-01-1970")) {

            TVDate3.text = "Daily tasks"
            TVDate.visibility = View.GONE
        }

        button_addTask.setOnClickListener() {

            val taskName = edittextMessage.text.toString()


            val starthour = startTimePicker.hour
            val startminute = startTimePicker.minute
            val endhour = endTimePicker.hour
            val endminute = endTimePicker.minute
            val takenhour = takenTimePicker.hour % 12
            var eror = true

            if (taskName.isEmpty()) {
                Toast.makeText(context, "Please enter a task name", Toast.LENGTH_SHORT).show()
                eror = false
            }

            var startdate = dateDayy + " " + starthour + ":" + startminute
            if (startminute < 10) {
                startdate = dateDayy + " " + starthour + ":0" + startminute
            }
            var enddate = ""

            if (radio1.isChecked) {

                enddate = dateDayy + " " + endhour + ":" + endminute
                if (endminute < 10) {
                    enddate = dateDayy + " " + endhour + ":0" + endminute
                }
            } else {
                enddate = dateDayy + " " + (starthour + takenhour) + ":" + startminute
                if (startminute < 10) {
                    enddate = dateDayy + " " + (starthour + takenhour) + ":0" + startminute
                }
                if ((starthour + takenhour) > 23) {
                    Toast.makeText(
                        context,
                        "The task most be ended in the same day",
                        Toast.LENGTH_SHORT
                    ).show()
                    enddate = dateDayy + " 23:59"
                    eror = false
                }

            }


            var starttimestamp = totimestamp(startdate) - 1000 * 60 * 60 * 2*0
            var endtimestamp = totimestamp(enddate) - 1000 * 60 * 60 * 2*0

            if (endtimestamp <= starttimestamp) {
                Toast.makeText(
                    context,
                    "The task end time most be after the task start time",
                    Toast.LENGTH_SHORT
                ).show()
                eror = false
            }


            lifecycleScope.launch {

                if (viewModel.checknew(starttimestamp, endtimestamp).isNotEmpty() && eror) {
                    Toast.makeText(context, "A task already exist in this time", Toast.LENGTH_SHORT)
                        .show()
                    eror = false

                } else {
                    println("testtt 1")
                    if (eror) {
                        println("testtt 2")
                        if (dateDayy.equals("01-01-1970")) {


                            println("testtt 3")


                            var datee = Calendar.getInstance()
                            val dayy = String.format("%02d", datee.get(Calendar.DAY_OF_MONTH))
                            val monthh = String.format("%02d", datee.get(Calendar.MONTH) + 1)
                            val yearr = datee.get(Calendar.YEAR)
                            val todayDate = dayy + "-" + monthh + "-" + yearr + " 00:00"
                            val todaytimestamp = totimestamp(todayDate)

                            var x: Long = todaytimestamp
                            var y: Task? = null
                            var test = false
                            var newcheck: List<Task>
                            do {
                                println("start: " + (starttimestamp + x) + " end: " + (endtimestamp + x))

                                newcheck =
                                    viewModel.checknew(
                                        starttimestamp + x - 3600000*0,
                                        endtimestamp + x - 3600000*0
                                    )
                                if (newcheck.isNotEmpty()) {
                                    println("Hussein : " + newcheck[0].taskId)
                                    y = newcheck[0]
                                    test = true
                                    println("testtt 3")
                                    break
                                }
                                x += 1000 * 60 * 60 * 24
                            } while (x < totimestamp("01-01-" + (yearr + 1) + " 00:00"))

                            println("testtt 4")
                            if (test) {
                                println("testtt 5")

                                val instant = Instant.ofEpochMilli(y?.taskStartDate ?: 0)
                                val localDateTime =
                                    instant.atZone(ZoneId.systemDefault()).toLocalDateTime()
                                val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
                                val formattedDate = localDateTime.format(formatter)

                                Toast.makeText(
                                    context,
                                    "you have to  " + y?.taskName + " at " + formattedDate + " in this time",
                                    Toast.LENGTH_SHORT
                                ).show()
                                println("No users found Count: $x")
                                eror = false
                            } else {
                                println("testtt 6")
                                viewModel.addTask(taskName, starttimestamp, endtimestamp)

                                val taskId = viewModel.getMaxId()
                                val triggerTime =
                                    (Calendar.getInstance().timeInMillis) / 86400000 * 86400000
                                scheduleExactAlarm(
                                    requireContext(),
                                    starttimestamp - 1000 * 60 * 5 + triggerTime - ZonedDateTime.now().offset.totalSeconds * 1000,
                                    "$taskName ",
                                    taskId.toInt()
                                )

                                val action =
                                    MainFragmentDirections.actionMainFragmentToTasksFragment(
                                        dateDayy
                                    )
                                println("Users found Count: $x")
                                if (view.findNavController().currentDestination?.id == R.id.mainFragment) {

                                    println("testtt 7")
                                    view.findNavController().navigate(action)
                                }
                            }


                        } else {
                            if (viewModel.checknew(
                                    starttimestamp % (1000 * 60 * 60 * 24) + 3600000*0,
                                    endtimestamp % (1000 * 60 * 60 * 24) + 3600000*0
                                ).isNotEmpty()
                            ) {
                                Toast.makeText(
                                    context,
                                    "there was a daily task exist in this time",
                                    Toast.LENGTH_SHORT
                                )
                                    .show()
                            } else {

                                viewModel.addTask(taskName, starttimestamp, endtimestamp)


                                val taskId = viewModel.getMaxId()
                                scheduleExactAlarm(
                                    requireContext(),
                                    starttimestamp - 1000 * 60 * 5 - ZonedDateTime.now().offset.totalSeconds * 1000,
                                    "$taskName ",
                                    taskId.toInt()
                                )

                                val action =
                                    MainFragmentDirections.actionMainFragmentToTasksFragment(
                                        dateDayy
                                    )
                                if (view.findNavController().currentDestination?.id == R.id.mainFragment) {

                                    println("testtt 8")
                                    view.findNavController().navigate(action)
                                }
                            }
                        }
                        println("testtt 9")
                    }

                }
            }

        }

        return view
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun totimestamp(dateString: String): Long {
        val formatter = DateTimeFormatter.ofPattern("d-M-yyyy H:mm")
        val dateTime = LocalDateTime.parse(dateString, formatter)
        val instant = dateTime.toInstant(ZoneOffset.UTC)
        return instant.toEpochMilli()
    }


    fun checkExactAlarmPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun requestExactAlarmPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
            context.startActivity(intent)
        }
    }

    fun scheduleExactAlarm(context: Context, triggerTime: Long, name: String, notId: Int) {
        val alarmManager = context.getSystemService(ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("notification_id", notId)
            putExtra("notification_name", name)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context, notId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (checkExactAlarmPermission(context)) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            requestExactAlarmPermission(context)
        }
    }


}