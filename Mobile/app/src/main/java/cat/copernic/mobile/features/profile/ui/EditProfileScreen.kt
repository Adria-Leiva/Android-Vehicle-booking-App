package cat.copernic.mobile.features.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {

    // -------- STATES --------
    var fullName by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("12345678A") } // PK → no editable
    var documentExpiry by remember { mutableStateOf("") }
    var licenseExpiry by remember { mutableStateOf("") }
    var creditCard by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Licencias dropdown
    val licencias = listOf("AM", "A1", "A2", "A", "B", "C", "D")
    var licenciaSeleccionada by remember { mutableStateOf("") }
    var licenciaExpanded by remember { mutableStateOf(false) }

    // Nacionalidad dropdown
    val nacionalidades = listOf("España", "Francia", "Italia", "Alemania")
    var nacionalidadSeleccionada by remember { mutableStateOf("") }
    var nacionalidadExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Edit Profile", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // FOTO PERFIL
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Text("Photo", color = Color.White)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { }) {
            Text("Change photo")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // -------- CAMPOS --------

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth()
        )

        // DNI PRIMARY KEY (NO EDITABLE)
        OutlinedTextField(
            value = dni,
            onValueChange = {},
            readOnly = true,
            label = { Text("Identification number") },
            supportingText = { Text("Primary identifier") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = documentExpiry,
            onValueChange = { documentExpiry = it },
            label = { Text("Document expiry date") },
            modifier = Modifier.fillMaxWidth()
        )

        // LICENCIA DESPLEGABLE
        ExposedDropdownMenuBox(
            expanded = licenciaExpanded,
            onExpandedChange = { licenciaExpanded = !licenciaExpanded }
        ) {
            OutlinedTextField(
                value = licenciaSeleccionada,
                onValueChange = {},
                readOnly = true,
                label = { Text("Type of driver's license") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(licenciaExpanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = licenciaExpanded,
                onDismissRequest = { licenciaExpanded = false }
            ) {
                licencias.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            licenciaSeleccionada = it
                            licenciaExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = licenseExpiry,
            onValueChange = { licenseExpiry = it },
            label = { Text("License expiry date") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = creditCard,
            onValueChange = { creditCard = it },
            label = { Text("Credit card number") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Address") },
            modifier = Modifier.fillMaxWidth()
        )

        // NACIONALIDAD DESPLEGABLE
        ExposedDropdownMenuBox(
            expanded = nacionalidadExpanded,
            onExpandedChange = { nacionalidadExpanded = !nacionalidadExpanded }
        ) {
            OutlinedTextField(
                value = nacionalidadSeleccionada,
                onValueChange = {},
                readOnly = true,
                label = { Text("Nationality") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(nacionalidadExpanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = nacionalidadExpanded,
                onDismissRequest = { nacionalidadExpanded = false }
            ) {
                nacionalidades.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            nacionalidadSeleccionada = it
                            nacionalidadExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { onBack() }) {
            Text("Save")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { onLogout() },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Logout")
        }
    }
}