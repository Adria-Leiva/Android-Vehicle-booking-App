package cat.copernic.mobile.features.auth.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel

// ----------------- AUTH ROUTES -----------------
object AuthRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
}

// ESTO YA NO ES UN @Composable que contiene NavHost
// Es una función de extensión que AÑADE rutas al NavHost padre
fun NavGraphBuilder.authGraph(
    navController: NavHostController,
    onAuthSuccess: () -> Unit,
    loginViewModel: LoginViewModel
) {
    // ----------------- LOGIN -----------------
    composable(AuthRoutes.LOGIN) {
        LoginScreen(
            viewModel = loginViewModel,
            onLoginSuccess = onAuthSuccess,
            onForgotPassword = {
                navController.navigate(AuthRoutes.FORGOT_PASSWORD)
            },
            onRegisterClick = {
                // Cuando exista: navController.navigate(AuthRoutes.REGISTER)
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