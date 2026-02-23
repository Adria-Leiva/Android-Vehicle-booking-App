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
    // Collect UI state from ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Load vehicle details when screen appears
    LaunchedEffect(vehicleId) {
        viewModel.loadVehicleById(vehicleId)
    }

    // Scaffold provides basic screen structure
    Scaffold(
        topBar = {
            // Top app bar with back navigation
            TopAppBar(
                title = {
                    Text(uiState.vehicle?.let {
                        "${it.marca} ${it.model}"
                    } ?: "Vehicle Detail")
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        // Handle different UI states
        when {
            // Loading state
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Error state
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

            // Success state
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
    // Scrollable column for long content
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Vehicle image section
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
                    .fillMaxWidth(0.8f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, Color.Gray, RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // Content section with padding
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Price card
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

            // Technical specifications
            Text(
                text = "Specifications",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Specifications card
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

            // Rental limits
            Text(
                text = "Rental limits",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Limits card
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

            // Book button
            Button(
                onClick = { /* Navigate to booking creation */ },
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
 * Shows a preview in Android Studio without running the app.
 * This uses sample data and does NOT connect to the database.
 */
/*@Preview(showBackground = true)
@Composable
fun VehicleDetailScreenPreview() {
    MaterialTheme {
        // Sample data for preview only
        val previewVehicle = Vehicle(
            matricula = "1234ABC",
            tipusVehicle = TipusVehicle.COTXE,
            estatVehicle = EstatVehicle.ALTA,
            marca = "Toyota",
            model = "Corolla",
            motor = "2.0 Hybrid",
            potencia = "140 CV",
            color = "White",
            limitQuilometratge = 200,
            preuHora = BigDecimal("25.00"),
            fiancaEstandard = BigDecimal("500.00"),
            minDiesLloguer = 1,
            maxDiesLloguer = 30,
            comentarisPrivats = null,
            rutaDocumentacioPrivada = null
        )

        // Display content with sample data
        VehicleDetailContent(
            vehicle = previewVehicle,
            modifier = Modifier
        )
    }
}*/