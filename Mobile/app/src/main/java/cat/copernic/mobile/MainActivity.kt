package cat.copernic.mobile

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

import androidx.navigation.compose.rememberNavController

import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.core.navigation.AppNavGraph
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel

/**
 * ------------------- MAIN ACTIVITY -------------------
 * Entry point of the application. Sets up the theme and hosts the main composable content.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                AppContent()
                //LlistatReservesScreen()
            }
        }
    }
}

/**
 * ------------------- APP CONTENT -------------------
 * Main composable that sets up the navigation and ViewModels for the app.
 * Creates all necessary ViewModels and passes them to the navigation graph.
 */
@Composable
fun AppContent() {
    // ------------------- NAVIGATION SETUP -------------------
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current

    val sessionManager = remember { cat.copernic.mobile.core.session.SessionManager(context) }
    val authApi = remember { RetrofitInstance.getRetrofit(context).create(AuthApi::class.java) }
    val authRepository = remember { AuthRepositoryImpl(authApi, sessionManager) }

    val loginViewModel = remember { LoginViewModel(authRepository) }
    val vehicleViewModel = remember { VehicleViewModel() }
    val reservaViewModel = remember { ReservaViewModel() }
    val registerViewModel = remember { RegisterViewModel(authRepository) } // <- Ya no saldrá el aviso
    val editProfileViewModel = remember { EditProfileViewModel(authRepository, sessionManager) }


    // ------------------- NAVIGATION GRAPH -------------------
    // Pass all ViewModels to the main navigation graph
    AppNavGraph(
        navController = navController,
        loginViewModel = loginViewModel,
        vehicleViewModel = vehicleViewModel,
        reservaViewModel = reservaViewModel
    )

    // AÑADIDO: Ahora usamos registerViewModel aquí
        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                navController = navController,
                viewModel = registerViewModel,
                onBackToLogin = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // AÑADIDO: Ruta de olvidar contraseña
        composable(AppRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBackToLogin = { navController.navigate(AppRoutes.LOGIN) }
            )
        }

        composable(AppRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                navController = navController,
                viewModel = editProfileViewModel
            )
        }

        composable(AppRoutes.LOGOUT) {
            LogoutScreen(
                viewModel = loginViewModel,
                onConfirm = {
                    loginViewModel.logout {
                        navController.navigate(AppRoutes.HOME) {
                            popUpTo(AppRoutes.HOME) { inclusive = true }
                        }
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }
}