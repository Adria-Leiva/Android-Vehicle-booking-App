package cat.copernic.mobile.core.network


import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.reservation.data.ReservaApiService
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate

object RetrofitInstance {

    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val gson = GsonBuilder()
        .registerTypeAdapter(LocalDate::class.java, JsonDeserializer { json: com.google.gson.JsonElement, _, _ ->
            LocalDate.parse(json.asJsonPrimitive.asString)
        })
        .create()

    // Debes inyectar tu SessionManager aquí
    lateinit var sessionManager: SessionManager

    private val okHttpClient by lazy {
        okhttp3.OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)  // ✅ Interceptor agregado
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val reservaService: ReservaApiService by lazy {
        retrofit.create(ReservaApiService::class.java)
    }
}