package com.example.viikko1.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.viikko1.data.model.TaskEntity
import com.example.viikko1.viewmodel.TaskViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: TaskViewModel,
    onTaskClick: (Int) -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateSettings: () -> Unit = {}
) {
    val tasks by viewModel.tasks.collectAsState()
    val selectedTask by viewModel.selectedTask.collectAsState()
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    // Ryhmitellään createdAt-päivämäärän mukaan
    val grouped = tasks.groupBy {
        Instant.ofEpochMilli(it.createdAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }.toSortedMap()

    Column(modifier = Modifier.padding(16.dp)) {

        TopAppBar(
            title = { Text("Calendar") },
            actions = {
                IconButton(onClick = onNavigateHome){
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Go to list")
                }
                IconButton(onClick = onNavigateSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Go to settings")
                }
            }
        )

        LazyColumn {
            grouped.forEach { (date, tasksOfDay) ->

                item {
                    Text(
                        text = date.format(formatter),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }

                items(tasksOfDay) { task ->
                    CalendarTaskCard(
                        task = task,
                        onTaskClick = { id -> onTaskClick(id) }
                    )
                }
            }
        }
    }

    if (selectedTask != null) {
        DetailDialog(
            task = selectedTask!!,
            onDismiss = { viewModel.closeDialog() },
            onSave = { viewModel.updateTask(it) },
            onDelete = { viewModel.removeTask(it) }
        )
    }
}

@Composable
fun CalendarTaskCard(
    task: TaskEntity,
    onTaskClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth()
            .clickable { onTaskClick(task.id) }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            if (task.description.isNotBlank()) {
                Text(task.description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
