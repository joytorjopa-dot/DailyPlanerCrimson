package com.example.planner.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

val RuLocale: Locale = Locale.forLanguageTag("ru-RU")

val TimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private val dayMonthFormatter = DateTimeFormatter.ofPattern("d MMMM", RuLocale)
private val fullFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", RuLocale)
private val longFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", RuLocale)

/** «Сегодня» / «Вчера» / «Завтра» / «12 мая». */
fun LocalDate.relativeTitle(): String {
    val today = LocalDate.now()
    return when (this) {
        today -> "Сегодня"
        today.minusDays(1) -> "Вчера"
        today.plusDays(1) -> "Завтра"
        else -> format(dayMonthFormatter)
    }
}

/** «Понедельник, 12 мая 2025». */
fun LocalDate.fullTitle(): String = format(fullFormatter).replaceFirstChar { it.uppercase() }

/** «Пн, 12 мая 2025» */
fun LocalDate.shortTitle(): String = format(longFormatter).replaceFirstChar { it.uppercase() }

/** «Пн». */
fun LocalDate.weekdayShort(): String =
    dayOfWeek.getDisplayName(TextStyle.SHORT, RuLocale).replaceFirstChar { it.uppercase() }

/** Material DatePicker оперирует UTC-миллисекундами начала дня. */
fun LocalDate.toPickerMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.pickerMillisToDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

fun minuteOfDayToString(minuteOfDay: Int): String =
    "%02d:%02d".format(minuteOfDay / 60, minuteOfDay % 60)
