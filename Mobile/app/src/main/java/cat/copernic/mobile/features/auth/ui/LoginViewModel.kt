package cat.copernic.mobile.features.auth.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel(
    private val repository: AuthRepositoryImpl,
    private val sessionManager: SessionManager
) : ViewModel() {

    var loginState = mutableStateOf<LoginState>(LoginState.Idle)
        private set

    // Datos del usuario logueado
    var loggedUserEmail = mutableStateOf<String?>(null)
        private set

    //Flow per saber si l'usuari està loguejat
    private val _isLoggedIn = MutableStateFlow(false) // Private mutable state
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow() // Public read-only state

    // Función de login simple (sin tokens)
    fun login(email: String, password: String) {
        loginState.value = LoginState.Loading
        viewModelScope.launch {
            try {
                val tokenOrRole = repository.login(email, password)
                sessionManager.saveSession(tokenOrRole, email)

                loggedUserEmail.value = email
                loginState.value = LoginState.Success
                _isLoggedIn.value = true // Update the private mutable state
            } catch (e: Exception) {
                loginState.value = LoginState.Error(e.message ?: "Error en login")
            }
        }
    }

    // Función de logout simple
    fun logout() {
        // Limpiar estado
        sessionManager.clearSession()
        loggedUserEmail.value = null
        loginState.value = LoginState.Idle
        _isLoggedIn.value = false
    }
}