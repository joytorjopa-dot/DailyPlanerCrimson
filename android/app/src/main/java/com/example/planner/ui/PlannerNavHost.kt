package com.example.planner.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.planner.ui.screens.CategoriesScreen
import com.example.planner.ui.screens.HistoryScreen
import com.example.planner.ui.screens.HomeScreen
import com.example.planner.ui.screens.SettingsScreen
import com.example.planner.ui.screens.TaskEditScreen
import com.example.planner.ui.theme.ActivePalette

private object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val CATEGORIES = "categories"
    const val TASK = "task/{id}/{epochDay}"
    fun task(id: Long, epochDay: Long) = "task/$id/$epochDay"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "Планы", Icons.Filled.Today),
    Tab(Routes.HISTORY, "История", Icons.Filled.History),
    Tab(Routes.SETTINGS, "Настройки", Icons.Filled.Settings)
)

@Composable
fun PlannerNavHost(vm: PlannerViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val destination = backStack?.destination
    val showBottomBar = tabs.any { tab -> destination?.hierarchy?.any { it.route == tab.route } == true }
    val onHome = destination?.route == Routes.HOME
    val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = ActivePalette.background,
        // Системные отступы обрабатывают сами экраны (statusBarsPadding / TopAppBar / NavigationBar)
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = ActivePalette.surface) {
                    tabs.forEach { tab ->
                        val selected = destination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ActivePalette.primary,
                                selectedTextColor = ActivePalette.primary,
                                indicatorColor = ActivePalette.primaryContainer,
                                unselectedIconColor = ActivePalette.textSecondary,
                                unselectedTextColor = ActivePalette.textSecondary
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (onHome) {
                FloatingActionButton(
                    onClick = { nav.navigate(Routes.task(0, selectedDate.toEpochDay())) },
                    shape = CircleShape,
                    containerColor = ActivePalette.accent,
                    contentColor = ActivePalette.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Добавить задачу")
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    vm = vm,
                    onEditTask = { item -> nav.navigate(Routes.task(item.task.id, item.date.toEpochDay())) }
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(
                    vm = vm,
                    onEditTask = { item -> nav.navigate(Routes.task(item.task.id, item.date.toEpochDay())) }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(vm = vm, onOpenCategories = { nav.navigate(Routes.CATEGORIES) })
            }
            composable(Routes.CATEGORIES) {
                CategoriesScreen(vm = vm, onBack = { nav.popBackStack() })
            }
            composable(
                route = Routes.TASK,
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("epochDay") { type = NavType.LongType }
                )
            ) { entry ->
                TaskEditScreen(
                    vm = vm,
                    taskId = entry.arguments?.getLong("id") ?: 0L,
                    initialEpochDay = entry.arguments?.getLong("epochDay") ?: 0L,
                    onClose = { nav.popBackStack() }
                )
            }
        }
    }
}
