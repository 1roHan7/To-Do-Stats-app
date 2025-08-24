package com.example.todoapp

import java.util.*

// Data Classes and Enums
data class TodoTask(
    val id: String,
    val title: String,
    val repeatType: RepeatType,
    val daysOfWeek: Set<Int> = emptySet(), // 1=Monday, 7=Sunday
    val createdDate: Date,
    val completions: List<Date> = emptyList()
)

enum class RepeatType(val displayName: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

enum class DateFilter(val displayName: String) {
    ALL_TIME("All Time"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    CUSTOM("Custom")
}

data class TaskStats(
    val completed: Int,
    val expected: Int
)