package cat.copernic.mobile.features.reservation.api
import cat.copernic.mobile.model.Reserva
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ReservaApiRest {
    //Aqui han d'anar els endpoints que es cridaran del backend

    //s'ha de fer el endpoint del backend
    @GET("read/reserves")
    suspend fun obtenirPerClient(email : String) : Response <List<Reserva>>
}