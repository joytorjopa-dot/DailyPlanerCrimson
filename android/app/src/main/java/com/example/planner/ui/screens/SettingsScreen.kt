package com.example.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planner.domain.ReminderOptions
import com.example.planner.notifications.NotificationHelper
import com.example.planner.ui.PlannerViewModel
import com.example.planner.ui.components.PlannerChip
import com.example.planner.ui.openExactAlarmSettings
import com.example.planner.ui.openNotificationSettings
import com.example.planner.ui.rememberPermissionStatus
import com.example.planner.ui.theme.ActivePalette

private val P = ActivePalette
private val Success = Color(0xFF3C8B5E)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    vm: PlannerViewModel,
    onOpenCategories: () -> Unit
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val status by rememberPermissionStatus()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(P.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Настройки", style = MaterialTheme.typography.headlineMedium, color = P.primary)
            Text(
                "Уведомления, разрешения и категории",
                style = MaterialTheme.typography.bodyMedium,
                color = P.textSecondary
            )
        }

        // ---------- Звук и вибрация ----------
        SettingsCard(title = "Уведомления") {
            SwitchRow(
                title = "Звук",
                subtitle = "Проигрывать сигнал при напоминании",
                checked = settings.soundEnabled,
                onChange = vm::setSoundEnabled
            )
            HorizontalDivider(color = P.outline)
            SwitchRow(
                title = "Вибрация",
                subtitle = "Вибрировать при напоминании",
                checked = settings.vibrationEnabled,
                onChange = vm::setVibrationEnabled
            )
        }

        // ---------- Напоминание по умолчанию ----------
        SettingsCard(title = "Напоминание по умолчанию") {
            Text(
                "Подставляется в каждую новую задачу. Можно выбрать несколько вариантов.",
                style = MaterialTheme.typography.bodyMedium,
                color = P.textSecondary
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlannerChip(
                    selected = settings.defaultOffsets.isEmpty(),
                    label = "Отключено",
                    onClick = { vm.setDefaultOffsets(emptyList()) }
                )
                ReminderOptions.offsets.forEach { minutes ->
                    PlannerChip(
                        selected = minutes in settings.defaultOffsets,
                        label = ReminderOptions.label(minutes),
                        onClick = {
                            val current = settings.defaultOffsets
                            vm.setDefaultOffsets(if (minutes in current) current - minutes else current + minutes)
                        }
                    )
                }
            }
        }

        // ---------- Разрешения ----------
        SettingsCard(title = "Разрешения") {
            PermissionRow(
                title = "Показ уведомлений",
                granted = status.notifications,
                grantedText = "Разрешено",
                missingText = "Без этого напоминания не появятся",
                onFix = { openNotificationSettings(context) }
            )
            HorizontalDivider(color = P.outline)
            PermissionRow(
                title = "Точные будильники",
                granted = status.exactAlarms,
                grantedText = "Напоминания придут секунда в секунду",
                missingText = "Напоминания могут запаздывать",
                onFix = { openExactAlarmSettings(context) }
            )
        }

        // ---------- Категории ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = P.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .clickable(onClick = onOpenCategories)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Category, contentDescription = null, tint = P.accent)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Категории", style = MaterialTheme.typography.titleMedium, color = P.textPrimary)
                    Text(
                        "Создавайте свои категории с иконками",
                        style = MaterialTheme.typography.bodyMedium,
                        color = P.textSecondary
                    )
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = P.textSecondary)
            }
        }

        OutlinedButton(
            onClick = { NotificationHelper.showTest(context, settings) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Проверить уведомление")
        }

        Text(
            "Приложение работает полностью офлайн: все данные хранятся только на вашем устройстве, " +
                "доступа к интернету нет.",
            style = MaterialTheme.typography.bodyMedium,
            color = P.textSecondary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = P.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = P.primary)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = P.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = P.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = P.primary,
                checkedThumbColor = P.onPrimary,
                uncheckedTrackColor = P.primaryContainer,
                uncheckedThumbColor = P.outlineStrong,
                uncheckedBorderColor = P.outlineStrong
            )
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    grantedText: String,
    missingText: String,
    onFix: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon: ImageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber
        Icon(icon, contentDescription = null, tint = if (granted) Success else P.danger)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = P.textPrimary)
            Text(
                if (granted) grantedText else missingText,
                style = MaterialTheme.typography.bodyMedium,
                color = P.textSecondary
            )
        }
        if (!granted) {
            TextButton(onClick = onFix) { Text("Включить") }
        }
    }
}
