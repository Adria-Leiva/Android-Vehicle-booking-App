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
import cat.copernic.mobile.core.navigation.AppNavGraph
import cat.copernic.mobile.core.navigation.AppRoutes

// import cat.copernic.mobile.features.auth.ui.RegisterViewModel  // Comentado

class MainActivity : ComponentActivity() {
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

@Composable
fun AppContent() {
    val navController = rememberNavController()

    // Create API and repository
    val authApi = RetrofitInstance.getRetrofit().create(AuthApi::class.java)
    val authRepository = remember { AuthRepositoryImpl(authApi) }

    // Create ViewModels
    val loginViewModel = remember { LoginViewModel(authRepository) }
    // val registerViewModel = remember { RegisterViewModel(authRepository) }  // Comentado

    AppNavGraph(
        navController = navController,
        startDestination = AppRoutes.AUTH,
        loginViewModel = loginViewModel
        // registerViewModel = registerViewModel  // Comentado
    )
}