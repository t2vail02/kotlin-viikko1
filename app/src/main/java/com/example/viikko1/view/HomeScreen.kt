package com.example.viikko1.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.viikko1.data.model.TaskEntity
import com.example.viikko1.viewmodel.TaskViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TaskViewModel,
    onTaskClick: (Int) -> Unit = {},
    onAddClick: () -> Unit = {},
    onNavigateCalendar: () -> Unit = {},
    onNavigateSettings: () -> Unit = {}
) {

    val tasks by viewModel.tasks.collectAsState()
    val selectedTask by viewModel.selectedTask.collectAsState()
    val addTaskFlag by viewModel.addTaskDialogVisible.collectAsState()
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    Column(modifier = Modifier.padding(16.dp)) {

        TopAppBar(
            title = { Text("Task List") },
            actions = {
                IconButton(onClick = onNavigateCalendar) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Go to calendar")
                }
                IconButton(onClick = onNavigateSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Go to settings")
                }
            }
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(tasks) { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTaskClick(task.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                task.title,
                                style = MaterialTheme.typography.bodyLarge,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                            )
                            Text(
                                Instant.ofEpochMilli(task.createdAt)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                                    .format(formatter),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { viewModel.toggleDone(task) }
                        )
                    }
                }
            }
        }

        Button(
            onClick = onAddClick,
            modifier = Modifier.padding(8.dp),
        ) {
            Text("Add Task")
        }
    }

    // Detail dialog
    if (selectedTask != null) {
        DetailDialog(
            task = selectedTask!!,
            onDismiss = { viewModel.closeDialog() },
            onSave = { viewModel.updateTask(it) },
            onDelete = {
                viewModel.removeTask(it)
                viewModel.closeDialog()
            }
        )
    }

    // Add dialog
    if (addTaskFlag) {
        AddDialog(
            onClose = { viewModel.addTaskDialogVisible.value = false },
            onSave = { title, description ->
                viewModel.addTask(title, description)
            }
        )
    }
}
