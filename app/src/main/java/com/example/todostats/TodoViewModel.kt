// TodoViewModel.kt - Complete updated version
package com.example.todostats

import android.content.Context
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*

class TodoViewModel : ViewModel() {
    private val _tasks = MutableStateFlow<List<TodoTask>>(emptyList())
    val tasks: StateFlow<List<TodoTask>> = _tasks.asStateFlow()

    private var taskStorage: TaskStorage? = null
    var selectedTask: TodoTask? = null

    fun loadTasks(context: Context) {
        if (taskStorage == null) {
            taskStorage = TaskStorage(context)
        }

        val savedTasks = taskStorage!!.loadTasks()

        // If no saved tasks and it's first launch, create sample data
        if (savedTasks.isEmpty() && taskStorage!!.isFirstLaunch()) {
            val sampleTasks = createSampleTasks()
            _tasks.value = sampleTasks
            saveTasks()
        } else {
            _tasks.value = savedTasks
        }
    }

    private fun createSampleTasks(): List<TodoTask> {
        return listOf(
            TodoTask(
                id = "sample_1",
                title = "Go to Gym",
                repeatType = RepeatType.WEEKLY,
                daysOfWeek = setOf(1, 2, 3, 4, 5), // Mon-Fri
                createdDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -30) }.time,
                completions = generateSampleCompletions(setOf(1, 2, 3, 4, 5), 30, 0.6)
            ),
            TodoTask(
                id = "sample_2",
                title = "Read Book",
                repeatType = RepeatType.DAILY,
                createdDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -14) }.time,
                completions = generateSampleCompletions(emptySet(), 14, 0.4)
            )
        )
    }

    private fun generateSampleCompletions(daysOfWeek: Set<Int>, daysBack: Int, completionRate: Double): List<Date> {
        val completions = mutableListOf<Date>()
        val calendar = Calendar.getInstance()

        for (i in 1..daysBack) {
            calendar.add(Calendar.DAY_OF_MONTH, -1)

            val shouldComplete = if (daysOfWeek.isNotEmpty()) {
                // Weekly task - check if it's a scheduled day
                val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
                val mondayBasedDay = if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1
                daysOfWeek.contains(mondayBasedDay) && Math.random() < completionRate
            } else {
                // Daily task
                Math.random() < completionRate
            }

            if (shouldComplete) {
                completions.add(Date(calendar.timeInMillis))
            }
        }
        return completions
    }

    fun addTask(task: TodoTask, context: Context) {
        _tasks.value = _tasks.value + task
        saveTasks()
    }

    fun markTaskDone(task: TodoTask, date: Date, context: Context) {
        val updatedTasks = _tasks.value.map { currentTask ->
            if (currentTask.id == task.id) {
                val newCompletions = currentTask.completions + date
                currentTask.copy(completions = newCompletions.distinct().sortedDescending())
            } else {
                currentTask
            }
        }
        _tasks.value = updatedTasks
        saveTasks()
    }

    fun deleteTask(taskId: String, context: Context) {
        _tasks.value = _tasks.value.filter { it.id != taskId }
        saveTasks()
    }

    private fun saveTasks() {
        taskStorage?.saveTasks(_tasks.value)
    }

    fun getTodayTasks(): List<TodoTask> {
        val today = Calendar.getInstance()
        val todayDayOfWeek = if (today.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) 7 else today.get(Calendar.DAY_OF_WEEK) - 1

        return _tasks.value.filter { task ->
            when (task.repeatType) {
                RepeatType.DAILY -> true
                RepeatType.WEEKLY -> task.daysOfWeek.contains(todayDayOfWeek)
                RepeatType.MONTHLY -> {
                    val taskCreatedDay = Calendar.getInstance().apply { time = task.createdDate }.get(Calendar.DAY_OF_MONTH)
                    today.get(Calendar.DAY_OF_MONTH) == taskCreatedDay
                }
            }
        }
    }

    // Optional: Add function to clear all data (for testing)
    fun clearAllTasks(context: Context) {
        _tasks.value = emptyList()
        taskStorage?.clearAllTasks()
    }
}