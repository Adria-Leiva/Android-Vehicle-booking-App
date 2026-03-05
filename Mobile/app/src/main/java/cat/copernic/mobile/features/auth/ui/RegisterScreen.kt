@file:Suppress("DEPRECATION")

package cat.copernic.mobile.features.auth.ui

import android.content.Context
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import org.json.JSONArray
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
    val context = LocalContext.current
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // Estados de los campos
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

    // Estados de fotos
    var fotoDocUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoLlicenciaUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoUsuariUri by remember { mutableStateOf<android.net.Uri?>(null) }

    // Estados de DatePicker
    var showDocPicker by remember { mutableStateOf(false) }
    var showLicenciaPicker by remember { mutableStateOf(false) }

    // Estados generales
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    // Launchers para seleccionar fotos
    val launcherDoc = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoDocUri = it }
    val launcherLlicencia = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoLlicenciaUri = it }
    val launcherUsuari = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoUsuariUri = it }

    // Observa el estado del registro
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
        Text("Register", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        // --- Campos obligatorios ---
        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Full Name*") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = dni,
            onValueChange = { dni = it },
            label = { Text("ID Number*") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            isError = !Pattern.matches("^[0-9]{8}[A-Za-z]$", dni) && dni.isNotEmpty()
        )
        Spacer(Modifier.height(8.dp))

        // Fecha caducidad documento
        OutlinedTextField(
            value = dataCaducitatDocument?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Document Expiration Date*") },
            trailingIcon = {
                Icon(Icons.Default.CalendarToday, contentDescription = null, Modifier.clickable { showDocPicker = true })
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (showDocPicker) {
            ShowDatePicker(
                initialDate = LocalDate.now(),
                onDateSelected = { dataCaducitatDocument = it },
                onDismissRequest = { showDocPicker = false }
            )
        }
        Spacer(Modifier.height(8.dp))

        // Dropdown licencia
        val permisos = listOf("AM","A1","A2","A","B1","B", "C1", "C", "D1", "D")
        var expandedLicencia by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = tipusLlicencia,
                onValueChange = {},
                readOnly = true,
                label = { Text("License Type*") },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, Modifier.clickable { expandedLicencia = !expandedLicencia })
                },
                modifier = Modifier.fillMaxWidth()
            )
            DropdownMenu(
                expanded = expandedLicencia,
                onDismissRequest = { expandedLicencia = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                permisos.forEach { permiso ->
                    DropdownMenuItem(
                        text = { Text(permiso) },
                        onClick = {
                            tipusLlicencia = permiso
                            expandedLicencia = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Fecha caducidad licencia
        OutlinedTextField(
            value = dataCaducitatLlicencia?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("License Expiration Date*") },
            trailingIcon = {
                Icon(Icons.Default.CalendarToday, contentDescription = null, Modifier.clickable { showLicenciaPicker = true })
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (showLicenciaPicker) {
            ShowDatePicker(
                initialDate = LocalDate.now(),
                onDateSelected = { dataCaducitatLlicencia = it },
                onDismissRequest = { showLicenciaPicker = false }
            )
        }
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = numeroTargetaCredit,
            onValueChange = { numeroTargetaCredit = it },
            label = { Text("Credit Card Number*") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = adreca,
            onValueChange = { adreca = it },
            label = { Text("Address*") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // Nacionalidad
        NacionalitatDropdown(
            nacionalitat = nacionalitat,
            onNacionalitatSelected = { nacionalitat = it }
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email*") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password*") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        // Fotos
        Row {
            listOf(
                Triple(fotoDocUri, "DNI", launcherDoc),
                Triple(fotoLlicenciaUri, "License", launcherLlicencia),
                Triple(fotoUsuariUri, "User", launcherUsuari)
            ).forEach { (uri, desc, launcher) ->
                Box(
                    Modifier
                        .size(80.dp)
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    uri?.let { u ->
                        val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, u)
                        Image(bitmap.asImageBitmap(), contentDescription = desc, modifier = Modifier.fillMaxSize())
                    } ?: Text(desc)
                }
                Spacer(Modifier.width(8.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        // Botón registrar
        Button(
            onClick = {
                // Validaciones obligatorias
                if (
                    nom.isBlank() || dni.isBlank() || !Pattern.matches("^[0-9]{8}[A-Za-z]$", dni) ||
                    dataCaducitatDocument == null || tipusLlicencia.isBlank() || dataCaducitatLlicencia == null ||
                    numeroTargetaCredit.isBlank() || adreca.isBlank() || nacionalitat.isBlank() ||
                    email.isBlank() || password.isBlank()
                ) {
                    errorMsg = "Todos los campos obligatorios deben ser completados correctamente"
                    return@Button
                }

                viewModel.register(
                    nom,
                    dni,
                    dataCaducitatDocument.toString(),
                    tipusLlicencia,
                    dataCaducitatLlicencia.toString(),
                    numeroTargetaCredit,
                    adreca,
                    nacionalitat,
                    email,
                    password,
                    fotoDocUri?.let { File(it.path!!) },
                    fotoLlicenciaUri?.let { File(it.path!!) },
                    fotoUsuariUri?.let { File(it.path!!) }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Register") }

        Spacer(Modifier.height(8.dp))

        Button(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) { Text("Back to Login") }

        Spacer(Modifier.height(8.dp))
        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (loading) CircularProgressIndicator()
    }
}

// --- Dropdown Nacionalidad ---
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
            label = { Text("Nationality*") },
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

// --- Cargar países desde JSON ---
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

// --- DatePicker funcional ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDatePicker(
    initialDate: LocalDate = LocalDate.now(),
    onDateSelected: (LocalDate) -> Unit,
    onDismissRequest: () -> Unit
) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialDate.toEpochDay() * 24*60*60*1000)
    Dialog(onDismissRequest = onDismissRequest) {
        Surface {
            DatePicker(
                state = pickerState,
                title = { Text("Selecciona la fecha") }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismissRequest) { Text("Cancelar") }
                TextButton(onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val date = LocalDate.ofEpochDay(millis / (24*60*60*1000))
                        onDateSelected(date)
                    }
                    onDismissRequest()
                }) { Text("Aceptar") }
            }
        }
    }
}