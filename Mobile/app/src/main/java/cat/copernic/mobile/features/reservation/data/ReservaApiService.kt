package cat.copernic.mobile.features.reservation.data

import cat.copernic.mobile.model.Reserva
import retrofit2.http.GET
import retrofit2.http.Path

interface ReservaApiService {
    //indicar el GET en la ruta endpoint del controller
    @GET("reserves/user/{email}")
    suspend fun getReservesByEmail(@Path("email") email: String): List<Reserva>

    @GET("reserves/all")
    suspend fun getReserves(): List<Reserva>
}