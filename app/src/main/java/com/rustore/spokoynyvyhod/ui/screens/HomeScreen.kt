package com.rustore.spokoynyvyhod.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rustore.spokoynyvyhod.domain.TaskItem
import com.rustore.spokoynyvyhod.ui.AppUiState
import com.rustore.spokoynyvyhod.ui.components.TaskCard
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    state: AppUiState,
    onToggle: (Long, Boolean) -> Unit,
    onAdd: () -> Unit,
    onReset: () -> Unit,
    onQuickCheck: () -> Unit,
    onSettings: () -> Unit,
    onHistory: () -> Unit,
    onDelete: (Long) -> Unit,
    onRestore: (String, String) -> Unit,
    onPin: (Long, Boolean) -> Unit
) {
    val showResetDialog = remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Спокойный выход")
                    Text("Сегодня всё под контролем")
                }
                Row {
                    IconButton(onClick = onHistory) { Text("Ист") }
                    IconButton(onClick = onSettings) { Text("⚙") }
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(state.tasks.filter { it.isEnabled }, key = { it.id }) { task ->
                    TaskCard(task = task, onToggle = { onToggle(task.id, it) })
                    TaskActions(task, onDelete, onRestore, onPin, snackbarHostState)
                }
            }
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("Добавить своё дело") }
            Button(onClick = { showResetDialog.value = true }, modifier = Modifier.fillMaxWidth()) { Text("Сбросить все отметки") }
            Button(onClick = onQuickCheck, modifier = Modifier.fillMaxWidth()) { Text("Перед выходом") }
        }
    }

    if (showResetDialog.value) {
        AlertDialog(
            onDismissRequest = { showResetDialog.value = false },
            confirmButton = {
                TextButton(onClick = {
                    onReset()
                    showResetDialog.value = false
                }) { Text("Сбросить") }
            },
            dismissButton = { TextButton(onClick = { showResetDialog.value = false }) { Text("Отмена") } },
            title = { Text("Сбросить отметки?") },
            text = { Text("Это действие обнулит выполненные дела за сегодня.") }
        )
    }

}

@Composable
private fun TaskActions(task: TaskItem, onDelete: (Long) -> Unit, onRestore: (String, String) -> Unit, onPin: (Long, Boolean) -> Unit, snackbarHostState: SnackbarHostState) {
    val scope = rememberCoroutineScope()
    if (!task.isDefault) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { onPin(task.id, !task.isPinned) }) { Text(if (task.isPinned) "Открепить" else "Закрепить") }
            TextButton(onClick = {
                onDelete(task.id)
                scope.launch {
                    val result = snackbarHostState.showSnackbar("Дело удалено", actionLabel = "Отменить")
                    if (result == SnackbarResult.ActionPerformed) onRestore(task.title, task.iconKey)
                }
            }) { Text("Удалить") }
        }
    }
}
