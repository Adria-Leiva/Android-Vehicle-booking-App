package cat.copernic.mobile.core.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.*
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.features.profile.ui.LogoutScreen

object AuthRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val EDIT_PROFILE = "edit_profile"
    const val LOGOUT = "logout"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AuthNavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel,
    onLogout: () -> Unit // <- Lambda para logout
) {
    NavHost(navController = navController, startDestination = AuthRoutes.LOGIN) {

        // Login
        composable(AuthRoutes.LOGIN) {
            LoginScreen(
                viewModel = loginViewModel,
                onForgotPassword = { navController.navigate(AuthRoutes.FORGOT_PASSWORD) },
                onLoginSuccess = { navController.navigate(AuthRoutes.EDIT_PROFILE) },
                onRegisterClick = { navController.navigate(AuthRoutes.REGISTER) }
            )
        }

        // Register
        composable(AuthRoutes.REGISTER) {
            RegisterScreen(
                navController = navController,
                viewModel = registerViewModel,
                onBackToLogin = { navController.navigate(AuthRoutes.LOGIN) {
                    popUpTo(AuthRoutes.LOGIN) { inclusive = true }
                } }
            )
        }

        // Forgot Password
        composable(AuthRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBackToLogin = { navController.navigate(AuthRoutes.LOGIN) }
            )
        }

        // Edit Profile
        composable(AuthRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                onBack = { navController.navigate(AuthRoutes.LOGIN) },
                onLogout = { navController.navigate(AuthRoutes.LOGOUT) }
            )
        }

        // Logout
        composable(AuthRoutes.LOGOUT) {
            LogoutScreen(
                viewModel = loginViewModel,
                onConfirm = {
                    loginViewModel.logout()
                    onLogout() // <- vuelve a Home
                },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}