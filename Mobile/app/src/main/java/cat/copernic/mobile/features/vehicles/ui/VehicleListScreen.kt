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
import cat.copernic.mobile.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleListScreen(
    onVehicleClick: (String) -> Unit,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vehicles = remember {
        listOf(
            VehicleListItem(
                id = "1",
                marca = "Toyota",
                model = "Corolla",
                preuPerHora = 25.0,
                imageRes = R.drawable.toyota_corolla
            ),
            VehicleListItem(
                id = "2",
                marca = "Honda",
                model = "Civic",
                preuPerHora = 28.0,
                imageRes = R.drawable.honda_civic
            ),
            VehicleListItem(
                id = "3",
                marca = "Seat",
                model = "Leon",
                preuPerHora = 30.0,
                imageRes = R.drawable.seat_ibiza
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vehicles") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tornar")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(vehicles) { vehicle ->
                VehicleCard(
                    vehicle = vehicle,
                    onClick = { onVehicleClick(vehicle.id) }
                )
            }
        }
    }
}

@Composable
fun VehicleCard(
    vehicle: VehicleListItem,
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
            // Foto a l'esquerra
            Image(
                painter = painterResource(id = vehicle.imageRes),
                contentDescription = "Foto del vehicle",
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Informació del vehicle
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${vehicle.marca} ${vehicle.model}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${vehicle.preuPerHora}€/hora",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Fletxa
            Text(
                text = ">",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

data class VehicleListItem(
    val id: String,
    val marca: String,
    val model: String,
    val preuPerHora: Double,
    val imageRes: Int
)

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