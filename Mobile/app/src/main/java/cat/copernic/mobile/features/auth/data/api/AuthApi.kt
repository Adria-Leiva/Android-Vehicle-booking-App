package cat.copernic.mobile.features.auth.data.api

import cat.copernic.mobile.features.auth.domain.LoginRequest
import cat.copernic.mobile.features.auth.domain.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("/auth/logout")
    suspend fun logout(): Response<Unit>
}