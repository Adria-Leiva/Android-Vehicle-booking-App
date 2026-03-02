package cat.copernic.mobile.features.auth.domain

data class LoginRequest(
    val email: String,
    val password: String
)