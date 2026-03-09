package cat.copernic.mobile.features.auth.data.api

import cat.copernic.mobile.features.auth.domain.LoginRequest
import cat.copernic.mobile.features.auth.domain.LoginResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*
import com.google.gson.annotations.SerializedName
interface AuthApi {

    @Multipart
    @POST("auth/register")
    suspend fun register(
        @Part("nomComplet") nomComplet: RequestBody,
        @Part("dni") dni: RequestBody,
        @Part("dataCaducitatDocument") dataCaducitatDocument: RequestBody,
        @Part("tipusLlicencia") tipusLlicencia: RequestBody,
        @Part("dataCaducitatLlicencia") dataCaducitatLlicencia: RequestBody,
        @Part("numeroTargetaCredit") numeroTargetaCredit: RequestBody,
        @Part("adreca") adreca: RequestBody,
        @Part("nacionalitat") nacionalitat: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part fotoDocument: MultipartBody.Part?,
        @Part fotoLlicencia: MultipartBody.Part?,
        @Part fotoUsuari: MultipartBody.Part?
    ): Response<Unit>


    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    @POST("auth/logout")
    suspend fun logout(): Response<Unit>
    @GET("auth/profile")
    suspend fun getProfile(): Response<UserResponse>

    /**
     * Actualiza el perfil. Usamos PUT para reemplazo completo o PATCH para parcial.
     * He mantenido la estructura Multipart para soportar el envío de nuevas fotos.
     */
    @Multipart
    @PUT("auth/profile")
    suspend fun updateProfile(
        @Part("nomComplet") nomComplet: RequestBody,
        @Part("dni") dni: RequestBody,
        @Part("dataCaducitatDocument") dataCaducitatDocument: RequestBody,
        @Part("tipusLlicencia") tipusLlicencia: RequestBody,
        @Part("dataCaducitatLlicencia") dataCaducitatLlicencia: RequestBody,
        @Part("numeroTargetaCredit") numeroTargetaCredit: RequestBody,
        @Part("adreca") adreca: RequestBody,
        @Part("nacionalitat") nacionalitat: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part fotoDocument: MultipartBody.Part?,
        @Part fotoLlicencia: MultipartBody.Part?,
        @Part fotoUsuari: MultipartBody.Part?
    ): Response<Unit>

// ================= RECUPERAR CONTRASEÑA =================
@POST("auth/recover-password")
suspend fun recoverPassword(@Body request: Map<String, String>): Response<RecoverPasswordResponse>

@POST("auth/reset-password")
suspend fun resetPassword(@Body request: Map<String, String>): Response<RecoverPasswordResponse>
}

data class UserResponse(
    @SerializedName("nomComplet") val nomComplet: String?,
    @SerializedName("dni") val dni: String?,
    @SerializedName("dataCaducitatDocument") val dataCaducitatDocument: String?,
    @SerializedName("tipusLlicencia") val tipusLlicencia: String?,
    @SerializedName("dataCaducitatLlicencia") val dataCaducitatLlicencia: String?,
    @SerializedName("numeroTargetaCredit") val numeroTargetaCredit: String?,
    @SerializedName("adreca") val adreca: String?,
    @SerializedName("nacionalitat") val nacionalitat: String?,
    @SerializedName("email") val email: String?
)
data class RecoverPasswordResponse(
    val message: String
)