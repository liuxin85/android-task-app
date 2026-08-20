package com.example.demo.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    fun observeTasks(): Flow<List<Task>> = taskDao.observeAll()

    suspend fun addTask(title: String) = taskDao.insert(Task(title = title.trim()))

    suspend fun toggleTask(task: Task) = taskDao.update(task.copy(isCompleted = !task.isCompleted))

    suspend fun deleteTask(task: Task) = taskDao.delete(task)
}
