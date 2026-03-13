package com.rustore.spokoynyvyhod.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rustore.spokoynyvyhod.ui.AppUiState
import com.rustore.spokoynyvyhod.ui.components.TaskCard

@Composable
fun QuickCheckScreen(
    state: AppUiState,
    onToggle: (Long, Boolean) -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
    onDoneMessageConsumed: () -> Unit
) {
    if (state.doneMessageVisible) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Главное проверено")
            Text("Можно выходить спокойнее")
            Button(onClick = {
                onDoneMessageConsumed()
                onBack()
            }) { Text("К списку") }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Перед выходом")
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.tasks.filter { it.isEnabled }, key = { it.id }) { task ->
                TaskCard(task = task, onToggle = { onToggle(task.id, it) }, modifier = Modifier.fillMaxWidth())
            }
        }
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Я всё проверил") }
    }
}
