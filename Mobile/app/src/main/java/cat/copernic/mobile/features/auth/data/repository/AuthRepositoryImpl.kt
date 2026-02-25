package cat.copernic.mobile.features.auth.data.repository

import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.domain.AuthRepository
import cat.copernic.mobile.features.auth.domain.LoginRequest
import cat.copernic.mobile.features.auth.domain.LoginResponse
import retrofit2.Response
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi
) : AuthRepository {

    override suspend fun login(email: String, password: String): Response<LoginResponse> {
        val request = LoginRequest(email, password)
        return api.login(request)
    }

    override suspend fun logout(): Response<Unit> {
        return api.logout()
    }
}