package cat.copernic.mobile.features.auth.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import cat.copernic.mobile.R
import cat.copernic.mobile.core.navigation.AppRoutes

/**
 * Pantalla que permet a l'usuari sol·licitar la recuperació de la seva contrasenya.
 *
 * L'usuari introdueix el seu correu electrònic i, si existeix al sistema de lloguer de vehicles,
 * rep un codi de recuperació. La pantalla gestiona estats d'error, connexió i èxit,
 * permetent navegar cap al següent pas una vegada s'ha enviat el codi correctament.
 *
 * @param onBackToLogin Funció de callback per navegar de tornada a la pantalla d'inici de sessió.
 * @param navController Controlador de navegació de Jetpack Compose per gestionar el flux de pantalles.
 * @param viewModel Instància del [ForgotPasswordViewModel] que gestiona la lògica de negoci i l'estat.
 */
@Composable
fun ForgotPasswordScreen(
    onBackToLogin: () -> Unit,
    navController: NavHostController,
    viewModel: ForgotPasswordViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }

    /**
     * Traducció dinàmica del missatge d'estat provinent del ViewModel.
     * Converteix les claus constants en cadenes de text localitzades segons l'idioma del dispositiu.
     */
    val displayText = when (viewModel.message.value) {
        "ERROR_EMAIL_EMPTY" -> stringResource(R.string.error_email_empty)
        "SUCCESS_SENT" -> stringResource(R.string.msg_recovery_code_sent)
        "ERROR_SENDING" -> stringResource(R.string.msg_error_sending_email)
        "ERROR_CONNECTION" -> stringResource(R.string.msg_connection_error)
        else -> viewModel.message.value
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.recover_password_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.label_email)) },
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
                Text(stringResource(R.string.btn_send_code))
            }

            OutlinedButton(onClick = onBackToLogin) {
                Text(stringResource(R.string.btn_back))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (viewModel.message.value.isNotEmpty()) {
            Text(displayText)

            /**
             * Botó de navegació cap a la pantalla de restabliment.
             * Només es mostra quan el servidor confirma que el codi s'ha enviat amb èxit.
             */
            if (viewModel.message.value == "SUCCESS_SENT") {
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = {
                    navController.navigate(AppRoutes.RESET_PASSWORD)
                }) {
                    Text(stringResource(R.string.btn_next))
                }
            }
        }
    }
}