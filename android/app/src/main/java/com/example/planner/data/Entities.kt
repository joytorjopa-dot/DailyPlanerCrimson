package com.example.planner.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Категория задач: название + иконка (ключ из CategoryIcons) + индекс пастельного цвета. */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorIndex: Int
)

/**
 * Задача.
 *  - startAt          — момент начала первой (или единственной) задачи, epoch millis (локальная зона).
 *  - reminderOffsets  — список «за сколько минут напомнить», через запятую: "0,15,60". Пусто = без напоминаний.
 *  - repeatType       — NONE / DAILY / WEEKLY / WEEKDAYS / CUSTOM.
 *  - repeatDays       — битовая маска дней недели для CUSTOM (бит 0 = понедельник ... бит 6 = воскресенье).
 */
@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val startAt: Long,
    val categoryId: Long? = null,
    val reminderOffsets: String = "0",
    val repeatType: String = "NONE",
    val repeatDays: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Отметка «выполнено» для конкретного вхождения задачи (задача + день).
 * Благодаря этому повторяющиеся задачи отмечаются независимо по дням.
 */
@Entity(
    tableName = "completions",
    primaryKeys = ["taskId", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("taskId")]
)
data class CompletionEntity(
    val taskId: Long,
    val epochDay: Long,
    val completedAt: Long = System.currentTimeMillis()
)
