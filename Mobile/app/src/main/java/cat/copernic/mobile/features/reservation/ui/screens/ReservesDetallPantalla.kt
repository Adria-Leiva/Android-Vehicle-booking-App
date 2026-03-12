package cat.copernic.mobile.features.reservation.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import cat.copernic.mobile.R
import cat.copernic.mobile.model.Reserva
import cat.copernic.mobile.model.Vehicle
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * PANTALLA DE DETALL DE RESERVA
 * Mostra la informació detallada d'una reserva i del vehicle associat.
 *
 * @param reserva Reserva que es vol mostrar
 * @param onBackPressed Quan l'usuari prem el botó de tornar enrere
 * @param modifier Modificador opcional de la UI
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservesDetallPantalla(
    reserva: Reserva,
    onBackPressed: () -> Unit,
    viewModel: ReservaViewModel,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reservation detail",
                        fontWeight = FontWeight.SemiBold
                    )
                },

                // Botó de navegació per tornar enrere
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

        Box(modifier = Modifier.fillMaxSize()) {
            // Mostrem el contingut principal
            ReservesDetallContent(
                reserva = reserva,
                viewModel = viewModel,
                modifier = modifier.padding(paddingValues)
            )

            // Diàleg de confirmació
            if (viewModel.showCancelDialog) {
                CancelConfirmationDialog(
                    reserva = reserva,
                    onConfirm = {
                        viewModel.cancelReservation(
                            reserva = reserva,
                            onSuccess = { onBackPressed() }
                        )
                    },
                    onDismiss = { viewModel.hideCancelDialog() }
                )
            }

            // Missatge de resultat (Snackbar)
            viewModel.cancelMessage?.let { message ->
                Snackbar(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.BottomCenter),
                    action = {
                        TextButton(onClick = { viewModel.clearMessage() }) {
                            Text("OK")
                        }
                    }
                ) {
                    Text(message)
                }
            }

            // Loading indicator
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

/**
 * CONTINGUT DEL DETALL DE RESERVA
 * Mostra les dades de la reserva i totes les dades del vehicle associat.
 *
 * @param reserva Reserva de la qual es mostraran les dades
 * @param modifier Modificador opcional de la UI
 */
