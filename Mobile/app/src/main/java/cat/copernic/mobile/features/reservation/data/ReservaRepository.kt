package cat.copernic.mobile.features.reservation.data

import android.se.omapi.Session
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.core.session.UserSession
import cat.copernic.mobile.features.reservation.api.ReservaApiService
import cat.copernic.mobile.model.Reserva

class ReservaRepository(
    private val api: ReservaApiService,
    private val session: SessionManager
    ) {


    suspend fun fetchMyReserves(): List<Reserva> {

        val email = session.fetchEmail()

        return if (email != null) api.getReservesByEmail(email) else emptyList()
    }

    suspend fun fetchAllReserves(): List<Reserva>{
        return api.getReserves()
    }

    /**
     * Envía la reserva al backend y devuelve el objeto respuesta (con su ID)
     * o null si algo sale mal.
     */
    suspend fun postReserva(vehicleId: String): ReservaResponseDTO? {
        return try {
            // 1. Preparamos el cuerpo mínimo que espera tu backend
            val requestBody = mapOf("vehicleId" to vehicleId)

            val response = api.createReserva(requestBody)

            // 3. Verificamos si el servidor respondió con un 200-299 OK
            if (response.isSuccessful) {
                // Retrofit ya ha convertido el JSON en nuestro objeto ReservaResponse
                // que contiene el ID generado por la base de datos
                response.body()
            } else {
                // Aquí podrías loguear errores como response.errorBody()?.string()
                null
            }
        } catch (e: Exception) {
            // Maneja errores de conexión, timeouts o falta de internet
            e.printStackTrace()
            null
        }
    }
}