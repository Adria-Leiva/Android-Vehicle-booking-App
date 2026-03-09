package cat.copernic.mobile.features.auth.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.features.auth.data.api.AuthApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ForgotPasswordViewModel(
    private val authApi: AuthApi = RetrofitInstance.authApi
) : ViewModel() {

    var email: String = ""
    var message = mutableStateOf("")

    fun sendRecoveryEmail() {
        if (email.isBlank()) {
            message.value = "Por favor ingresa tu email"
            return
        }

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    authApi.recoverPassword(mapOf("email" to email.trim()))
                }

                message.value = if (response.isSuccessful) {
                    response.body()?.message ?: "Código enviado"
                } else {
                    // Esto captura errores del backend
                    response.errorBody()?.string() ?: "Error al enviar el email"
                }

            } catch (e: Exception) {
                message.value = "Error de conexión: ${e.localizedMessage}"
            }
        }
    }
}