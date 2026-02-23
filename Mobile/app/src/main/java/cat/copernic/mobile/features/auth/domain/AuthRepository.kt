package cat.copernic.mobile.features.auth.domain

import retrofit2.Response

interface AuthRepository {
    suspend fun login(email: String, password: String): Response<LoginResponse>
    suspend fun logout(): Response<Unit>
}