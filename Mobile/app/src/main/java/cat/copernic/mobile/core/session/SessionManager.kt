package cat.copernic.mobile.core.session // <--- Mira bien este paquete

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val USER_TOKEN = "user_token"
        private const val USER_EMAIL = "user_email"
    }

    fun saveSession(token: String, email: String) {
        prefs.edit {
            putString(USER_TOKEN, token)
            putString(USER_EMAIL, email)
        }
    }

    fun fetchAuthToken(): String? = prefs.getString(USER_TOKEN, null)

    // ESTA ES LA FUNCIÓN QUE TE FALLA
    fun fetchEmail(): String? = prefs.getString(USER_EMAIL, null)

    fun clearSession() {
        prefs.edit { clear() }
    }
}