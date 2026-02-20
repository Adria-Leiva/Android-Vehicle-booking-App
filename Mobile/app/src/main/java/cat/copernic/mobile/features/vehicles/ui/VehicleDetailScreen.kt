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
 * @param viewModel ViewModel that provides the vehicle data
 * @param modifier Modifier for styling and layout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailScreen(
    vehicleId: String,
    onBackPressed: () -> Unit,
    viewModel: VehicleViewModel = viewModel(),
    modifier: Modifier = Modifier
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
                        "${it.marca ?: ""} ${it.model ?: ""}"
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
        // HANDLE DIFFERENT UI STATES
        when {
            // LOADING STATE - Show progress indicator
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // ERROR STATE - Show error message with retry button
            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error: ${uiState.error}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadVehicleById(vehicleId) }) {
                            Text("Retry")
                        }
                    }
                }
            }

            // SUCCESS STATE - Vehicle data loaded, display content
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
    // SCROLLABLE COLUMN FOR LONG CONTENT
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // VEHICLE IMAGE SECTION
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // TEMPORARY PLACEHOLDER IMAGE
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

        // CONTENT SECTION WITH PADDING
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // PRICE CARD - Displays hourly rate and deposit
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

            // TECHNICAL SPECIFICATIONS SECTION
            Text(
                text = "Specifications",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            // SPECIFICATIONS CARD
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailRow("Vehicle type", vehicle.tipusVehicle.toString())
                    DetailRow("Engine", vehicle.motor ?: "")
                    DetailRow("Power", vehicle.potencia ?: "")
                    DetailRow("Color", vehicle.color ?: "")
                    DetailRow("Status", vehicle.estatVehicle.toString())
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // RENTAL LIMITS SECTION
            Text(
                text = "Rental limits",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            // LIMITS CARD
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

            // BOOK BUTTON
            // TODO: Implement navigation to booking creation screen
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
 */
@Preview(showBackground = true)
@Composable
fun VehicleDetailScreenPreview() {
    MaterialTheme {
        // CREATE SAMPLE VEHICLE DATA FOR PREVIEW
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

        // DISPLAY CONTENT DIRECTLY WITH SAMPLE DATA
        VehicleDetailContent(
            vehicle = previewVehicle,
            modifier = Modifier
        )
    }
}