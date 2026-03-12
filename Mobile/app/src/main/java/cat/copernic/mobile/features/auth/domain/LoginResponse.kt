package cat.copernic.mobile.features.auth.domain

/**
 * Representa la resposta enviada pel servidor després d'un inici de sessió correcte.
 *
 * Aquesta classe conté la informació necessària per gestionar la sessió de l'usuari
 * i determinar quines funcionalitats de l'aplicació de lloguer té permeses.
 *
 * @property token El testimoni d'autenticació
 * @property role El rol assignat a l'usuari
 */
data class LoginResponse(
    val token: String,
    val role: String
)