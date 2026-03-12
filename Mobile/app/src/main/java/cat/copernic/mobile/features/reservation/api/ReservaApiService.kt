package cat.copernic.mobile.features.reservation.api

import cat.copernic.mobile.features.reservation.data.ReservaRequestDTO
import cat.copernic.mobile.features.reservation.data.ReservaResponseDTO
import cat.copernic.mobile.model.Reserva
import retrofit2.Response

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.POST
import retrofit2.http.Path


interface ReservaApiService {
    //indicar el GET en la ruta endpoint del controller
    @GET("api/reserves/user/{email}")
    suspend fun getReservesByEmail(@Path("email") email: String): List<Reserva>

    @GET("api/reserves/all")
    suspend fun getReserves(): List<Reserva>

    @POST("api/reserves/ferReserva")
    suspend fun createReserva(
        @Body request: ReservaRequestDTO
    ): Response<ReservaResponseDTO>
}