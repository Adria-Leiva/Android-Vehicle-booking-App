package cat.copernic.mobile.core.network

import android.content.Context
import cat.copernic.mobile.core.session.SessionManager
import okhttp3.OkHttpClient
import cat.copernic.mobile.features.reservation.data.ReservaApiService
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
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

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
    fun getRetrofit(context: Context): Retrofit {

        // 1. Instanciamos el SessionManager y el Interceptor
        val sessionManager = SessionManager(context)
        val authInterceptor = AuthInterceptor(sessionManager)

        // 2. Creamos un cliente OkHttp y le añadimos el interceptor
        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()

        // 3. Construimos Retrofit usando ese cliente
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client) // <--- Esta es la clave
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val reservaService: ReservaApiService = retrofit.create(ReservaApiService::class.java)
}