package com.example.viikko1.data.repository

import com.example.viikko1.data.local.TaskDao
import com.example.viikko1.data.model.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {

    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()

    suspend fun insert(task: TaskEntity) {
        dao.insert(task)
    }

    suspend fun update(task: TaskEntity) {
        dao.update(task)
    }

    suspend fun delete(task: TaskEntity) {
        dao.delete(task)
    }

    suspend fun deleteById(id: Int) {
        dao.deleteById(id)
    }

    suspend fun toggleCompleted(task: TaskEntity) {
        dao.updateTaskStatus(task.id, !task.isCompleted)
    }
}
