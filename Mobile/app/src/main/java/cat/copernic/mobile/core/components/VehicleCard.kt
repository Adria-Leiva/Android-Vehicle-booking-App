package cat.copernic.mobile.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cat.copernic.mobile.R
import cat.copernic.mobile.model.Vehicle

/**
 * VEHICLE CARD COMPONENT
 * Shows vehicle image, specs, license plate, and hourly price.
 * Used inside the vehicle list.
 *
 * @param vehicle Vehicle domain model.
 * @param onClick Called when card is pressed.
 * @param modifier UI modifier.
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
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // --------------------------- VEHICLE IMAGE ---------------------------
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
                }
                else {
                    painterResource(id = R.drawable.ic_launcher_foreground)
                },
                contentDescription = if (bitmap != null) "Photo of ${vehicle.matricula}" else "No image available",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                contentScale = ContentScale.Crop
            )

            // Vehicle information section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .padding(16.dp)
            ) {
                // Brand and model
                Text(
                    text = "${vehicle.marca} ${vehicle.model}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))

                // License plate
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = vehicle.matricula,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Vehicle specifications row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Engine", style = MaterialTheme.typography.labelSmall)
                        Text(
                            vehicle.motor,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text("Name", style = MaterialTheme.typography.labelSmall)
                        Text(
                            vehicle.nom,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text("Power", style = MaterialTheme.typography.labelSmall)
                        Text(
                            "${vehicle.potencia} HP",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Price and button row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${vehicle.preuHora} €/h",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Button(
                        onClick = onClick,
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "View Details",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("›", fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }
}