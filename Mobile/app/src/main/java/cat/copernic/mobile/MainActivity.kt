package cat.copernic.mobile

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.material3.MaterialTheme
import androidx.navigation.compose.rememberNavController
import cat.copernic.mobile.core.network.AuthInterceptor
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.core.navigation.AuthNavGraph
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Crear sesión
        val sessionManager = SessionManager(this)

        // OkHttp con interceptor para Authorization
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .build()

        // Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8080/") // URL backend
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        // Crear repositorio y viewmodel manualmente
        val authApi = retrofit.create(AuthApi::class.java)
        val authRepository = AuthRepositoryImpl(authApi)
        val loginViewModel = LoginViewModel(authRepository, sessionManager)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                AuthNavGraph(
                    navController = navController,
                    loginViewModel = loginViewModel
                )
            }
        }
    }
}