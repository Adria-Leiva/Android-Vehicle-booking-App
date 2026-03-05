package cat.copernic.mobile

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController

import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.core.navigation.AppNavGraph
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileViewModel
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel

/**
 * ------------------- MAIN ACTIVITY -------------------
 * Entry point of the application. Sets up the theme and hosts the main composable content.
 */
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager = SessionManager(this)
        RetrofitInstance.sessionManager = sessionManager
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                AppContent()
            }
        }
    }
}

/**
 * ------------------- APP CONTENT -------------------
 * Main composable that sets up the navigation and ViewModels for the app.
 * Creates all necessary ViewModels and passes them to the navigation graph.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppContent() {
    // ------------------- NAVIGATION SETUP -------------------
    val navController = rememberNavController()

    // SessionManager
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }

    // Repositorios
    val authApi = RetrofitInstance.retrofit.create(AuthApi::class.java)
    val authRepository = remember { AuthRepositoryImpl(authApi, sessionManager) }

    val reservaApi = remember { RetrofitInstance.getRetrofit(context).create(ReservaApiService::class.java) }
    val reservaRepository = remember { ReservaRepository(reservaApi, sessionManager) }

    val loginViewModel = remember { LoginViewModel(authRepository) }
    val vehicleViewModel = remember { VehicleViewModel() }
    val reservaViewModel = remember { ReservaViewModel(reservaRepository) }
    val registerViewModel = remember { RegisterViewModel(authRepository) } // <- Ya no saldrá el aviso
    val editProfileViewModel = remember { EditProfileViewModel(authRepository, sessionManager) }
    val vehicleViewModel = remember { VehicleViewModel() }
    val reservaViewModel = remember { ReservaViewModel() }
    val registerViewModel = remember { RegisterViewModel(authRepository) }
    val isLoggedIn by loginViewModel.isLoggedIn.collectAsStateWithLifecycle(false)

    AppNavGraph(
        navController = navController,
        loginViewModel = loginViewModel,
        editProfileViewModel = editProfileViewModel, // <-- ahora sí se pasa
        vehicleViewModel = vehicleViewModel,
        reservaViewModel = reservaViewModel,
        isLoggedIn = isLoggedIn,
        registerViewModel = registerViewModel
    )
}