package com.myfamilyfood.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.myfamilyfood.app.domain.model.Plan
import com.myfamilyfood.app.presentation.auth.AuthViewModel
import com.myfamilyfood.app.presentation.auth.LoginScreen
import com.myfamilyfood.app.presentation.auth.RegisterScreen
import com.myfamilyfood.app.presentation.home.HomeScreen
import com.myfamilyfood.app.presentation.home.HomeViewModel
import com.myfamilyfood.app.presentation.listdetail.ListDetailScreen
import com.myfamilyfood.app.presentation.listdetail.ListDetailViewModel
import com.myfamilyfood.app.presentation.settings.SettingsScreen
import com.myfamilyfood.app.presentation.settings.SettingsViewModel
import com.myfamilyfood.app.presentation.sharing.SharingScreen
import com.myfamilyfood.app.presentation.sharing.SharingViewModel

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object ListDetail : Screen("list/{listId}") {
        fun createRoute(listId: String) = "list/$listId"
    }
    data object Sharing : Screen("sharing/{listId}") {
        fun createRoute(listId: String) = "sharing/$listId"
    }
    data object Settings : Screen("settings")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    isLoggedIn: Boolean,
    onGoogleSignIn: () -> Unit
) {
    val startDestination = if (isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            if (uiState.isLoggedIn) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }

            LoginScreen(
                viewModel = viewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onGoogleSignIn = onGoogleSignIn
            )
        }

        composable(Screen.Register.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            if (uiState.isLoggedIn) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }

            RegisterScreen(
                viewModel = viewModel,
                onNavigateToLogin = { navController.popBackStack() },
                onGoogleSignIn = onGoogleSignIn
            )
        }

        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = viewModel,
                onListClick = { listId ->
                    navController.navigate(Screen.ListDetail.createRoute(listId))
                },
                onShareClick = { listId ->
                    navController.navigate(Screen.Sharing.createRoute(listId))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(
            route = Screen.ListDetail.route,
            arguments = listOf(navArgument("listId") { type = NavType.StringType })
        ) {
            val viewModel: ListDetailViewModel = hiltViewModel()
            ListDetailScreen(
                viewModel = viewModel,
                userPlan = Plan.FREE,
                onNavigateBack = { navController.popBackStack() },
                onShareClick = {
                    val listId = it.arguments?.getString("listId") ?: ""
                    navController.navigate(Screen.Sharing.createRoute(listId))
                }
            )
        }

        composable(
            route = Screen.Sharing.route,
            arguments = listOf(navArgument("listId") { type = NavType.StringType })
        ) {
            val viewModel: SharingViewModel = hiltViewModel()
            SharingScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            val viewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onSignedOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
