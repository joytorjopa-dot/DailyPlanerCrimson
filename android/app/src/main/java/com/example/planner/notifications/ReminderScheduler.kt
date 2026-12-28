package com.example.planner.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.planner.data.TaskEntity
import com.example.planner.domain.PlannedReminder
import com.example.planner.domain.ReminderOptions
import com.example.planner.domain.planReminders

/**
 * Работа с AlarmManager.
 *
 * Для каждой задачи используется до 8 «слотов» PendingIntent:
 *   слоты 0..5 — по одному на каждый вариант напоминания (ReminderOptions.offsets),
 *   слот 7     — отложенное напоминание (snooze).
 * requestCode = taskId * 8 + slot, плюс уникальный data-URI — коллизий нет.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** true, если можно ставить точные будильники (на Android 12-12L нужно разрешение пользователя). */
    fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    /** Ставит ближайшие напоминания задачи. Предыдущие «обычные» будильники задачи заменяются. */
    fun schedule(task: TaskEntity, completedDays: Set<Long>) {
        cancelRegular(task.id)
        task.planReminders(completedDays).forEach { setReminderAlarm(task.id, it) }
    }

    /** Отложить напоминание на [minutes] минут. */
    fun snooze(taskId: Long, epochDay: Long, offsetMinutes: Int, minutes: Int = SNOOZE_MINUTES) {
        val intent = baseIntent(taskId, SNOOZE_SLOT).apply {
            putExtra(NotificationReceiver.EXTRA_TASK_ID, taskId)
            putExtra(NotificationReceiver.EXTRA_DAY, epochDay)
            putExtra(NotificationReceiver.EXTRA_OFFSET, offsetMinutes)
            putExtra(NotificationReceiver.EXTRA_SNOOZE, true)
        }
        val pi = pending(intent, taskId, SNOOZE_SLOT, PendingIntent.FLAG_UPDATE_CURRENT)!!
        setAlarm(System.currentTimeMillis() + minutes * 60_000L, pi)
    }

    /** Отменяет ВСЕ будильники задачи (при удалении и редактировании). */
    fun cancel(taskId: Long) {
        cancelRegular(taskId)
        cancelSlot(taskId, SNOOZE_SLOT)
    }

    private fun cancelRegular(taskId: Long) {
        for (slot in ReminderOptions.offsets.indices) cancelSlot(taskId, slot)
    }

    private fun cancelSlot(taskId: Long, slot: Int) {
        val pi = pending(baseIntent(taskId, slot), taskId, slot, PendingIntent.FLAG_NO_CREATE)
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun setReminderAlarm(taskId: Long, reminder: PlannedReminder) {
        val intent = baseIntent(taskId, reminder.slot).apply {
            putExtra(NotificationReceiver.EXTRA_TASK_ID, taskId)
            putExtra(NotificationReceiver.EXTRA_DAY, reminder.occurrenceDay)
            putExtra(NotificationReceiver.EXTRA_OFFSET, reminder.offsetMinutes)
            putExtra(NotificationReceiver.EXTRA_SNOOZE, false)
        }
        val pi = pending(intent, taskId, reminder.slot, PendingIntent.FLAG_UPDATE_CURRENT)!!
        setAlarm(reminder.triggerAt, pi)
    }

    private fun setAlarm(triggerAt: Long, pi: PendingIntent) {
        try {
            if (canScheduleExact()) {
                // Срабатывает точно и даже в режиме Doze
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                // Нет разрешения на точные будильники — приблизительный, но всё равно в Doze
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun baseIntent(taskId: Long, slot: Int): Intent =
        Intent(context, NotificationReceiver::class.java).apply {
            action = NotificationReceiver.ACTION_REMIND
            data = Uri.parse("planner://task/$taskId/slot/$slot")
        }

    private fun pending(intent: Intent, taskId: Long, slot: Int, flags: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            (taskId * SLOTS + slot).toInt(),
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )

    companion object {
        const val SNOOZE_MINUTES = 10
        private const val SLOTS = 8
        private const val SNOOZE_SLOT = 7
    }
}
