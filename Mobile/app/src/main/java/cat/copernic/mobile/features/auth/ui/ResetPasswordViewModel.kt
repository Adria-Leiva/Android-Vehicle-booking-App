package cat.copernic.mobile.features.auth.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.features.auth.data.api.AuthApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResetPasswordViewModel(
    private val authApi: AuthApi = RetrofitInstance.authApi
) : ViewModel() {

    var message = mutableStateOf("")

    fun resetPassword(email: String, code: String, newPassword: String) {
        if (email.isBlank() || code.isBlank() || newPassword.isBlank()) {
            message.value = "Todos los campos son obligatorios"
            return
        }

        viewModelScope.launch {
            try {
                val body = mapOf(
                    "email" to email.trim(),
                    "code" to code.trim(),
                    "newPassword" to newPassword.trim()
                )

                val response = withContext(Dispatchers.IO) {
                    authApi.resetPassword(body)
                }

                message.value = if (response.isSuccessful) {
                    "Contraseña actualizada correctamente"
                } else {
                    response.errorBody()?.string() ?: "Error al cambiar contraseña"
                }

            } catch (e: Exception) {
                message.value = "Error de conexión: ${e.localizedMessage}"
            }
        }
    }
}