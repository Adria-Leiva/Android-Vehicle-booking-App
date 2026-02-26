package cat.copernic.mobile.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class RegisterViewModel(
    private val repository: AuthRepositoryImpl
) : ViewModel() {

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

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
            _registerState.value =
                if (result.isSuccess) RegisterState.Success
                else RegisterState.Error(result.exceptionOrNull()?.message ?: "Error en registro")
        }
    }
}