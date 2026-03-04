package cat.copernic.mobile.features.reservation.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cat.copernic.mobile.model.Reserva
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.reservation.data.ReservaRepository
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ReservaViewModel(private val repository: ReservaRepository = ReservaRepository()):ViewModel() {
    // Estado de la lista
    //var reservesList: List<Reserva> by mutableStateOf(listOf())
    var reservesList by mutableStateOf(listOf<ReservaUiState>())
    //var isLoading: Boolean by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    init {
        fetchReserves()
    }
    fun fetchReserves() {
        viewModelScope.launch {
            isLoading = true
            try {
                val rawReserves = repository.fetchMyReserves()

                reservesList = rawReserves.map{it.toUiState()}
            } catch (e: Exception) {
                println("DEBUGG_APP: Error making the connection: ${e.message}")
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    // Funció per fer el mapping de les reserves que venen del backend,
    // per adaptarles a les necessitats de la UI sense afegir logica a la UI
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private fun Reserva.toUiState(): ReservaUiState {
        val hoy = LocalDate.now()

        val dataIniciFormatejada = this.dataInici?.format(formatter) ?: "No date"
        val dataFiFormatejada = this.dataFi?.format(formatter) ?: "No date"


        return ReservaUiState(
            idReserva = "Reservation #${this.idReserva ?: "---"}",

            rangDates = "$dataIniciFormatejada ➔ $dataFiFormatejada",
            matricula = this.vehicle?.matricula,
            motor = "Motor: ${this.vehicle?.motor}",
            preuTotal = this.importTotal ?: BigDecimal.ZERO,
            deposit = this.fiancaPagada?.toLong() ?: 0L,
            //logica de mostrar el boto o no
            mostrarBotoAnular = this.dataInici?.isAfter(hoy) ?:false,
            dataInici = this.dataInici?: LocalDate.now() // La guardamos para poder ordenar la lista
        )
    }
}