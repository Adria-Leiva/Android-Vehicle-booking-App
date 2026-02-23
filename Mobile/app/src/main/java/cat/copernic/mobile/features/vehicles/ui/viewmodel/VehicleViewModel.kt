package cat.copernic.mobile.features.vehicles.ui.viewmodel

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
 * UI STATE FOR VEHICLE SCREENS.
 * Represents the different states that vehicle screens can be in.
 * Used by both list and detail screens to manage UI presentation.
 *
 * @property isLoading Indicates if data is currently being loaded
 * @property vehicles List of vehicles for the list screen
 * @property vehicle Single vehicle for the detail screen
 * @property error Error message if something went wrong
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
 * Follows MVVM pattern by exposing state flows that screens can observe.
 * Handles asynchronous operations using coroutines.
 */
class VehicleViewModel : ViewModel() {

    //En un futur es canviarà per l'import de la classe corresponent.
    // retrofit instance to communicate with the backend api
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8080/") // 10.0.2.2 is the emulator's localhost address
        .addConverterFactory(GsonConverterFactory.create()) // converts json to kotlin objects
        .build()
    private val api = retrofit.create(VehicleApi::class.java)
    private val repository = VehicleRepository(api)
    private val _uiState = MutableStateFlow(VehicleListUiState(isLoading = true))
    val uiState: StateFlow<VehicleListUiState> = _uiState.asStateFlow()

    // loads vehicles as soon as the viewmodel is created
    init {
        loadVehicles()
    }

    /**
     * LOADS ALL VEHICLES FROM REPOSITORY.
     * This function is called during initialization and when user requests refresh.
     *
     * Updates UI state throughout the loading process:
     * - Sets loading state to true before network call
     * - On success: updates vehicles list and sets loading to false
     * - On failure: sets error message and sets loading to false
     *
     * Uses viewModelScope to ensure coroutine is cancelled when ViewModel is destroyed.
     */
    fun loadVehicles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val vehicles = repository.getVehicles() // fetch vehicles from the repository
                _uiState.update { it.copy(isLoading = false, vehicles = vehicles) } // update ui with the retrieved vehicles
            }
            catch (e: Exception) {
                _uiState.update { // show error message if something went wrong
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
            // show loading indicator and clear previous vehicle data
            _uiState.update { it.copy(isLoading = true, error = null, vehicle = null) }

            try { // fetch specific vehicle from the repository
                val vehicle = repository.getVehicleById(matricula)
                _uiState.update { it.copy(isLoading = false, vehicle = vehicle) } // update ui with the retrieved vehicle
            }
            catch (e: Exception) {
                _uiState.update { // show error message if something went wrong
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error occurred"
                    )
                }
            }
        }
    }
}