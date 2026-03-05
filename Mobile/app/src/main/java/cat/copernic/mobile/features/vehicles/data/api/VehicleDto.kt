package cat.copernic.mobile.features.vehicles.data.api

import cat.copernic.mobile.model.EstatVehicle
import cat.copernic.mobile.model.TipusVehicle
import cat.copernic.mobile.model.Vehicle
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

/**
 * DATA TRANSFER OBJECT FOR VEHICLE.
 * Matches the JSON response from the backend /vehicles endpoint.
 * All field names must match the backend Vehicle entity exactly.
 */
data class VehicleDto(
    val matricula: String?,
    val nom: String?,
    val tipusVehicle: TipusVehicle?,       // backend enum converted to kotlin enum
    val estatVehicle: EstatVehicle?,       // backend enum converted to kotlin enum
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
    val rutaDocumentacioPrivada: String?,
    @SerializedName("foto") val foto: String?
) {
    /**
     * CONVERTS THIS DTO TO A DOMAIN MODEL VEHICLE.
     * Uses Elvis operator (?:) to provide default values for nullable fields.
     * This ensures the domain model always has non-null values.
     *
     * @return Vehicle domain model with default values for null fields
     */
    fun toVehicle(): Vehicle {
        return Vehicle(
            matricula = this.matricula ?: "",
            nom = this.nom ?: "",
            tipusVehicle = this.tipusVehicle ?: TipusVehicle.COTXE,
            estatVehicle = this.estatVehicle ?: EstatVehicle.ALTA,
            marca = this.marca ?: "",
            model = this.model ?: "",
            motor = this.motor ?: "",
            potencia = this.potencia ?: "",
            color = this.color ?: "",
            limitQuilometratge = this.limitQuilometratge ?: 0,
            preuHora = this.preuHora ?: BigDecimal.ZERO,
            fiancaEstandard = this.fiancaEstandard ?: BigDecimal.ZERO,
            minDiesLloguer = this.minDiesLloguer ?: 1,
            maxDiesLloguer = this.maxDiesLloguer ?: 30,
            comentarisPrivats = this.comentarisPrivats,
            rutaDocumentacioPrivada = this.rutaDocumentacioPrivada,
            foto = this.foto
        )
    }
}