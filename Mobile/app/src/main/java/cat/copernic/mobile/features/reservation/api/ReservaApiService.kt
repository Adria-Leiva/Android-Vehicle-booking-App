package cat.copernic.mobile.features.reservation.api

import cat.copernic.mobile.model.Reserva
import retrofit2.http.GET
import retrofit2.http.Path

interface ReservaApiService {
    //indicar el GET en la ruta endpoint del controller
    @GET("api/reserves/user/{email}")
    suspend fun getReservesByEmail(@Path("email") email: String): List<Reserva>

    @GET("api/reserves/all")
    suspend fun getReserves(): List<Reserva>
}