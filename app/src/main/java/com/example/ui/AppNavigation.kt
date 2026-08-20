package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.MainViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val mainViewModel: MainViewModel = viewModel()

    val currentUser by mainViewModel.currentUser.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (currentUser == null) "auth" else "home"
    ) {
        composable("auth") {
            AuthScreen(
                viewModel = authViewModel,
                onAuthSuccess = { user ->
                    mainViewModel.setUser(user)
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                viewModel = mainViewModel,
                navController = navController
            )
        }
        composable("spin") {
            SpinScreen(
                viewModel = mainViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("quiz") {
            QuizScreen(onBack = { navController.popBackStack() })
        }
        composable("tasks") {
            TasksScreen(onBack = { navController.popBackStack() })
        }
        composable("referral") {
            ReferralScreen(onBack = { navController.popBackStack() })
        }
        composable("wallet") {
            WalletScreen(onBack = { navController.popBackStack() })
        }
        composable("admin") {
            AdminScreen(onBack = { navController.popBackStack() })
        }
    }
}
