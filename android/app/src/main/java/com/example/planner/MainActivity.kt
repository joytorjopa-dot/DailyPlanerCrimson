package com.example.planner

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.planner.ui.PermissionGate
import com.example.planner.ui.PlannerNavHost
import com.example.planner.ui.PlannerViewModel
import com.example.planner.ui.theme.PlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Приложение светлое: всегда тёмные значки в строке состояния и навигации.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            PlannerTheme {
                val vm: PlannerViewModel = viewModel()
                PlannerNavHost(vm)
                PermissionGate()
            }
        }
    }
}