@Composable
fun ReservesDetallContent(
    reserva: Reserva,
    viewModel: ReservaViewModel,
    modifier: Modifier = Modifier
) {
    // En aquesta pantalla assumim que una reserva sempre té vehicle associat
    val vehicle: Vehicle = reserva.vehicle!!

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // --------------------------- IMATGE DEL VEHICLE ---------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            val bitmap = remember(vehicle.foto) {
                if (!vehicle.foto.isNullOrEmpty()) {
                    try {
                        // Decodifiquem la imatge Base64 del vehicle
                        val decodedBytes =
                            android.util.Base64.decode(vehicle.foto, android.util.Base64.DEFAULT)

                        // Convertim els bytes a Bitmap de Compose
                        android.graphics.BitmapFactory
                            .decodeByteArray(decodedBytes, 0, decodedBytes.size)
                            ?.asImageBitmap()
                    } catch (_: Exception) {
                        null
                    }
                } else {
                    null
                }
            }

            // Mostrem la imatge del vehicle o una imatge per defecte si no hi ha foto disponible
            Image(
                painter = if (bitmap != null) {
                    androidx.compose.ui.graphics.painter.BitmapPainter(bitmap)
                } else {
                    painterResource(id = R.drawable.ic_launcher_foreground)
                },
                contentDescription = if (bitmap != null) {
                    "Photo of ${vehicle.matricula}"
                } else {
                    "No image available"
                },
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

        // --------------------------- CONTINGUT PRINCIPAL ---------------------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                .padding(16.dp)
        ) {
            // --------------------------- IDENTIFICADOR DE RESERVA ---------------------------
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Mostrem el número de reserva com a títol destacat
                Text(
                    text = "Reservation #${reserva.idReserva}",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --------------------------- RESUM ECONÒMIC ---------------------------
            Card(
                // Mostrem el resum econòmic de la reserva, destacant l'import total i la fiança pagada
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                )
            ) {
                Row(
                    // Mostrem l'import total de la reserva i la fiança pagada en una fila amb espai entre ells
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        // Mostrem l'import total de la reserva amb un estil destacat
                        Text(
                            text = "Total amount",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "${reserva.importTotal}€",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        // Mostrem la fiança pagada com a informació destacada dins d'una superfície amb un color diferent
                        Text(
                            text = "Deposit: ${reserva.fiancaPagada}€",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --------------------------- DATES DE LA RESERVA ---------------------------
            Text(
                // Mostrem les dates de la reserva com a secció destacada
                text = "Reservation dates",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Mostrem la data d'inici
                ReservationCard(
                    label = "Start date",
                    value = reserva.dataInici.toString()
                )
                // Mostrem la data de fi
                ReservationCard(
                    label = "End date",
                    value = reserva.dataFi.toString()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --------------------------- RESUM DEL VEHICLE ---------------------------
            Text(
                // Mostrem un resum del vehicle associat a la reserva com a secció destacada
                text = "Vehicle",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Mostrem la matrícula
                    Text(
                        text = vehicle.matricula,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    // Mostrem el nom del vehicle
                    Text(
                        text = vehicle.nom,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --------------------------- INFORMACIÓ ECONÒMICA DEL VEHICLE ---------------------------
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        // Mostrem el preu per hora del vehicle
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
                        // Mostrem la fiança estàndard del vehicle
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

            // --------------------------- ESPECIFICACIONS DEL VEHICLE ---------------------------
            Text(
                text = "Specifications",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mostrem les especificacions del vehicle en una columna amb espai entre cada targeta de detall
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailCard("Name", vehicle.nom)
                DetailCard("Vehicle type", vehicle.tipusVehicle.toString())
                DetailCard("Engine", vehicle.motor)
                DetailCard("Power", vehicle.potencia)
                DetailCard("Color", vehicle.color)
                DetailCard("Status", vehicle.estatVehicle.toString())
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --------------------------- CONDICIONS DE LLOGUER ---------------------------
            Text(
                // Mostrem les condicions de lloguer del vehicle com a secció destacada
                text = "Rental limits",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mostrem les condicions de lloguer del vehicle en una columna amb espai entre cada targeta de detall
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailCard("Minimum days", "${vehicle.minDiesLloguer} days")
                DetailCard("Maximum days", "${vehicle.maxDiesLloguer} days")
                DetailCard("Kilometer limit", "${vehicle.limitQuilometratge} km/day")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --------------------------- BOTÓ D'ANUL·LAR ---------------------------
            Button(
                onClick = { viewModel.showCancelDialog() },  // CANVIAR AQUÍ
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(
                    text = "Cancel Reservation",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * DIÀLEG DE CONFIRMACIÓ D'ANUL·LACIÓ
 */
@Composable
fun CancelConfirmationDialog(
    reserva: Reserva, // Añadimos la reserva para calcular la fecha
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    // Lógica visual: Si faltan menos de 7 días, avisamos al usuario
    val fechaInicio = LocalDate.parse(reserva.dataInici.toString())
    val diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), fechaInicio)
    val avisReembors = if (diasRestantes < 7) {
        "Attention: Cancellation is within 7 days of the start date. According to our policy, no refund will be provided."
    } else {
        "The total amount of the reservation will be refunded."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cancel reservation") },
        text = {
            Column {
                Text("Are you sure you want to cancel this reservation?")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = avisReembors,
                    color = if (diasRestantes < 7) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Yes, cancel", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("No, go back.") }
        }
    )
}
/**
 * TARGETA DE RESERVA
 * Component reutilitzable per mostrar una parella etiqueta-valor
 * relacionada amb les dades pròpies de la reserva.
 *
 * @param label Text de l'etiqueta
 * @param value Text del valor
 */
@Composable
fun ReservationCard(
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Etiqueta del camp
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )

            // Valor del camp
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * TARGETA DE DETALL
 * Component reutilitzable per mostrar una parella etiqueta-valor
 * per a les dades del vehicle.
 *
 * @param label Text de l'etiqueta
 * @param value Text del valor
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Etiqueta descriptiva
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Valor de la propietat
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}