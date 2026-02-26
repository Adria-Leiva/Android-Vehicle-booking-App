package cat.copernic.mobile.features.vehicles.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.vehicles.data.api.VehicleApi
import cat.copernic.mobile.features.vehicles.data.repository.VehicleRepository
import cat.copernic.mobile.model.Vehicle
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate

/**
 * UI STATE FOR VEHICLE SCREENS.
 * Represents all possible states of the vehicle list/detail screens.
 *
 * @property isLoading Indicates if data is being fetched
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
 * Manages UI state, handles data loading from repository, and provides sorted vehicle lists.
 * Follows MVVM pattern by exposing StateFlows that screens can observe.
 * Uses coroutines for asynchronous operations.
 */
class VehicleViewModel : ViewModel() {

    // Retrofit instance for API communication
    // 10.0.2.2 is the special alias to localhost for Android emulator
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8080/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // API service and repository initialization
    private val api = retrofit.create(VehicleApi::class.java)
    private val repository = VehicleRepository(api)

    // UI State - private mutable for updates, public read-only for UI
    private val _uiState = MutableStateFlow(VehicleListUiState(isLoading = true))
    val uiState: StateFlow<VehicleListUiState> = _uiState.asStateFlow()

    // Sort order state - true = ascending, false = descending
    private val _sortAscending = MutableStateFlow(true)
    val sortAscending: StateFlow<Boolean> = _sortAscending.asStateFlow()

    // SORTED VEHICLES - Combines UI state and sort order
    // Automatically recalculates when either vehicles or sort order changes
    val sortedVehicles: StateFlow<List<Vehicle>> = combine(
        _uiState,
        _sortAscending
    ) { uiState, ascending ->
        // Sort vehicles by price according to current order
        if (ascending) {
            uiState.vehicles.sortedBy { it.preuHora }
        } else {
            uiState.vehicles.sortedByDescending { it.preuHora }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000), // Keeps flow active while observed
        initialValue = emptyList() // Empty list until data loads
    )

    // Initialize by loading vehicles when ViewModel is created
    init {
        loadVehicles()
    }

    /**
     * LOADS ALL VEHICLES FROM REPOSITORY.
     * Called during initialization and when user requests refresh.
     * Updates UI state throughout the loading process.
     */
    fun loadVehicles() {
        viewModelScope.launch {
            // Show loading indicator and clear previous errors
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Fetch vehicles from repository
                val vehicles = repository.getVehicles()
                // Update UI with retrieved vehicles
                _uiState.update { it.copy(isLoading = false, vehicles = vehicles) }
            } catch (e: Exception) {
                // Show error message if something went wrong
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
     * Used by the detail screen to display specific vehicle information.
     *
     * @param matricula The vehicle license plate identifier
     */
    fun loadVehicleById(matricula: String) {
        viewModelScope.launch {
            // Show loading indicator and clear previous vehicle data
            _uiState.update { it.copy(isLoading = true, error = null, vehicle = null) }
            try {
                // Fetch specific vehicle from repository
                val vehicle = repository.getVehicleById(matricula)
                // Update UI with retrieved vehicle
                _uiState.update { it.copy(isLoading = false, vehicle = vehicle) }
            } catch (e: Exception) {
                // Show error message if something went wrong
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
     * TOGGLES THE SORT ORDER BETWEEN ASCENDING AND DESCENDING.
     * Called when user clicks the sort button in the UI.
     * Triggers automatic recalculation of sortedVehicles.
     */
    fun toggleSortOrder() {
        _sortAscending.update { !it }
    }

    /**
     * LOADS AVAILABLE VEHICLES FOR A DATE RANGE.
     * Calls repository to get vehicles available between start and end dates.
     * Updates UI state based on success or failure.
     *
     * @param startDate Start of rental period
     * @param endDate End of rental period
     */
    fun loadAvailableVehicles(startDate: LocalDate, endDate: LocalDate) {
        // Launch coroutine in ViewModel scope
        viewModelScope.launch {
            // Show loading indicator and clear previous errors
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // Fetch available vehicles from repository for the date range
                val vehicles = repository.retrieveAvailableVehicles(startDate, endDate)

                // Update UI with retrieved vehicles
                _uiState.update { it.copy(isLoading = false, vehicles = vehicles) }
            }
            catch (e: Exception) {
                _uiState.update { // Show error message
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error loading available vehicles"
                    )
                }
            }
        }
    }
}