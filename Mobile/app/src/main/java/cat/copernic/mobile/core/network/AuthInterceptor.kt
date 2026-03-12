package cat.copernic.mobile.core.network


import cat.copernic.mobile.core.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = sessionManager.fetchAuthToken()
        val requestBuilder = request.newBuilder()

        // Solo añadir token si existe y no es un endpoint público
        val isPublicEndpoint = request.url.encodedPath.contains("/auth/recover-password") ||
                request.url.encodedPath.contains("/auth/login") ||
                request.url.encodedPath.contains("/auth/register")

        if (!token.isNullOrBlank() && !isPublicEndpoint) {
            android.util.Log.d("AUTH_DEBUG", "Añadiendo Token: Bearer $token")
            requestBuilder.addHeader("Authorization", "Bearer $token")
        } else if (!isPublicEndpoint) {
            android.util.Log.e("AUTH_DEBUG", "¡OJO! El token está vacío o es nulo")
        }

        return chain.proceed(requestBuilder.build())
    }
}