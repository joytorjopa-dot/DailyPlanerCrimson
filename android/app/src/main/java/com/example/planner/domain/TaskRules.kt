package com.example.planner.domain

import com.example.planner.data.TaskEntity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Тип повтора задачи. */
enum class RepeatType(val key: String, val label: String) {
    NONE("NONE", "Не повторять"),
    DAILY("DAILY", "Каждый день"),
    WEEKLY("WEEKLY", "Каждую неделю"),
    WEEKDAYS("WEEKDAYS", "По будням"),
    CUSTOM("CUSTOM", "Выбранные дни");

    companion object {
        fun from(key: String): RepeatType = entries.firstOrNull { it.key == key } ?: NONE
    }
}

/** Варианты напоминаний (минуты «за сколько до начала»). */
object ReminderOptions {
    val offsets: List<Int> = listOf(0, 5, 15, 30, 60, 1440)

    fun label(minutes: Int): String = when (minutes) {
        0 -> "В момент начала"
        5 -> "За 5 минут"
        15 -> "За 15 минут"
        30 -> "За 30 минут"
        60 -> "За 1 час"
        1440 -> "За 1 день"
        else -> "За $minutes мин"
    }

    /** Текст для уведомления: «Через 15 минут». */
    fun inLabel(minutes: Int): String = when (minutes) {
        0 -> "Сейчас"
        5 -> "Через 5 минут"
        15 -> "Через 15 минут"
        30 -> "Через 30 минут"
        60 -> "Через 1 час"
        1440 -> "Завтра"
        else -> "Через $minutes мин"
    }

    fun encode(list: Collection<Int>): String = list.distinct().sorted().joinToString(",")

    fun decode(csv: String): List<Int> =
        csv.split(",").mapNotNull { it.trim().toIntOrNull() }.distinct().sorted()
}

val WeekDayShortNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private val zone: ZoneId get() = ZoneId.systemDefault()

fun TaskEntity.repeat(): RepeatType = RepeatType.from(repeatType)

fun TaskEntity.offsets(): List<Int> = ReminderOptions.decode(reminderOffsets)

fun TaskEntity.startDateTime(): LocalDateTime =
    LocalDateTime.ofInstant(Instant.ofEpochMilli(startAt), zone)

fun TaskEntity.startDate(): LocalDate = startDateTime().toLocalDate()

fun TaskEntity.startTime(): LocalTime = startDateTime().toLocalTime()

/** Начало вхождения задачи в конкретный день (epoch millis). */
fun TaskEntity.occurrenceMillis(date: LocalDate): Long =
    LocalDateTime.of(date, startTime()).atZone(zone).toInstant().toEpochMilli()

/** Есть ли у задачи вхождение в указанный день (с учётом повторов). */
fun TaskEntity.occursOn(date: LocalDate): Boolean {
    val start = startDate()
    if (date.isBefore(start)) return false
    return when (repeat()) {
        RepeatType.NONE -> date == start
        RepeatType.DAILY -> true
        RepeatType.WEEKLY -> date.dayOfWeek == start.dayOfWeek
        RepeatType.WEEKDAYS -> date.dayOfWeek.value in 1..5
        RepeatType.CUSTOM -> ((repeatDays shr (date.dayOfWeek.value - 1)) and 1) == 1
    }
}

/** Краткое описание повтора для карточки/редактора. */
fun TaskEntity.repeatSummary(): String = when (val type = repeat()) {
    RepeatType.CUSTOM -> (0..6).filter { ((repeatDays shr it) and 1) == 1 }
        .joinToString(", ") { WeekDayShortNames[it] }
    else -> type.label
}

/** Запланированное напоминание: когда сработать и для какого вхождения. */
data class PlannedReminder(
    val offsetMinutes: Int,
    val slot: Int,
    val triggerAt: Long,
    val occurrenceDay: Long
)

/**
 * Для каждого выбранного смещения находит БЛИЖАЙШЕЕ будущее срабатывание.
 * Выполненные вхождения пропускаются. После срабатывания ресивер вызывает планирование заново —
 * так работают и повторяющиеся задачи (один будильник на смещение, а не сотни).
 */
fun TaskEntity.planReminders(
    completedDays: Set<Long>,
    now: Long = System.currentTimeMillis()
): List<PlannedReminder> {
    val wanted = offsets()
    if (wanted.isEmpty()) return emptyList()

    val firstDay = maxOf(startDate(), LocalDate.now().minusDays(1))
    val result = mutableListOf<PlannedReminder>()

    for (offset in wanted) {
        val slot = ReminderOptions.offsets.indexOf(offset)
        if (slot < 0) continue
        for (i in 0..400) {
            val day = firstDay.plusDays(i.toLong())
            if (!occursOn(day)) continue
            if (day.toEpochDay() in completedDays) continue
            val trigger = occurrenceMillis(day) - offset * 60_000L
            if (trigger > now + 1_000L) {
                result += PlannedReminder(offset, slot, trigger, day.toEpochDay())
                break
            }
        }
    }
    return result
}
