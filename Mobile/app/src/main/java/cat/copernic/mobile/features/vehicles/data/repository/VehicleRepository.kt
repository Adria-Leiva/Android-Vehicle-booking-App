package cat.copernic.mobile.features.vehicles.data.repository

import cat.copernic.mobile.features.vehicles.data.api.VehicleApi
import cat.copernic.mobile.model.Vehicle
    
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
}