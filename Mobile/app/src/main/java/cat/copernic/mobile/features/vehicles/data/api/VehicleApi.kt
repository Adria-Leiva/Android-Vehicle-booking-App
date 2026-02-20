package cat.copernic.mobile.features.vehicles.data.api

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * RETROFIT API INTERFACE FOR VEHICLE ENDPOINTS.
 * Defines the network calls to the backend vehicle services.
 */
interface VehicleApi {

    // RETRIEVES ALL VEHICLES FROM THE BACKEND.
    @GET("vehicles")
    suspend fun getVehicles(): List<VehicleDto>

    // RETRIEVES A SINGLE VEHICLE BY ITS ID (MATRICULA).
    @GET("vehicles/{matricula}")
    suspend fun getVehicleById(@Path("matricula") matricula: String): VehicleDto
}