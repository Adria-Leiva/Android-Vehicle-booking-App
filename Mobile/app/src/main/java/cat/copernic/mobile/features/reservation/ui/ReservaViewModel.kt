package cat.copernic.mobile.features.reservation.ui

import android.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cat.copernic.mobile.model.Reserva
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.reservation.data.ReservaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReservaViewModel(private val repository: ReservaRepository):ViewModel() {
    // Estado de la lista
    //var reservesList: List<Reserva> by mutableStateOf(listOf())
    var reservesList by mutableStateOf(listOf<Reserva>())
    //var isLoading: Boolean by mutableStateOf(false)
    var isLoading by mutableStateOf(false)

    // 1. Declaramos la variable privada (con el guion bajo) que se puede modificar
    private val _reservationId = MutableStateFlow<Long?>(null)

    // 2. Exponemos una versión pública que solo se puede leer (sin el guion bajo)
    val reservationId: StateFlow<Long?> = _reservationId.asStateFlow()


    // Controlem l'estat del boto per tal d'evitar que un usuari
    //presioni el boto varies vegades provocant multiples reserves en
    //el mateix moment
    private val _carregantReserva = MutableStateFlow(false)
    val carregantReserva = _carregantReserva.asStateFlow()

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

    fun ferReserva(vehicleId: String){
        viewModelScope.launch {
            val resultado = repository.postReserva(vehicleId)

            if (resultado != null) {
                // ¡Éxito! El ID de Spring Boot ya está aquí
                _reservationId.value = resultado.idReserva
            } else {
                // Error: podrías disparar un estado de error para mostrar un Toast
            }
        }
    }
}