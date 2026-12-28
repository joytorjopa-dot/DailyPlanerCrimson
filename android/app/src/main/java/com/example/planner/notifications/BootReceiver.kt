package com.example.planner.notifications

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.planner.PlannerApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * AlarmManager теряет все будильники при перезагрузке телефона.
 * Этот ресивер заново ставит напоминания всех задач после:
 *  - перезагрузки (BOOT_COMPLETED),
 *  - обновления приложения (MY_PACKAGE_REPLACED),
 *  - смены времени / часового пояса,
 *  - выдачи разрешения на точные будильники.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val handled = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        )
        if (intent.action !in handled) return

        val pending = goAsync()
        val app = context.applicationContext as PlannerApp
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                NotificationHelper.createChannels(app)
                app.repository.rescheduleAll()
            } finally {
                pending.finish()
            }
        }
    }
}
