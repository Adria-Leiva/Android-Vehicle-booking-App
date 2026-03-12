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

    // Eliminar una reserva
    suspend fun deleteReserva(idReserva: Long): Result<Unit> {
        return try {
            val email = session.fetchEmail() ?: throw Exception("User not logged in")
            val response = api.deleteReserva(idReserva, email)

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al eliminar: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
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