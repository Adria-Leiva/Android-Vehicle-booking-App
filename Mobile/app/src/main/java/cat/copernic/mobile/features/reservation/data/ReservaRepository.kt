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
}