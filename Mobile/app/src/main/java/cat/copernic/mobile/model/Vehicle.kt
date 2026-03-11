package cat.copernic.mobile.model

import java.math.BigDecimal

/**
 * ENTITAT VEHICLE PER A LA CAPA DE DOMINI.
 * Aquesta és una classe de dades Kotlin pura que coincideix amb l'estructura de l'entitat Vehicle del backend.
 *
 * @param matricula Placa de matrícula única del vehicle
 * @param nom Nom del vehicle
 * @param tipusVehicle Tipus de vehicle de l'enumeració del backend
 * @param estatVehicle Estat actual de l'enumeració del backend
 * @param motor Tipus o especificacions del motor
 * @param potencia Potència en CV
 * @param color Color del vehicle
 * @param limitQuilometratge Quilometratge màxim permès per lloguer
 * @param preuHora Preu de lloguer per hora en euros
 * @param fiancaEstandard Import estàndard de la fiança en euros
 * @param minDiesLloguer Nombre mínim de dies de lloguer permès
 * @param maxDiesLloguer Nombre màxim de dies de lloguer permès
 * @param comentarisPrivats Comentaris privats interns
 * @param rutaDocumentacioPrivada Ruta cap als fitxers de documentació privada
 * @param foto cadena codificada de la foto del vehicle
 */
data class Vehicle(
    val matricula: String,
    val nom: String,
    val tipusVehicle: TipusVehicle = TipusVehicle.COTXE,
    val estatVehicle: EstatVehicle = EstatVehicle.ALTA,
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