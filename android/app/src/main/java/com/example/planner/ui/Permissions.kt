package com.example.planner.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.planner.PlannerApp
import com.example.planner.ui.theme.ActivePalette

data class PermissionStatus(
    val notifications: Boolean,
    val exactAlarms: Boolean
)

fun readPermissionStatus(context: Context): PermissionStatus {
    val postGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    val enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
    val exact = (context.applicationContext as PlannerApp).scheduler.canScheduleExact()
    return PermissionStatus(notifications = postGranted && enabled, exactAlarms = exact)
}

/** Статус разрешений, который автоматически обновляется при возврате из системных настроек. */
@Composable
fun rememberPermissionStatus(): State<PermissionStatus> {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val state = remember { mutableStateOf(readPermissionStatus(context)) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) state.value = readPermissionStatus(context)
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    return state
}

/** Открывает системный экран «Будильники и напоминания» (Android 12+). */
fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val intent = Intent(
            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            openAppSettings(context)
        }
    }
}

/** Открывает системные настройки уведомлений приложения. */
fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        openAppSettings(context)
    }
}

fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

/**
 * Запрашивает у пользователя нужные разрешения с пояснительными диалогами:
 *  1) POST_NOTIFICATIONS (Android 13+),
 *  2) SCHEDULE_EXACT_ALARM («Будильники и напоминания», Android 12/12L).
 */
@Composable
fun PermissionGate() {
    val context = LocalContext.current
    val status by rememberPermissionStatus()

    var notifDismissed by rememberSaveable { mutableStateOf(false) }
    var exactDismissed by rememberSaveable { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* статус обновится при возврате (ON_RESUME) */ }

    val showNotificationDialog = !status.notifications && !notifDismissed
    val showExactDialog = !showNotificationDialog && !status.exactAlarms && !exactDismissed

    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { notifDismissed = true },
            containerColor = ActivePalette.surface,
            titleContentColor = ActivePalette.textPrimary,
            textContentColor = ActivePalette.textSecondary,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Включить уведомления?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Чтобы напоминать о задачах вовремя, приложению нужно разрешение на показ уведомлений. " +
                        "Все данные остаются на вашем телефоне — интернет не используется.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ActivePalette.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    notifDismissed = true
                    val needsRuntime = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            context, Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    if (needsRuntime) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        openNotificationSettings(context)
                    }
                }) { Text("Разрешить") }
            },
            dismissButton = {
                TextButton(onClick = { notifDismissed = true }) { Text("Позже") }
            }
        )
    }

    if (showExactDialog) {
        AlertDialog(
            onDismissRequest = { exactDismissed = true },
            containerColor = ActivePalette.surface,
            titleContentColor = ActivePalette.textPrimary,
            textContentColor = ActivePalette.textSecondary,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Точные напоминания", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Чтобы напоминания приходили секунда в секунду, даже в режиме энергосбережения, " +
                        "включите для приложения переключатель «Будильники и напоминания».",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ActivePalette.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    exactDismissed = true
                    openExactAlarmSettings(context)
                }) { Text("Открыть настройки") }
            },
            dismissButton = {
                TextButton(onClick = { exactDismissed = true }) { Text("Не сейчас") }
            }
        )
    }
}
