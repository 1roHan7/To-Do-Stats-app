package com.example.todoapp

import android.content.Context
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*

class TodoViewModel : ViewModel() {
    private val _tasks = MutableStateFlow<List<TodoTask>>(emptyList())
    val tasks: StateFlow<List<TodoTask>> = _tasks.asStateFlow()

    var selectedTask: TodoTask? = null

    fun loadTasks(context: Context) {
        // In a real app, you would load from database or SharedPreferences
        // For demo purposes, we'll start with sample data
        if (_tasks.value.isEmpty()) {
            val sampleTasks = listOf(
                TodoTask(
                    id = "1",
                    title = "Go to Gym",
                    repeatType = RepeatType.WEEKLY,
                    daysOfWeek = setOf(1, 2, 3, 4, 5), // Mon-Fri
                    createdDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -30) }.time,
                    completions = generateSampleCompletions()
                ),
                TodoTask(
                    id = "2",
                    title = "Read Book",
                    repeatType = RepeatType.DAILY,
                    createdDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -14) }.time,
                    completions = generateSampleReadingCompletions()
                )
            )
            _tasks.value = sampleTasks
        }
    }

    private fun generateSampleCompletions(): List<Date> {
        val completions = mutableListOf<Date>()
        val calendar = Calendar.getInstance()

        // Generate some sample completions for the gym task (60% completion rate)
        for (i in 1..20) {
            calendar.add(Calendar.DAY_OF_MONTH, -1)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            val mondayBasedDay = if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1

            if (setOf(1, 2, 3, 4, 5).contains(mondayBasedDay) && Math.random() < 0.6) {
                completions.add(Date(calendar.timeInMillis))
            }
        }
        return completions
    }

    private fun generateSampleReadingCompletions(): List<Date> {
        val completions = mutableListOf<Date>()
        val calendar = Calendar.getInstance()

        // Generate some sample completions for reading (40% completion rate)
        for (i in 1..14) {
            calendar.add(Calendar.DAY_OF_MONTH, -1)
            if (Math.random() < 0.4) {
                completions.add(Date(calendar.timeInMillis))
            }
        }
        return completions
    }

    fun addTask(task: TodoTask, context: Context) {
        _tasks.value = _tasks.value + task
        // In a real app, save to database here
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
        // In a real app, save to database here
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
}