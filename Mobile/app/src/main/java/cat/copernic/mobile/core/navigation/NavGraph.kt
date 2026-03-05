package cat.copernic.mobile.core.navigation
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.AppRoutes
import cat.copernic.mobile.features.auth.ui.*
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.features.profile.ui.EditProfileViewModel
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
    editProfileViewModel: EditProfileViewModel, // <- Añadimos este
    onLogout: () -> Unit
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
                onBackToLogin = {
                    navController.navigate(AuthRoutes.LOGIN) {
                        popUpTo(AuthRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // Forgot Password
        composable(AuthRoutes.FORGOT_PASSWORD) {
            val forgotPasswordViewModel = viewModel<ForgotPasswordViewModel>()
            ForgotPasswordScreen(
                viewModel = forgotPasswordViewModel,
                onBackToLogin = { navController.navigate(AppRoutes.LOGIN) }
            )
        }

        // Edit Profile (Descomentado y corregido)
        composable(AuthRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                navController = navController,
                viewModel = editProfileViewModel
            )
        }

        // Logout
        composable(AuthRoutes.LOGOUT) {
            LogoutScreen(
                viewModel = loginViewModel,
                onConfirm = {

                    loginViewModel.logout {
                        onLogout()
                    }
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }
    }
}