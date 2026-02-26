package cat.copernic.mobile.features.vehicles.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.mobile.R
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.model.Vehicle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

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
    onBackPressed: () -> Unit,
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
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },

                // Sort button in top bar
                actions = {
                    AssistChip(
                        onClick = { viewModel.toggleSortOrder() },  // Toggle sort order when clicked
                        label = { Text(if (isAscending) "Price ↑" else "Price ↓") },  // Show current sort direction
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sort vehicles")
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
                modifier = Modifier.padding(16.dp)       // Add padding around the selector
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

/**
 * VEHICLE CARD COMPONENT
 * Shows vehicle image, specs, license plate, and hourly price.
 * Used inside the vehicle list.
 *
 * @param vehicle Vehicle domain model.
 * @param onClick Called when card is pressed.
 * @param modifier UI modifier.
 */
@Composable
fun VehicleCard(
    vehicle: Vehicle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,  // Entire card is clickable
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),  // Rounded corners for modern look
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)  // Subtle shadow
    ) {
        Column {
            // Vehicle image at top of card
            Image(
                painter = painterResource(id = R.drawable.toyota_corolla),  // TODO: Replace with dynamic image loading
                contentDescription = "Vehicle photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),  // Rounded only top corners
                contentScale = ContentScale.Crop  // Crop image to fill space
            )

            // Vehicle information section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))  // Semi-transparent background
                    .padding(16.dp)
            ) {
                // Brand and model (truncated if too long)
                Text(
                    text = "${vehicle.marca} ${vehicle.model}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis  // Add ... if too long
                )

                Spacer(Modifier.height(8.dp))

                // License plate with colored background
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)  // Light primary color
                ) {
                    Text(
                        text = vehicle.matricula,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Vehicle specifications row (3 columns)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Engine information column
                    Column {
                        Text("Engine", style = MaterialTheme.typography.labelSmall)
                        Text(
                            vehicle.motor,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    // Vehicle name column
                    Column {
                        Text("Name", style = MaterialTheme.typography.labelSmall)
                        Text(
                            vehicle.nom,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    // Power information column
                    Column {
                        Text("Power", style = MaterialTheme.typography.labelSmall)
                        Text(
                            "${vehicle.potencia} HP",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Price and action button row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hourly price (large and prominent)
                    Text(
                        text = "${vehicle.preuHora} €/h",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // View details button
                    Button(
                        onClick = onClick,
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View Details",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.width(6.dp))
                            // Right arrow indicator
                            Text("›", fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * DATE RANGE SELECTOR COMPONENT
 * Allows user to select start and end dates for availability check.
 */
@Suppress("UnusedPrivateProperty")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeSelector(
    startDate: LocalDate,
    endDate: LocalDate,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    dateFormatter: DateTimeFormatter,
    modifier: Modifier = Modifier
) {
    // State for showing/hiding date picker dialogs
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    // Container card for the date selector
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Section title
            Text(
                text = "Select rental period",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(12.dp))

            // Start date selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showStartPicker = true }  // Open start date picker when clicked
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "From:",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = startDate.format(dateFormatter),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // End date selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEndPicker = true }  // Open end date picker when clicked
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "To:",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = endDate.format(dateFormatter),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Start Date Picker Dialog
    if (showStartPicker) {
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },  // Close dialog without selecting
            onDateSelected = { selectedDate ->
                selectedDate?.let {
                    onStartDateChange(it)  // Update start date with selected date
                }
                showStartPicker = false  // Close dialog after selection
            }
        )
    }

    // End Date Picker Dialog
    if (showEndPicker) {
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            onDateSelected = { selectedDate ->
                selectedDate?.let {
                    // Ensure end date is not before start date
                    if (it.isBefore(startDate)) {
                        // If selected date is before start date, set to start date + 1 day
                        onEndDateChange(startDate.plusDays(1))
                    } else {
                        onEndDateChange(it)  // Valid date, update normally
                    }
                }
                showEndPicker = false
            }
        )
    }
}

/**
 * DATE PICKER DIALOG COMPONENT
 * Shows a material date picker for selecting a date.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    onDismissRequest: () -> Unit,
    onDateSelected: (LocalDate?) -> Unit
) {
    // State for the date picker
    val datePickerState = rememberDatePickerState()

    // Material 3 Date Picker Dialog
    androidx.compose.material3.DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    // Convert selected milliseconds to LocalDate
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = LocalDate.ofEpochDay(
                            TimeUnit.MILLISECONDS.toDays(millis)  // Convert ms to days since epoch
                        )
                        onDateSelected(selectedDate)
                    } ?: onDateSelected(null)  // No date selected
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    ) {
        // The actual date picker UI
        DatePicker(state = datePickerState)
    }
}

/**
 * PREVIEW FUNCTION
 * Shows a preview inside Android Studio without running the app.
 */
@Preview(showBackground = true)
@Composable
fun VehicleListScreenPreview() {
    MaterialTheme {
        VehicleListScreen(
            onVehicleClick = {},
            onBackPressed = {}
        )
    }
}