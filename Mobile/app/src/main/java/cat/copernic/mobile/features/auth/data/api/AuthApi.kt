package cat.copernic.mobile.features.auth.data.api

import cat.copernic.mobile.features.auth.domain.LoginRequest
import cat.copernic.mobile.features.auth.domain.LoginResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*
import com.google.gson.annotations.SerializedName

/**
 * Interfície que defineix els punts d'accés (endpoints) de l'API per a l'autenticació
 * i la gestió d'usuaris de l'aplicació de lloguer de vehicles.
 * * Utilitza Retrofit per gestionar les peticions de xarxa.
 */
interface AuthApi {

    /**
     * Registra un nou usuari al sistema enviant dades personals i fitxers multimèdia.
     * * @param nomComplet Nom i cognoms de l'usuari.
     * @param dni Document Nacional d'Identitat.
     * @param dataCaducitatDocument Data de venciment del DNI.
     * @param tipusLlicencia Categoria del carnet de conduir (ex: B, A).
     * @param dataCaducitatLlicencia Data de venciment del carnet de conduir.
     * @param numeroTargetaCredit Dades de pagament per al lloguer.
     * @param adreca Adreça de residència.
     * @param nacionalitat País de l'usuari.
     * @param email Correu electrònic (s'utilitzarà com a identificador).
     * @param password Contrasenya d'accés.
     * @param fotoDocument Fitxer d'imatge del DNI (opcional).
     * @param fotoLlicencia Fitxer d'imatge del carnet de conduir (opcional).
     * @param fotoUsuari Foto de perfil de l'usuari (opcional).
     * @return Una [Response] que indica si el registre s'ha realitzat correctament.
     */
    @Multipart
    @POST("auth/register")
    suspend fun register(
        @Part("nomComplet") nomComplet: RequestBody,
        @Part("dni") dni: RequestBody,
        @Part("dataCaducitatDocument") dataCaducitatDocument: RequestBody,
        @Part("tipusLlicencia") tipusLlicencia: RequestBody,
        @Part("dataCaducitatLlicencia") dataCaducitatLlicencia: RequestBody,
        @Part("numeroTargetaCredit") numeroTargetaCredit: RequestBody,
        @Part("adreca") adreca: RequestBody,
        @Part("nacionalitat") nacionalitat: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part fotoDocument: MultipartBody.Part?,
        @Part fotoLlicencia: MultipartBody.Part?,
        @Part fotoUsuari: MultipartBody.Part?
    ): Response<Unit>

    /**
     * Autentica un usuari al sistema.
     * * @param request Objecte que conté les credencials (email i contrasenya).
     * @return [Response] amb el token d'accés i la informació de la sessió a [LoginResponse].
     */
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    /**
     * Tanca la sessió de l'usuari actual i invalida el token.
     * * @return [Response] buida amb el codi d'estat corresponent.
     */
    @POST("auth/logout")
    suspend fun logout(): Response<Unit>

    /**
     * Obté la informació detallada del perfil de l'usuari autenticat.
     * * @return [Response] que conté les dades de l'usuari a [UserResponse].
     */
    @GET("auth/profile")
    suspend fun getProfile(): Response<UserResponse>

    /**
     * Actualitza les dades del perfil de l'usuari, incloent-hi la possibilitat de pujar noves imatges.
     * * @param nomComplet Nom actualitzat.
     * @param dni DNI actualitzat.
     * @param dataCaducitatDocument Nova data de caducitat del DNI.
     * @param tipusLlicencia Nova categoria de la llicència.
     * @param dataCaducitatLlicencia Nova data de caducitat de la llicència.
     * @param numeroTargetaCredit Nova targeta de crèdit.
     * @param adreca Nova adreça de residència.
     * @param nacionalitat Nova nacionalitat.
     * @param email Nou correu electrònic.
     * @param password Nova contrasenya.
     * @param fotoDocument Nova imatge del DNI (opcional).
     * @param fotoLlicencia Nova imatge de la llicència (opcional).
     * @param fotoUsuari Nova foto de perfil (opcional).
     * @return [Response] que confirma si l'actualització ha estat exitosa.
     */
    @Multipart
    @PUT("auth/profile")
    suspend fun updateProfile(
        @Part("nomComplet") nomComplet: RequestBody,
        @Part("dni") dni: RequestBody,
        @Part("dataCaducitatDocument") dataCaducitatDocument: RequestBody,
        @Part("tipusLlicencia") tipusLlicencia: RequestBody,
        @Part("dataCaducitatLlicencia") dataCaducitatLlicencia: RequestBody,
        @Part("numeroTargetaCredit") numeroTargetaCredit: RequestBody,
        @Part("adreca") adreca: RequestBody,
        @Part("nacionalitat") nacionalitat: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part fotoDocument: MultipartBody.Part?,
        @Part fotoLlicencia: MultipartBody.Part?,
        @Part fotoUsuari: MultipartBody.Part?
    ): Response<Unit>

    /**
     * Sol·licita un procés de recuperació de contrasenya enviant un correu a l'usuari.
     * * @param request Mapa que ha de contenir la clau "email".
     * @return [Response] amb un missatge de confirmació a [RecoverPasswordResponse].
     */
    @POST("auth/recover-password")
    suspend fun recoverPassword(@Body request: Map<String, String>): Response<RecoverPasswordResponse>

    /**
     * Estableix una nova contrasenya utilitzant el codi rebut per correu.
     * * @param request Mapa amb les claus "email", "code" (codi de recuperació) i "newPassword".
     * @return [Response] confirmant que la contrasenya s'ha canviat correctament.
     */
    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: Map<String, String>): Response<RecoverPasswordResponse>
}

/**
 * Model de dades que representa la resposta del perfil d'usuari des del servidor.
 * * @property nomComplet Nom complet de l'usuari.
 * @property dni Document d'identitat.
 * @property email Correu electrònic de contacte.
 */
data class UserResponse(
    @SerializedName("nomComplet") val nomComplet: String?,
    @SerializedName("dni") val dni: String?,
    @SerializedName("dataCaducitatDocument") val dataCaducitatDocument: String?,
    @SerializedName("tipusLlicencia") val tipusLlicencia: String?,
    @SerializedName("dataCaducitatLlicencia") val dataCaducitatLlicencia: String?,
    @SerializedName("numeroTargetaCredit") val numeroTargetaCredit: String?,
    @SerializedName("adreca") val adreca: String?,
    @SerializedName("nacionalitat") val nacionalitat: String?,
    @SerializedName("email") val email: String?
)

/**
 * Resposta estàndard per a operacions de recuperació de compte.
 * * @property message Missatge informatiu enviat pel servidor.
 */
data class RecoverPasswordResponse(
    val message: String
)