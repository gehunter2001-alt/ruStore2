package com.rustore.spokoynyvyhod.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Зачем это приложение")
        Text("Проверь важное перед выходом и не тревожься по дороге.")
        Text("Как пользоваться")
        Text("Включайте свитч у каждого выполненного дела.")
        Text("Ежедневный старт")
        Text("Список автоматически обнуляется каждый новый день.")
        Button(onClick = onFinish) { Text("Начать") }
    }
}
