package cat.copernic.mobile.features.auth.data.repository

import android.util.Log
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.domain.LoginRequest
import cat.copernic.mobile.core.utils.MultipartHelper
import cat.copernic.mobile.features.auth.domain.LoginResponse
import cat.copernic.mobile.features.profile.ui.UserData
import retrofit2.Response
import java.io.File

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val sessionManager: SessionManager
) {

    // ================= 1. LOGIN =================
    suspend fun login(email: String, password: String): LoginResponse {
        val response = api.login(LoginRequest(email, password))
        if (response.isSuccessful) {
            return response.body() ?: throw Exception("Cuerpo de respuesta vacío")
        } else {
            // Podrías extraer el mensaje de error real del servidor aquí
            throw Exception("Error en la autenticación: ${response.code()}")
        }
    }
    // ================= 2. REGISTER =================
    suspend fun register(
        nomComplet: String, dni: String, dataDoc: String, tipusLic: String,
        dataLic: String, tarjeta: String, adreca: String, nac: String,
        email: String, pass: String, fDoc: File?, fLic: File?, fUsu: File?
    ): Result<Unit> {
        return try {
            val response = api.register(
                nomComplet = MultipartHelper.createRequestBody(nomComplet),
                dni = MultipartHelper.createRequestBody(dni),
                dataCaducitatDocument = MultipartHelper.createRequestBody(dataDoc),
                tipusLlicencia = MultipartHelper.createRequestBody(tipusLic),
                dataCaducitatLlicencia = MultipartHelper.createRequestBody(dataLic),
                numeroTargetaCredit = MultipartHelper.createRequestBody(tarjeta),
                adreca = MultipartHelper.createRequestBody(adreca),
                nacionalitat = MultipartHelper.createRequestBody(nac),
                email = MultipartHelper.createRequestBody(email),
                password = MultipartHelper.createRequestBody(pass),
                fotoDocument = MultipartHelper.createFilePart("fotoDocument", fDoc),
                fotoLlicencia = MultipartHelper.createFilePart("fotoLlicencia", fLic),
                fotoUsuari = MultipartHelper.createFilePart("fotoUsuari", fUsu)
            )
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Error en el registro: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ================= 3. GET CURRENT USER (CORREGIDO) =================
    suspend fun getCurrentUser(): Result<UserData> {
        return try {
            val response = api.getProfile()
            if (response.isSuccessful && response.body() != null) {
                val r = response.body()!!

                // Log para depurar qué está llegando exactamente del servidor
                Log.d("API_SUCCESS", "Datos recibidos: Nom=${r.nomComplet}, Email=${r.email}")

                Result.success(
                    UserData(
                        nom = r.nomComplet ?: "",
                        dni = r.dni ?: "",
                        dataCaducitatDocument = r.dataCaducitatDocument ?: "",
                        tipusLlicencia = r.tipusLlicencia ?: "",
                        dataCaducitatLlicencia = r.dataCaducitatLlicencia ?: "",
                        numeroTargetaCredit = r.numeroTargetaCredit ?: "",
                        adreca = r.adreca ?: "",
                        nacionalitat = r.nacionalitat ?: "",
                        email = r.email ?: ""
                    )
                )
            } else {
                Log.e("API_ERROR", "Error en perfil: ${response.code()} - ${response.errorBody()?.string()}")
                Result.failure(Exception("No se pudo cargar el perfil del servidor"))
            }
        } catch (e: Exception) {
            Log.e("API_EXCEPTION", "Fallo de red: ${e.message}")
            Result.failure(e)
        }
    }

    // ================= 4. UPDATE PROFILE =================
    // AuthRepositoryImpl.kt
    suspend fun updateUser(
        nomComplet: String, dni: String, dataDoc: String, tipusLic: String,
        dataLic: String, tarjeta: String, adreca: String, nac: String,
        email: String, pass: String,
        fDoc: File?, fLic: File?, fUsu: File? // <--- Recibe los 3 archivos
    ): Result<Unit> {
        return try {
            val response = api.updateProfile(
                nomComplet = MultipartHelper.createRequestBody(nomComplet),
                dni = MultipartHelper.createRequestBody(dni),
                dataCaducitatDocument = MultipartHelper.createRequestBody(dataDoc),
                tipusLlicencia = MultipartHelper.createRequestBody(tipusLic),
                dataCaducitatLlicencia = MultipartHelper.createRequestBody(dataLic),
                numeroTargetaCredit = MultipartHelper.createRequestBody(tarjeta),
                adreca = MultipartHelper.createRequestBody(adreca),
                nacionalitat = MultipartHelper.createRequestBody(nac),
                email = MultipartHelper.createRequestBody(email),
                password = MultipartHelper.createRequestBody(pass),
                fotoDocument = MultipartHelper.createFilePart("fotoDocument", fDoc),
                fotoLlicencia = MultipartHelper.createFilePart("fotoLlicencia", fLic),
                fotoUsuari = MultipartHelper.createFilePart("fotoUsuari", fUsu) // <--- Parte clave
            )
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Error al actualizar: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    // ================= 5. LOGOUT =================
    suspend fun logout(): Response<Unit> {
        return try {
            val response = api.logout()
            sessionManager.clearSession()
            response
        } catch (e: Exception) {
            sessionManager.clearSession()
            throw e
        }
    }
}