package com.example.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planner.data.TaskEntity
import com.example.planner.domain.RepeatType
import com.example.planner.domain.ReminderOptions
import com.example.planner.domain.WeekDayShortNames
import com.example.planner.domain.minuteOfDayToString
import com.example.planner.domain.pickerMillisToDate
import com.example.planner.domain.shortTitle
import com.example.planner.domain.startDateTime
import com.example.planner.domain.toPickerMillis
import com.example.planner.ui.CategoryIcons
import com.example.planner.ui.PlannerViewModel
import com.example.planner.ui.components.CategoryEditorDialog
import com.example.planner.ui.components.PlannerChip
import com.example.planner.ui.components.TimePickerDialog
import com.example.planner.ui.theme.ActivePalette
import com.example.planner.ui.theme.CategoryColors
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

private val P = ActivePalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditScreen(
    vm: PlannerViewModel,
    taskId: Long,
    initialEpochDay: Long,
    onClose: () -> Unit
) {
    val isEdit = taskId > 0
    val categories by vm.categories.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    // Всё состояние формы — примитивы в rememberSaveable (переживает поворот экрана).
    var loaded by rememberSaveable { mutableStateOf(false) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var dayEpoch by rememberSaveable { mutableLongStateOf(initialEpochDay) }
    var minuteOfDay by rememberSaveable { mutableIntStateOf(defaultMinuteOfDay()) }
    var categoryId by rememberSaveable { mutableLongStateOf(-1L) }
    var offsetsCsv by rememberSaveable { mutableStateOf(ReminderOptions.encode(settings.defaultOffsets)) }
    var repeatKey by rememberSaveable { mutableStateOf(RepeatType.NONE.key) }
    var repeatDays by rememberSaveable { mutableIntStateOf(0) }
    var titleError by rememberSaveable { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Загрузка существующей задачи для редактирования
    LaunchedEffect(taskId) {
        if (isEdit && !loaded) {
            val task = vm.loadTask(taskId)
            if (task == null) {
                onClose()
                return@LaunchedEffect
            }
            val start = task.startDateTime()
            title = task.title
            description = task.description
            dayEpoch = start.toLocalDate().toEpochDay()
            minuteOfDay = start.hour * 60 + start.minute
            categoryId = task.categoryId ?: -1L
            offsetsCsv = task.reminderOffsets
            repeatKey = task.repeatType
            repeatDays = task.repeatDays
        }
        loaded = true
    }

    val offsets = ReminderOptions.decode(offsetsCsv)
    val repeatType = RepeatType.from(repeatKey)
    val date = LocalDate.ofEpochDay(dayEpoch)

    fun save() {
        if (title.isBlank()) {
            titleError = true
            return
        }
        val effectiveType =
            if (repeatType == RepeatType.CUSTOM && repeatDays == 0) RepeatType.NONE else repeatType
        val startMillis = LocalDateTime.of(date, LocalTime.of(minuteOfDay / 60, minuteOfDay % 60))
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        vm.saveTask(
            TaskEntity(
                id = if (isEdit) taskId else 0L,
                title = title.trim(),
                description = description.trim(),
                startAt = startMillis,
                categoryId = categoryId.takeIf { it > 0 },
                reminderOffsets = ReminderOptions.encode(offsets),
                repeatType = effectiveType.key,
                repeatDays = if (effectiveType == RepeatType.CUSTOM) repeatDays else 0
            ),
            onDone = onClose
        )
    }

    Scaffold(
        containerColor = P.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEdit) "Редактирование" else "Новая задача",
                        style = MaterialTheme.typography.titleLarge,
                        color = P.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = P.primary)
                    }
                },
                actions = {
                    if (isEdit) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Удалить", tint = P.danger)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = P.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ---------- Название и описание ----------
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = false },
                label = { Text("Название") },
                singleLine = true,
                isError = titleError,
                supportingText = if (titleError) ({ Text("Введите название задачи") }) else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание (необязательно)") },
                minLines = 3,
                maxLines = 6,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // ---------- Дата и время ----------
            SectionLabel(if (repeatType == RepeatType.NONE) "Когда" else "Начало (первая дата)")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PickerField(
                    icon = Icons.Filled.Event,
                    label = "Дата",
                    value = date.shortTitle(),
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1.6f)
                )
                PickerField(
                    icon = Icons.Filled.Schedule,
                    label = "Время",
                    value = minuteOfDayToString(minuteOfDay),
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // ---------- Категория ----------
            SectionLabel("Категория")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlannerChip(
                    selected = categoryId <= 0,
                    label = "Без категории",
                    onClick = { categoryId = -1L }
                )
                categories.forEach { category ->
                    val colors = CategoryColors.get(category.colorIndex)
                    PlannerChip(
                        selected = category.id == categoryId,
                        label = category.name,
                        onClick = { categoryId = category.id },
                        leadingIcon = {
                            Icon(
                                CategoryIcons.get(category.iconKey),
                                contentDescription = null,
                                tint = colors.foreground,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
                PlannerChip(
                    selected = false,
                    label = "Новая",
                    onClick = { showCategoryDialog = true },
                    leadingIcon = {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                )
            }

            // ---------- Напоминания ----------
            SectionLabel("Напоминания")
            Text(
                "Можно выбрать несколько вариантов сразу",
                style = MaterialTheme.typography.bodyMedium,
                color = P.textSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlannerChip(
                    selected = offsets.isEmpty(),
                    label = "Без напоминания",
                    onClick = { offsetsCsv = "" }
                )
                ReminderOptions.offsets.forEach { minutes ->
                    PlannerChip(
                        selected = minutes in offsets,
                        label = ReminderOptions.label(minutes),
                        onClick = {
                            offsetsCsv = ReminderOptions.encode(
                                if (minutes in offsets) offsets - minutes else offsets + minutes
                            )
                        }
                    )
                }
            }

            // ---------- Повтор ----------
            SectionLabel("Повтор")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RepeatType.entries.forEach { type ->
                    PlannerChip(
                        selected = type == repeatType,
                        label = type.label,
                        onClick = {
                            repeatKey = type.key
                            if (type == RepeatType.CUSTOM && repeatDays == 0) {
                                // по умолчанию подставляем день недели выбранной даты
                                repeatDays = 1 shl (date.dayOfWeek.value - 1)
                            }
                        }
                    )
                }
            }
            if (repeatType == RepeatType.CUSTOM) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeekDayShortNames.forEachIndexed { index, name ->
                        val on = ((repeatDays shr index) and 1) == 1
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (on) P.primary else P.surface)
                                .border(1.dp, if (on) P.primary else P.outline, CircleShape)
                                .clickable { repeatDays = repeatDays xor (1 shl index) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (on) P.onPrimary else P.textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { save() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = P.primary, contentColor = P.onPrimary)
            ) {
                Text(
                    if (isEdit) "Сохранить изменения" else "Добавить задачу",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    // ---------- Диалоги ----------
    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = date.toPickerMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dayEpoch = it.pickerMillisToDate().toEpochDay() }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Отмена") } },
            colors = DatePickerDefaults.colors(containerColor = P.surface)
        ) { DatePicker(state = state) }
    }

    if (showTimePicker) {
        TimePickerDialog(
            initialMinuteOfDay = minuteOfDay,
            onDismiss = { showTimePicker = false },
            onConfirm = {
                minuteOfDay = it
                showTimePicker = false
            }
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            initial = null,
            suggestedColorIndex = categories.size % CategoryColors.palette.size,
            onDismiss = { showCategoryDialog = false },
            onSave = { name, iconKey, colorIndex ->
                vm.saveCategory(0L, name, iconKey, colorIndex) { newId -> categoryId = newId }
                showCategoryDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = P.surface,
            titleContentColor = P.textPrimary,
            textContentColor = P.textSecondary,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Удалить задачу?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    if (repeatType == RepeatType.NONE) "Задача и её напоминания будут удалены."
                    else "Будут удалены все повторения этой задачи и её напоминания.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = P.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.deleteTask(taskId, onDone = onClose)
                }) { Text("Удалить", color = P.danger, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Отмена") } }
        )
    }
}

private fun defaultMinuteOfDay(): Int = (LocalTime.now().hour + 1).coerceAtMost(23) * 60

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    // Текст ввода задаём ЯВНО: раньше он зависел от дефолтов Material,
    // из-за которых на части устройств шрифт сливался с фоном поля.
    focusedTextColor = P.textPrimary,
    unfocusedTextColor = P.textPrimary,
    disabledTextColor = P.textSecondary,
    focusedContainerColor = P.surface,
    unfocusedContainerColor = P.surface,
    focusedBorderColor = P.primary,
    unfocusedBorderColor = P.outlineStrong,
    focusedLabelColor = P.primary,
    unfocusedLabelColor = P.textSecondary,
    errorLabelColor = P.danger,
    errorBorderColor = P.danger,
    cursorColor = P.primary
)

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = P.primary,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
private fun PickerField(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(P.surface)
            .border(1.dp, P.outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = P.accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = P.textSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium, color = P.textPrimary)
        }
    }
}
