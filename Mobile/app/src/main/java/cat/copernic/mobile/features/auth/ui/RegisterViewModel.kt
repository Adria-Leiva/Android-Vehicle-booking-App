package cat.copernic.mobile.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * Representa els diferents estats del procés de registre.
 */
sealed class RegisterState {
    /** Estat inicial abans de realitzar cap acció. */
    object Idle : RegisterState()

    /** Indica que la petició de registre s'està processant al servidor. */
    object Loading : RegisterState()

    /** Indica que el registre s'ha completat correctament. */
    object Success : RegisterState()

    /** * Indica que s'ha produït un error durant el registre.
     * @property message Missatge descriptiu de l'error.
     */
    data class Error(val message: String) : RegisterState()
}

/**
 * ViewModel encarregat de gestionar la lògica de negoci per al registre de nous usuaris.
 *
 * Actua com a pont entre la [RegisterScreen] i el [AuthRepositoryImpl], gestionant
 * l'estat de la interfície mitjançant un flux de dades ([StateFlow]).
 *
 * @property repository Instància del repositori d'autenticació per realitzar les operacions de xarxa.
 */
class RegisterViewModel(
    private val repository: AuthRepositoryImpl
) : ViewModel() {

    /**
     * Estat intern del registre, representat com un flux de dades mutable.
     */
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)

    /**
     * Flux de dades d'exposició pública per a la UI. Permet observar els canvis
     * en el procés de registre (càrrega, èxit o error).
     */
    val registerState: StateFlow<RegisterState> = _registerState

    /**
     * Executa la petició de registre enviant tota la informació de l'usuari i els fitxers de documentació.
     *
     * Aquesta funció s'executa en una corrutina dins de l'àmbit del ViewModel ([viewModelScope]).
     *
     * @param nomComplet Nom i cognoms del nou usuari.
     * @param dni Número d'identificació (DNI/NIE).
     * @param dataCaducitatDocument Data de venciment del document d'identitat.
     * @param tipusLlicencia Categoria del carnet de conduir (ex: B).
     * @param dataCaducitatLlicencia Data de venciment del carnet de conduir.
     * @param numeroTargetaCredit Número de 16 dígits de la targeta de crèdit.
     * @param adreca Domicili de l'usuari.
     * @param nacionalitat País d'origen de l'usuari.
     * @param email Correu electrònic per a l'accés.
     * @param password Contrasenya per al compte.
     * @param fotoDocument Fitxer d'imatge del DNI.
     * @param fotoLlicencia Fitxer d'imatge del carnet de conduir.
     * @param fotoUsuari Fitxer d'imatge de la foto de perfil.
     */
    fun register(
        nomComplet: String,
        dni: String,
        dataCaducitatDocument: String,
        tipusLlicencia: String,
        dataCaducitatLlicencia: String,
        numeroTargetaCredit: String,
        adreca: String,
        nacionalitat: String,
        email: String,
        password: String,
        fotoDocument: File?,
        fotoLlicencia: File?,
        fotoUsuari: File?
    ) {
        viewModelScope.launch {
            // Canviem l'estat a càrrega
            _registerState.value = RegisterState.Loading

            val result = repository.register(
                nomComplet,
                dni,
                dataCaducitatDocument,
                tipusLlicencia,
                dataCaducitatLlicencia,
                numeroTargetaCredit,
                adreca,
                nacionalitat,
                email,
                password,
                fotoDocument,
                fotoLlicencia,
                fotoUsuari
            )

            // Actualitzem l'estat segons el resultat del repositori
            _registerState.value = if (result.isSuccess) {
                RegisterState.Success
            } else {
                RegisterState.Error(result.exceptionOrNull()?.message ?: "Error en el registre")
            }
        }
    }
}