package cat.copernic.mobile.features.profile.ui


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp


@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()), // Scroll si hay muchos campos
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Editar Perfil", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // FOTO DE PERFIL
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Text("Foto", color = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { /* TODO: cambiar foto */ }) {
            Text("Cambiar foto")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CAMPOS DE TEXTO
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Nombre completo") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Número de identificación") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Fecha caducidad documento") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Tipo de licencia de conducir") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Fecha caducidad licencia") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Número tarjeta de crédito") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Dirección") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Nacionalidad") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Email") })
        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Botón Guardar
        Button(onClick = { onBack() }) {
            Text("Guardar")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Botón Logout
        Button(
            onClick = { onLogout() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Cerrar sesión")
        }
    }
}
