package com.example.planner.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * ВСЕ цвета приложения собраны здесь.
 *
 * Чтобы переключить тему с синей на бордовую, достаточно изменить ОДНУ строку ниже:
 *     val ActivePalette = BluePalette     ->     val ActivePalette = CrimsonPalette
 */
data class PlannerPalette(
    val primary: Color,          // основной цвет: заголовки, кнопки, выбранные элементы
    val onPrimary: Color,        // текст/иконки на основном цвете
    val accent: Color,           // акцент: FAB, ссылки, подсветка «сегодня»
    val background: Color,       // фон экранов
    val surface: Color,          // карточки, панели
    val primaryContainer: Color, // мягкая подложка выбранных чипов, полоски прогресса
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,          // тонкие границы
    val outlineStrong: Color,    // чекбоксы, границы полей
    val danger: Color            // удаление, ошибки
)

/** Мягкий синий (Soft Slate Blue) — тема по умолчанию. */
val BluePalette = PlannerPalette(
    primary = Color(0xFF2B5B84),
    onPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFF4A90E2),
    background = Color(0xFFF4F7FB),
    surface = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE9F7),
    textPrimary = Color(0xFF1E2A38),
    textSecondary = Color(0xFF6B7A8C),
    outline = Color(0xFFE3EAF3),
    outlineStrong = Color(0xFFB8C6D6),
    danger = Color(0xFFD16B6B)
)

/** Мягкий приглушённый красный / бордовый (Crimson / Burgundy). */
val CrimsonPalette = PlannerPalette(
    primary = Color(0xFF8E3B46),
    onPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFFC0616B),
    background = Color(0xFFFBF5F5),
    surface = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF4DDDF),
    textPrimary = Color(0xFF2E1F22),
    textSecondary = Color(0xFF7D6A6D),
    outline = Color(0xFFF0E3E4),
    outlineStrong = Color(0xFFD6BEC1),
    danger = Color(0xFFB5474F)
)

// ▼▼▼ ПЕРЕКЛЮЧАТЕЛЬ ТЕМЫ: BluePalette  или  CrimsonPalette ▼▼▼
val ActivePalette: PlannerPalette = CrimsonPalette
// ▲▲▲ ----------------------------------------------------- ▲▲▲

/** Пара «фон бейджа + цвет иконки/текста» для категории. */
data class CategoryColor(val background: Color, val foreground: Color)

/** Мягкие пастельные цвета категорий (каждая категория получает свой индекс). */
object CategoryColors {
    val palette: List<CategoryColor> = listOf(
        CategoryColor(Color(0xFFDCEBFA), Color(0xFF3B6FA3)), // голубой
        CategoryColor(Color(0xFFE4E0F7), Color(0xFF6454A8)), // лавандовый
        CategoryColor(Color(0xFFD9F1E3), Color(0xFF3C8B5E)), // мятный
        CategoryColor(Color(0xFFFCE9D3), Color(0xFFB36A1E)), // персиковый
        CategoryColor(Color(0xFFFADDE4), Color(0xFFB0475F)), // розовый
        CategoryColor(Color(0xFFFFF1C9), Color(0xFF9A7A12)), // песочный
        CategoryColor(Color(0xFFD5F0F0), Color(0xFF2F8587)), // бирюзовый
        CategoryColor(Color(0xFFEADFF2), Color(0xFF8A4F9E)), // сиреневый
        CategoryColor(Color(0xFFE2EBD3), Color(0xFF68822F)), // оливковый
        CategoryColor(Color(0xFFE6E8EC), Color(0xFF5B6573))  // серо-стальной
    )

    private val neutral = CategoryColor(Color(0xFFE6E8EC), Color(0xFF5B6573))

    fun get(index: Int?): CategoryColor =
        if (index == null || index < 0) neutral else palette[index % palette.size]
}
