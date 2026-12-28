package com.example.planner.data

import android.content.Context
import com.example.planner.notifications.NotificationHelper
import com.example.planner.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow

/**
 * Единая точка доступа к данным. Все операции, меняющие задачи, сразу
 * пересоздают (или отменяют) будильники AlarmManager.
 */
class PlannerRepository(
    private val context: Context,
    db: PlannerDatabase,
    private val scheduler: ReminderScheduler
) {
    private val taskDao = db.taskDao()
    private val categoryDao = db.categoryDao()
    private val completionDao = db.completionDao()

    val tasks: Flow<List<TaskEntity>> = taskDao.observeAll()
    val completions: Flow<List<CompletionEntity>> = completionDao.observeAll()
    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()

    // ---------- Задачи ----------

    suspend fun getTask(id: Long): TaskEntity? = taskDao.getById(id)

    suspend fun getCategory(id: Long?): CategoryEntity? = id?.let { categoryDao.getById(it) }

    suspend fun isCompleted(taskId: Long, epochDay: Long): Boolean =
        completionDao.countFor(taskId, epochDay) > 0

    /** Создаёт или обновляет задачу. Старые напоминания отменяются, новые ставятся. */
    suspend fun saveTask(task: TaskEntity): Long {
        val id = if (task.id == 0L) {
            taskDao.insert(task)
        } else {
            taskDao.update(task)
            task.id
        }
        scheduler.cancel(id)          // убираем ВСЕ старые будильники (включая отложенный)
        reschedule(id)                // ставим новые
        return id
    }

    suspend fun deleteTask(id: Long) {
        scheduler.cancel(id)
        NotificationHelper.cancel(context, id)
        taskDao.deleteById(id)        // completions удалятся каскадно
    }

    suspend fun setCompleted(taskId: Long, epochDay: Long, done: Boolean) {
        if (taskDao.getById(taskId) == null) return
        if (done) {
            completionDao.insert(CompletionEntity(taskId, epochDay))
            NotificationHelper.cancel(context, taskId)
        } else {
            completionDao.delete(taskId, epochDay)
        }
        reschedule(taskId)
    }

    // ---------- Напоминания ----------

    suspend fun reschedule(taskId: Long) {
        val task = taskDao.getById(taskId) ?: return
        scheduler.schedule(task, completionDao.completedDays(taskId).toSet())
    }

    suspend fun rescheduleAll() {
        taskDao.getAll().forEach { task ->
            scheduler.schedule(task, completionDao.completedDays(task.id).toSet())
        }
    }

    // ---------- Категории ----------

    suspend fun saveCategory(category: CategoryEntity): Long =
        if (category.id == 0L) categoryDao.insert(category)
        else {
            categoryDao.update(category)
            category.id
        }

    suspend fun deleteCategory(id: Long) = categoryDao.deleteById(id)

    /** Предустановленные категории при первом запуске. */
    suspend fun seedIfEmpty() {
        if (categoryDao.count() > 0) return
        listOf(
            CategoryEntity(name = "Учёба", iconKey = "school", colorIndex = 0),
            CategoryEntity(name = "Работа", iconKey = "work", colorIndex = 1),
            CategoryEntity(name = "Спорт", iconKey = "fitness", colorIndex = 2),
            CategoryEntity(name = "Дом", iconKey = "home", colorIndex = 3),
            CategoryEntity(name = "Покупки", iconKey = "cart", colorIndex = 4),
            CategoryEntity(name = "Театр", iconKey = "theater", colorIndex = 5),
            CategoryEntity(name = "Чтение", iconKey = "book", colorIndex = 6)
        ).forEach { categoryDao.insert(it) }
    }
}
