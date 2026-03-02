package cat.copernic.mobile.features.auth.data.api

import cat.copernic.mobile.features.auth.domain.LoginRequest
import cat.copernic.mobile.features.auth.domain.LoginResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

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
}