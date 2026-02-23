package cat.copernic.mobile.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.domain.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _loginState = MutableStateFlow(false)
    val loginState: StateFlow<Boolean> = _loginState

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                val response = repository.login(email, password)
                if (response.isSuccessful) {
                    response.body()?.token?.let { token ->
                        sessionManager.saveToken(token)
                    }
                    _loginState.value = true
                    _errorMessage.value = null
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Error desconocido"
                    _errorMessage.value = errorMsg
                    _loginState.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Error desconocido"
                _loginState.value = false
            }
        }
    }

    fun logout() {
        sessionManager.clearToken()
        _loginState.value = false
        _errorMessage.value = null
    }
    fun clearErrorMessage() {
        _errorMessage.value = null
    }
}