package cat.copernic.mobile.model

open class Usuari(
    var email: String = "",
    var password: String = "",
    var rol: UserRole = UserRole.NONE
) {

    // Constructor secundario con email
    constructor(email: String) : this(email, "", UserRole.NONE)

    // Retorna roles del usuario como lista
    fun getAuthorities(): List<UserRole> {
        return listOf(rol)
    }

    fun getUsername(): String = email

    override fun toString(): String {
        return "Usuari(email=$email, password=$password, rol=$rol)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Usuari) return false
        return email == other.email
    }

    override fun hashCode(): Int {
        return email.hashCode()
    }
}