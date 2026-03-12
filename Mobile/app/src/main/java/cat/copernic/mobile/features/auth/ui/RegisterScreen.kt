@file:Suppress("DEPRECATION")

package cat.copernic.mobile.features.auth.ui

import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.json.JSONArray
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.regex.Pattern

/**
 * Pantalla de registre de nous usuaris per a l'aplicació de lloguer de vehicles.
 *
 * Aquesta composable gestiona un formulari extens que recull dades personals,
 * de la llicència de conduir i de pagament. També permet la selecció d'imatges
 * per a la verificació de documents (DNI i Llicència) i la foto de perfil.
 *
 * @param navController Controlador per gestionar la navegació entre pantalles.
 * @param viewModel Instància del [RegisterViewModel] que conté la lògica i l'estat del registre.
 * @param onBackToLogin Funció que s'executa per cancel·lar el registre i tornar al login.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel,
    onBackToLogin: () -> Unit
) {
    val scrollState = rememberScrollState()
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // --- Estats dels camps de text ---
    var nom by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var dataCaducitatDocument by remember { mutableStateOf<LocalDate?>(null) }
    var tipusLlicencia by remember { mutableStateOf("") }
    var dataCaducitatLlicencia by remember { mutableStateOf<LocalDate?>(null) }
    var numeroTargetaCredit by remember { mutableStateOf("") }
    var adreca by remember { mutableStateOf("") }
    var nacionalitat by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // --- Estats per a la gestió de fitxers multimèdia ---
    var fotoDocUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoLlicenciaUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoUsuariUri by remember { mutableStateOf<android.net.Uri?>(null) }

    var showDocPicker by remember { mutableStateOf(false) }
    var showLicenciaPicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    // --- Selectors de fitxers (Launchers) ---
    val launcherDoc = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoDocUri = it }
    val launcherLlicencia = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoLlicenciaUri = it }
    val launcherUsuari = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoUsuariUri = it }

    /**
     * Observa els canvis d'estat del registre al ViewModel per actuar en conseqüència (èxit o error).
     */
    LaunchedEffect(Unit) {
        viewModel.registerState.collect { state ->
            when (state) {
                RegisterState.Loading -> loading = true
                RegisterState.Success -> {
                    loading = false
                    navController.navigate("login")
                }
                is RegisterState.Error -> {
                    loading = false
                    errorMsg = state.message
                }
                else -> loading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Registre", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        // NOM: Filtre per permetre només lletres i espais
        OutlinedTextField(
            value = nom,
            onValueChange = { if (it.all { c -> c.isLetter() || c.isWhitespace() }) nom = it },
            label = { Text("Nom complet*") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = dni,
            onValueChange = { dni = it },
            label = { Text("Número de DNI/NIE*") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // SELECTOR DATA DOCUMENT
        OutlinedTextField(
            value = dataCaducitatDocument?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Data caducitat document*") },
            trailingIcon = {
                IconButton(onClick = { showDocPicker = true }) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (showDocPicker) {
            ShowDatePicker(
                onDateSelected = { dataCaducitatDocument = it },
                onDismissRequest = { showDocPicker = false }
            )
        }
        Spacer(Modifier.height(8.dp))

        // SELECTOR TIPUS LLICÈNCIA
        val permisos = listOf("AM","A1","A2","A","B1","B", "C1", "C", "D1", "D")
        var expandedLicencia by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = tipusLlicencia,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipus de llicència*") },
                trailingIcon = {
                    IconButton(onClick = { expandedLicencia = !expandedLicencia }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            DropdownMenu(expanded = expandedLicencia, onDismissRequest = { expandedLicencia = false }) {
                permisos.forEach { p ->
                    DropdownMenuItem(text = { Text(p) }, onClick = { tipusLlicencia = p; expandedLicencia = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = dataCaducitatLlicencia?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Data caducitat llicència*") },
            trailingIcon = {
                IconButton(onClick = { showLicenciaPicker = true }) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (showLicenciaPicker) {
            ShowDatePicker(
                onDateSelected = { dataCaducitatLlicencia = it },
                onDismissRequest = { showLicenciaPicker = false }
            )
        }
        Spacer(Modifier.height(8.dp))

        // TARGETA DE CRÈDIT: Validació de 16 dígits
        OutlinedTextField(
            value = numeroTargetaCredit,
            onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 16) numeroTargetaCredit = it },
            label = { Text("Targeta de crèdit* (16 dígits)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = adreca,
            onValueChange = { adreca = it },
            label = { Text("Adreça*") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        NacionalitatDropdown(nacionalitat = nacionalitat, onNacionalitatSelected = { nacionalitat = it })
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correu electrònic*") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contrasenya*") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = null)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // SECCIÓ DE FOTOGRAFIES
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            PhotoButton(fotoDocUri, "DNI") { launcherDoc.launch("image/*") }
            PhotoButton(fotoLlicenciaUri, "Llicència") { launcherLlicencia.launch("image/*") }
            PhotoButton(fotoUsuariUri, "Perfil") { launcherUsuari.launch("image/*") }
        }

        Spacer(Modifier.height(24.dp))

        /**
         * Botó per processar el registre. Inclou validacions de format per al DNI, Email i Targeta.
         */
        Button(
            onClick = {
                val emailPattern = android.util.Patterns.EMAIL_ADDRESS
                val isEmailValid = emailPattern.matcher(email).matches()
                val isCardValid = numeroTargetaCredit.length == 16
                val isDniValid = Pattern.matches("^[0-9]{8}[A-Za-z]$", dni)

                if (nom.isBlank() || !isDniValid || !isEmailValid || !isCardValid ||
                    dataCaducitatDocument == null || tipusLlicencia.isBlank() ||
                    dataCaducitatLlicencia == null || adreca.isBlank() ||
                    nacionalitat.isBlank() || password.isBlank()
                ) {
                    errorMsg = "Verifica que tots els camps siguin correctes (DNI, Email i 16 dígits de targeta)."
                    return@Button
                }

                viewModel.register(
                    nom, dni, dataCaducitatDocument.toString(), tipusLlicencia,
                    dataCaducitatLlicencia.toString(), numeroTargetaCredit, adreca,
                    nacionalitat, email, password,
                    fotoDocUri?.path?.let { File(it) },
                    fotoLlicenciaUri?.path?.let { File(it) },
                    fotoUsuariUri?.path?.let { File(it) }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
            else Text("Registrar-se")
        }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) {
            Text("Tornar a l'inici de sessió")
        }

        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp)) }
    }
}

/**
 * Component visual per seleccionar una fotografia.
 *
 * @param uri URI de la imatge seleccionada. Si és null, mostra la icona de càmera.
 * @param label Text descriptiu sota la icona.
 * @param onClick Acció per obrir la galeria.
 */
@Composable
fun PhotoButton(uri: android.net.Uri?, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clickable { onClick() }
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (uri != null) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
            } else {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(48.dp))
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

/**
 * Diàleg selector de dates que bloqueja les dates passades per garantir que els documents siguin vigents.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDatePicker(
    onDateSelected: (LocalDate) -> Unit,
    onDismissRequest: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= System.currentTimeMillis() - 86400000
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = {
                datePickerState.selectedDateMillis?.let {
                    val date = java.time.Instant.ofEpochMilli(it)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
                    onDateSelected(date)
                }
                onDismissRequest()
            }) { Text("Acceptar") }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) { Text("Cancel·lar") }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

/**
 * Desplegable per triar la nacionalitat carregada des d'un fitxer JSON d'actius.
 */
@Composable
fun NacionalitatDropdown(
    nacionalitat: String,
    onNacionalitatSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val paisos = loadPaisesFromJson(context)
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = nacionalitat,
            onValueChange = {},
            readOnly = true,
            label = { Text("Nacionalitat*") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    Modifier.clickable { expanded = !expanded }
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            paisos.forEach { pais ->
                DropdownMenuItem(
                    text = { Text(pais) },
                    onClick = {
                        onNacionalitatSelected(pais)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * Funció d'utilitat que llegeix el fitxer `paises.json` de la carpeta assets.
 */
fun loadPaisesFromJson(context: Context): List<String> {
    return try {
        val inputStream = context.assets.open("paises.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val jsonArray = JSONArray(jsonString)
        List(jsonArray.length()) { i -> jsonArray.getString(i) }.sorted()
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }
}