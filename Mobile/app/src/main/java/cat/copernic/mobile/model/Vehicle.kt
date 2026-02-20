package cat.copernic.mobile.model

import java.math.BigDecimal

/**
 * VEHICLE ENTITY FOR THE DOMAIN LAYER.
 * This is a pure Kotlin data class that matches the backend Vehicle entity structure.
 *
 * @param matricula Unique vehicle license plate (acts as identifier)
 * @param tipusVehicle Type of vehicle (CAR? = null, MOTORCYCLE? = null, etc.) from backend enum
 * @param estatVehicle Current status (ACTIVE? = null, INACTIVE) from backend enum
 * @param motor Engine type or specifications
 * @param potencia Power output in CV (horsepower)
 * @param color Vehicle color
 * @param limitQuilometratge Maximum allowed kilometers per rental
 * @param preuHora Rental price per hour in euros
 * @param fiancaEstandard Standard deposit amount in euros
 * @param minDiesLloguer Minimum rental days allowed
 * @param maxDiesLloguer Maximum rental days allowed
 * @param comentarisPrivats Internal private comments (not shown to users)
 * @param rutaDocumentacioPrivada Path to private documentation files
 */
data class Vehicle(
    val matricula: String? = null,
    val tipusVehicle: TipusVehicle? = null,       // Will be converted from backend enum
    val estatVehicle: EstatVehicle? = null,       // Will be converted from backend enum
    val motor: String? = null,
    val potencia: String? = null,
    val color: String? = null,
    val limitQuilometratge: Int? = null,
    val preuHora: BigDecimal? = null,
    val fiancaEstandard: BigDecimal? = null,
    val minDiesLloguer: Int? = null,
    val maxDiesLloguer: Int? = null,
    val comentarisPrivats: String? = null,
    val rutaDocumentacioPrivada: String? = null
)

