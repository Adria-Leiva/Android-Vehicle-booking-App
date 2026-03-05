package cat.copernic.mobile.model

import java.time.LocalDate
import java.math.BigDecimal

// Asegúrate de que use paréntesis ( ) y no llaves { } para los campos
data class Reserva(
    val idReserva: Long? = null,
    val dataInici: String? = null,
    val dataFi: String? = null,
    val importTotal: Double? = null,
    val fiancaPagada: Double? = null,
    val vehicle: Vehicle? = null
)