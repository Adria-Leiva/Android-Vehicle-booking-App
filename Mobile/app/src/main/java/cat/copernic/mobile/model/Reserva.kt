package cat.copernic.mobile.model

import java.time.LocalDate
import java.math.BigDecimal

// Asegúrate de que use paréntesis ( ) y no llaves { } para los campos
data class Reserva(
    val idReserva: Long? = null,
    val dataInici: LocalDate? = null,
    val dataFi: LocalDate? = null,
    val importTotal: BigDecimal? = null,
    val fiancaPagada: BigDecimal? = null,
    val vehicle: Vehicle? = null
)