package cat.copernic.mobile.features.vehicles.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.mobile.R
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.model.Vehicle

/**
 * VEHICLE LIST SCREEN COMPOSABLE.
 * Displays a scrollable list of all available vehicles.
 * Handles loading, error, and content states.
 * Uses Material Design 3 components for consistent UI.
 *
 * @param onVehicleClick Callback function when a vehicle card is clicked
 * @param onBackPressed Callback function when back button is pressed
 * @param modifier Modifier for styling and layout
 * @param viewModel ViewModel that provides the vehicle data and UI state
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleListScreen(
    onVehicleClick: (String) -> Unit,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VehicleViewModel = viewModel()

) {
    // Observes changes to the UI state flow and triggers recomposition when state changes
    val uiState by viewModel.uiState.collectAsState()

    // Includes TopAppBar and content area with proper system UI padding
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vehicles") },
                navigationIcon = {
                    // Back button icon that returns to previous screen
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        // When expression to display appropriate UI based on current state
        when {
            // Displayed while data is being fetched from repository
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Displayed when an exception occurs during data loading
            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error: ${uiState.error}")
                        Spacer(modifier = Modifier.height(8.dp))

                        // Retry button calls loadVehicles again
                        Button(onClick = { viewModel.loadVehicles() }) {
                            Text("Retry")
                        }
                    }
                }
            }

            // Shows LazyColumn with vehicle cards or empty list
            else -> {
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Each vehicle becomes a card in the list
                    items(uiState.vehicles) { vehicle ->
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
 * VEHICLE CARD COMPOSABLE.
 * Displays a single vehicle in a card format within the list.
 * Shows vehicle image, brand, model, and hourly price.
 *
 * @param vehicle The vehicle data to display
 * @param onClick Callback function when the card is clicked
 * @param modifier Modifier for styling and layout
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
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Temporary placeholder image (80x80 dp) with rounded corners
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Vehicle photo",
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Vehicle brand and model with null safety
                Text(
                    text = "${vehicle.marca} ${vehicle.model}",
                    style = MaterialTheme.typography.titleMedium
                )
                // Hourly price in primary color for emphasis
                Text(
                    text = "${vehicle.preuHora}€/hour",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Visual cue that card is clickable for more details
            Text(
                text = ">",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * PREVIEW FOR VEHICLE LIST SCREEN.
 * Displays a preview of the screen in Android Studio.
 *
 * Note: Preview shows only the UI structure without real data.
 * Actual functionality requires running the app with backend connection.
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