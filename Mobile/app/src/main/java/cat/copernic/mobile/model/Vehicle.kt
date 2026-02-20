package cat.copernic.mobile.model

import java.math.BigDecimal

/**
 * VEHICLE ENTITY FOR THE DOMAIN LAYER.
 * This is a pure Kotlin data class that matches the backend Vehicle entity structure.
 *
 * @param matricula Unique vehicle license plate
 * @param tipusVehicle Type of vehicle from backend enum
 * @param estatVehicle Current status from backend enum
 * @param motor Engine type or specifications
 * @param potencia Power output in CV
 * @param color Vehicle color
 * @param limitQuilometratge Maximum allowed kilometers per rental
 * @param preuHora Rental price per hour in euros
 * @param fiancaEstandard Standard deposit amount in euros
 * @param minDiesLloguer Minimum rental days allowed
 * @param maxDiesLloguer Maximum rental days allowed
 * @param comentarisPrivats Internal private comments
 * @param rutaDocumentacioPrivada Path to private documentation files
 */
data class Vehicle(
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
)

