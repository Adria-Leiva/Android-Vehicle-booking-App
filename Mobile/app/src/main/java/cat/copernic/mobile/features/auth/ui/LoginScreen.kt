package cat.copernic.mobile.features.auth.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cat.copernic.mobile.R

/**
 * Pantalla principal d'inici de sessió de l'aplicació.
 *
 * Aquesta composable gestiona la interfície d'usuari on els clients introdueixen les seves
 * credencials (correu electrònic i contrasenya) per accedir als serveis de lloguer de vehicles.
 * Inclou la gestió d'estats de càrrega, errors d'autenticació i la lògica per mostrar/ocultar
 * la contrasenya.
 *
 * @param viewModel Instància de [LoginViewModel] que conté la lògica de negoci i l'estat de la sessió.
 * @param onLoginSuccess Callback que s'executa quan l'autenticació ha estat exitosa.
 * @param onForgotPassword Callback per navegar cap a la pantalla de recuperació de contrasenya.
 * @param onRegisterClick Callback per navegar cap al formulari de registre de nou usuari.
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onForgotPassword: () -> Unit,
    onRegisterClick: () -> Unit
) {
    /**
     * Estats locals per gestionar l'entrada de text de l'usuari i la visibilitat de la contrasenya.
     */
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    /**
     * Observa l'estat actual del procés de login definit al ViewModel.
     */
    val loginState = viewModel.loginState.value

    /**
     * Efecte llançat quan l'estat de login canvia. Si l'estat és [LoginState.Success],
     * es dispara la navegació cap a la pantalla principal de l'aplicació.
     */
    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(Modifier.height(32.dp))

        /**
         * Camp de text per al correu electrònic amb configuració de teclat específica.
         */
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.label_email)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(Modifier.height(16.dp))

        /**
         * Camp de text per a la contrasenya amb funcionalitat de transformació visual
         * per ocultar els caràcters per seguretat.
         */
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.btn_password)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(Modifier.height(24.dp))

        /**
         * Botó d'acció principal. Es deshabilita durant el procés de càrrega per evitar
         * múltiples peticions simultànies.
         */
        Button(
            onClick = { viewModel.login(email, password) },
            modifier = Modifier.fillMaxWidth(),
            enabled = loginState !is LoginState.Loading
        ) {
            if (loginState is LoginState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.btn_login))
            }
        }

        /**
         * Visualització del missatge d'error en cas que les credencials siguin incorrectes
         * o hi hagi problemes de xarxa.
         */
        if (loginState is LoginState.Error) {
            Text(
                text = loginState.message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        Spacer(Modifier.height(24.dp))

        // Enllaços de navegació secundària
        TextButton(onClick = onForgotPassword) {
            Text(stringResource(R.string.forgot_password))
        }

        TextButton(onClick = onRegisterClick) {
            Text(stringResource(R.string.register_prompt))
        }
    }
}