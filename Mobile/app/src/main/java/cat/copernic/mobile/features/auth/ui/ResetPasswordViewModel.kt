package cat.copernic.mobile.features.auth.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.features.auth.data.api.AuthApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel encarregat de gestionar la lògica per restablir la contrasenya de l'usuari.
 *
 * Aquesta classe rep el codi de verificació enviat per correu electrònic i la nova
 * contrasenya, comunicant-se amb l'API per consolidar el canvi. Utilitza un sistema
 * de claus de missatge per permetre que la capa de presentació (UI) gestioni les traduccions.
 *
 * @property authApi Instància de l'API d'autenticació per realitzar la crida de restabliment.
 */
class ResetPasswordViewModel(
    private val authApi: AuthApi = RetrofitInstance.authApi
) : ViewModel() {

    /**
     * Estat reactiu que conté la clau del missatge de resultat o error.
     * Valors possibles: "FIELDS_EMPTY", "SUCCESS", "ERROR_CONNECTION", o errors enviats pel servidor.
     */
    var message = mutableStateOf("")

    /**
     * Executa el procés de canvi de contrasenya al servidor.
     *
     * Realitza una validació bàsica de camps buits abans d'iniciar la petició de xarxa
     * en un fil secundari ([Dispatchers.IO]).
     *
     * @param email Correu electrònic de l'usuari que vol recuperar el compte.
     * @param code Codi de recuperació rebut prèviament per l'usuari.
     * @param newPassword La nova contrasenya que l'usuari vol establir.
     */
    fun resetPassword(email: String, code: String, newPassword: String) {
        // Validació prèvia per evitar peticions innecessàries
        if (email.isBlank() || code.isBlank() || newPassword.isBlank()) {
            message.value = "FIELDS_EMPTY"
            return
        }

        viewModelScope.launch {
            try {
                val body = mapOf(
                    "email" to email.trim(),
                    "code" to code.trim(),
                    "newPassword" to newPassword.trim()
                )

                // Execució de la crida a l'API en el context d'E/S (IO)
                val response = withContext(Dispatchers.IO) {
                    authApi.resetPassword(body)
                }

                if (response.isSuccessful) {
                    message.value = "SUCCESS"
                } else {
                    // Si el servidor retorna un error específic, el capturem; si no, usem una clau genèrica.
                    message.value = response.errorBody()?.string() ?: "ERROR_UPDATE"
                }

            } catch (_: Exception) {
                // Captura d'errors de xarxa o de temps d'espera (timeout)
                message.value = "ERROR_CONNECTION"
            }
        }
    }
}