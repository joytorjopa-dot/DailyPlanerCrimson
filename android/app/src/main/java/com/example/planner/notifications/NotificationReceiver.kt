package com.example.planner.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.planner.PlannerApp
import com.example.planner.domain.occursOn
import com.example.planner.domain.offsets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Принимает:
 *  - ACTION_REMIND  — сработал будильник: показать уведомление и поставить следующее напоминание;
 *  - ACTION_DONE    — кнопка «Выполнено»;
 *  - ACTION_SNOOZE  — кнопка «Отложить на 10 минут».
 */
class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()                      // даём время на работу с БД
        val app = context.applicationContext as PlannerApp
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                handle(app, intent)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handle(app: PlannerApp, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId < 0) return
        val epochDay = intent.getLongExtra(EXTRA_DAY, LocalDate.now().toEpochDay())
        val offset = intent.getIntExtra(EXTRA_OFFSET, 0)
        val snoozed = intent.getBooleanExtra(EXTRA_SNOOZE, false)
        val repo = app.repository

        when (intent.action) {
            ACTION_REMIND -> {
                val task = repo.getTask(taskId) ?: return
                val date = LocalDate.ofEpochDay(epochDay)
                // Проверка актуальности: задача могла быть изменена/выполнена, пока будильник ждал.
                val stillValid = task.occursOn(date) &&
                    !repo.isCompleted(taskId, epochDay) &&
                    (snoozed || offset in task.offsets())
                if (stillValid) {
                    NotificationHelper.showReminder(
                        context = app,
                        task = task,
                        category = repo.getCategory(task.categoryId),
                        epochDay = epochDay,
                        offsetMinutes = offset,
                        snoozed = snoozed,
                        settings = app.settingsRepository.current()
                    )
                }
                // Для повторяющихся задач (и остальных смещений) ставим следующее срабатывание.
                if (!snoozed) repo.reschedule(taskId)
            }

            ACTION_DONE -> {
                repo.setCompleted(taskId, epochDay, true)
                NotificationHelper.cancel(app, taskId)
            }

            ACTION_SNOOZE -> {
                NotificationHelper.cancel(app, taskId)
                if (repo.getTask(taskId) != null) {
                    app.scheduler.snooze(taskId, epochDay, offset)
                }
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "com.example.planner.action.REMIND"
        const val ACTION_DONE = "com.example.planner.action.DONE"
        const val ACTION_SNOOZE = "com.example.planner.action.SNOOZE"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_DAY = "extra_epoch_day"
        const val EXTRA_OFFSET = "extra_offset_minutes"
        const val EXTRA_SNOOZE = "extra_snooze"
    }
}
