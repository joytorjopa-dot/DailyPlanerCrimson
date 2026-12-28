package com.example.planner.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.planner.data.CategoryEntity
import com.example.planner.ui.CategoryIcons
import com.example.planner.ui.theme.ActivePalette
import com.example.planner.ui.theme.CategoryColors

private val P = ActivePalette

/** Круглый чекбокс с плавной анимацией заливки и галочки. */
@Composable
fun CheckCircle(checked: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val fill by animateColorAsState(
        if (checked) P.primary else Color.Transparent,
        animationSpec = tween(250),
        label = "checkFill"
    )
    val border by animateColorAsState(
        if (checked) P.primary else P.outlineStrong,
        animationSpec = tween(250),
        label = "checkBorder"
    )
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(fill)
            .border(2.dp, border, CircleShape)
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = scaleIn(tween(250)) + fadeIn(tween(250)),
            exit = scaleOut(tween(200)) + fadeOut(tween(200))
        ) {
            Icon(
                Icons.Filled.Check,
                contentDescription = "Выполнено",
                tint = P.onPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** Текст с плавно «прорисовывающимся» зачёркиванием (линия растёт слева направо по каждой строке). */
@Composable
fun StrikeText(
    text: String,
    struck: Boolean,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = if (struck) 1f else 0f,
        animationSpec = tween(350),
        label = "strikeProgress"
    )
    val textColor by animateColorAsState(
        targetValue = if (struck) P.textSecondary else color,
        animationSpec = tween(350),
        label = "strikeColor"
    )
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        style = style,
        color = textColor,
        onTextLayout = { layout = it },
        modifier = modifier.drawWithContent {
            drawContent()
            val l = layout
            if (l != null && progress > 0f) {
                for (i in 0 until l.lineCount) {
                    val y = (l.getLineTop(i) + l.getLineBottom(i)) / 2f
                    val left = l.getLineLeft(i)
                    val right = l.getLineRight(i)
                    drawLine(
                        color = textColor,
                        start = Offset(left, y),
                        end = Offset(left + (right - left) * progress, y),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
        }
    )
}

/** Бейдж категории: иконка + название на мягком цветном фоне. */
@Composable
fun CategoryBadge(category: CategoryEntity, modifier: Modifier = Modifier) {
    val colors = CategoryColors.get(category.colorIndex)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            CategoryIcons.get(category.iconKey),
            contentDescription = null,
            tint = colors.foreground,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            category.name,
            style = MaterialTheme.typography.labelMedium,
            color = colors.foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Круглая иконка категории (для списков). */
@Composable
fun CategoryIconCircle(
    iconKey: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val colors = CategoryColors.get(colorIndex)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            CategoryIcons.get(iconKey),
            contentDescription = null,
            tint = colors.foreground,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

/** Чип в единой стилистике приложения. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = leadingIcon,
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = P.surface,
            labelColor = P.textPrimary,
            iconColor = P.textSecondary,
            selectedContainerColor = P.primaryContainer,
            selectedLabelColor = P.primary,
            selectedLeadingIconColor = P.primary
        )
    )
}

/** Диалог выбора времени (24 часа). Возвращает минуты от начала суток. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    initialMinuteOfDay: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialMinuteOfDay / 60,
        initialMinute = initialMinuteOfDay % 60,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = P.surface,
        titleContentColor = P.textPrimary,
        textContentColor = P.textSecondary,
        shape = RoundedCornerShape(28.dp),
        title = { Text("Время начала", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

/**
 * Диалог создания / редактирования категории:
 * название + выбор иконки из набора Material Icons + выбор цвета бейджа.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    initial: CategoryEntity?,
    suggestedColorIndex: Int,
    onDismiss: () -> Unit,
    onSave: (name: String, iconKey: String, colorIndex: Int) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initial?.name ?: "") }
    var iconKey by rememberSaveable { mutableStateOf(initial?.iconKey ?: CategoryIcons.all.first().first) }
    var colorIndex by rememberSaveable { mutableIntStateOf(initial?.colorIndex ?: suggestedColorIndex) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = P.surface,
        titleContentColor = P.textPrimary,
        textContentColor = P.textSecondary,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                if (initial == null) "Новая категория" else "Изменить категорию",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(24); showError = false },
                    label = { Text("Название") },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) ({ Text("Введите название") }) else null,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = P.textPrimary,
                        unfocusedTextColor = P.textPrimary,
                        focusedLabelColor = P.primary,
                        unfocusedLabelColor = P.textSecondary,
                        errorLabelColor = P.danger,
                        cursorColor = P.primary
                    )
                )

                Text("Иконка", style = MaterialTheme.typography.labelLarge, color = P.textSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val current = CategoryColors.get(colorIndex)
                    CategoryIcons.all.forEach { (key, icon) ->
                        val selected = key == iconKey
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) current.background else P.background)
                                .border(
                                    width = if (selected) 2.dp else 0.dp,
                                    color = if (selected) current.foreground else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { iconKey = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = if (selected) current.foreground else P.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Text("Цвет", style = MaterialTheme.typography.labelLarge, color = P.textSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryColors.palette.forEachIndexed { index, c ->
                        val selected = index == colorIndex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c.background)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) c.foreground else P.outline,
                                    shape = CircleShape
                                )
                                .clickable { colorIndex = index },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = c.foreground,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) showError = true
                else onSave(name.trim(), iconKey, colorIndex)
            }) { Text("Сохранить", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
