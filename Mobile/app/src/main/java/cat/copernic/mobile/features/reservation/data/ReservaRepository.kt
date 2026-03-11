package cat.copernic.mobile.features.reservation.data

import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.reservation.api.ReservaApiService
import cat.copernic.mobile.model.Reserva

class ReservaRepository(
    private val api: ReservaApiService,
    private val session: SessionManager
) {
    // Obtenir les reserves d'un usuari per email
    suspend fun fetchMyReserves(): List<Reserva> {
        val email = session.fetchEmail()
        return if (email != null) api.getReservesByEmail(email) else emptyList()
    }

    // Obtenir totes les reserves
    suspend fun fetchAllReserves(): List<Reserva>{
        return api.getReserves()
    }

    // Actualitzar una reserva
    suspend fun updateReserva(reserva: Reserva): Result<Reserva> {
        return try {
            val updated = api.updateReserva(reserva.idReserva!!, reserva)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Eliminar una reserva
    suspend fun deleteReserva(idReserva: Long): Result<Unit> {
        return try {
            api.deleteReserva(idReserva)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}