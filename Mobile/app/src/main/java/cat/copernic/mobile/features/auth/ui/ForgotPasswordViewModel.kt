package cat.copernic.mobile.features.auth.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class ForgotPasswordViewModel : ViewModel() {
    var email: String = ""
    var message by mutableStateOf("") // <- state observable para Compose
        private set

    fun sendRecoveryEmail() {
        viewModelScope.launch {
            try {
                val client = OkHttpClient()
                val json = """{"email":"$email"}"""
                val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url("http://10.0.2.2:8080/auth/recover-password")
                    .post(body)
                    .build()

                withContext(Dispatchers.IO) {
                    client.newCall(request).execute().use { response ->
                        message = if (response.isSuccessful) {
                            response.body?.string() ?: "Respuesta vacía"
                        } else {
                            "Error HTTP: ${response.code} - ${response.message}"
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                message = "Excepción: ${e.localizedMessage ?: e.toString()}"
            }
        }
    }
}