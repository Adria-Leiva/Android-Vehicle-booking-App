package cat.copernic.mobile.features.auth.domain

data class LoginResponse(
    val token: String,
    val role: String
)
