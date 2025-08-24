// TodoTask.kt
package com.example.todostats

import com.google.gson.annotations.SerializedName
import java.util.*

// Data Classes and Enums
data class TodoTask(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("repeatType")
    val repeatType: RepeatType,
    @SerializedName("daysOfWeek")
    val daysOfWeek: Set<Int> = emptySet(), // 1=Monday, 7=Sunday
    @SerializedName("createdDate")
    val createdDate: Date,
    @SerializedName("completions")
    val completions: List<Date> = emptyList()
)

enum class RepeatType(val displayName: String) {
    @SerializedName("DAILY")
    DAILY("Daily"),
    @SerializedName("WEEKLY")
    WEEKLY("Weekly"),
    @SerializedName("MONTHLY")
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