package com.example.planner

import android.app.Application
import com.example.planner.data.PlannerDatabase
import com.example.planner.data.PlannerRepository
import com.example.planner.data.SettingsRepository
import com.example.planner.notifications.NotificationHelper
import com.example.planner.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Application: простой «контейнер зависимостей» без DI-фреймворков. */
class PlannerApp : Application() {

    val database by lazy { PlannerDatabase.get(this) }
    val scheduler by lazy { ReminderScheduler(this) }
    val settingsRepository by lazy { SettingsRepository(this) }
    val repository by lazy { PlannerRepository(this, database, scheduler) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        appScope.launch {
            repository.seedIfEmpty()
            // Страховка: при каждом запуске приводим будильники в соответствие с базой.
            repository.rescheduleAll()
        }
    }
}
