package cat.copernic.mobile.features.reservation.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cat.copernic.mobile.model.Reserva
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.reservation.data.ReservaRepository
import kotlinx.coroutines.launch

class ReservaViewModel(private val repository: ReservaRepository):ViewModel() {

    var reservesList by mutableStateOf(listOf<Reserva>())

    var isLoading by mutableStateOf(false)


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
}