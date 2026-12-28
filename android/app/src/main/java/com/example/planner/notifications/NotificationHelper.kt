package com.example.planner.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.compose.ui.graphics.toArgb
import com.example.planner.MainActivity
import com.example.planner.R
import com.example.planner.data.AppSettings
import com.example.planner.data.CategoryEntity
import com.example.planner.data.TaskEntity
import com.example.planner.domain.ReminderOptions
import com.example.planner.domain.TimeFormatter
import com.example.planner.domain.startTime
import com.example.planner.ui.theme.ActivePalette
import java.time.LocalDate

object NotificationHelper {

    /**
     * Звук и вибрация у канала уведомлений задаются при создании и потом не меняются
     * (ограничение Android). Поэтому создаём 4 канала (звук/без × вибрация/без)
     * и выбираем нужный по настройкам приложения.
     */
    fun channelId(sound: Boolean, vibration: Boolean): String =
        "reminders_${if (sound) "sound" else "mute"}_${if (vibration) "vibro" else "novibro"}"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        for (sound in listOf(true, false)) {
            for (vibration in listOf(true, false)) {
                val title = "Напоминания: " +
                    (if (sound) "со звуком" else "без звука") + ", " +
                    (if (vibration) "с вибрацией" else "без вибрации")
                val channel = NotificationChannel(
                    channelId(sound, vibration),
                    title,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Напоминания о запланированных задачах"
                    if (sound) setSound(soundUri, attrs) else setSound(null, null)
                    enableVibration(vibration)
                    if (vibration) vibrationPattern = longArrayOf(0, 300, 200, 300)
                    setShowBadge(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun notificationId(taskId: Long): Int = taskId.toInt()

    fun cancel(context: Context, taskId: Long) {
        NotificationManagerCompat.from(context).cancel(notificationId(taskId))
    }

    /** Показывает уведомление-напоминание с кнопками «Выполнено» и «Отложить на 10 минут». */
    fun showReminder(
        context: Context,
        task: TaskEntity,
        category: CategoryEntity?,
        epochDay: Long,
        offsetMinutes: Int,
        snoozed: Boolean,
        settings: AppSettings
    ) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val time = task.startTime().format(TimeFormatter)
        val whenText = when {
            snoozed -> "Отложенное напоминание · $time"
            offsetMinutes == 0 -> "Начинается сейчас · $time"
            else -> "${ReminderOptions.inLabel(offsetMinutes)} · $time"
        }
        val categoryName = category?.name
        val contentText = if (categoryName != null) "$categoryName · $whenText" else whenText
        val bigText = buildString {
            append(contentText)
            if (task.description.isNotBlank()) append("\n").append(task.description)
        }

        val openApp = PendingIntent.getActivity(
            context,
            notificationId(task.id),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            channelId(settings.soundEnabled, settings.vibrationEnabled)
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setLargeIcon(CategoryIconRenderer.render(context, category))
            .setContentTitle(task.title)
            .setContentText(contentText)
            .setSubText(categoryName)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setColor(ActivePalette.primary.toArgb())
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .addAction(
                0,
                "Выполнено",
                actionIntent(context, NotificationReceiver.ACTION_DONE, task.id, epochDay, offsetMinutes)
            )
            .addAction(
                0,
                "Отложить на ${ReminderScheduler.SNOOZE_MINUTES} мин",
                actionIntent(context, NotificationReceiver.ACTION_SNOOZE, task.id, epochDay, offsetMinutes)
            )
            .build()

        try {
            manager.notify(notificationId(task.id), notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS не выдано — молча пропускаем
        }
    }

    /** Тестовое уведомление из экрана настроек (кнопки действий для него безвредны). */
    fun showTest(context: Context, settings: AppSettings) {
        val task = TaskEntity(
            id = 0,
            title = "Тестовое напоминание",
            description = "Так будут выглядеть уведомления о ваших задачах.",
            startAt = System.currentTimeMillis()
        )
        showReminder(context, task, null, LocalDate.now().toEpochDay(), 0, false, settings)
    }

    private fun actionIntent(
        context: Context,
        action: String,
        taskId: Long,
        epochDay: Long,
        offsetMinutes: Int
    ): PendingIntent {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            this.action = action
            data = Uri.parse("planner://notification/$taskId/$action")
            putExtra(NotificationReceiver.EXTRA_TASK_ID, taskId)
            putExtra(NotificationReceiver.EXTRA_DAY, epochDay)
            putExtra(NotificationReceiver.EXTRA_OFFSET, offsetMinutes)
        }
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
