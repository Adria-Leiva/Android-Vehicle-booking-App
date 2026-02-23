package cat.copernic.mobile.features.vehicles.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

/**
 * VEHICLE LIST SCREEN
 * Displays a list of vehicles from the ViewModel.
 * Handles loading, error, and success UI states.
 * Allows sorting vehicles by price.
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
                        // Toggle sort order when clicked
                        onClick = { viewModel.toggleSortOrder() },
                        // Show current sort direction with arrow
                        label = { Text(if (isAscending) "Price ↑" else "Price ↓") },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort vehicles")
                        }
                    )
                }
            )
        }
    ) { paddingValues ->
        // Handle different UI states
        when {
            // Loading state - show circular progress indicator
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            // Error state - show error message with retry button
            uiState.error != null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
                        Button(onClick = { viewModel.loadVehicles() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Retry")
                            Spacer(Modifier.width(8.dp))
                            Text("Retry")
                        }
                    }
                }
            }

            // Success state - display vehicle list
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Display pre-sorted vehicles from ViewModel
                    items(sortedVehicles) { vehicle ->
                        VehicleCard(
                            vehicle = vehicle,
                            onClick = { onVehicleClick(vehicle.matricula) }
                        )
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
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {

        Column {
            // VEHICLE IMAGE SECTION
            Image(
                painter = painterResource(id = R.drawable.toyota_corolla),
                contentDescription = "Vehicle photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                contentScale = ContentScale.Crop
            )

            // VEHICLE INFO SECTION
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .padding(16.dp)
            ) {
                // Brand and model
                Text(
                    text = "${vehicle.marca} ${vehicle.model}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))

                // License plate with colored background
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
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
                    // Engine info column
                    Column {
                        Text("Engine", style = MaterialTheme.typography.labelSmall)
                        Text(
                            vehicle.motor,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Custom name column
                    Column {
                        Text("Name", style = MaterialTheme.typography.labelSmall)
                        Text(
                            vehicle.nom,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Power info column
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
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View Details",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.width(6.dp))
                            // Right arrow indicator
                            Text("›", color = Color.White, fontSize = 24.sp)
                        }
                    }
                }
            }
        }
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