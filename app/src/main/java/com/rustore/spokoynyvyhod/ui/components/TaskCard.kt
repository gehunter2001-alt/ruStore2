package com.rustore.spokoynyvyhod.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rustore.spokoynyvyhod.domain.TaskItem
import com.rustore.spokoynyvyhod.util.IconCatalog

@Composable
fun TaskCard(task: TaskItem, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth().semantics { contentDescription = "Дело ${task.title}" }) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(painter = painterResource(IconCatalog.resolve(task.iconKey)), contentDescription = "Иконка ${task.title}")
            Text(task.title, modifier = Modifier.weight(1f), color = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            if (task.isCompleted) Icon(Icons.Default.Check, contentDescription = "Выполнено")
            Switch(checked = task.isCompleted, onCheckedChange = onToggle)
        }
    }
}
