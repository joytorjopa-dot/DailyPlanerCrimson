package com.example.planner.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.planner.PlannerApp
import com.example.planner.data.AppSettings
import com.example.planner.data.CategoryEntity
import com.example.planner.data.TaskEntity
import com.example.planner.domain.occursOn
import com.example.planner.domain.startDate
import com.example.planner.domain.startTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Одно вхождение задачи в конкретный день (для повторяющихся задач — по одному на день). */
data class TaskUi(
    val task: TaskEntity,
    val category: CategoryEntity?,
    val date: LocalDate,
    val completed: Boolean
)

data class HistoryGroup(val date: LocalDate, val items: List<TaskUi>)

enum class HistoryFilter(val label: String) {
    COMPLETED("Выполненные"),
    MISSED("Пропущенные")
}

class PlannerViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PlannerApp
    private val repo = app.repository
    private val settingsRepo = app.settingsRepository

    // ---------- Состояние UI ----------

    val selectedDate = MutableStateFlow(LocalDate.now())
    val historyFilter = MutableStateFlow(HistoryFilter.COMPLETED)

    val categories: StateFlow<List<CategoryEntity>> = repo.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val settings: StateFlow<AppSettings> = settingsRepo.settings

    /** Задачи выбранного дня, отсортированные по времени. */
    val dayTasks: StateFlow<List<TaskUi>> = combine(
        repo.tasks, repo.completions, repo.categories, selectedDate
    ) { tasks, completions, categories, date ->
        val day = date.toEpochDay()
        val done = completions.filter { it.epochDay == day }.map { it.taskId }.toSet()
        val byId = categories.associateBy { it.id }
        tasks.filter { it.occursOn(date) }
            .sortedBy { it.startTime() }
            .map { TaskUi(it, byId[it.categoryId], date, it.id in done) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** История: выполненные (по датам) или пропущенные за последние 60 дней. */
    val history: StateFlow<List<HistoryGroup>> = combine(
        repo.tasks, repo.completions, repo.categories, historyFilter
    ) { tasks, completions, categories, filter ->
        val byCategory = categories.associateBy { it.id }
        val byTask = tasks.associateBy { it.id }
        when (filter) {
            HistoryFilter.COMPLETED -> completions
                .mapNotNull { c ->
                    val task = byTask[c.taskId] ?: return@mapNotNull null
                    TaskUi(task, byCategory[task.categoryId], LocalDate.ofEpochDay(c.epochDay), true)
                }
                .groupBy { it.date }
                .entries
                .sortedByDescending { it.key }
                .map { entry ->
                    HistoryGroup(entry.key, entry.value.sortedBy { it.task.startTime() })
                }

            HistoryFilter.MISSED -> {
                val done = completions.map { it.taskId to it.epochDay }.toHashSet()
                val today = LocalDate.now()
                (1..60).mapNotNull { back ->
                    val date = today.minusDays(back.toLong())
                    val items = tasks
                        .filter { it.occursOn(date) && (it.id to date.toEpochDay()) !in done }
                        .sortedBy { it.startTime() }
                        .map { TaskUi(it, byCategory[it.categoryId], date, false) }
                    if (items.isEmpty()) null else HistoryGroup(date, items)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---------- Действия ----------

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        historyFilter.value = filter
    }

    fun toggleCompleted(item: TaskUi) {
        viewModelScope.launch {
            repo.setCompleted(item.task.id, item.date.toEpochDay(), !item.completed)
        }
    }

    suspend fun loadTask(id: Long): TaskEntity? = repo.getTask(id)

    fun saveTask(task: TaskEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.saveTask(task)
            selectedDate.value = task.startDate()   // сразу показываем день сохранённой задачи
            onDone()
        }
    }

    fun deleteTask(id: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.deleteTask(id)
            onDone()
        }
    }

    fun saveCategory(id: Long, name: String, iconKey: String, colorIndex: Int, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val savedId = repo.saveCategory(
                CategoryEntity(id = id, name = name, iconKey = iconKey, colorIndex = colorIndex)
            )
            onSaved(savedId)
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch { repo.deleteCategory(id) }
    }

    // ---------- Настройки ----------

    fun setSoundEnabled(enabled: Boolean) = settingsRepo.setSoundEnabled(enabled)

    fun setVibrationEnabled(enabled: Boolean) = settingsRepo.setVibrationEnabled(enabled)

    fun setDefaultOffsets(offsets: Collection<Int>) = settingsRepo.setDefaultOffsets(offsets)
}
