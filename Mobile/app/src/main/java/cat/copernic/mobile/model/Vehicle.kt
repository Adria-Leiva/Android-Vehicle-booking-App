package cat.copernic.mobile.model

import java.math.BigDecimal

/**
 * VEHICLE ENTITY FOR THE DOMAIN LAYER.
 * This is a pure Kotlin data class that matches the backend Vehicle entity structure.
 *
 * @param matricula Unique vehicle license plate
 * @param nom Name of vehicle
 * @param tipusVehicle Type of vehicle from backend enum
 * @param estatVehicle Current status from backend enum
 * @param marca Vehicle brand
 * @param model Vehicle model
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
 * @param foto encoded string of the vehicle's photo
 */
data class Vehicle(
    val matricula: String,
    val nom: String,
    val tipusVehicle: TipusVehicle = TipusVehicle.COTXE,
    val estatVehicle: EstatVehicle = EstatVehicle.ALTA,
    val marca: String = "",
    val model: String = "",
    val motor: String = "",
    val potencia: String = "",
    val color: String = "",
    val limitQuilometratge: Int = 0,
    val preuHora: BigDecimal = BigDecimal.ZERO,
    val fiancaEstandard: BigDecimal = BigDecimal.ZERO,
    val minDiesLloguer: Int = 1,
    val maxDiesLloguer: Int = 30,
    val comentarisPrivats: String? = null,
    val rutaDocumentacioPrivada: String? = null,
    val foto : String? = null
)