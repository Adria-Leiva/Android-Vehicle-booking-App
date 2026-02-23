package cat.copernic.mobile.features.vehicles.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.mobile.R
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.model.Vehicle
import cat.copernic.mobile.model.TipusVehicle
import cat.copernic.mobile.model.EstatVehicle
import java.math.BigDecimal

/**
 * VEHICLE DETAIL SCREEN COMPOSABLE.
 * Displays detailed information about a specific vehicle.
 * Handles loading, error, and content states.
 *
 * @param vehicleId The unique identifier (matricula) of the vehicle to display
 * @param onBackPressed Callback function when back button is pressed
 * @param modifier Modifier for styling and layout
 * @param viewModel ViewModel that provides the vehicle data
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailScreen(
    vehicleId: String,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VehicleViewModel = viewModel()

) {
    // COLLECT UI STATE FROM VIEWMODEL
    val uiState by viewModel.uiState.collectAsState()

    // LOAD VEHICLE DETAILS WHEN SCREEN APPEARS
    LaunchedEffect(vehicleId) {
        viewModel.loadVehicleById(vehicleId)
    }

    // SCAFFOLD PROVIDES BASIC SCREEN STRUCTURE
    Scaffold(
        topBar = {
            // TOP APP BAR WITH BACK NAVIGATION
            TopAppBar(
                title = {
                    Text(uiState.vehicle?.let { // Display vehicle brand and model, or placeholder if not loaded
                        "${it.marca} ${it.model}"
                    } ?: "Vehicle Detail")
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) { // Back button icon
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        when { // When expression to handle loading, error, and success states

            // Displayed while data is being fetched from the repository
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
                        // Retry button calls loadVehicleById again
                        Button(onClick = { viewModel.loadVehicleById(vehicleId) }) {
                            Text("Retry")
                        }
                    }
                }
            }

            // Displayed when vehicle data is successfully retrieved
            uiState.vehicle != null -> {
                VehicleDetailContent(
                    vehicle = uiState.vehicle!!,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

/**
 * VEHICLE DETAIL CONTENT COMPOSABLE.
 * Displays the actual vehicle information in a scrollable column.
 *
 * @param vehicle The vehicle data to display
 * @param modifier Modifier for styling and layout
 */
@Composable
fun VehicleDetailContent(
    vehicle: Vehicle,
    modifier: Modifier = Modifier
) {
    // Allows users to scroll when content exceeds screen height
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Centered box containing the vehicle image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // TODO: Replace with actual image loading from URL (Coil/Glide)
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Vehicle photo",
                modifier = Modifier
                    .fillMaxWidth(0.8f)           // 80% of screen width
                    .aspectRatio(1f)                // Square aspect ratio
                    .clip(RoundedCornerShape(16.dp)) // Rounded corners
                    .border(2.dp, Color.Gray, RoundedCornerShape(16.dp)), // Gray border
                contentScale = ContentScale.Crop    // Crop image to fill space
            )
        }

        // Contains all text information about the vehicle
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Uses primary container color for visual emphasis
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Price per hour",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${vehicle.preuHora}€",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Deposit: ${vehicle.fiancaEstandard}€",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Displays vehicle technical details
            Text(
                text = "Specifications",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Uses DetailRow composable for consistent formatting
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailRow("Vehicle type", vehicle.tipusVehicle.toString())
                    DetailRow("Engine", vehicle.motor)
                    DetailRow("Power", vehicle.potencia)
                    DetailRow("Color", vehicle.color)
                    DetailRow("Status", vehicle.estatVehicle.toString())
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Displays rental policy information
            Text(
                text = "Rental limits",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Shows minimum days, maximum days, and kilometer limits
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailRow("Minimum days", vehicle.minDiesLloguer.toString())
                    DetailRow("Maximum days", vehicle.maxDiesLloguer.toString())
                    DetailRow("Km limit", vehicle.limitQuilometratge.toString())
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // TODO: Implement navigation to booking creation screen
            // Will navigate to the booking flow when implemented
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Book now")
            }
        }
    }
}

/**
 * DETAIL ROW COMPOSABLE.
 * Reusable component for displaying a label-value pair in a row.
 * Used throughout the detail screen for consistent formatting.
 *
 * @param label The label text
 * @param value The value text
 * @param modifier Modifier for styling and layout
 */
@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}

/**
 * PREVIEW FOR VEHICLE DETAIL SCREEN.
 * Displays a preview of the screen with sample data in Android Studio.
 * Allows developers to see UI changes without running the app.
 */
@Preview(showBackground = true)
@Composable
fun VehicleDetailScreenPreview() {
    MaterialTheme {
        // Hardcoded values for preview purposes only
        val previewVehicle = Vehicle(
            matricula = "1234ABC",
            tipusVehicle = TipusVehicle.COTXE,
            estatVehicle = EstatVehicle.ALTA,
            marca = "Toyota",
            model = "Corolla",
            motor = "2.0 TDI",
            potencia = "150 CV",
            color = "White",
            limitQuilometratge = 200,
            preuHora = BigDecimal("25.00"),
            fiancaEstandard = BigDecimal("500.00"),
            minDiesLloguer = 1,
            maxDiesLloguer = 30,
            comentarisPrivats = null,
            rutaDocumentacioPrivada = null
        )

        // Uses VehicleDetailContent directly to avoid ViewModel dependency in preview
        VehicleDetailContent(
            vehicle = previewVehicle,
            modifier = Modifier
        )
    }
}