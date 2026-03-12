package cat.copernic.mobile.features.auth.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.mobile.R

/**
 * Pantalla que permet a l'usuari establir una nova contrasenya.
 *
 * Aquesta composable forma part del flux de recuperació de compte. L'usuari ha de
 * proporcionar el seu correu, el codi de verificació rebut prèviament i la nova
 * contrasenya que desitja utilitzar per accedir al seu compte de lloguer de vehicles.
 *
 * @param onNavigateBack Callback per tornar a la pantalla anterior o al login.
 * @param onSuccess Callback que s'executa quan la contrasenya s'ha canviat correctament.
 * @param viewModel Instància de [ResetPasswordViewModel] que gestiona la lògica de restabliment.
 */
@Composable
fun ResetPasswordScreen(
    onNavigateBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: ResetPasswordViewModel = viewModel()
) {
    /**
     * Estats locals per capturar l'entrada de dades de l'usuari.
     */
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.reset_password_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        /**
         * Camp per introduir el correu electrònic associat al compte.
         */
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.label_email1)) },
            modifier = Modifier.fillMaxWidth()
        )

        /**
         * Camp per introduir el codi de recuperació rebut per correu electrònic.
         */
        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text(stringResource(R.string.label_recovery_code)) },
            modifier = Modifier.fillMaxWidth()
        )

        /**
         * Camp per a la nova contrasenya amb transformació visual per ocultar els caràcters.
         */
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text(stringResource(R.string.label_new_password1)) },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            /**
             * Botó per processar el canvi de contrasenya.
             */
            Button(onClick = {
                viewModel.resetPassword(email, code, newPassword)
                // Nota: Idealment, onSuccess() s'hauria de cridar basant-se en un estat d'èxit del ViewModel
                onSuccess()
            }) {
                Text(stringResource(R.string.btn_change_password))
            }

            /**
             * Botó per cancel·lar l'operació i tornar enrere.
             */
            OutlinedButton(onClick = onNavigateBack) {
                Text(stringResource(R.string.btn_back))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        /**
         * Mostra missatges d'error o informació provinents de la lògica de negoci.
         */
        if (viewModel.message.value.isNotEmpty()) {
            Text(
                text = viewModel.message.value,
                color = MaterialTheme.colorScheme.primary // O .error si vols destacar fallades
            )
        }
    }
}