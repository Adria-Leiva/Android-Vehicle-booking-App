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
import cat.copernic.mobile.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailScreen(
    vehicleId: String,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vehicle = remember(vehicleId) {
        when (vehicleId) {
            "1" -> VehicleDetail(
                id = "1",
                marca = "Toyota",
                model = "Corolla",
                variant = "Híbrid",
                potencia = "140 CV",
                combustible = "Híbrid",
                transmisio = "Automàtica",
                color = "Blanc",
                preuPerHora = 25.0,
                fianca = 500.0,
                minDies = 1,
                maxDies = 30,
                limitKm = 200,
                imageRes = R.drawable.toyota_corolla
            )
            "2" -> VehicleDetail(
                id = "2",
                marca = "Honda",
                model = "Civic",
                variant = "Sport",
                potencia = "130 CV",
                combustible = "Gasolina",
                transmisio = "Manual",
                color = "Blanc",
                preuPerHora = 28.0,
                fianca = 550.0,
                minDies = 1,
                maxDies = 25,
                limitKm = 220,
                imageRes = R.drawable.honda_civic
            )
            else -> VehicleDetail(
                id = "3",
                marca = "Seat",
                model = "Leon",
                variant = "TSI",
                potencia = "150 CV",
                combustible = "Gasolina",
                transmisio = "Manual",
                color = "Negre",
                preuPerHora = 30.0,
                fianca = 600.0,
                minDies = 2,
                maxDies = 20,
                limitKm = 250,
                imageRes = R.drawable.seat_ibiza
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${vehicle.marca} ${vehicle.model}") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Tornar"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Foto flexible que s'adapta a l'amplada de la pantalla
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = vehicle.imageRes),
                    contentDescription = "Foto del vehicle",
                    modifier = Modifier
                        .fillMaxWidth(0.8f)  // Ocupa el 80% de l'amplada
                        .aspectRatio(1f)      // Manté proporció quadrada
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, Color.Gray, RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Preu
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
                            text = "Preu per hora",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "${vehicle.preuPerHora}€",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Fiança: ${vehicle.fianca}€",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Característiques
                Text(
                    text = "Característiques",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailRow("Variant", vehicle.variant)
                        DetailRow("Potència", vehicle.potencia)
                        DetailRow("Combustible", vehicle.combustible)
                        DetailRow("Transmissió", vehicle.transmisio)
                        DetailRow("Color", vehicle.color)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Límits
                Text(
                    text = "Límits de lloguer",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailRow("Mínim", "${vehicle.minDies} dies")
                        DetailRow("Màxim", "${vehicle.maxDies} dies")
                        DetailRow("Límit km/dia", vehicle.limitKm.toString())
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botó reservar
                Button(
                    onClick = { /* TODO: Navegar a reserva */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reservar")
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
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

data class VehicleDetail(
    val id: String,
    val marca: String,
    val model: String,
    val variant: String,
    val potencia: String,
    val combustible: String,
    val transmisio: String,
    val color: String,
    val preuPerHora: Double,
    val fianca: Double,
    val minDies: Int,
    val maxDies: Int,
    val limitKm: Int,
    val imageRes: Int
)

@Preview(showBackground = true)
@Composable
fun VehicleDetailScreenPreview() {
    MaterialTheme {
        VehicleDetailScreen(
            vehicleId = "1",
            onBackPressed = {}
        )
    }
}