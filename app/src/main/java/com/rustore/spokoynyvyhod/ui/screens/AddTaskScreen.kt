package com.rustore.spokoynyvyhod.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rustore.spokoynyvyhod.util.IconCatalog

@Composable
fun AddTaskScreen(onSave: (String, String) -> Unit, onBack: () -> Unit) {
    val title = remember { mutableStateOf("") }
    val icon = remember { mutableStateOf("custom") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Новое дело")
        OutlinedTextField(
            value = title.value,
            onValueChange = { title.value = it.take(40) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Название") }
        )
        Text("Выберите иконку")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(IconCatalog.availableKeys) { key ->
                Button(onClick = { icon.value = key }) { Text(key) }
            }
        }
        Text("Выбрано: ${icon.value}")
        Button(onClick = { onSave(title.value, icon.value) }, enabled = title.value.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Сохранить") }
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }
}
