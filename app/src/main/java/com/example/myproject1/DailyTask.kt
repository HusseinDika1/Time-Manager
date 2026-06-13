package com.example.tasksmangements


import androidx.room.Entity


@Entity(tableName = "daily_task_table", primaryKeys = ["taskId", "date"])
data class DailyTask(
    var taskId: Long = 0L,
    var date: Long= 0L,
    var done: Boolean = false

)