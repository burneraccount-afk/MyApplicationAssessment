package com.example.myapplicationassessment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplicationassessment.repository.UniversityRepository
import com.example.myapplicationassessment.ui.theme.MyApplicationAssessmentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UniversityRepository.initPersistence(applicationContext)
        enableEdgeToEdge()
        setContent {
            val systemInDark = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemInDark) }

            MyApplicationAssessmentTheme(darkTheme = isDarkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        systemInDark = systemInDark,
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = { isDarkTheme = it },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    systemInDark: Boolean,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.LOGIN,
        modifier = modifier
    ) {
        composable(NavRoutes.LOGIN) {
            // Revert dark mode to system default when on login screen
            val currentUserDark = UniversityRepository.currentUser?.darkModeEnabled ?: systemInDark
            LaunchedEffect(Unit) {
                onToggleDarkTheme(currentUserDark)
            }

            LoginScreen(
                onLoginSuccess = { role ->
                    // Set dark mode preference specific to the authenticated user
                    val userDark = UniversityRepository.currentUser?.darkModeEnabled ?: systemInDark
                    onToggleDarkTheme(userDark)

                    val destination = when (role) {
                        "TEACHER" -> NavRoutes.TEACHER_DASHBOARD
                        "ADMINISTRATOR" -> NavRoutes.ADMIN_DASHBOARD
                        else -> NavRoutes.STUDENT_DASHBOARD
                    }
                    navController.navigate(destination) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToActivateAccount = {
                    navController.navigate(NavRoutes.ACTIVATE_ACCOUNT)
                }
            )
        }

        composable(NavRoutes.STUDENT_DASHBOARD) {
            val student = UniversityRepository.sampleStudent
            LaunchedEffect(student.userID) {
                onToggleDarkTheme(student.darkModeEnabled)
            }

            StudentDashboardScreen(
                isDarkTheme = student.darkModeEnabled,
                onToggleDarkTheme = onToggleDarkTheme,
                onLogout = {
                    onToggleDarkTheme(systemInDark)
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.TEACHER_DASHBOARD) {
            val teacher = UniversityRepository.sampleTeacher
            LaunchedEffect(teacher.userID) {
                onToggleDarkTheme(teacher.darkModeEnabled)
            }

            TeacherDashboardScreen(
                isDarkTheme = teacher.darkModeEnabled,
                onToggleDarkTheme = onToggleDarkTheme,
                onLogout = {
                    onToggleDarkTheme(systemInDark)
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.ADMIN_DASHBOARD) {
            val admin = UniversityRepository.sampleAdministrator
            LaunchedEffect(admin.userID) {
                onToggleDarkTheme(admin.darkModeEnabled)
            }

            AdminDashboardScreen(
                isDarkTheme = admin.darkModeEnabled,
                onToggleDarkTheme = onToggleDarkTheme,
                onLogout = {
                    onToggleDarkTheme(systemInDark)
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.ACTIVATE_ACCOUNT) {
            ActivateAccountScreen(
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
    }
}
