@file:Suppress("DEPRECATION")

package cat.copernic.mobile.features.auth.ui

import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.io.File
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Campos de registro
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

    // Contraseña visible
    var passwordVisible by remember { mutableStateOf(false) }

    // Fotos
    var fotoDocUri by remember { mutableStateOf<Uri?>(null) }
    var fotoLlicenciaUri by remember { mutableStateOf<Uri?>(null) }
    var fotoUsuariUri by remember { mutableStateOf<Uri?>(null) }

    // Estados
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    // Pickers
    val launcherDoc = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        fotoDocUri = it
    }
    val launcherLlicencia = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        fotoLlicenciaUri = it
    }
    val launcherUsuari = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        fotoUsuariUri = it
    }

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
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Registro", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(nom, { nom = it }, label = { Text("Nombre completo") }, singleLine = true)
        OutlinedTextField(dni, { dni = it }, label = { Text("Número de identificación") }, singleLine = true)
        OutlinedTextField(dataCaducitatDocument, { dataCaducitatDocument = it }, label = { Text("Fecha caducidad documento") }, singleLine = true)
        OutlinedTextField(tipusLlicencia, { tipusLlicencia = it }, label = { Text("Tipo de licencia") }, singleLine = true)
        OutlinedTextField(dataCaducitatLlicencia, { dataCaducitatLlicencia = it }, label = { Text("Fecha caducidad licencia") }, singleLine = true)
        OutlinedTextField(numeroTargetaCredit, { numeroTargetaCredit = it }, label = { Text("Número tarjeta de crédito") }, singleLine = true)
        OutlinedTextField(adreca, { adreca = it }, label = { Text("Dirección domicilio") }, singleLine = true)

        // Dropdown de nacionalidades
        NacionalitatDropdown(
            nacionalitat = nacionalitat,
            onNacionalitatSelected = { nacionalitat = it }
        )

        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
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
                        contentDescription = if (passwordVisible) "Ocultar" else "Mostrar"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(Modifier.height(16.dp))
        // Fotos
        Row {
            Box(Modifier.size(80.dp).clickable { launcherDoc.launch("image/*") }) {
                fotoDocUri?.let { uri ->
                    val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    Image(bitmap.asImageBitmap(), contentDescription = "DNI", modifier = Modifier.fillMaxSize())
                } ?: Text("DNI")
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(80.dp).clickable { launcherLlicencia.launch("image/*") }) {
                fotoLlicenciaUri?.let { uri ->
                    val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    Image(bitmap.asImageBitmap(), contentDescription = "Licencia", modifier = Modifier.fillMaxSize())
                } ?: Text("Licencia")
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(80.dp).clickable { launcherUsuari.launch("image/*") }) {
                fotoUsuariUri?.let { uri ->
                    val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    Image(bitmap.asImageBitmap(), contentDescription = "Usuario", modifier = Modifier.fillMaxSize())
                } ?: Text("Usuario")
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = {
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
        }) {
            Text("Registrar")
        }

        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (loading) CircularProgressIndicator()
    }
}

@Composable
fun NacionalitatDropdown(
    nacionalitat: String,
    onNacionalitatSelected: (String) -> Unit
) {
    val paisos = remember {
        Locale.getISOCountries().map { code ->
            Locale("", code).displayCountry
        }.sorted()
    }

    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = nacionalitat,
            onValueChange = {},
            readOnly = true,
            label = { Text("Nacionalidad") },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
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