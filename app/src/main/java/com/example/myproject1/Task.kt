package com.example.tasksmangements

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "task_table")
data class Task(
    @PrimaryKey(autoGenerate = true)
    var taskId: Long = 0L,
    @ColumnInfo(name = "task_name")
    var taskName: String = "",
    @ColumnInfo(name = "task_done")
    var taskDone: Boolean = false,
    @ColumnInfo(name = "task_start_date")
    var taskStartDate :Long = 0L,
    @ColumnInfo(name = "task_end_date")
    var taskEndDate :Long = 0L

)