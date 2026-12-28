package com.example.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planner.domain.relativeTitle
import com.example.planner.domain.shortTitle
import com.example.planner.ui.HistoryFilter
import com.example.planner.ui.PlannerViewModel
import com.example.planner.ui.TaskUi
import com.example.planner.ui.components.EmptyState
import com.example.planner.ui.components.PlannerChip
import com.example.planner.ui.components.TaskCard
import com.example.planner.ui.theme.ActivePalette
import java.time.LocalDate

private val P = ActivePalette

/** История планов: выполненные (или пропущенные) задачи, сгруппированные по датам. */
@Composable
fun HistoryScreen(
    vm: PlannerViewModel,
    onEditTask: (TaskUi) -> Unit
) {
    val groups by vm.history.collectAsStateWithLifecycle()
    val filter by vm.historyFilter.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(P.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
        ) {
            Text("История", style = MaterialTheme.typography.headlineMedium, color = P.primary)
            Text(
                "Все завершённые планы по датам",
                style = MaterialTheme.typography.bodyMedium,
                color = P.textSecondary
            )
        }

        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryFilter.entries.forEach { option ->
                PlannerChip(
                    selected = option == filter,
                    label = option.label,
                    onClick = { vm.setHistoryFilter(option) }
                )
            }
        }

        if (groups.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.History,
                title = if (filter == HistoryFilter.COMPLETED) "Пока нет выполненных задач" else "Пропущенных задач нет",
                subtitle = if (filter == HistoryFilter.COMPLETED)
                    "Отмечайте задачи галочкой — они появятся здесь"
                else
                    "Отлично! За последние 60 дней вы ничего не пропустили"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                groups.forEach { group ->
                    item(key = "header_${group.date.toEpochDay()}") {
                        DateHeader(
                            date = group.date,
                            count = group.items.size,
                            modifier = Modifier.animateItem()
                        )
                    }
                    items(
                        items = group.items,
                        key = { "${it.task.id}_${it.date.toEpochDay()}" }
                    ) { item ->
                        TaskCard(
                            item = item,
                            onToggle = { vm.toggleCompleted(item) },
                            onClick = { onEditTask(item) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateHeader(date: LocalDate, count: Int, modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val isNear = date == today || date == today.minusDays(1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (isNear) "${date.relativeTitle()} · ${date.shortTitle()}" else date.shortTitle(),
            style = MaterialTheme.typography.titleMedium,
            color = P.primary
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelLarge,
            color = P.textSecondary
        )
    }
}
