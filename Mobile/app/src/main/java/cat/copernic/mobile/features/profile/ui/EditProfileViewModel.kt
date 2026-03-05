package cat.copernic.mobile.features.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed class EditProfileState {
    object Idle : EditProfileState()
    object Loading : EditProfileState()
    object Success : EditProfileState()
    data class Error(val message: String) : EditProfileState()
    data class UserLoaded(val user: UserData) : EditProfileState()
}

data class UserData(
    val nom: String,
    val dni: String,
    val dataCaducitatDocument: String,
    val tipusLlicencia: String,
    val dataCaducitatLlicencia: String,
    val numeroTargetaCredit: String,
    val adreca: String,
    val nacionalitat: String,
    val email: String,
    val urlFotoDoc: String? = null,
    val urlFotoLic: String? = null,
    val urlFotoPerfil: String? = null
)

class EditProfileViewModel(
    private val repository: AuthRepositoryImpl,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow<EditProfileState>(EditProfileState.Idle)
    val state = _state.asStateFlow()

    init {
        // Al iniciar, cargamos los datos usando el email de la sesión
        loadUserData()
    }

    fun loadUserData() {
        val emailSesion = sessionManager.fetchEmail()

        if (emailSesion == null) {
            _state.value = EditProfileState.Error("No se encontró sesión activa")
            return
        }

        viewModelScope.launch {
            _state.value = EditProfileState.Loading
            // Usamos el repositorio para obtener los datos del servidor
            repository.getCurrentUser().fold(
                onSuccess = { user ->
                    _state.value = EditProfileState.UserLoaded(user)
                },
                onFailure = { e ->
                    _state.value = EditProfileState.Error(e.message ?: "Error al cargar datos")
                }
            )
        }
    }

    fun updateProfile(
        nom: String, dni: String, dataDoc: String, tipusLic: String,
        dataLic: String, tarjeta: String, adreca: String, nac: String,
        email: String, pass: String?, fDoc: File?, fLic: File?, fUsu: File?
    ) {
        viewModelScope.launch {
            _state.value = EditProfileState.Loading

            // Enviamos el password tal cual (si es vacío, el backend mantendrá el anterior)
            repository.updateUser(
                nom, dni, dataDoc, tipusLic, dataLic, tarjeta, adreca, nac, email,
                pass ?: "", fDoc, fLic, fUsu
            ).fold(
                onSuccess = {
                    _state.value = EditProfileState.Success
                    // Recargamos los datos para ver los cambios (incluyendo fotos nuevas)
                    loadUserData()
                },
                onFailure = { e ->
                    _state.value = EditProfileState.Error(e.message ?: "Fallo al actualizar perfil")
                }
            )
        }
    }

    fun logout(onLogoutSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.logout()
                sessionManager.clearSession() // Limpiamos las SharedPreferences
            } catch (_: Exception) {
                // Ignoramos error de red para salir siempre
            } finally {
                onLogoutSuccess()
            }
        }
    }
}