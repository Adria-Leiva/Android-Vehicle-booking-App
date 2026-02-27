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
     * Calls the API and converts DTOs to domain models.
     *
     * @return List of Vehicle domain models
     */
    suspend fun getVehicles(): List<Vehicle> {
        return api.getVehicles().map { it.toVehicle() }
    }

    /**
     * RETRIEVES A SINGLE VEHICLE BY ITS ID (MATRICULA).
     * Calls the API and converts DTO to domain model.
     *
     * @param matricula The vehicle license plate
     * @return Vehicle domain model
     */
    suspend fun getVehicleById(matricula: String): Vehicle {
        return api.getVehicleById(matricula).toVehicle()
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