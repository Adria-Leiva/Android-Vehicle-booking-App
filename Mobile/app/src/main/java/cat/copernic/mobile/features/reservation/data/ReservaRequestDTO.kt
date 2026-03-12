package cat.copernic.mobile.features.reservation.data

data class ReservaRequestDTO(
    val emailClient: String,
    val matricula: String,
    val inici: String, // Format: "YYYY-MM-DD"
    val fi: String,    // Format: "YYYY-MM-DD"
    val userName: String
)
