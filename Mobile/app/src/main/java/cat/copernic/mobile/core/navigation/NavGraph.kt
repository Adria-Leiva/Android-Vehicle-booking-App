package cat.copernic.mobile.core.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import cat.copernic.mobile.features.auth.ui.LoginScreen
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.RegisterScreen
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.features.profile.ui.LogoutScreen

object AuthRoutes {
    const val LOGIN = "login"

    const val REGISTER = "register"   // 👈 NUEVO
    const val FORGOT_PASSWORD = "forgot_password"
    const val EDIT_PROFILE = "edit_profile"
    const val LOGOUT = "logout"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AuthNavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel
) {
    NavHost(navController = navController, startDestination = AuthRoutes.LOGIN) {

        composable(AuthRoutes.LOGIN) {
            LoginScreen(
                viewModel = loginViewModel,
                onForgotPassword = { navController.navigate(AuthRoutes.FORGOT_PASSWORD) },
                onLoginSuccess = { navController.navigate(AuthRoutes.EDIT_PROFILE) },
                onRegisterClick = { navController.navigate(AuthRoutes.REGISTER) }// o tu pantalla principal
            )
        }

        composable(AuthRoutes.REGISTER) {
            RegisterScreen(
                navController = navController,
                viewModel = registerViewModel
            )
        }


        composable(AuthRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(onBackToLogin = { navController.navigate(AuthRoutes.LOGIN) })
        }

        composable(AuthRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                onBack = { navController.navigate(AuthRoutes.LOGIN) },
                onLogout = { navController.navigate(AuthRoutes.LOGOUT) }
            )
        }

        composable(AuthRoutes.LOGOUT) {
            LogoutScreen(
                viewModel = loginViewModel,
                onConfirm = {
                    loginViewModel.logout()
                    navController.navigate(AuthRoutes.LOGIN) {
                        popUpTo(AuthRoutes.LOGIN) { inclusive = true }
                    }
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }
    }
}