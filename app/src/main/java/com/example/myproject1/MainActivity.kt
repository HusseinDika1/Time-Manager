package com.example.tasksmangements

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.lifecycleScope
import com.example.myproject1.ReminderReceiver
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        createNotificationChannel(this)

        val dao = TaskDatabase.getInstance(this).taskDao
        val viewModel = TasksViewModel(dao)


        val triggerTime = Calendar.getInstance().timeInMillis
        lifecycleScope.launch {
            viewModel.load(triggerTime, triggerTime + 1000 * 60 * 60 * 24)
            for (task in viewModel.tasks) {
                if (task.taskStartDate > 86400000)
                    scheduleExactAlarm(
                        this@MainActivity,
                        task.taskStartDate - 1000 * 60 * 5,
                        "${task.taskName} ",
                        task.taskId.toInt()
                    )
                else
                    if (task.taskStartDate > triggerTime % 86400000)
                        scheduleExactAlarm(
                            this@MainActivity,
                            task.taskStartDate + (triggerTime / 86400000 * 86400000) - 1000 * 60 * 5 ,
                            "${task.taskName} ",
                            task.taskId.toInt()
                        )
            }
        }
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "reminder_channel"
            val channelName = "Reminder Notifications"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Channel for reminder notifications"
            }

            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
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
            putExtra("notification_id", notId) // Pass notification ID
            putExtra("notification_name", name) // Pass notification name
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