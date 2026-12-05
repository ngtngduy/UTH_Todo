package com.example.uthtodo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.uthtodo.components.UthToastOverlay
import com.example.uthtodo.intro.OnboardingScreen
import com.example.uthtodo.intro.SplashScreen
import kotlinx.coroutines.delay

@Composable
fun AppNavigation(
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()
    val taskViewModel: TaskViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()
    val notificationViewModel: NotificationViewModel = viewModel()

    var toastMessage by remember { mutableStateOf<String?>(null) }
    var toastTriggerId by remember { mutableLongStateOf(0L) }

    fun showToast(message: String) {
        toastMessage = message
        toastTriggerId += 1L
    }

    LaunchedEffect(toastTriggerId) {
        if (toastMessage != null) {
            delay(2200)
            toastMessage = null
        }
    }

    fun navigateToMainTab(route: String) {
        navController.navigate(route) {
            popUpTo("home") {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = "splash") {
            // 1/10 · Khởi động
            composable("splash") {
                SplashScreen(onFinished = {
                    navController.navigate("onboarding") {
                        popUpTo("splash") { inclusive = true }
                    }
                })
            }

            // 2/10 · Onboarding (3 pages)
            composable("onboarding") {
                OnboardingScreen(onFinished = {
                    navController.navigate("loginScreen") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                })
            }

            // 3/10 · Đăng nhập
            composable("loginScreen") {
                LoginScreen(
                    userViewModel = userViewModel,
                    onShowToast = ::showToast,
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("loginScreen") { inclusive = true }
                        }
                    }
                )
            }

            // 4/10 · Trang chủ
            composable("home") {
                HomeScreen(
                    taskViewModel = taskViewModel,
                    userViewModel = userViewModel,
                    notificationViewModel = notificationViewModel,
                    onNavigateTab = ::navigateToMainTab,
                    onNavigateToTaskList = { category ->
                        if (category != null) {
                            taskViewModel.setSelectedCategory(category)
                        }
                        navigateToMainTab("taskList")
                    },
                    onNavigateToTaskDetail = { taskId ->
                        navController.navigate("taskDetail/$taskId?from=home")
                    },
                    onNavigateToAddTask = { navController.navigate("addTask") },
                    onNavigateToProfile = { navController.navigate("profileScreen?from=home") },
                    onShowToast = ::showToast
                )
            }

            // 5/10 · Danh sách
            composable("taskList") {
                TaskListScreen(
                    taskViewModel = taskViewModel,
                    notificationViewModel = notificationViewModel,
                    onNavigateTab = ::navigateToMainTab,
                    onNavigateToTaskDetail = { taskId ->
                        navController.navigate("taskDetail/$taskId?from=list")
                    },
                    onNavigateToAddTask = { navController.navigate("addTask") },
                    onShowToast = ::showToast
                )
            }

            // 6/10 · Thêm việc mới
            composable("addTask") {
                AddTaskScreen(
                    taskViewModel = taskViewModel,
                    taskId = null,
                    onBackClick = { navController.popBackStack() },
                    onTaskCreated = { newId ->
                        navController.navigate("taskDetail/$newId?from=list") {
                            popUpTo("addTask") { inclusive = true }
                        }
                    },
                    onShowToast = ::showToast
                )
            }

            // 6/10 · Sửa công việc
            composable(
                route = "editTask/{taskId}",
                arguments = listOf(navArgument("taskId") { type = NavType.IntType })
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getInt("taskId") ?: 0
                AddTaskScreen(
                    taskViewModel = taskViewModel,
                    taskId = taskId,
                    onBackClick = { navController.popBackStack() },
                    onTaskCreated = { navController.popBackStack() },
                    onShowToast = ::showToast
                )
            }

            // 7/10 · Chi tiết công việc
            composable(
                route = "taskDetail/{taskId}?from={from}",
                arguments = listOf(
                    navArgument("taskId") { type = NavType.IntType },
                    navArgument("from") {
                        type = NavType.StringType
                        defaultValue = "list"
                    }
                )
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getInt("taskId") ?: 0
                val from = backStackEntry.arguments?.getString("from") ?: "list"
                val backLabel = if (from == "home") "Trang chủ" else "Danh sách"

                TaskDetailScreen(
                    taskId = taskId,
                    backLabel = backLabel,
                    taskViewModel = taskViewModel,
                    onEditClick = { id -> navController.navigate("editTask/$id") },
                    onBackClick = { navController.popBackStack() },
                    onShowToast = ::showToast
                )
            }

            // 8/10 · Thông báo
            composable("notifications") {
                NotificationsScreen(
                    notificationViewModel = notificationViewModel,
                    onNavigateTab = ::navigateToMainTab,
                    onNavigateToAddTask = { navController.navigate("addTask") }
                )
            }

            // 9/10 · Cài đặt
            composable("settings") {
                SettingsScreen(
                    settingsViewModel = settingsViewModel,
                    userViewModel = userViewModel,
                    notificationViewModel = notificationViewModel,
                    onNavigateTab = ::navigateToMainTab,
                    onNavigateToAddTask = { navController.navigate("addTask") },
                    onNavigateToProfile = { navController.navigate("profileScreen?from=settings") }
                )
            }

            // 10/10 · Hồ sơ
            composable(
                route = "profileScreen?from={from}",
                arguments = listOf(
                    navArgument("from") {
                        type = NavType.StringType
                        defaultValue = "settings"
                    }
                )
            ) { backStackEntry ->
                val from = backStackEntry.arguments?.getString("from") ?: "settings"
                val backLabel = if (from == "home") "Trang chủ" else "Cài đặt"

                ProfileScreen(
                    taskViewModel = taskViewModel,
                    userViewModel = userViewModel,
                    backLabel = backLabel,
                    onLogoutClick = {
                        navController.navigate("loginScreen") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onBackClick = { navController.popBackStack() },
                    onShowToast = ::showToast
                )
            }
        }

        // Global pill toast overlay matching the prototype
        UthToastOverlay(message = toastMessage)
    }
}
