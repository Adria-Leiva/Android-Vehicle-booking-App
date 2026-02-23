package cat.copernic.mobile.features.reservation.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cat.copernic.mobile.model.Reserva

import androidx.compose.runtime.*

import androidx.lifecycle.viewModelScope

import cat.copernic.mobile.features.reservation.data.ReservaApiService
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate

class ReservaViewModel: ViewModel() {
    // Estado de la lista
    var reservesList: List<Reserva> by mutableStateOf(listOf())
    var isLoading: Boolean by mutableStateOf(false)
    val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // Esto muestra TODO el JSON en consola
    }
    /*val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()*/
    // 1. Creamos un Gson "inteligente" que sabe traducir textos a LocalDate
    val gsonPersonalizado = GsonBuilder()
        .registerTypeAdapter(LocalDate::class.java, JsonDeserializer { json, _, _ ->
            LocalDate.parse(json.asJsonPrimitive.asString)
        })
        .create()
    // Configuración de Retrofit (Lo ideal es usar un Singleton, pero para empezar así vale)
        /*private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8080/")
        .client(client)// IP especial para acceder al localhost de tu PC desde el emulador
        .addConverterFactory(GsonConverterFactory.create(gsonPersonalizado))
        .build()*/
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8080/")
        // IP especial para acceder al localhost de tu PC desde el emulador
        .addConverterFactory(GsonConverterFactory.create(gsonPersonalizado))
        .build()

    private val apiService = retrofit.create(ReservaApiService::class.java)

    init {
        fetchReserves()
    }
    fun fetchReserves() {
        viewModelScope.launch {
            isLoading = true
            try {
                reservesList = apiService.getReserves()
            } catch (e: Exception) {
                println("DEBUGG_APP: Error making the connection: ${e.message}")
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
}