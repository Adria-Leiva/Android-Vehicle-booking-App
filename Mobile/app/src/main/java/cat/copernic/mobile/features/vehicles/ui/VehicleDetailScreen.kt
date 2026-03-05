package cat.copernic.mobile.features.vehicles.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.mobile.R
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.model.Vehicle
import cat.copernic.mobile.model.TipusVehicle
import cat.copernic.mobile.model.EstatVehicle
import java.math.BigDecimal

/**
 * VEHICLE DETAIL SCREEN
 * Displays detailed information about a specific vehicle.
 * Handles loading, error, and success UI states.
 *
 * @param vehicleId The unique identifier (matricula) of the vehicle to display
 * @param onBackPressed Callback function when back button is pressed
 * @param modifier UI modifier
 * @param viewModel Provides UI state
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.vehicle?.let { "${it.marca} ${it.model}" } ?: "Vehicle Detail",
                        fontWeight = FontWeight.SemiBold
                    )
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
                        Icon(
                            Icons.Default.Error,
                            contentDescription = "Error icon",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Error: ${uiState.error}",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadVehicleById(vehicleId) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Retry")
                            Spacer(Modifier.width(8.dp))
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
 * VEHICLE DETAIL CONTENT
 * Displays the actual vehicle information in a scrollable column.
 *
 * @param vehicle The vehicle data to display
 * @param modifier UI modifier
 */
@Composable
fun VehicleDetailContent(
    vehicle: Vehicle,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // --------------------------- VEHICLE IMAGE ---------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            val bitmap = remember(vehicle.foto) {
                if (!vehicle.foto.isNullOrEmpty()) { // Check if photo exists before attempting to decode
                    try {
                        // Decode Base64 string to byte array
                        val decodedBytes = android.util.Base64.decode(vehicle.foto, android.util.Base64.DEFAULT)
                        // Convert byte array to Android Bitmap
                        android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)?.asImageBitmap()
                    }
                    catch (_: Exception) {
                        null    // Return null if any error occurs during decoding
                    }
                }
                else {
                    null        // Return null if photo is null or empty
                }
            }

            Image( // Display the image using Compose Image
                painter = if (bitmap != null) { // Use BitmapPainter if we have a valid bitmap
                    androidx.compose.ui.graphics.painter.BitmapPainter(bitmap)
                } else {
                    painterResource(id = R.drawable.ic_launcher_foreground)
                },
                contentDescription = if (bitmap != null) "Photo of ${vehicle.matricula}" else "No image available",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        2.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        RoundedCornerShape(20.dp)
                    ),
                contentScale = ContentScale.Crop
            )
        }

        // Content section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                .padding(16.dp)
        ) {
            // License plate card
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = vehicle.matricula,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Price card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Price per hour",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${vehicle.preuHora}€",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Deposit: ${vehicle.fiancaEstandard}€",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Specifications section
            Text(
                text = "Specifications",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Specs cards grid
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailCard("Vehicle type", vehicle.tipusVehicle.toString())
                DetailCard("Engine", vehicle.motor)
                DetailCard("Power", vehicle.potencia)
                DetailCard("Color", vehicle.color)
                DetailCard("Status", vehicle.estatVehicle.toString())
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Rental limits section
            Text(
                text = "Rental limits",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Limits cards
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailCard("Minimum days", "${vehicle.minDiesLloguer} days")
                DetailCard("Maximum days", "${vehicle.maxDiesLloguer} days")
                DetailCard("Kilometer limit", "${vehicle.limitQuilometratge} km/day")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Book button
            Button(
                onClick = { /* Navigate to booking creation */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "Book Now",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * DETAIL CARD COMPONENT
 * Reusable card for displaying a label-value pair.
 * Matches the style of vehicle cards in the list.
 *
 * @param label The label text
 * @param value The value text
 */
@Composable
fun DetailCard(
    label: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * PREVIEW FUNCTION
 * Shows a preview inside Android Studio without running the app.
 */
@Preview(showBackground = true)
@Composable
fun VehicleDetailScreenPreview() {
    MaterialTheme {
        val previewVehicle = Vehicle(
            matricula = "9988GTI",
            nom = "Toyota Corolla Hybrid",
            tipusVehicle = TipusVehicle.COTXE,
            estatVehicle = EstatVehicle.ALTA,
            marca = "Toyota",
            model = "Corolla",
            motor = "2.0 Hybrid",
            potencia = "140 CV",
            color = "Blanc Perla",
            limitQuilometratge = 250,
            preuHora = BigDecimal("25.00"),
            fiancaEstandard = BigDecimal("500.00"),
            minDiesLloguer = 1,
            maxDiesLloguer = 30,
            comentarisPrivats = "Vehicle en perfecte estat, disponible immediatament",
            rutaDocumentacioPrivada = "/documents/vehicles/9988GTI"
        )

        VehicleDetailContent(
            vehicle = previewVehicle,
            modifier = Modifier
        )
    }
}