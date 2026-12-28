package com.example.planner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planner.data.CategoryEntity
import com.example.planner.ui.PlannerViewModel
import com.example.planner.ui.components.CategoryEditorDialog
import com.example.planner.ui.components.CategoryIconCircle
import com.example.planner.ui.components.EmptyState
import com.example.planner.ui.theme.ActivePalette
import com.example.planner.ui.theme.CategoryColors

private val P = ActivePalette

/** Управление категориями: создание, редактирование (название, иконка, цвет) и удаление. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    vm: PlannerViewModel,
    onBack: () -> Unit
) {
    val categories by vm.categories.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<CategoryEntity?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<CategoryEntity?>(null) }

    Scaffold(
        containerColor = P.background,
        topBar = {
            TopAppBar(
                title = { Text("Категории", style = MaterialTheme.typography.titleLarge, color = P.primary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = P.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = P.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { creating = true },
                shape = CircleShape,
                containerColor = P.accent,
                contentColor = P.onPrimary
            ) { Icon(Icons.Filled.Add, contentDescription = "Новая категория") }
        }
    ) { padding ->
        if (categories.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.Category,
                title = "Категорий пока нет",
                subtitle = "Нажмите «+», чтобы создать первую",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories, key = { it.id }) { category ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = P.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryIconCircle(category.iconKey, category.colorIndex)
                            Spacer(Modifier.width(14.dp))
                            Text(
                                category.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = P.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { editing = category }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Изменить", tint = P.textSecondary)
                            }
                            IconButton(onClick = { deleting = category }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Удалить", tint = P.danger)
                            }
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        CategoryEditorDialog(
            initial = null,
            suggestedColorIndex = categories.size % CategoryColors.palette.size,
            onDismiss = { creating = false },
            onSave = { name, iconKey, colorIndex ->
                vm.saveCategory(0L, name, iconKey, colorIndex)
                creating = false
            }
        )
    }

    editing?.let { category ->
        CategoryEditorDialog(
            initial = category,
            suggestedColorIndex = category.colorIndex,
            onDismiss = { editing = null },
            onSave = { name, iconKey, colorIndex ->
                vm.saveCategory(category.id, name, iconKey, colorIndex)
                editing = null
            }
        )
    }

    deleting?.let { category ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = P.surface,
            titleContentColor = P.textPrimary,
            textContentColor = P.textSecondary,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Удалить «${category.name}»?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Задачи этой категории останутся, но будут без категории.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = P.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteCategory(category.id)
                    deleting = null
                }) { Text("Удалить", color = P.danger, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Отмена") } }
        )
    }
}
