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
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReservaViewModel(private val repository: ReservaRepository):ViewModel() {

    var reservesList by mutableStateOf(listOf<Reserva>())

    var isLoading by mutableStateOf(false)

    var reservationId by mutableStateOf<Long?>(null)
        private set


    init {
        fetchReservesByEmail()
    }
    fun fetchReserves() {
        viewModelScope.launch {
            isLoading = true
            try {
                reservesList = repository.fetchAllReserves()
                //reservesList = repository.fetchMyReserves()
            } catch (e: Exception) {
                println("DEBUGG_APP: Error making the connection: ${e.message}")
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
    fun fetchReservesByEmail() {
        viewModelScope.launch {
            isLoading = true
            try {
                //reservesList = repository.fetchAllReserves()
                reservesList = repository.fetchMyReserves()
            } catch (e: Exception) {
                println("DEBUGG_APP: Error making the connection: ${e.message}")
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun clearData() {
        reservesList = emptyList()
        isLoading = false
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