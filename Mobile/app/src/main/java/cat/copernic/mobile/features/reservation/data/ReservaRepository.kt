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

    suspend fun postReserva(request: ReservaRequestDTO): ReservaResponseDTO? {
        return try {
            val response = api.createReserva(request)
            if (response.isSuccessful) {
                response.body()
            } else {
                println("ERROR API: ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            println("DEBUG_APP: Error de red: ${e.message}")
            null
        }
    }
}