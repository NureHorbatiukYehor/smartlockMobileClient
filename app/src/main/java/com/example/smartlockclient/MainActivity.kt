package com.example.smartlockclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.smartlockclient.ui.HomeScreen
import com.example.smartlockclient.ui.HomeViewModel
import com.example.smartlockclient.ui.LoginScreen
import com.example.smartlockclient.ui.RegisterScreen
import com.example.smartlockclient.ui.AuthViewModel
import com.example.smartlockclient.ui.LockSettingsScreen
import com.example.smartlockclient.ui.LockSettingsViewModel
import com.example.smartlockclient.data.LockRepository
import com.example.smartlockclient.network.createRetrofit
import com.example.smartlockclient.network.TokenManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)
        tokenManager.clearAll()
        val api = createRetrofit(tokenManager)
        val repository = LockRepository(api)

        val authViewModel = AuthViewModel(api, tokenManager)
        val homeViewModel = HomeViewModel(repository)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    val startDestination = if (tokenManager.getToken() != null) {
                        "home"
                    } else {
                        "login"
                    }

                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("login") {
                            LoginScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                }
                            )
                        }

                        composable("register") {
                            RegisterScreen(
                                viewModel = authViewModel,
                                onRegisterSuccess = {

                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToLogin = {

                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("home") {
                            HomeScreen(
                                viewModel = homeViewModel,
                                onNavigateToSettings = { lockId, lockName ->
                                    navController.navigate("settings/$lockId?lockName=$lockName")
                                },
                                onNavigateToProfile = {
                                    navController.navigate("profile")
                                }
                            )
                        }

                        composable("settings/{lockId}?lockName={lockName}") { backStackEntry ->
                            val lockId = backStackEntry.arguments?.getString("lockId") ?: ""
                            val lockName = backStackEntry.arguments?.getString("lockName") ?: ""
                            val lockSettingsViewModel = LockSettingsViewModel(repository, tokenManager, lockId, lockName)
                            LockSettingsScreen(
                                viewModel = lockSettingsViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onLockDeleted = { navController.popBackStack() }
                            )
                        }
                        composable("profile") {
                            val profileViewModel = com.example.smartlockclient.ui.ProfileViewModel(tokenManager)
                            com.example.smartlockclient.ui.ProfileScreen(
                                viewModel = profileViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onLogout = {
                                    tokenManager.clearAll()
                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}