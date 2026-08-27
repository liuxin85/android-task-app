package com.example.demo.data

import com.example.demo.data.network.TaskApiService
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val taskApiService: TaskApiService,
) {
    fun observeTasks(): Flow<List<Task>> = taskDao.observeAll()

    suspend fun addTask(title: String) = taskDao.insert(Task(title = title.trim()))

    suspend fun toggleTask(task: Task) = taskDao.update(task.copy(isCompleted = !task.isCompleted))

    suspend fun deleteTask(task: Task) = taskDao.delete(task)

    suspend fun importSampleTasks(): Int {
        val remoteTasks = taskApiService.getTasks(userId = 1).take(3)
        remoteTasks.forEach { remoteTask ->
            taskDao.insert(
                Task(
                    title = remoteTask.title,
                    isCompleted = remoteTask.completed,
                ),
            )
        }
        return remoteTasks.size
    }
}
