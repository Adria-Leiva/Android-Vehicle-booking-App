package cat.copernic.mobile.features.reservation.data

import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.core.session.UserSession
import cat.copernic.mobile.model.Reserva

class ReservaRepository {
    private val api = RetrofitInstance.reservaService

    suspend fun fetchMyReserves(): List<Reserva> {
        val email = UserSession.email
        return if (email != null) api.getReservesByEmail(email) else emptyList()
    }

    suspend fun fetchAllReserves(): List<Reserva>{
        return api.getReserves()
    }
}