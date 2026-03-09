package cat.copernic.mobile.features.auth.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import cat.copernic.mobile.core.navigation.AppRoutes

@Composable
fun ForgotPasswordScreen(
    onBackToLogin: () -> Unit,
    navController: NavHostController,
    viewModel: ForgotPasswordViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Recover Password", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = {
                viewModel.email = email
                viewModel.sendRecoveryEmail()
            }) {
                Text("Send Code")
            }

            OutlinedButton(onClick = onBackToLogin) {
                Text("Back")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (viewModel.message.value.isNotEmpty()) {
            Text(viewModel.message.value)
            // Si se envió correctamente, mostrar botón "Next"
            if (viewModel.message.value.contains("enviado")) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = {
                    navController.navigate(AppRoutes.RESET_PASSWORD)
                }) {
                    Text("Next")
                }
            }
        }
    }
}