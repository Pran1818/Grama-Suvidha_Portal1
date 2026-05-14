package com.example.grama_suvidhaportal

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.grama_suvidhaportal.ui.theme.GramaSuvidhaPortalTheme
import com.example.grama_suvidhaportal.ui.DashboardScreen
import com.example.grama_suvidhaportal.ui.FeedbackScreen
import com.example.grama_suvidhaportal.ui.LanguageSelectionScreen
import com.example.grama_suvidhaportal.ui.LoginScreen
import com.example.grama_suvidhaportal.ui.ProjectDetailScreen
import com.example.grama_suvidhaportal.ui.ProjectDetailViewModel
import com.example.grama_suvidhaportal.ui.ProjectListViewModel
import com.example.grama_suvidhaportal.preferences.LanguagePreferences
import com.example.grama_suvidhaportal.preferences.UserPreferences
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GramaSuvidhaPortalApp()
        }
    }
}

@Composable
fun GramaSuvidhaPortalApp() {
    val navController = rememberNavController()
    val application = LocalContext.current.applicationContext as Application
    val userPrefs = remember { UserPreferences(application) }
    val profile by userPrefs.profileFlow.collectAsState(
        initial = com.example.grama_suvidhaportal.preferences.UserProfileState(false, "", "")
    )

    GramaSuvidhaPortalTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
            NavHost(
                navController = navController,
                startDestination = if (profile.isLoggedIn) "language" else "login",
                modifier = Modifier
            ) {
                composable("login") {
                    val scope = rememberCoroutineScope()
                    LoginScreen(
                        onLogin = { name, phone ->
                            scope.launch {
                                userPrefs.login(name, phone)
                            }
                            navController.navigate("language") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }
                composable("language") {
                    val prefs = remember { LanguagePreferences(application) }
                    val scope = rememberCoroutineScope()
                    LanguageSelectionScreen(
                        onEnglish = { selectedLang ->
                            scope.launch { prefs.setLanguage(selectedLang) }
                            navController.navigate("dashboard") {
                                popUpTo("language") { inclusive = true }
                            }
                        },
                        onKannada = { selectedLang ->
                            scope.launch { prefs.setLanguage(selectedLang) }
                            navController.navigate("dashboard") {
                                popUpTo("language") { inclusive = true }
                            }
                        }
                    )
                }
                composable("dashboard") {
                    val application = LocalContext.current.applicationContext as Application
                    val vm = remember { ProjectListViewModel(application) }
                    DashboardScreen(
                        viewModel = vm,
                        onProjectClick = { projectId ->
                            navController.navigate("projectDetail/$projectId")
                        }
                    )
                }
                composable(
                    route = "projectDetail/{projectId}",
                    arguments = listOf(
                        navArgument("projectId") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val projectId = backStackEntry.arguments?.getString("projectId") ?: return@composable
                    val application = LocalContext.current.applicationContext as Application
                    val vm = remember(projectId) { ProjectDetailViewModel(application, projectId) }
                    ProjectDetailScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                        onOpenFeedback = { navController.navigate("feedback/$projectId") }
                    )
                }
                composable(
                    route = "feedback/{projectId}",
                    arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val projectId = backStackEntry.arguments?.getString("projectId") ?: return@composable
                    val application = LocalContext.current.applicationContext as Application
                    val vm = remember(projectId) { ProjectDetailViewModel(application, projectId) }
                    FeedbackScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}