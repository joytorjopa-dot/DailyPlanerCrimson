package com.example.planner.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planner.domain.fullTitle
import com.example.planner.domain.pickerMillisToDate
import com.example.planner.domain.relativeTitle
import com.example.planner.domain.toPickerMillis
import com.example.planner.domain.weekdayShort
import com.example.planner.ui.PlannerViewModel
import com.example.planner.ui.TaskUi
import com.example.planner.ui.components.EmptyState
import com.example.planner.ui.components.TaskCard
import com.example.planner.ui.theme.ActivePalette
import java.time.LocalDate

private val P = ActivePalette

/** Горизонтальный календарь: 365 дней назад и 365 вперёд от сегодняшнего дня. */
private const val DAYS_BACK = 365
private const val DAYS_TOTAL = 731

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: PlannerViewModel,
    onEditTask: (TaskUi) -> Unit
) {
    val selected by vm.selectedDate.collectAsStateWithLifecycle()
    val tasks by vm.dayTasks.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }
    var showPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(P.background)
    ) {
        // ---------- Заголовок ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selected.relativeTitle(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = P.primary
                )
                Text(
                    text = selected.fullTitle(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = P.textSecondary
                )
            }
            if (selected != today) {
                TextButton(onClick = { vm.selectDate(today) }) { Text("Сегодня") }
            }
            IconButton(onClick = { showPicker = true }) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = "Выбрать дату", tint = P.primary)
            }
        }

        // ---------- Календарь ----------
        CalendarStrip(selected = selected, today = today, onSelect = vm::selectDate)

        // ---------- Прогресс дня ----------
        if (tasks.isNotEmpty()) {
            val done = tasks.count { it.completed }
            val progress by animateFloatAsState(
                targetValue = done / tasks.size.toFloat(),
                animationSpec = tween(400),
                label = "dayProgress"
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = P.primary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Выполнено $done из ${tasks.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = P.onPrimary
                        )
                        Text(
                            "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = P.onPrimary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }
        } else {
            Spacer(Modifier.height(8.dp))
        }

        // ---------- Список задач ----------
        if (tasks.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.EventAvailable,
                title = "На этот день планов нет",
                subtitle = "Нажмите «+», чтобы добавить первую задачу"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tasks, key = { it.task.id }) { item ->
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

    // ---------- Выбор произвольной даты ----------
    if (showPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = selected.toPickerMillis())
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { vm.selectDate(it.pickerMillisToDate()) }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Отмена") } },
            colors = androidx.compose.material3.DatePickerDefaults.colors(containerColor = P.surface)
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun CalendarStrip(
    selected: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit
) {
    fun indexOf(date: LocalDate): Int = (date.toEpochDay() - today.toEpochDay()).toInt() + DAYS_BACK

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (indexOf(selected) - 2).coerceIn(0, DAYS_TOTAL - 1)
    )
    // Когда дата меняется (кнопка «Сегодня», DatePicker) — прокручиваем календарь к ней.
    LaunchedEffect(selected) {
        val index = indexOf(selected)
        if (index in 0 until DAYS_TOTAL) listState.animateScrollToItem((index - 2).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(count = DAYS_TOTAL, key = { it }) { i ->
            val date = today.plusDays((i - DAYS_BACK).toLong())
            DayChip(
                date = date,
                isSelected = date == selected,
                isToday = date == today,
                onClick = { onSelect(date) }
            )
        }
    }
}

@Composable
private fun DayChip(date: LocalDate, isSelected: Boolean, isToday: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val borderColor = when {
        isSelected -> P.primary
        isToday -> P.accent
        else -> P.outline
    }
    Column(
        modifier = Modifier
            .width(54.dp)
            .clip(shape)
            .background(if (isSelected) P.primary else P.surface)
            .border(if (isToday && !isSelected) 1.5.dp else 1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = date.weekdayShort(),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) P.onPrimary.copy(alpha = 0.8f) else P.textSecondary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = if (isSelected) P.onPrimary else if (isToday) P.accent else P.textPrimary
        )
    }
}
