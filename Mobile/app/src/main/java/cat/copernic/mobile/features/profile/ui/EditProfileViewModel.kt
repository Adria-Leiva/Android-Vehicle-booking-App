package cat.copernic.mobile.features.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * Defineix els estats possibles per a la pantalla d'edició de perfil.
 */
sealed class EditProfileState {
    /** Estat inicial. */
    object Idle : EditProfileState()

    /** Indica que s'està realitzant una operació de xarxa (càrrega o actualització). */
    object Loading : EditProfileState()

    /** Indica que l'actualització del perfil s'ha realitzat amb èxit. */
    object Success : EditProfileState()

    /**
     * Estat d'error.
     * @property message Descripció de l'error produït.
     */
    data class Error(val message: String) : EditProfileState()

    /**
     * Indica que les dades de l'usuari s'han carregat correctament des del servidor.
     * @property user Objecte amb tota la informació de l'usuari.
     */
    data class UserLoaded(val user: UserData) : EditProfileState()
}

/**
 * Model de dades que representa la informació del perfil d'usuari.
 */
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

/**
 * ViewModel que gestiona la lògica de l'edició del perfil d'usuari.
 * * S'encarrega de recuperar les dades actuals, processar les actualitzacions
 * (incloent-hi fitxers multimèdia) i gestionar el tancament de la sessió.
 *
 * @property repository Repositori d'autenticació per a les crides a l'API.
 * @property sessionManager Gestor de la sessió local (SharedPreferences/DataStore).
 */
class EditProfileViewModel(
    private val repository: AuthRepositoryImpl,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow<EditProfileState>(EditProfileState.Idle)

    /**
     * Flux d'estat que exposa la situació actual de la pantalla cap a la UI.
     */
    val state = _state.asStateFlow()

    init {
        // En instanciar el ViewModel, carreguem les dades automàticament.
        loadUserData()
    }

    /**
     * Obté les dades de l'usuari actual mitjançant el repositori.
     * Actualitza l'estat a [EditProfileState.UserLoaded] en cas d'èxit.
     */
    fun getCurrentUser() {
        viewModelScope.launch {
            _state.value = EditProfileState.Loading
            try {
                val result = repository.getCurrentUser()
                if (result.isSuccess) {
                    _state.value = EditProfileState.UserLoaded(result.getOrNull()!!)
                } else {
                    _state.value = EditProfileState.Error(result.exceptionOrNull()?.message ?: "Error desconegut")
                }
            } catch (e: Exception) {
                _state.value = EditProfileState.Error(e.message ?: "Error en carregar l'usuari")
            }
        }
    }

    /**
     * Carrega les dades inicials verificant primer si existeix un correu a la sessió activa.
     */
    fun loadUserData() {
        val emailSesion = sessionManager.fetchEmail()

        if (emailSesion == null) {
            _state.value = EditProfileState.Error("No s'ha trobat cap sessió activa")
            return
        }

        viewModelScope.launch {
            _state.value = EditProfileState.Loading
            repository.getCurrentUser().fold(
                onSuccess = { user ->
                    _state.value = EditProfileState.UserLoaded(user)
                },
                onFailure = { e ->
                    _state.value = EditProfileState.Error(e.message ?: "Error en carregar les dades")
                }
            )
        }
    }

    /**
     * Envia les modificacions del perfil al servidor.
     * * @param nom Nom de l'usuari.
     * @param dni DNI de l'usuari.
     * @param dataDoc Data de caducitat del DNI.
     * @param tipusLic Tipus de llicència de conduir.
     * @param dataLic Data de caducitat de la llicència.
     * @param tarjeta Número de targeta de crèdit.
     * @param adreca Adreça postal.
     * @param nac Nacionalitat.
     * @param email Correu electrònic.
     * @param pass Nova contrasenya (opcional).
     * @param fotoDoc Fitxer de la foto del DNI (opcional).
     * @param fotoLicencia Fitxer de la foto de la llicència (opcional).
     * @param fotoUsuario Fitxer de la foto de perfil (opcional).
     */
    fun updateProfile(
        nom: String,
        dni: String,
        dataDoc: String,
        tipusLic: String,
        dataLic: String,
        tarjeta: String,
        adreca: String,
        nac: String,
        email: String,
        pass: String,
        fotoDoc: File?,
        fotoLicencia: File?,
        fotoUsuario: File?
    ) {
        viewModelScope.launch {
            _state.value = EditProfileState.Loading
            try {
                val result = repository.updateUser(
                    nom, dni, dataDoc, tipusLic,
                    dataLic, tarjeta, adreca, nac,
                    email, pass, fotoDoc, fotoLicencia, fotoUsuario
                )

                if (result.isSuccess) {
                    // Si l'actualització té èxit, refresquem les dades de l'usuari carregat
                    val currentUserResult = repository.getCurrentUser()
                    currentUserResult.onSuccess { user ->
                        _state.value = EditProfileState.UserLoaded(user)
                        _state.value = EditProfileState.Success
                    }.onFailure { error ->
                        _state.value = EditProfileState.Error(error.message ?: "Error en carregar l'usuari actualitzat")
                    }
                } else {
                    _state.value = EditProfileState.Error(result.exceptionOrNull()?.message ?: "Error en actualitzar")
                }

            } catch (e: Exception) {
                _state.value = EditProfileState.Error(e.message ?: "Error inesperat")
            }
        }
    }

    /**
     * Tanca la sessió de l'usuari actual, netejant el repositori, el gestor de sessions i l'estat del ViewModel.
     * * @param onLogoutSuccess Callback per notificar a la UI que el tancament ha finalitzat.
     */
    fun logout(onLogoutSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.logout()
                sessionManager.clearSession()
                // Netegem l'estat per evitar que dades sensibles quedin en memòria
                _state.value = EditProfileState.Idle
            } catch (_: Exception) {
                // Ignorem errors de xarxa en el tancament per permetre la sortida local
            } finally {
                onLogoutSuccess()
            }
        }
    }
}