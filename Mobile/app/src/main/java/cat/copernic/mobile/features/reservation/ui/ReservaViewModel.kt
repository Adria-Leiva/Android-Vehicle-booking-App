package cat.copernic.mobile.features.reservation.ui

import android.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cat.copernic.mobile.model.Reserva
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.reservation.data.ReservaRepository
import cat.copernic.mobile.features.reservation.data.ReservaRequestDTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * VIEWMODEL PER A LA GESTIÓ DE RESERVES.
 * S'encarrega d'obtenir les dades del repositori i gestionar la lògica de cancel·lació.
 */
class ReservaViewModel(private val repository: ReservaRepository): ViewModel() {

    // Llista de reserves que es mostrarà a la UI
    var reservesList by mutableStateOf(listOf<Reserva>())

    // Estat de càrrega per mostrar un indicador mentre es fan les peticions a l'API
    var isLoading by mutableStateOf(false)

    var reservationId by mutableStateOf<Long?>(null)
        private set

    // Estats pel diàleg de cancel·lació
    var showCancelDialog by mutableStateOf(false)

    // Missatge de cancel·lació (reembors, error, etc.)
    var cancelMessage by mutableStateOf<String?>(null)

    init {
        fetchReservesByEmail()
    }

    /**
     * OBTÉ LES RESERVES DE L'USUARI ACTUAL.
     */
    fun fetchReservesByEmail() {
        viewModelScope.launch {
            isLoading = true
            try {
                reservesList = repository.fetchMyReserves()
            } catch (e: Exception) {
                println("DEBUGG_APP: Error making the connection: ${e.message}")
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * NETEJA LES DADES DEL VIEWMODEL.
     */
    fun clearData() {
        reservesList = emptyList()
        isLoading = false
    }

    // ---------------------------- FUNCIONS SIMPLES PER CANCEL·LAR ----------------------------
    /**
     * MOSTRA EL DIÀLEG DE CONFIRMACIÓ.
     */
    fun showCancelDialog() {
        showCancelDialog = true
    }

    /**
     * AMAGA EL DIÀLEG DE CONFIRMACIÓ.
     */
    fun hideCancelDialog() {
        showCancelDialog = false
    }

    /**
     * CANCEL·LA UNA RESERVA.
     * Comprova si es pot cancel·lar segons la data i calcula el reembors si escau.
     *
     * @param reserva La reserva a cancel·lar.
     */
    fun cancelReservation(
        reserva: Reserva,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            hideCancelDialog()

            try {
                // Comprovar dates per determinar si es pot cancel·lar i el reembors
                val avui = LocalDate.now()
                val dataInici = LocalDate.parse(reserva.dataInici)
                val dataFi = LocalDate.parse(reserva.dataFi)

                when {
                    // Si la reserva ja ha finalitzat, no es pot cancel·lar
                    avui.isAfter(dataFi) -> {
                        cancelMessage = "Cannot cancel a completed reservation"
                    }

                    // Si la reserva ja ha començat, no es pot cancel·lar
                    avui in dataInici..dataFi -> {
                        cancelMessage = "Cannot cancel a reservation that has already been started"
                    }

                    // Cancel·lació fora de termini (més de 7 dies abans de l'inici)
                    else -> {
                        // Calcular dies de diferència
                        val dies = ChronoUnit.DAYS.between(avui, dataInici)

                        val result = repository.deleteReserva(reserva.idReserva!!)

                        if (result.isSuccess) {
                            cancelMessage = if (dies >= 7) {
                                // Si es cancel·la amb més de 7 dies d'antelació, es reemborsa el total
                                "Booking cancelled. You will be refunded ${reserva.importTotal}€"
                            } else {
                                // Si es cancel·la amb menys de 7 dies d'antelació, no hi ha reembors
                                "Reservation cancelled without refund (out of time)"
                            }
                            reservesList = reservesList.filter { it.idReserva != reserva.idReserva }
                            // Refrescar llista
                            fetchReservesByEmail()

                            delay(1000)

                            // Tornar a la pantalla anterior
                            onSuccess()
                        }
                        else {
                            // Si hi ha un error en la cancel·lació, mostrar el missatge d'error
                            cancelMessage = "Error canceling: ${result.exceptionOrNull()?.message}"
                        }
                    }
                }
            } catch (e: Exception) {
                cancelMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * NETEJA EL MISSATGE DE CANCEL·LACIÓ.
     */
    fun clearMessage() {
        cancelMessage = null
    }

    fun ferReserva(
        matricula: String,
        emailClient: String,
        userName: String,
        dataInici: LocalDate,
        dataFi: LocalDate
    ) {
        viewModelScope.launch {
            isLoading = true
            try {
                val request = ReservaRequestDTO(
                    emailClient = emailClient,
                    matricula = matricula,
                    inici = dataInici.toString(), // Convierte a "YYYY-MM-DD"
                    fi = dataFi.toString(),       // Convierte a "YYYY-MM-DD"
                    userName = userName
                )

                val resultat = repository.postReserva(request)

                if (resultat != null && resultat.idReserva != null) {
                    reservationId = resultat.idReserva
                } else {
                    // Aquí podrías gestionar un mensaje de error para la UI
                    println("DEBUG_APP: La respuesta del servidor fue nula o sin ID")
                }
            } catch (e: Exception) {
                println("Error en ViewModelReserva ferReserva(): ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    // Función necesaria para "cerrar" el diálogo de éxito
    fun resetReservaId() {
        reservationId = null
    }
}