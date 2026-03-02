package cat.copernic.mobile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.core.navigation.AppNavGraph
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
@Composable
fun AppContent() {
    val navController = rememberNavController()

    // Create ViewModels
    val authApi = RetrofitInstance.getRetrofit().create(AuthApi::class.java)
    val authRepository = remember { AuthRepositoryImpl(authApi) }
    val loginViewModel = remember { LoginViewModel(authRepository) }
    val registerViewModel = remember { RegisterViewModel(authRepository) }
    val vehicleViewModel = remember { VehicleViewModel() }

    AppNavGraph(
        navController = navController,
        loginViewModel = loginViewModel,
        registerViewModel = registerViewModel,
        vehicleViewModel = vehicleViewModel
    )
}