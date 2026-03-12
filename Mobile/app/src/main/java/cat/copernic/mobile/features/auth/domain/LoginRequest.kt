package cat.copernic.mobile.features.auth.domain

/**
 * Representa la petició de dades necessària per a realitzar l'inici de sessió (login).
 *
 * Aquesta classe s'utilitza per encapsular les credencials del client abans d'enviar-les
 * al servidor a través de l'API d'autenticació.
 *
 * @property email Correu electrònic de l'usuari/client registrat al sistema.
 * @property password Contrasenya associada al compte per verificar la identitat.
 */
data class LoginRequest(
    val email: String,
    val password: String
)