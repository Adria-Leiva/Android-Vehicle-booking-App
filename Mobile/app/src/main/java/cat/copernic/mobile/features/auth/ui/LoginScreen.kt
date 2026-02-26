package cat.copernic.mobile.features.auth.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onForgotPassword: () -> Unit,
    onRegisterClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    // Observamos el estado de login
    val loginState = viewModel.loginState.value

    // Lanzamos efecto cuando el login sea exitoso
    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Login", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val iconText = if (showPassword) "🙈" else "👁"
                Text(iconText, modifier = Modifier.clickable { showPassword = !showPassword })
            }
        )

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { viewModel.login(email, password) },
            enabled = loginState != LoginState.Loading
        ) {
            Text(
                when (loginState) {
                    LoginState.Loading -> "Logging in..."
                    else -> "Login"
                }
            )
        }

        Spacer(Modifier.height(8.dp))
        if (loginState is LoginState.Error) {
            Text(loginState.message, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Olvidé mi contraseña",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { onForgotPassword() }
        )

        Spacer(Modifier.height(8.dp))
        Text(
            "¿No tienes cuenta? Registrarse",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { onRegisterClick() }
        )
    }
}