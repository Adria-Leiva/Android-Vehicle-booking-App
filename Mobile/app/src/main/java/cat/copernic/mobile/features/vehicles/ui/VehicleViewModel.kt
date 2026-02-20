package cat.copernic.mobile.features.vehicles.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.vehicles.data.api.VehicleApi
import cat.copernic.mobile.features.vehicles.data.repository.VehicleRepository
import cat.copernic.mobile.model.Vehicle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * UI STATE FOR VEHICLE LIST SCREEN.
 * Represents the different states the screen can be in.
 */
data class VehicleListUiState(
    val isLoading: Boolean = false,
    val vehicles: List<Vehicle> = emptyList(),
    val vehicle: Vehicle? = null,
    val error: String? = null
)

/**
 * VIEWMODEL FOR VEHICLE SCREENS.
 * Manages UI state and handles data loading from repository.
 */
class VehicleViewModel : ViewModel() {

    // RETROFIT INSTANCE CREATION
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8080/") // Default emulator localhost
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // API AND REPOSITORY INITIALIZATION
    private val api = retrofit.create(VehicleApi::class.java)
    private val repository = VehicleRepository(api)

    // UI STATE
    private val _uiState = MutableStateFlow(VehicleListUiState(isLoading = true))
    val uiState: StateFlow<VehicleListUiState> = _uiState.asStateFlow()

    init {
        loadVehicles()
    }

    /**
     * LOADS ALL VEHICLES FROM REPOSITORY.
     * Updates UI state based on success or failure.
     */
    fun loadVehicles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val vehicles = repository.getVehicles()
                _uiState.update { it.copy(isLoading = false, vehicles = vehicles) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error occurred"
                    )
                }
            }
        }
    }

    /**
     * LOADS A SINGLE VEHICLE BY ID FROM REPOSITORY.
     * Updates UI state based on success or failure.
     *
     * @param matricula The vehicle license plate identifier
     */
    fun loadVehicleById(matricula: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, vehicle = null) }

            try {
                val vehicle = repository.getVehicleById(matricula)
                _uiState.update { it.copy(isLoading = false, vehicle = vehicle) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error occurred"
                    )
                }
            }
        }
    }
}