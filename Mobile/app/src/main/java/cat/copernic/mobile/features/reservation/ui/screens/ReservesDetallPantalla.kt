package cat.copernic.mobile.features.reservation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cat.copernic.mobile.model.Reserva

/**
 * RESERVES DETAIL SCREEN
 * Mostra la informació detallada d'una reserva.
 *
 * @param reserva La reserva que es vol mostrar
 * @param onBackPressed Acció quan es prem el botó de tornar enrere
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservesDetallPantalla(
    reserva: Reserva,
    onBackPressed: () -> Unit,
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

                // Botó per tornar enrere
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

        // Contingut principal de la pantalla
        ReservesDetallContent(
            reserva = reserva,
            modifier = modifier.padding(paddingValues)
        )
    }
}

/**
 * RESERVES DETAIL CONTENT
 * Mostra les dades reals de la reserva en una columna amb scroll.
 *
 * @param reserva Les dades de la reserva
 * @param modifier Modificador de la UI
 */
@Composable
fun ReservesDetallContent(
    reserva: Reserva,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                .padding(16.dp)
        ) {

            // --------------------------- ID RESERVA ---------------------------
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Reservation #${reserva.idReserva}",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))


            // --------------------------- INFORMACIÓ ECONÒMICA ---------------------------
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
                        Text(
                            text = "Deposit: ${reserva.fiancaPagada}€",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))


            // --------------------------- DATES RESERVA ---------------------------
            Text(
                text = "Reservation dates",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReservationCard(
                    label = "Start date",
                    value = reserva.dataInici.toString()
                )
                ReservationCard(
                    label = "End date",
                    value = reserva.dataFi.toString()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))


            // --------------------------- VEHICLE ---------------------------
            Text(
                text = "Vehicle",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            ReservationCard(
                label = "License plate",
                value = reserva.vehicle?.matricula ?: "---"
            )
        }
    }
}


/**
 * RESERVATION CARD COMPONENT
 * Component reutilitzable per mostrar una parella etiqueta-valor.
 *
 * @param label El text de l'etiqueta
 * @param value El text del valor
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

            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}