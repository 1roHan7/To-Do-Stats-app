// TaskStorage.kt
package com.example.todostats

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

class TaskStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("todo_tasks", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val TASKS_KEY = "tasks_list"
        private const val FIRST_LAUNCH_KEY = "first_launch"
    }

    fun saveTasks(tasks: List<TodoTask>) {
        val json = gson.toJson(tasks)
        prefs.edit().putString(TASKS_KEY, json).apply()
    }

    fun loadTasks(): List<TodoTask> {
        val json = prefs.getString(TASKS_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<List<TodoTask>>() {}.type
            try {
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                // If there's an error parsing, return empty list and clear corrupted data
                prefs.edit().remove(TASKS_KEY).apply()
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    fun isFirstLaunch(): Boolean {
        val isFirst = prefs.getBoolean(FIRST_LAUNCH_KEY, true)
        if (isFirst) {
            prefs.edit().putBoolean(FIRST_LAUNCH_KEY, false).apply()
        }
        return isFirst
    }

    fun clearAllTasks() {
        prefs.edit().remove(TASKS_KEY).apply()
    }
}