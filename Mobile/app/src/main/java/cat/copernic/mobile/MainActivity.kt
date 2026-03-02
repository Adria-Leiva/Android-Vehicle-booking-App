package cat.copernic.mobile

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
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.core.navigation.AppNavGraph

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
                AppContent() // Call the main app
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
    val navController = rememberNavController() // Navigation controller for the app

    // ------------------- VIEW MODELS SETUP -------------------
    // Create API and repository instances
    val authApi = RetrofitInstance.getRetrofit().create(AuthApi::class.java)
    val authRepository = remember { AuthRepositoryImpl(authApi) }

    // Create ViewModels for each feature
    val loginViewModel = remember { LoginViewModel(authRepository) }
    val registerViewModel = remember { RegisterViewModel(authRepository) }
    val vehicleViewModel = remember { VehicleViewModel() }

    // ------------------- NAVIGATION GRAPH -------------------
    AppNavGraph(
        navController = navController,
        loginViewModel = loginViewModel,
        registerViewModel = registerViewModel,
        vehicleViewModel = vehicleViewModel
    )
}