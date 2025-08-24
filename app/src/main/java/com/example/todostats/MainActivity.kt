// MainActivity.kt
package com.example.todostats
import androidx.compose.material3.AlertDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todostats.ui.theme.TodoStatsTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodoStatsTheme {
                TodoStatsApp()
            }
        }
    }
}

// Main App Composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoStatsApp() {
    val viewModel: TodoViewModel = viewModel()
    var currentScreen by remember { mutableStateOf("tasks") }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadTasks(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("To-Do Stats") },
                actions = {
                    Row {
                        TextButton(
                            onClick = { currentScreen = "tasks" }
                        ) {
                            Text("Tasks", color = if (currentScreen == "tasks") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                        TextButton(
                            onClick = { currentScreen = "analytics" }
                        ) {
                            Text("Analytics", color = if (currentScreen == "analytics") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentScreen == "tasks") {
                FloatingActionButton(
                    onClick = { currentScreen = "add" }
                ) {
                    Text("+", fontSize = 20.sp)
                }
            }
        }
    ) { paddingValues ->
        when (currentScreen) {
            "tasks" -> TasksScreen(
                modifier = Modifier.padding(paddingValues),
                viewModel = viewModel,
                onTaskClick = { task ->
                    viewModel.selectedTask = task
                    currentScreen = "task_detail"
                }
            )
            "add" -> AddTaskScreen(
                modifier = Modifier.padding(paddingValues),
                onSave = { task ->
                    viewModel.addTask(task, context)
                    currentScreen = "tasks"
                },
                onCancel = { currentScreen = "tasks" }
            )
            "task_detail" -> TaskDetailScreen(
                modifier = Modifier.padding(paddingValues),
                task = viewModel.selectedTask!!,
                onBack = { currentScreen = "tasks" },
                onMarkDone = { task, date ->
                    viewModel.markTaskDone(task, date, context)
                    currentScreen = "tasks"
                },
                onDelete = { task ->
                    viewModel.deleteTask(task.id, context)
                    currentScreen = "tasks"
                }
            )
            "analytics" -> AnalyticsScreen(
                modifier = Modifier.padding(paddingValues),
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    viewModel: TodoViewModel,
    onTaskClick: (TodoTask) -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    val todayTasks = viewModel.getTodayTasks()

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Today's Tasks",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(todayTasks) { task ->
            TaskItem(
                task = task,
                onClick = { onTaskClick(task) },
                isToday = true
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "All Tasks",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(tasks) { task ->
            TaskItem(
                task = task,
                onClick = { onTaskClick(task) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItem(
    task: TodoTask,
    onClick: () -> Unit,
    isToday: Boolean = false
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = task.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Repeat: ${task.repeatType.displayName}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Created: ${dateFormat.format(task.createdDate)}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    modifier: Modifier = Modifier,
    onSave: (TodoTask) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedRepeatType by remember { mutableStateOf(RepeatType.DAILY) }
    var selectedDays by remember { mutableStateOf(setOf<Int>()) }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Add New Task",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Task Title") },
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = selectedRepeatType.displayName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Repeat Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                RepeatType.values().forEach { repeatType ->
                    DropdownMenuItem(
                        text = { Text(repeatType.displayName) },
                        onClick = {
                            selectedRepeatType = repeatType
                            expanded = false
                        }
                    )
                }
            }
        }

        if (selectedRepeatType == RepeatType.WEEKLY) {
            Text("Select Days:")
            val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            LazyColumn {
                items(daysOfWeek.size) { index ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedDays.contains(index + 1),
                            onCheckedChange = { checked ->
                                selectedDays = if (checked) {
                                    selectedDays + (index + 1)
                                } else {
                                    selectedDays - (index + 1)
                                }
                            }
                        )
                        Text(daysOfWeek[index])
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val task = TodoTask(
                            id = System.currentTimeMillis().toString(),
                            title = title,
                            repeatType = selectedRepeatType,
                            daysOfWeek = selectedDays,
                            createdDate = Date()
                        )
                        onSave(task)
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = title.isNotBlank()
            ) {
                Text("Save")
            }
        }
    }
}

@Composable
fun TaskDetailScreen(
    modifier: Modifier = Modifier,
    task: TodoTask,
    onBack: () -> Unit,
    onMarkDone: (TodoTask, Date) -> Unit,
    onDelete: (TodoTask) -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val today = Date()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row {
            Button(onClick = onBack) {
                Text("← Back")
            }
        }

        Text(
            text = task.title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Task Details", fontWeight = FontWeight.Medium)
                Text("Repeat: ${task.repeatType.displayName}")
                Text("Created: ${dateFormat.format(task.createdDate)}")
                if (task.daysOfWeek.isNotEmpty()) {
                    val days = task.daysOfWeek.sorted().joinToString(", ") {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")[it - 1]
                    }
                    Text("Days: $days")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onMarkDone(task, today) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Mark as Done Today")
            }

            Button(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete Task")
            }
        }

        // Show recent completions
        Text("Recent Completions:", fontWeight = FontWeight.Medium)
        val recentCompletions = task.completions.sortedByDescending { it }.take(10)
        LazyColumn {
            items(recentCompletions) { date ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "✓ ${dateFormat.format(date)}",
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Task") },
            text = { Text("Are you sure you want to delete '${task.title}'? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(task)
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    modifier: Modifier = Modifier,
    viewModel: TodoViewModel
) {
    val tasks by viewModel.tasks.collectAsState()
    var selectedFilter by remember { mutableStateOf(DateFilter.ALL_TIME) }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Analytics Dashboard",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        // Filter dropdown
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = selectedFilter.displayName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Time Period") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DateFilter.values().forEach { filter ->
                    DropdownMenuItem(
                        text = { Text(filter.displayName) },
                        onClick = {
                            selectedFilter = filter
                            expanded = false
                        }
                    )
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tasks) { task ->
                TaskAnalyticsItem(task = task, filter = selectedFilter)
            }
        }
    }
}

@Composable
fun TaskAnalyticsItem(task: TodoTask, filter: DateFilter) {
    val stats = calculateTaskStats(task, filter)
    val percentage = if (stats.expected > 0) (stats.completed * 100 / stats.expected) else 0
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = task.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Stats: ${stats.completed}/${stats.expected} - ${percentage}%",
                fontSize = 14.sp,
                color = if (percentage >= 70) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Text(
                text = "Created: ${dateFormat.format(task.createdDate)}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Progress bar
            LinearProgressIndicator(
                progress = if (stats.expected > 0) stats.completed.toFloat() / stats.expected else 0f,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}