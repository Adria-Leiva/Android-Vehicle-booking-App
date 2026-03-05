package cat.copernic.mobile.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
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
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                // USAR TRIM Y LOWERCASE ES VITAL
                val emailLimpio = email.trim().lowercase()
                val passLimpia = password.trim()

                repository.login(emailLimpio, passLimpia)
                _loginState.value = LoginState.Success
            } catch (e: Exception) {
                // Imprime el error real en Logcat para saber si es 401, 404 o 500
                android.util.Log.e("LOGIN_ERROR", "Error: ${e.message}")
                _loginState.value = LoginState.Error("Email o contraseña incorrectos")
            }
        }
    }
        fun logout(onLogoutSuccess: () -> Unit) { // <-- IMPORTANTE: Debe tener este parámetro
            viewModelScope.launch {
                try {
                    repository.logout()
                    onLogoutSuccess()
                } catch (_: Exception) {
                    onLogoutSuccess() // Forzamos el éxito localmente
                }
            }
        }
    }
