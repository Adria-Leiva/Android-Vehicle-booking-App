package cat.copernic.mobile.core.network


import cat.copernic.mobile.core.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionManager.fetchAuthToken()
        val requestBuilder = chain.request().newBuilder()

        if (!token.isNullOrBlank()) {
            // Log para depurar en el Logcat (Búscalo como "AUTH_DEBUG")
            android.util.Log.d("AUTH_DEBUG", "Añadiendo Token: Bearer $token")
            requestBuilder.addHeader("Authorization", "Bearer $token".trim())
        } else {
            android.util.Log.e("AUTH_DEBUG", "¡OJO! El token está vacío o es nulo")
        }

        return chain.proceed(requestBuilder.build())
    }
}