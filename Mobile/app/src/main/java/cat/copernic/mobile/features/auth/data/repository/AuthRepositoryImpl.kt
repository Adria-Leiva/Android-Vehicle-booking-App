package cat.copernic.mobile.features.auth.data.repository

import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.domain.LoginRequest
import retrofit2.Response
import cat.copernic.mobile.core.utils.MultipartHelper
import java.io.File

class AuthRepositoryImpl(
    private val api: AuthApi
) {

    // ================= LOGIN =================
    suspend fun login(email: String, password: String): String {

        val response = api.login(LoginRequest(email, password))

        if (response.isSuccessful) {
            return response.body()?.role ?: "NONE"
        } else {
            throw Exception("Login incorrecto")
        }
    }

    // ================= REGISTER =================
    suspend fun register(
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
    ): Result<Unit> {
        return try {
            val response = api.register(
                nomComplet = MultipartHelper.createRequestBody(nomComplet),
                dni = MultipartHelper.createRequestBody(dni),
                dataCaducitatDocument = MultipartHelper.createRequestBody(dataCaducitatDocument),
                tipusLlicencia = MultipartHelper.createRequestBody(tipusLlicencia),
                dataCaducitatLlicencia = MultipartHelper.createRequestBody(dataCaducitatLlicencia),
                numeroTargetaCredit = MultipartHelper.createRequestBody(numeroTargetaCredit),
                adreca = MultipartHelper.createRequestBody(adreca),
                nacionalitat = MultipartHelper.createRequestBody(nacionalitat),
                email = MultipartHelper.createRequestBody(email),
                password = MultipartHelper.createRequestBody(password),
                fotoDocument = MultipartHelper.createFilePart("fotoDocument", fotoDocument),
                fotoLlicencia = MultipartHelper.createFilePart("fotoLlicencia", fotoLlicencia),
                fotoUsuari = MultipartHelper.createFilePart("fotoUsuari", fotoUsuari)
            )

            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Error en registro: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun logout(): Response<Unit> {
        return api.logout()
    }
}