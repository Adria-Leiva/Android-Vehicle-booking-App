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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.navigation.NavController
import org.json.JSONArray
import java.io.File

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel,
    onBackToLogin: () -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Estados de los campos
    var nom by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var dataCaducitatDocument by remember { mutableStateOf("") }
    var tipusLlicencia by remember { mutableStateOf("") }
    var dataCaducitatLlicencia by remember { mutableStateOf("") }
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

        // Campos de texto

        val fields = listOf(
            Triple("Full Name", { value: String -> nom = value }, nom),
            Triple("ID Number", { value: String -> dni = value }, dni),
            Triple("Document Expiration Date", { value: String -> dataCaducitatDocument = value }, dataCaducitatDocument),
            Triple("License Type", { value: String -> tipusLlicencia = value }, tipusLlicencia),
            Triple("License Expiration Date", { value: String -> dataCaducitatLlicencia = value }, dataCaducitatLlicencia),
            Triple("Credit Card Number", { value: String -> numeroTargetaCredit = value }, numeroTargetaCredit),
            Triple("Address", { value: String -> adreca = value }, adreca),
            Triple("Email", { value: String -> email = value }, email)
        )

        fields.forEach { (label, setter, value) ->
            OutlinedTextField(
                value = value,
                onValueChange = setter,
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }
        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide" else "Show"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // Dropdown nacionalidad
        NacionalitatDropdown(
            nacionalitat = nacionalitat,
            onNacionalitatSelected = { selected: String -> nacionalitat = selected }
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
                viewModel.register(
                    nom,
                    dni,
                    dataCaducitatDocument,
                    tipusLlicencia,
                    dataCaducitatLlicencia,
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

        // Botón volver al login
        Button(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) { Text("Back to Login") }

        Spacer(Modifier.height(8.dp))

        // Mensaje de error
        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (loading) CircularProgressIndicator()
    }
}

// Dropdown de nacionalidad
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
            onValueChange = {}, // read-only
            readOnly = true,
            label = { Text("Nationality") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown",
                    modifier = Modifier.clickable { expanded = !expanded }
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
// Función para cargar países desde JSON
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