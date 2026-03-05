package cat.copernic.mobile.features.reservation.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cat.copernic.mobile.model.Reserva
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.reservation.data.ReservaRepository
import kotlinx.coroutines.launch

class ReservaViewModel(private val repository: ReservaRepository = ReservaRepository()):ViewModel() {
    // Estado de la lista
    //var reservesList: List<Reserva> by mutableStateOf(listOf())
    var reservesList by mutableStateOf(listOf<Reserva>())
    //var isLoading: Boolean by mutableStateOf(false)
    var isLoading by mutableStateOf(false)

    /*val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // Esto muestra TODO el JSON en consola
    }
    val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()*/
    init {
        fetchReserves()
    }
    fun fetchReserves() {
        viewModelScope.launch {
            isLoading = true
            try {
                //reservesList = repository.fetchMyReserves()
                reservesList = repository.fetchAllReserves()
            } catch (e: Exception) {
                println("DEBUGG_APP: Error making the connection: ${e.message}")
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
}