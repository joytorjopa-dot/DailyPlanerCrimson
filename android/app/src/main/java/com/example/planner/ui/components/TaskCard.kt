package com.example.planner.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.planner.domain.RepeatType
import com.example.planner.domain.TimeFormatter
import com.example.planner.domain.offsets
import com.example.planner.domain.repeat
import com.example.planner.domain.repeatSummary
import com.example.planner.domain.startTime
import com.example.planner.ui.TaskUi
import com.example.planner.ui.theme.ActivePalette

private val P = ActivePalette

/** Чистая карточка задачи: чекбокс, название с анимированным зачёркиванием, время, категория. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
    item: TaskUi,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val task = item.task
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = P.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            CheckCircle(checked = item.completed, onToggle = onToggle)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                StrikeText(
                    text = task.title,
                    struck = item.completed,
                    style = MaterialTheme.typography.titleMedium,
                    color = P.textPrimary
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = P.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                FlowRow(
                    modifier = Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetaItem(Icons.Filled.Schedule, task.startTime().format(TimeFormatter))
                    item.category?.let { CategoryBadge(it) }
                    if (task.offsets().isNotEmpty()) {
                        Icon(
                            Icons.Filled.NotificationsActive,
                            contentDescription = "Есть напоминание",
                            tint = P.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (task.repeat() != RepeatType.NONE) {
                        MetaItem(Icons.Filled.Repeat, task.repeatSummary())
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = P.textSecondary, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = P.textSecondary)
    }
}

/** Пустое состояние списка. */
@Composable
fun EmptyState(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(P.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = P.primary, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = P.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.size(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = P.textSecondary, textAlign = TextAlign.Center)
    }
}
