package cat.copernic.mobile.features.profile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cat.copernic.mobile.R
import cat.copernic.mobile.features.auth.ui.LoginViewModel

/**
 * Pantalla de confirmació per al tancament de sessió.
 *
 * Aquesta composable actua com un pas intermedi de seguretat per evitar que l'usuari
 * tanqui la seva sessió accidentalment. Presenta un diàleg visual on es demana confirmació
 * abans d'invocar la lògica de neteja de credencials al [LoginViewModel].
 *
 * @param viewModel El ViewModel d'autenticació que conté la funció de `logout` per netejar la sessió.
 * @param onConfirm Callback que s'executa un cop l'usuari ha confirmat que vol sortir (generalment navega al Login).
 * @param onCancel Callback que s'executa si l'usuari decideix romandre a l'aplicació.
 */
@Composable
fun LogoutScreen(
    viewModel: LoginViewModel,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        /**
         * Text informatiu que pregunta a l'usuari si realment vol tancar la sessió.
         */
        Text(
            text = stringResource(R.string.do_you_want_to_log_out),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            /**
             * Botó de confirmació: Crida a la lògica de tancament del ViewModel i executa el callback d'èxit.
             */
            Button(onClick = {
                viewModel.logout()
                onConfirm()
            }) {
                Text(stringResource(R.string.yes_logout))
            }

            /**
             * Botó de cancel·lació: Retorna l'usuari a la pantalla anterior sense modificar la sessió.
             */
            OutlinedButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}