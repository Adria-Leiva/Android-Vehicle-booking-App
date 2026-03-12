package cat.copernic.mobile.features.vehicles.data.repository

import cat.copernic.mobile.features.vehicles.data.api.VehicleApi
import cat.copernic.mobile.model.Vehicle
import java.time.LocalDate

/**
 * REPOSITORY FOR VEHICLE DATA OPERATIONS.
 * This class provides vehicle data to the ViewModel by calling the API.
 */
class VehicleRepository(private val api: VehicleApi) {

    /**
     * RETRIEVES ALL VEHICLES FROM THE BACKEND.
     * Makes an API call to fetch all vehicles and converts each DTO to a domain model.
     *
     * @return List of Vehicle domain models containing all vehicle data
     */
    suspend fun getVehicles(): List<Vehicle> {
        val dtos = api.getVehicles()

        return dtos.map {
            it.toVehicle()
        }
    }

    /**
     * RETRIEVES A SINGLE VEHICLE BY ITS IDENTIFIER (MATRICULA).
     * Makes an API call to fetch a specific vehicle and converts the DTO to a domain model.
     *
     * @param matricula The vehicle's license plate number used as unique identifier
     * @return Vehicle domain model containing the vehicle's detailed information
     */
    suspend fun getVehicleById(matricula: String): Vehicle {
        val dto = api.getVehicleById(matricula)
        return dto.toVehicle()
    }

    /**
     * RETRIEVES AVAILABLE VEHICLES FOR A DATE RANGE.
     * Calls API to get vehicles not reserved between start and end dates.
     *
     * @param startDate Start of rental period
     * @param endDate End of rental period
     * @return List of available vehicles
     */
    suspend fun retrieveAvailableVehicles(startDate: LocalDate, endDate: LocalDate): List<Vehicle> {
        // Convert LocalDate to String (ISO format: YYYY-MM-DD)
        val startStr = startDate.toString()  // "2024-03-25"
        val endStr = endDate.toString()      // "2024-03-28"

        // API call
        val response = api.retrieveAvailableVehicles(startStr, endStr)

        // Convert DTOs to Model and return
        return response.map { it.toVehicle() }
    }
}