package cat.copernic.mobile.features.reservation.data

import cat.copernic.mobile.model.Reserva
import retrofit2.http.GET

interface ReservaApiService {
    //indicar el GET en la ruta endpoint del controller
    @GET("reserves/all")
    suspend fun getReserves(): List<Reserva>
}