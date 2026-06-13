package com.example.tasksmangements

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TaskDao {
    @Insert

    suspend fun insert(task: Task)

    @Update

    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query(
        "SELECT *, (task_start_date + 0 * 60 * 60 * 1000) % 86400000 AS remainder " +
                "FROM task_table " +
                "WHERE (task_start_date <= :endDate " +
                "AND task_end_date >= :strtDate) " +
                "OR (task_start_date <= 86400000 " +
                "AND EXISTS ( " +
                "    SELECT 1 FROM daily_task_table dt " +
                "    WHERE dt.taskId = task_table.taskId " +
                "    AND dt.date = (SELECT MAX(date) FROM daily_task_table WHERE taskId = dt.taskId) " +
                "    AND dt.date <= :strtDate " +
                "    AND dt.date > :strtDate - 86400000 * 365" +
                ")) " +
                "ORDER BY remainder ASC"
    )
    suspend fun checkDatee(strtDate: Long, endDate: Long): List<Task>



    @Query(
        "SELECT * FROM task_table "
                + "WHERE task_start_date <= :endDate "
                + "AND task_end_date >= :strtDate ORDER BY task_start_date ASC"
    )
    suspend fun checkDatenew(strtDate: Long, endDate: Long): List<Task>


    @Query("SELECT max(taskId) FROM task_table ")
    suspend fun getMaxId(): Long


    @Query("INSERT INTO daily_task_table (taskId, date ,done) VALUES (:taskId, :date ,0 )")
    suspend fun insertDaily(taskId: Long, date: Long)

    @Query("UPDATE daily_task_table SET done = :done WHERE taskId = :taskId AND date = :date")
    suspend fun updateDailyTask(taskId: Long, date: Long, done: Boolean)

    @Query("DELETE FROM daily_task_table WHERE taskId = :taskId ")
    suspend fun deletDailyTask(taskId: Long)

    @Query("SELECT * FROM daily_task_table WHERE taskId = :taskId AND date = :date")
    suspend fun selectdailbyid(taskId: Long, date: Long): DailyTask

    @Update
    suspend fun updatee(dailyTask: DailyTask)
}