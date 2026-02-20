package cat.copernic.mobile.model

data class Client(
    var dni: String = "",
    var adreca: String = "",
    var carnetConduir: String = "",
    var numeroTargetaCredit: String = "",
    var reservas: MutableList<Reserva> = mutableListOf()
) : Usuari() {

    // equals y hashCode ya están gestionados automáticamente por 'data class' con 'dni'
    // Si quieres que solo 'dni' determine la igualdad, podemos sobreescribirlo:

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Client) return false
        return dni == other.dni
    }

    override fun hashCode(): Int = dni.hashCode()

    override fun toString(): String {
        return "Client(dni=$dni, adreca=$adreca, carnetConduir=$carnetConduir, " +
                "numeroTargetaCredit=$numeroTargetaCredit, reservas=$reservas)"
    }
}