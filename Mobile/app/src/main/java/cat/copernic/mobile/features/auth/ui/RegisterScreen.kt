@file:Suppress("DEPRECATION")

package cat.copernic.mobile.features.auth.ui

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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import cat.copernic.mobile.R
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.regex.Pattern

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel,
    onBackToLogin: () -> Unit
) {
    val scrollState = rememberScrollState()
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // --- Estats ---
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

    var fotoDocUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoLlicenciaUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoUsuariUri by remember { mutableStateOf<android.net.Uri?>(null) }

    var showDocPicker by remember { mutableStateOf(false) }
    var showLicenciaPicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val launcherDoc = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoDocUri = it }
    val launcherLlicencia = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoLlicenciaUri = it }
    val launcherUsuari = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoUsuariUri = it }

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
        Text(stringResource(R.string.register), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        // NOM
        OutlinedTextField(
            value = nom,
            onValueChange = { if (it.all { c -> c.isLetter() || c.isWhitespace() }) nom = it },
            label = { Text(stringResource(R.string.label_full_name)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // DNI
        OutlinedTextField(
            value = dni,
            onValueChange = { dni = it },
            label = { Text(stringResource(R.string.label_dni)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // DATA CADUCITAT DNI
        OutlinedTextField(
            value = dataCaducitatDocument?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.label_doc_expiry)) },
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

        // TIPUS LLICÈNCIA
        val permisos = listOf("AM","A1","A2","A","B1","B", "C1", "C", "D1", "D")
        var expandedLicencia by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = tipusLlicencia,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.label_license_type)) },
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

        // DATA CADUCITAT LLICÈNCIA
        OutlinedTextField(
            value = dataCaducitatLlicencia?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.label_license_expiry)) },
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

        // TARGETA
        OutlinedTextField(
            value = numeroTargetaCredit,
            onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 16) numeroTargetaCredit = it },
            label = { Text(stringResource(R.string.label_card_number)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // ADREÇA
        OutlinedTextField(
            value = adreca,
            onValueChange = { adreca = it },
            label = { Text(stringResource(R.string.label_address)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // NACIONALITAT (RN29)
        NacionalitatDropdown(nacionalitat = nacionalitat, onNacionalitatSelected = { nacionalitat = it })
        Spacer(Modifier.height(8.dp))

        // EMAIL
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.label_email1)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // PASSWORD
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.btn_password)) },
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

        // SECCIÓ FOTOS
        Text(stringResource(R.string.documentation_section_title), style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            PhotoButton(fotoDocUri, stringResource(R.string.photo_label_dni)) { launcherDoc.launch("image/*") }
            PhotoButton(fotoLlicenciaUri, stringResource(R.string.photo_label_license)) { launcherLlicencia.launch("image/*") }
            PhotoButton(fotoUsuariUri, stringResource(R.string.photo_label_profile)) { launcherUsuari.launch("image/*") }
        }

        Spacer(Modifier.height(24.dp))

        // BOTÓ REGISTRE
        Button(
            onClick = {
                val isEmailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
                val isCardValid = numeroTargetaCredit.length == 16
                val isDniValid = Pattern.matches("^[0-9]{8}[A-Za-z]$", dni)

                if (nom.isBlank() || !isDniValid || !isEmailValid || !isCardValid ||
                    dataCaducitatDocument == null || tipusLlicencia.isBlank() ||
                    dataCaducitatLlicencia == null || adreca.isBlank() ||
                    nacionalitat.isBlank() || password.isBlank()
                ) {
                    // Pots crear un string nou per a aquest error o usar error_generic
                    errorMsg = "Verifica les dades."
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
            else Text(stringResource(R.string.btn_login)) // En el teu XML l'has anomenat btn_login per al registre
        }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_back))
        }

        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp)) }
    }
}

@Composable
fun NacionalitatDropdown(nacionalitat: String, onNacionalitatSelected: (String) -> Unit) {
    val paisos = stringArrayResource(R.array.countries_array).toList().sorted()
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = nacionalitat,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.nationality_label)) },
            trailingIcon = {
                Icon(Icons.Default.ArrowDropDown, null, Modifier.clickable { expanded = !expanded })
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            paisos.forEach { pais ->
                DropdownMenuItem(text = { Text(pais) }, onClick = { onNacionalitatSelected(pais); expanded = false })
            }
        }
    }
}

@Composable
fun PhotoButton(uri: android.net.Uri?, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(80.dp).clickable { onClick() }.padding(4.dp), contentAlignment = Alignment.Center) {
            if (uri != null) Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
            else Icon(Icons.Default.AddAPhoto, null, modifier = Modifier.size(48.dp))
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDatePicker(
    onDateSelected: (LocalDate) -> Unit,
    onDismissRequest: () -> Unit
) {

    val todayMillis = System.currentTimeMillis()

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= todayMillis
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = {
                datePickerState.selectedDateMillis?.let {
                    onDateSelected(
                        java.time.Instant.ofEpochMilli(it)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                    )
                }
                onDismissRequest()
            }) {
                Text(stringResource(R.string.accept))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}