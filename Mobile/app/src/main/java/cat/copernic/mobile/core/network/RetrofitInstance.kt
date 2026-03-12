package cat.copernic.mobile.core.network

import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.reservation.api.ReservaApiService

import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate

object RetrofitInstance {

    private const val BASE_URL = "http://10.0.2.2:8080/"

    /**
     * Ahora necesitamos el contexto para inicializar el SessionManager
     * y poder recuperar el Token de las SharedPreferences.
     */
    private val gson = GsonBuilder()
        .registerTypeAdapter(LocalDate::class.java, JsonDeserializer { json, _, _ ->
            LocalDate.parse(json.asJsonPrimitive.asString)
        })
        .create()

    // Se inicializa en MainActivity
    lateinit var sessionManager: SessionManager

    // Añadimos un interceptor de Logs para ver los errores 400 en la consola
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.HEADERS // Verás los Headers en el Logcat
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager)) // ✅ Tu interceptor actual
            .addInterceptor(loggingInterceptor) // ✅ Para ver qué enviamos exactamente
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient) // ✅ Conecta el cliente con el interceptor
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val authApi: cat.copernic.mobile.features.auth.data.api.AuthApi by lazy {
        retrofit.create(cat.copernic.mobile.features.auth.data.api.AuthApi::class.java)
    }

    val reservaService: ReservaApiService by lazy {
        retrofit.create(ReservaApiService::class.java)
    }
}