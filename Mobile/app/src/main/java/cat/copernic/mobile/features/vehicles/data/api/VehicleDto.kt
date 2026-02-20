package cat.copernic.mobile.features.vehicles.data.api

import cat.copernic.mobile.model.EstatVehicle
import cat.copernic.mobile.model.TipusVehicle
import cat.copernic.mobile.model.Vehicle
import java.math.BigDecimal

/**
 * DATA TRANSFER OBJECT FOR VEHICLE.
 * Matches the JSON response from the backend /vehicles endpoint.
 * All field names must match the backend Vehicle entity exactly.
 */
data class VehicleDto(
    val matricula: String?,
    val tipusVehicle: TipusVehicle?,       // Will be converted from backend enum
    val estatVehicle: EstatVehicle?,       // Will be converted from backend enum
    val marca: String?,
    val model: String?,
    val motor: String?,
    val potencia: String?,
    val color: String?,
    val limitQuilometratge: Int?,
    val preuHora: BigDecimal?,
    val fiancaEstandard: BigDecimal?,
    val minDiesLloguer: Int?,
    val maxDiesLloguer: Int?,
    val comentarisPrivats: String?,
    val rutaDocumentacioPrivada: String?
) {
    /**
     * CONVERTS THIS DTO TO A DOMAIN MODEL VEHICLE.
     * Used to transform API response data into the pure domain model.
     *
     * @return Vehicle domain model with the same data
     */
    fun toVehicle(): Vehicle {
        return Vehicle(
            matricula = this.matricula,
            tipusVehicle = this.tipusVehicle,
            estatVehicle = this.estatVehicle,
            marca = this.marca,
            model = this.model,
            motor = this.motor,
            potencia = this.potencia,
            color = this.color,
            limitQuilometratge = this.limitQuilometratge,
            preuHora = this.preuHora,
            fiancaEstandard = this.fiancaEstandard,
            minDiesLloguer = this.minDiesLloguer,
            maxDiesLloguer = this.maxDiesLloguer,
            comentarisPrivats = this.comentarisPrivats,
            rutaDocumentacioPrivada = this.rutaDocumentacioPrivada
        )
    }
}