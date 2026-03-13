package com.rustore.spokoynyvyhod.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rustore.spokoynyvyhod.domain.AppTheme
import com.rustore.spokoynyvyhod.domain.ReminderSettings
import com.rustore.spokoynyvyhod.rustore.UpdateState
import com.rustore.spokoynyvyhod.ui.AppUiState

@Composable
fun SettingsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onEnableChanged: (Long, Boolean) -> Unit,
    onReminderChanged: (ReminderSettings) -> Unit,
    onThemeChanged: (AppTheme) -> Unit,
    onMove: (Long, Int) -> Unit,
    onRename: (Long, String) -> Unit
) {
    val hour = remember { mutableStateOf(state.reminder.hour.toString()) }
    val minute = remember { mutableStateOf(state.reminder.minute.toString()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Настройки")
        when (val update = state.updateState) {
            is UpdateState.Available -> Text("Доступно обновление: ${update.versionName}")
            UpdateState.NotAvailable -> Text("Обновление не найдено")
        }
        Text("Напоминание")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Включить")
            Switch(checked = state.reminder.enabled, onCheckedChange = {
                onReminderChanged(state.reminder.copy(enabled = it))
            })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = hour.value, onValueChange = { hour.value = it }, label = { Text("Часы") })
            OutlinedTextField(value = minute.value, onValueChange = { minute.value = it }, label = { Text("Минуты") })
        }
        Button(onClick = {
            onReminderChanged(state.reminder.copy(hour = hour.value.toIntOrNull()?.coerceIn(0, 23) ?: 8, minute = minute.value.toIntOrNull()?.coerceIn(0, 59) ?: 0))
        }) { Text("Сохранить время") }

        Text("Видимость стандартных дел")
        state.tasks.filter { it.isDefault }.forEach { task ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(task.title)
                Switch(checked = task.isEnabled, onCheckedChange = { onEnableChanged(task.id, it) })
            }
        }

        Text("Переименовать своё дело")
        state.tasks.filter { !it.isDefault }.take(1).forEach { task ->
            Button(onClick = { onRename(task.id, "${task.title} ✨") }) { Text("Переименовать ${task.title}") }
            Button(onClick = { onMove(task.id, 0) }) { Text("Поднять наверх") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onThemeChanged(AppTheme.SYSTEM) }) { Text("Системная") }
            Button(onClick = { onThemeChanged(AppTheme.LIGHT) }) { Text("Светлая") }
            Button(onClick = { onThemeChanged(AppTheme.DARK) }) { Text("Тёмная") }
        }
        Button(onClick = onBack) { Text("Готово") }
    }
}
