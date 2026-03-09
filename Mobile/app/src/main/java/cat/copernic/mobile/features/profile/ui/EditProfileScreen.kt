@file:Suppress("DEPRECATION")

package cat.copernic.mobile.features.profile.ui

import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import cat.copernic.mobile.core.navigation.AppRoutes
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.NacionalitatDropdown
import cat.copernic.mobile.features.auth.ui.ShowDatePicker
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.log

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun EditProfileScreen(
    navController: NavHostController,
    editProfileViewModel: EditProfileViewModel,
    loginViewModel: LoginViewModel,
    onLogoutSuccess: () -> Unit // <--- Callback para avisar al NavGraph del correcte logout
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

    // Uris para nuevas fotos
    var fotoDocUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoLlicenciaUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoUsuariUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val launcherDoc = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoDocUri = it }
    val launcherLlicencia = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoLlicenciaUri = it }
    val launcherUsuari = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoUsuariUri = it }

    var showDocPicker by remember { mutableStateOf(false) }
    var showLicenciaPicker by remember { mutableStateOf(false) }

    val state by editProfileViewModel.state.collectAsStateWithLifecycle()
    val currentState = state

    // Cargar usuario al iniciar
    LaunchedEffect(Unit) {
        editProfileViewModel.getCurrentUser()
    }

    // Gestión de estado y navegación
    LaunchedEffect(currentState) {
        when (currentState) {
            is EditProfileState.UserLoaded -> {
                val user = currentState.user
                nom = user.nom
                dni = user.dni
                adreca = user.adreca
                email = user.email
                nacionalitat = user.nacionalitat
                tipusLlicencia = user.tipusLlicencia
                numeroTargetaCredit = user.numeroTargetaCredit
                dataCaducitatDocument = try { LocalDate.parse(user.dataCaducitatDocument) } catch (_: Exception) { null }
                dataCaducitatLlicencia = try { LocalDate.parse(user.dataCaducitatLlicencia) } catch (_: Exception) { null }
            }
            is EditProfileState.Success -> {
                navController.navigate(AppRoutes.VEHICLE_LIST) {
                    popUpTo(AppRoutes.EDIT_PROFILE) { inclusive = true }
                }
            }
            is EditProfileState.Error -> {
                Toast.makeText(context, currentState.message, Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Editar Perfil", style = MaterialTheme.typography.headlineMedium)

        if (state is EditProfileState.Loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp))
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = nom, onValueChange = { nom = it }, label = { Text("Nombre Completo*") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(value = dni, onValueChange = { dni = it }, readOnly = true, enabled = false, label = { Text("Número de Identificación*") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = dataCaducitatDocument?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Fecha Caducidad Documento*") },
            trailingIcon = { IconButton(onClick = { showDocPicker = true }) { Icon(Icons.Default.CalendarToday, null) } },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        LlicenciaDropdown(seleccionada = tipusLlicencia, onLlicenciaSelected = { tipusLlicencia = it })
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = dataCaducitatLlicencia?.format(dateFormatter) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Fecha Caducidad Licencia*") },
            trailingIcon = { IconButton(onClick = { showLicenciaPicker = true }) { Icon(Icons.Default.CalendarToday, null) } },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = numeroTargetaCredit,
            onValueChange = { numeroTargetaCredit = it },
            label = { Text("Número de Tarjeta*") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(value = adreca, onValueChange = { adreca = it }, label = { Text("Dirección*") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        NacionalitatDropdown(nacionalitat = nacionalitat, onNacionalitatSelected = { nacionalitat = it })
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (Usuario)*") }, modifier = Modifier.fillMaxWidth(), enabled = false)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Nueva Contraseña (vacío para no cambiar)") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Text("Documentación y Foto de Perfil", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            PhotoSelector(uri = fotoDocUri, label = "DNI", onSelect = { launcherDoc.launch("image/*") })
            PhotoSelector(uri = fotoLlicenciaUri, label = "Licencia", onSelect = { launcherLlicencia.launch("image/*") })
            PhotoSelector(uri = fotoUsuariUri, label = "Perfil", onSelect = { launcherUsuari.launch("image/*") })
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                val dateDocStr = dataCaducitatDocument?.toString() ?: ""
                val dateLicStr = dataCaducitatLlicencia?.toString() ?: ""
                val passwordAEnviar = password.ifEmpty { "" }

                editProfileViewModel.updateProfile(
                    nom = nom,
                    dni = dni,
                    dataDoc = dateDocStr,
                    tipusLic = tipusLlicencia,
                    dataLic = dateLicStr,
                    tarjeta = numeroTargetaCredit,
                    adreca = adreca,
                    nac = nacionalitat,
                    email = email,
                    pass = passwordAEnviar,
                    fotoDoc = fotoDocUri?.toFile(context),
                    fotoLicencia = fotoLlicenciaUri?.toFile(context),
                    fotoUsuario = fotoUsuariUri?.toFile(context)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = state !is EditProfileState.Loading && nom.isNotBlank() && dni.isNotBlank()
        ) {
            Text("Guardar Cambios")
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                // Pasamos el bloque de navegación como el parámetro 'onLogoutSuccess'
                editProfileViewModel.logout {
                    onLogoutSuccess()
                    loginViewModel.logout()
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, null)
            Spacer(Modifier.width(8.dp))
            Text("Cerrar Sesión")
        }

        // Modales de fecha
        if (showDocPicker) {
            ShowDatePicker(
                initialDate = dataCaducitatDocument ?: LocalDate.now(),
                onDateSelected = { dataCaducitatDocument = it; showDocPicker = false },
                onDismissRequest = { showDocPicker = false }
            )
        }
        if (showLicenciaPicker) {
            ShowDatePicker(
                initialDate = dataCaducitatLlicencia ?: LocalDate.now(),
                onDateSelected = { dataCaducitatLlicencia = it; showLicenciaPicker = false },
                onDismissRequest = { showLicenciaPicker = false }
            )
        }
    }
}

@Composable
fun LlicenciaDropdown(
    seleccionada: String,
    onLlicenciaSelected: (String) -> Unit
) {
    val opciones = listOf("AM","A1","A2","A","B1","B", "C1", "C", "D1", "D")
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = seleccionada,
            onValueChange = {},
            readOnly = true,
            label = { Text("Tipo de Licencia*") },
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onLlicenciaSelected(opcion)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun PhotoSelector(uri: android.net.Uri?, label: String, onSelect: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember(uri) {
        uri?.let {
            try {
                if (Build.VERSION.SDK_INT < 28) {
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                } else {
                    val source = android.graphics.ImageDecoder.createSource(context.contentResolver, it)
                    android.graphics.ImageDecoder.decodeBitmap(source)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .clickable { onSelect() }
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(bitmap = bitmap.asImageBitmap(), contentDescription = label, modifier = Modifier.fillMaxSize())
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxSize(),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.padding(24.dp))
                }
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

fun android.net.Uri.toFile(context: android.content.Context): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(this) ?: return null
        val tempFile = File.createTempFile("upload_${System.currentTimeMillis()}", ".jpg", context.cacheDir)
        tempFile.outputStream().use { output -> inputStream.copyTo(output) }
        tempFile
    } catch (e: Exception) {
        android.util.Log.e("FILE_ERROR", "Error al convertir URI a File", e)
        null
    }
}