package com.example.demo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.demo.data.Task

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    tasks: List<Task>,
    importState: RemoteImportUiState,
    onAddClick: () -> Unit,
    onImportClick: () -> Unit,
    onTaskCheckedChange: (Task) -> Unit,
    onDeleteConfirmed: (Task) -> Unit,
) {
    var taskPendingDeletion by remember { mutableStateOf<Task?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("我的任务") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "新增任务")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NetworkImportAction(
                state = importState,
                onImportClick = onImportClick,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            if (tasks.isEmpty()) {
                EmptyTaskList(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(tasks, key = { it.id }) { task ->
                        TaskListItem(
                            task = task,
                            onCheckedChange = { onTaskCheckedChange(task) },
                            onDeleteClick = { taskPendingDeletion = task },
                        )
                    }
                }
            }
        }
    }

    taskPendingDeletion?.let { task ->
        AlertDialog(
            onDismissRequest = { taskPendingDeletion = null },
            title = { Text("删除任务？") },
            text = { Text("“${task.title}” 将被永久删除。") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteConfirmed(task)
                    taskPendingDeletion = null
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { taskPendingDeletion = null }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun NetworkImportAction(
    state: RemoteImportUiState,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = onImportClick,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.isLoading) "正在请求网络…" else "从网络导入示例任务")
        }
        if (state.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        state.message?.let { message ->
            Text(
                text = message,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun EmptyTaskList(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "还没有任务\n点击右下角按钮开始添加吧",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun TaskListItem(
    task: Task,
    onCheckedChange: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    ListItem(
        headlineContent = {
            Text(
                text = task.title,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                color = if (task.isCompleted) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        },
        leadingContent = {
            Checkbox(checked = task.isCompleted, onCheckedChange = { onCheckedChange() })
        },
        trailingContent = {
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = "删除 ${task.title}")
            }
        },
    )
}
