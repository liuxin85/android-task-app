package com.example.demo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.demo.data.Task
import com.example.demo.data.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {
    val tasks: StateFlow<List<Task>> = repository.observeTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val _importState = MutableStateFlow(RemoteImportUiState())
    val importState: StateFlow<RemoteImportUiState> = _importState

    fun addTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch { repository.addTask(title) }
    }

    fun toggleTask(task: Task) {
        viewModelScope.launch { repository.toggleTask(task) }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun importSampleTasks() {
        if (_importState.value.isLoading) return

        _importState.value = RemoteImportUiState(isLoading = true)
        viewModelScope.launch {
            runCatching { repository.importSampleTasks() }
                .onSuccess { importedCount ->
                    _importState.value = RemoteImportUiState(
                        message = "已从网络导入 $importedCount 条示例任务",
                    )
                }
                .onFailure {
                    _importState.value = RemoteImportUiState(
                        message = "网络请求失败，请检查网络后重试",
                    )
                }
        }
    }
}

data class RemoteImportUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
)

class TaskViewModelFactory(private val repository: TaskRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TaskViewModel::class.java))
        return TaskViewModel(repository) as T
    }
}
