package cat.copernic.mobile.features.profile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.copernic.mobile.features.auth.ui.LoginViewModel

@Composable
fun LogoutScreen(
    viewModel: LoginViewModel,
    onConfirm: () -> Unit, // Acción unificada para cerrar sesión e ir al Login
    onCancel: () -> Unit,   // Acción para volver atrás

) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("¿Do you want to log out?", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(20.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = {
                viewModel.logout() // Primero limpiamos la sesión
                onConfirm()        // Luego ejecutamos la navegación
            }) {
                Text("Yes, Logout")
            }
            OutlinedButton(onClick = onCancel) {
                Text("Cancel")
            }
        }
    }
}