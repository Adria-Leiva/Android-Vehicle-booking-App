package cat.copernic.mobile.features.auth.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.core.session.UserSession
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel(
    private val repository: AuthRepositoryImpl
) : ViewModel() {

    var loginState = mutableStateOf<LoginState>(LoginState.Idle)
        private set

    // Datos del usuario logueado
    var loggedUserEmail = mutableStateOf<String?>(null)
        private set

    // Función de login simple (sin tokens)
    fun login(email: String, password: String) {
        loginState.value = LoginState.Loading
        viewModelScope.launch {
            try {
                val role = repository.login(email, password) // backend devuelve role
                loggedUserEmail.value = email
                UserSession.email = email
                loginState.value = LoginState.Success
            } catch (e: Exception) {
                loginState.value = LoginState.Error(e.message ?: "Error en login")
            }
        }
    }

    // Función de logout simple
    fun logout() {
        // Limpiar estado
        loggedUserEmail.value = null
        loginState.value = LoginState.Idle
    }
}