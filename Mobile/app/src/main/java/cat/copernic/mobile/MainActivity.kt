package cat.copernic.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen
import cat.copernic.mobile.ui.theme.MobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    // Estats per controlar la navegació
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var selectedVehicleId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        when (currentScreen) {
            Screen.HOME -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { currentScreen = Screen.VEHICLE_LIST },
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Veure llistat de vehicles")
                    }
                }
            }

            Screen.VEHICLE_LIST -> {
                VehicleListScreen(
                    onVehicleClick = { vehicleId ->
                        // Quan cliquem un vehicle, guardem l'ID i anem al detall
                        selectedVehicleId = vehicleId
                        currentScreen = Screen.VEHICLE_DETAIL
                    },
                    onBackPressed = {
                        // Tornem a la pantalla inicial
                        currentScreen = Screen.HOME
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            Screen.VEHICLE_DETAIL -> {
                selectedVehicleId?.let { vehicleId ->
                    VehicleDetailScreen(
                        vehicleId = vehicleId,
                        onBackPressed = {
                            // Tornem a la llista de vehicles
                            currentScreen = Screen.VEHICLE_LIST
                            selectedVehicleId = null
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Enum per controlar les pantalles
enum class Screen {
    HOME,
    VEHICLE_LIST,
    VEHICLE_DETAIL
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MobileTheme {
        MainScreen()
    }
}