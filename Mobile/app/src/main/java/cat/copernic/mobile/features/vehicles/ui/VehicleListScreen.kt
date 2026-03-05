package cat.copernic.mobile.features.vehicles.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.mobile.core.components.DateRangeSelector
import cat.copernic.mobile.core.components.VehicleCard
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * VEHICLE LIST SCREEN
 * Displays a list of vehicles from the ViewModel.
 * Handles loading, error, and success UI states.
 * Allows sorting vehicles by price and filtering by date range.
 *
 * @param onVehicleClick Called when a vehicle is clicked.
 * @param onBackPressed Called when back button is pressed.
 * @param modifier UI modifier.
 * @param viewModel Provides UI state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleListScreen(
    onVehicleClick: (String) -> Unit,
    /*onBackPressed: () -> Unit,*/
    modifier: Modifier = Modifier,
    viewModel: VehicleViewModel = viewModel()
) {
    // Collect UI state from ViewModel (loading, vehicles, error)
    val uiState by viewModel.uiState.collectAsState()

    // Collect sort order state (true = ascending, false = descending)
    val isAscending by viewModel.sortAscending.collectAsState()

    // Collect pre-sorted vehicles list from ViewModel
    val sortedVehicles by viewModel.sortedVehicles.collectAsState()

    // Date range state for availability filtering
    var startDate by remember { mutableStateOf(LocalDate.now()) }  // Default start date is today
    var endDate by remember { mutableStateOf(LocalDate.now().plusDays(3)) }  // Default end date is today+3

    // Date constraints
    val minDate = LocalDate.now()                  // Cannot select past dates
    val maxDate = LocalDate.now().plusMonths(1)    // Max 1 month in advance

    // Date formatter for display (dd/MM/yyyy format)
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    // Load available vehicles when dates change
    // This effect runs whenever startDate or endDate changes
    LaunchedEffect(startDate, endDate) {
        viewModel.loadAvailableVehicles(startDate, endDate)
    }

    // Main scaffold with top app bar
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vehicles", fontWeight = FontWeight.SemiBold) },

                // Back button navigation
                /*navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },*/

                // Sort button in top bar
                actions = {
                    AssistChip(
                        onClick = { viewModel.toggleSortOrder() },  // Toggle sort order when clicked
                        label = { Text(if (isAscending) "Price ↑" else "Price ↓") },  // Show current sort direction
                        leadingIcon = {
                            Icon(
                                Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sort vehicles"
                            )
                        }
                    )
                }
            )
        }
    ) { paddingValues ->
        // Main content column with proper padding from top bar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Date range selector component
            DateRangeSelector(
                startDate = startDate,
                endDate = endDate,
                onStartDateChange = { startDate = it },  // Update start date when changed
                onEndDateChange = { endDate = it },      // Update end date when changed
                dateFormatter = dateFormatter,
                minDate = minDate,                        // Pass min date constraint
                maxDate = maxDate,                        // Pass max date constraint
                modifier = Modifier.padding(16.dp)        // Add padding around the selector
            )

            // Handle different UI states
            when {
                // Loading state - show circular progress indicator
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),  // Take remaining space
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                // Error state - show error message with retry button
                uiState.error != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Error icon
                            Icon(
                                Icons.Default.Error,
                                contentDescription = "Error icon",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Error loading vehicles", color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))

                            // Retry button
                            Button(onClick = {
                                viewModel.loadAvailableVehicles(startDate, endDate)  // Retry with current dates
                            }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Retry")
                                Spacer(Modifier.width(8.dp))
                                Text("Retry")
                            }
                        }
                    }
                }

                // Empty state - no vehicles available for selected dates
                sortedVehicles.isEmpty() && !uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Calendar icon indicating no availability
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = "No vehicles",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "No vehicles available for selected dates",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Show the selected date range
                            Text(
                                text = "${startDate.format(dateFormatter)} - ${
                                    endDate.format(dateFormatter)
                                }",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Success state - display vehicle list
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)  // Take remaining space
                            .padding(horizontal = 16.dp),  // Horizontal padding only
                        contentPadding = PaddingValues(vertical = 16.dp),  // Vertical padding for content
                        verticalArrangement = Arrangement.spacedBy(16.dp)  // Space between cards
                    ) {
                        // Display each vehicle as a card
                        items(sortedVehicles) { vehicle ->
                            VehicleCard(
                                vehicle = vehicle,
                                onClick = { onVehicleClick(vehicle.matricula) }  // Navigate to details
                            )
                        }
                    }
                }
            }
        }
    }
}