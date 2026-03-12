package cat.copernic.mobile.model

/**
 * ENTITAT DE RESERVA
 * Representa una reserva realitzada per un usuari, amb les seves dates, import i vehicle associat.
 *
 * @param idReserva Identificador únic de la reserva
 * @param dataInici Data d'inici de la reserva
 * @param dataFi Data de fi de la reserva
 * @param importTotal Import total de la reserva
 * @param fiancaPagada Import de la fianca pagada
 * @param vehicle Vehicle associat a la reserva
 */
data class Reserva(
    val idReserva: Long? = null,
    val dataInici: String? = null,
    val dataFi: String? = null,
    val importTotal: Double? = null,
    val fiancaPagada: Double? = null,
    val vehicle: Vehicle? = null
)