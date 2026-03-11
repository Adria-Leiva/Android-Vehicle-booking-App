package cat.copernic.mobile.features.reservation.api

import retrofit2.Response
import cat.copernic.mobile.model.Reserva
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Body

interface ReservaApiService {
    // Obtenir les reserves d'un usuari per email
    @GET("api/reserves/user/{email}")
    suspend fun getReservesByEmail(@Path("email") email: String): List<Reserva>

    // Obtenir totes les reserves
    @GET("api/reserves/all")
    suspend fun getReserves(): List<Reserva>

    // Actualitzar una reserva
    @PUT("api/reserves/{id}")
    suspend fun updateReserva(@Path("id") idReserva: Long, @Body reserva: Reserva): Reserva

    // Eliminar una reserva
    @DELETE("api/reserves/{id}")
    suspend fun deleteReserva(@Path("id") idReserva: Long): Response<Unit>
}