package cat.copernic.mobile.features.auth.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.RegisterScreen
import cat.copernic.mobile.features.auth.ui.RegisterViewModel

// ----------------- AUTH ROUTES -----------------
object AuthRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AuthNavGraph(
    navController: NavHostController,
    onAuthSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = AuthRoutes.LOGIN
    ) {
        // ----------------- LOGIN -----------------
        composable(AuthRoutes.LOGIN) {
            val viewModel: LoginViewModel = viewModel()
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    onAuthSuccess()
                },
                onForgotPassword = {
                    navController.navigate(AuthRoutes.FORGOT_PASSWORD)
                },
                onRegisterClick = {
                    navController.navigate(AuthRoutes.REGISTER)
                }
            )
        }

        // ----------------- REGISTER -----------------
        composable(AuthRoutes.REGISTER) {
            val viewModel: RegisterViewModel = viewModel()
            RegisterScreen(
                navController = navController,
                viewModel = viewModel,
                onBackToLogin = {
                    navController.navigate(AuthRoutes.LOGIN) {
                        popUpTo(AuthRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // ----------------- FORGOT PASSWORD -----------------
        composable(AuthRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBackToLogin = {
                    navController.navigate(AuthRoutes.LOGIN) {
                        popUpTo(AuthRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
    }
}