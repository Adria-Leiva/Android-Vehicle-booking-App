package cat.copernic.mobile.features.reservation.api

import retrofit2.Response
import cat.copernic.mobile.features.reservation.data.ReservaRequestDTO
import cat.copernic.mobile.features.reservation.data.ReservaResponseDTO
import cat.copernic.mobile.model.Reserva
import retrofit2.Response

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.DELETE
import retrofit2.http.POST

import retrofit2.http.Path
import retrofit2.http.Query


interface ReservaApiService {
    // Obtenir les reserves d'un usuari per email
    @GET("api/reserves/user/{email}")
    suspend fun getReservesByEmail(@Path("email") email: String): List<Reserva>

    // Obtenir totes les reserves
    @GET("api/reserves/all")
    suspend fun getReserves(): List<Reserva>

    // Eliminar una reserva
    @DELETE("api/reserves/{id}")
    suspend fun deleteReserva(
        @Path("id") idReserva: Long,
        @Query("userName") email: String
    ): Response<Unit>
    @POST("api/reserves/ferReserva")
    suspend fun createReserva(
        @Body request: ReservaRequestDTO
    ): Response<ReservaResponseDTO>
}