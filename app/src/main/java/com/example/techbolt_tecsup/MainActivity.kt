package com.example.techbolt_tecsup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent                     // <- IMPORT CRÍTICO
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.techbolt_tecsup.ui.theme.TechBoltTecsupTheme
import com.example.techbolt_tecsup.ui.screens.LoginScreen
import com.example.techbolt_tecsup.ui.screens.RegisterScreen
import com.example.techbolt_tecsup.ui.screens.HomeScreen
import com.example.techbolt_tecsup.data.AuthRepository

class MainActivity : ComponentActivity() {
    private val authRepo by lazy { AuthRepository(applicationContext) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TechBoltTecsupTheme {
                Surface {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "login") {
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = { navController.navigate("home") { popUpTo("login") { inclusive = true } } },
                                onGoRegister = { navController.navigate("register") },
                                authRepo = authRepo
                            )
                        }
                        composable("register") {
                            RegisterScreen(onRegistered = {
                                navController.navigate("home") { popUpTo("register") { inclusive = true } }
                            }, onBack = { navController.popBackStack() }, authRepo = authRepo)
                        }
                        composable("home") {
                            HomeScreen(onLogout = {
                                authRepo.logout()
                                navController.navigate("login") { popUpTo("home") { inclusive = true } }
                            }, authRepo = authRepo)
                        }
                    }
                }
            }
        }
    }
}