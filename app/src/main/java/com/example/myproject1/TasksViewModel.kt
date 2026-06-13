package com.example.tasksmangements



import  androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TasksViewModel(val dao: TaskDao) : ViewModel() {

    var startDateTime = getCurrentTimestampInBeirutLegacy()
    var endDateTime = getCurrentTimestampInBeirutLegacy() + 1000 * 60 * 60 * 24 - 1

    var tasks : List<Task> = listOf()


    suspend fun load(strtDate: Long, endDate: Long){

        tasks= dao.checkDatee(strtDate, endDate)
    }

    lateinit var task: Task


    fun getCurrentTimestampInBeirutLegacy(): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd ", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("Asia/Beirut")  // Set Beirut timezone
        val dateString = sdf.format(Date())  // Format current date
        return sdf.parse(dateString)?.time ?: 0  // Convert to timestamp
    }



    fun addTask(name: String, strtDate: Long, endDate: Long) {
        viewModelScope.launch {
            val task = Task()
            task.taskName = name
            task.taskStartDate = strtDate
            task.taskEndDate = endDate
            dao.insert(task)
            
            if (strtDate <86400000){
                val maxId = getMaxId()
                dao.insertDaily(maxId,getCurrentTimestampInBeirutLegacy())
                insertDaily(maxId)
            }

        }
    }


    fun updateDone(task: Task) {
        viewModelScope.launch {
            dao.update(task)
        }
    }

    fun deleteClose(task: Task) {
        viewModelScope.launch {
            dao.delete(task)
        }
    }


    suspend fun checknew(strtDate: Long, endDate: Long): List<Task> {
        return withContext(Dispatchers.IO) {
            dao.checkDatenew(strtDate, endDate)
        }

    }

    fun deleteDailyTask(taskId: Long) {
        viewModelScope.launch {
            dao.deletDailyTask(taskId)
        }

    }

    suspend fun getMaxId(): Long {
        return withContext(Dispatchers.IO) {
            dao.getMaxId() ?: 0
        }

    }


    fun insertDaily(taskId: Long) {
        viewModelScope.launch {
            for (x in 1..365) {
                dao.insertDaily(taskId, x.toLong())
            }
        }

    }

    suspend fun selectdailbyid(taskId: Long, date: Long): DailyTask {
        return withContext(Dispatchers.IO) {
            dao.selectdailbyid(taskId, date)
        }
    }

    fun updateedone(dailyTask: DailyTask) {
        viewModelScope.launch {
            dao.updatee(dailyTask)
        }
    }

}