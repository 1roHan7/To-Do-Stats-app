// TaskUtils.kt
package com.example.todostats

import java.util.*

// Helper functions for analytics calculations
fun calculateTaskStats(task: TodoTask, filter: DateFilter): TaskStats {
    val now = Date()
    val calendar = Calendar.getInstance()

    val startDate = when (filter) {
        DateFilter.THIS_WEEK -> {
            calendar.time = now
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            calendar.time
        }
        DateFilter.THIS_MONTH -> {
            calendar.time = now
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.time
        }
        else -> task.createdDate
    }

    val endDate = now

    // Calculate expected occurrences
    val expected = calculateExpectedOccurrences(task, startDate, endDate)

    // Calculate completed occurrences
    val completed = task.completions.count { completion ->
        completion.after(startDate) && completion.before(endDate) ||
                completion.equals(startDate) || completion.equals(endDate)
    }

    return TaskStats(completed, expected)
}

fun calculateExpectedOccurrences(task: TodoTask, startDate: Date, endDate: Date): Int {
    val calendar = Calendar.getInstance()
    var count = 0

    calendar.time = startDate
    while (calendar.time.before(endDate) || calendar.time.equals(endDate)) {
        when (task.repeatType) {
            RepeatType.DAILY -> count++
            RepeatType.WEEKLY -> {
                val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
                val mondayBasedDay = if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1
                if (task.daysOfWeek.contains(mondayBasedDay)) count++
            }
            RepeatType.MONTHLY -> {
                if (calendar.get(Calendar.DAY_OF_MONTH) == Calendar.getInstance().apply { time = task.createdDate }.get(Calendar.DAY_OF_MONTH)) {
                    count++
                }
            }
        }
        calendar.add(Calendar.DAY_OF_MONTH, 1)
    }

    return count
}