package com.example.viikko1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.viikko1.data.local.AppDatabase
import com.example.viikko1.data.model.TaskEntity
import com.example.viikko1.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).taskDao()
    private val repository = TaskRepository(dao)

    val tasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTask = MutableStateFlow<TaskEntity?>(null)
    val selectedTask: StateFlow<TaskEntity?> = _selectedTask

    val addTaskDialogVisible = MutableStateFlow(false)

    fun openTask(id: Int) {
        viewModelScope.launch {
            _selectedTask.value = dao.getTaskById(id)
        }
    }

    fun addTask(title: String, description: String) {
        viewModelScope.launch {
            repository.insert(TaskEntity(title = title, description = description))
        }
    }

    fun toggleDone(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleCompleted(task)
        }
    }

    fun removeTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.update(task)
        }
        _selectedTask.value = null
    }

    fun closeDialog() {
        _selectedTask.value = null
    }
}
