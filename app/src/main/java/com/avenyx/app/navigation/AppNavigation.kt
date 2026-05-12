package com.avenyx.app.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.avenyx.app.ui.screens.*
import com.avenyx.app.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavigation(
    onThemeChanged: () -> Unit
) {

    val vm: AuthViewModel = viewModel()

    var screen by remember {
        mutableStateOf("login")
    }

    // 🔥 REAL AUTH STATE
    val firebaseUser =
        FirebaseAuth.getInstance().currentUser

    val loggedIn =
        firebaseUser != null

    // 🔥 LOGIN SUCCESS
    LaunchedEffect(vm.message) {

        if (vm.message == "LOGIN_SUCCESS") {

            vm.clearMessage()
        }
    }

    when {

        // LOGIN
        !loggedIn && screen == "login" -> {

            LoginScreen(
                vm = vm,

                onSuccess = {},

                onNavigateToRegister = {
                    screen = "register"
                }
            )
        }

        // REGISTER
        !loggedIn && screen == "register" -> {

            RegisterScreen(
                onBackToLogin = {
                    screen = "login"
                }
            )
        }

        // THEME SETTINGS
        loggedIn && screen == "theme_settings" -> {

            ThemeSettingsScreen(

                onBack = {

                    screen = "dashboard"
                },

                onThemeChanged = onThemeChanged
            )
        }

        // WAIT FOR ROLE
        loggedIn && vm.userRole == null -> {

            androidx.compose.material3.CircularProgressIndicator()
        }

        // DASHBOARD
        loggedIn && vm.userRole != null -> {

            DashboardScreen(

                userRole = vm.userRole!!,

                vm = vm,

                onOpenThemeSettings = {

                    screen = "theme_settings"
                }
            )
        }

        // FALLBACK
        else -> {

            screen = "login"
        }
    }
}