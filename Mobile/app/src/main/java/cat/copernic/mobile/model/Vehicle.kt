package cat.copernic.mobile.model



import java.math.BigDecimal

data class Vehicle(
    val matricula: String? = null,
    val estatVehicle: EstatVehicle? = null, // Asumo que tienes un enum o clase EstatVehicle
    val motor: String? = null,
    val potencia: String? = null,
    val color: String? = null,
    val limitQuilometratge: Int? = null,
    val preuHora: BigDecimal? = null,
    val fiancaEstandard: BigDecimal? = null,
    val minDiesLloguer: Int? = null,
    val maxDiesLloguer: Int? = null,
    val comentarisPrivats: String? = null,
    val rutaDocumentacioPrivada: String? = null,
    // Nota sobre las relaciones bidireccionales:
    // Es recomendable inicializar las listas vacías para evitar problemas de nulos
    val reservas: List<Reserva> = emptyList()
)
