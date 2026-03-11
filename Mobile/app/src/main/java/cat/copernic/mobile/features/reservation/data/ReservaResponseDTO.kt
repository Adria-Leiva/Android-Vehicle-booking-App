package cat.copernic.mobile.features.reservation.data

import cat.copernic.mobile.model.Vehicle

data class ReservaResponseDTO(
    val idReserva: Long? = null,
    val dataInici: String? = null,
    val dataFi: String? = null,
    val importTotal: Double? = null,
    val fiancaPagada: Double? = null,
    val vehicle: Vehicle? = null
)
