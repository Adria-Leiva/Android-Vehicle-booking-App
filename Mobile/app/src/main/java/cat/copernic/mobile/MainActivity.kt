package cat.copernic.mobile

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import cat.copernic.mobile.features.auth.ui.*
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.features.profile.ui.EditProfileViewModel
import cat.copernic.mobile.features.profile.ui.LogoutScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen

object AppRoutes {
    const val HOME = "home"
    const val VEHICLE_LIST = "vehicle_list"
    const val VEHICLE_DETAIL = "vehicle_detail/{vehicleId}"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val EDIT_PROFILE = "edit_profile"
    const val LOGOUT = "logout"

    fun vehicleDetail(vehicleId: String) = "vehicle_detail/$vehicleId"
}

class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                AppContent()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppContent() {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current

    val sessionManager = remember { cat.copernic.mobile.core.session.SessionManager(context) }
    val authApi = remember { RetrofitInstance.getRetrofit(context).create(AuthApi::class.java) }
    val authRepository = remember { AuthRepositoryImpl(authApi, sessionManager) }

    val loginViewModel = remember { LoginViewModel(authRepository) }
    val registerViewModel = remember { RegisterViewModel(authRepository) } // <- Ya no saldrá el aviso
    val editProfileViewModel = remember { EditProfileViewModel(authRepository, sessionManager) }

    NavHost(navController = navController, startDestination = AppRoutes.HOME) {

        composable(AppRoutes.HOME) {
            HomeScreen(
                onNavigateToVehicles = { navController.navigate(AppRoutes.VEHICLE_LIST) },
                onNavigateToAuth = {
                    val route = if (sessionManager.fetchAuthToken() != null) AppRoutes.EDIT_PROFILE else AppRoutes.LOGIN
                    navController.navigate(route)
                }
            )
        }

        // ----------------- AUTH -----------------
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                viewModel = loginViewModel,
                onForgotPassword = { navController.navigate(AppRoutes.FORGOT_PASSWORD) },
                onLoginSuccess = { navController.navigate(AppRoutes.EDIT_PROFILE) },
                onRegisterClick = { navController.navigate(AppRoutes.REGISTER) }
            )
        }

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
            val forgotPasswordViewModel = viewModel<ForgotPasswordViewModel>()
            ForgotPasswordScreen(
                viewModel = forgotPasswordViewModel,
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

        // ----------------- VEHICLES -----------------
        composable(AppRoutes.VEHICLE_LIST) {
            VehicleListScreen(
                onVehicleClick = { vehicleId ->
                    navController.navigate(AppRoutes.vehicleDetail(vehicleId))
                },
                onBackPressed = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.VEHICLE_DETAIL) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
            VehicleDetailScreen(
                vehicleId = vehicleId,
                onBackPressed = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun HomeScreen(
    onNavigateToVehicles: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = onNavigateToVehicles,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Vehicles")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToAuth,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Autenticació")
        }
    }
}