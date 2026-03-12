package cat.copernic.mobile.features.reservation.ui

import java.math.BigDecimal
import java.time.LocalDate


data class ReservaUiState(
    val idReserva: String,
    val rangDates: String,
    val matricula: String?,
    val motor: String,
    val preuTotal: BigDecimal,
    val deposit: Long,
    val mostrarBotoAnular: Boolean,
    val dataInici: LocalDate?
    )
