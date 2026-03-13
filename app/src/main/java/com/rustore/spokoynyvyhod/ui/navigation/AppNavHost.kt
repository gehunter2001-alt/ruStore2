package com.rustore.spokoynyvyhod.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rustore.spokoynyvyhod.ui.AppViewModel
import com.rustore.spokoynyvyhod.ui.screens.AddTaskScreen
import com.rustore.spokoynyvyhod.ui.screens.HistoryScreen
import com.rustore.spokoynyvyhod.ui.screens.HomeScreen
import com.rustore.spokoynyvyhod.ui.screens.OnboardingScreen
import com.rustore.spokoynyvyhod.ui.screens.QuickCheckScreen
import com.rustore.spokoynyvyhod.ui.screens.SettingsScreen

@Composable
fun AppNavHost(viewModel: AppViewModel, openQuickCheck: Boolean) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()
    val start = if (!state.onboardingDone) "onboarding" else if (openQuickCheck) "quick" else "home"

    NavHost(navController = navController, startDestination = start) {
        composable("onboarding") {
            OnboardingScreen(onFinish = {
                viewModel.completeOnboarding()
                navController.navigate("home") { popUpTo("onboarding") { inclusive = true } }
            })
        }
        composable("home") {
            HomeScreen(
                state = state,
                onToggle = viewModel::toggleTask,
                onAdd = { navController.navigate("add") },
                onReset = viewModel::resetAll,
                onQuickCheck = { navController.navigate("quick") },
                onSettings = { navController.navigate("settings") },
                onHistory = { navController.navigate("history") },
                onDelete = viewModel::deleteCustomTask,
                onRestore = viewModel::addCustomTask,
                onPin = viewModel::setPinned
            )
        }
        composable("add") {
            AddTaskScreen(onSave = { title, icon ->
                viewModel.addCustomTask(title, icon)
                navController.popBackStack()
            }, onBack = { navController.popBackStack() })
        }
        composable("quick") {
            QuickCheckScreen(state = state, onToggle = viewModel::toggleTask, onDone = {
                viewModel.finishChecklist()
            }, onBack = { navController.popBackStack() }, onDoneMessageConsumed = viewModel::consumeDoneMessage)
        }
        composable("history") { HistoryScreen(state.history, onBack = { navController.popBackStack() }) }
        composable("settings") {
            SettingsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onEnableChanged = viewModel::toggleEnabled,
                onReminderChanged = viewModel::setReminder,
                onThemeChanged = viewModel::setTheme,
                onMove = viewModel::reorder,
                onRename = viewModel::rename
            )
        }
    }
}
