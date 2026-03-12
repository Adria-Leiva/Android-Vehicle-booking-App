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
 * ViewModel encarregat de gestionar la lògica de la pantalla de recuperació de contrasenya.
 *
 * Aquesta classe connecta la interfície d'usuari amb l'API d'autenticació per sol·licitar
 * l'enviament de correus de recuperació. Gestiona l'estat dels missatges de retorn
 * utilitzant claus constants per facilitar la traducció dinàmica a la UI.
 *
 * @property authApi Instància de l'API d'autenticació (per defecte utilitza [RetrofitInstance.authApi]).
 */
class ForgotPasswordViewModel(
    private val authApi: AuthApi = RetrofitInstance.authApi
) : ViewModel() {

    /**
     * Emmagatzema el correu electrònic introduït per l'usuari a la pantalla.
     */
    var email: String = ""

    /**
     * Estat reactiu que conté el missatge de retorn o la clau d'error per mostrar a la UI.
     * Els valors possibles inclouen: "ERROR_EMAIL_EMPTY", "SUCCESS_SENT", "ERROR_SENDING", "ERROR_CONNECTION".
     */
    var message = mutableStateOf("")

    /**
     * Executa la petició per enviar un correu de recuperació al compte especificat.
     *
     * El mètode realitza les següents operacions:
     * 1. Valida que el camp de correu no estigui buit.
     * 2. Llança una corrutina al fil de IO per no bloquejar la interfície.
     * 3. Gestiona la resposta del servidor o captura excepcions de xarxa.
     */
    fun sendRecoveryEmail() {
        if (email.isBlank()) {
            message.value = "ERROR_EMAIL_EMPTY"
            return
        }

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    authApi.recoverPassword(mapOf("email" to email.trim()))
                }

                message.value = if (response.isSuccessful) {
                    "SUCCESS_SENT"
                } else {
                    // Captura el missatge d'error del backend o assigna una clau genèrica
                    response.errorBody()?.string() ?: "ERROR_SENDING"
                }

            } catch (_: Exception) {
                // Captura errors de connexió (ex: falta d'internet o servidor caigut)
                message.value = "ERROR_CONNECTION"
            }
        }
    }
}