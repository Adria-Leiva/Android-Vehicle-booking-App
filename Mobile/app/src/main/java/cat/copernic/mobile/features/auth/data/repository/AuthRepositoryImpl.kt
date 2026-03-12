package cat.copernic.mobile.features.auth.data.repository

import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.domain.LoginRequest
import cat.copernic.mobile.core.utils.MultipartHelper
import cat.copernic.mobile.features.auth.domain.LoginResponse
import cat.copernic.mobile.features.profile.ui.UserData
import retrofit2.Response
import java.io.File

/**
 * Implementació del repositori d'autenticació.
 *
 * Aquesta classe gestiona les operacions d'accés, registre i manteniment del perfil
 * d'usuari, actuant com a mediador entre l'API de xarxa [AuthApi] i la gestió
 * de sessions local [SessionManager].
 *
 * @property api Instància de l'interfície Retrofit per a les crides a l'API.
 * @property sessionManager Gestor per emmagatzemar o netejar les dades de sessió localment.
 */
class AuthRepositoryImpl(
    private val api: AuthApi,
    private val sessionManager: SessionManager
) {

    /**
     * Realitza l'inici de sessió de l'usuari.
     *
     * @param email Correu electrònic de l'usuari.
     * @param password Contrasenya de l'usuari.
     * @return [LoginResponse] amb les dades de sessió si l'operació té èxit.
     * @throws Exception Si la resposta és buida o si el servidor retorna un codi d'error.
     */
    suspend fun login(email: String, password: String): LoginResponse {
        val response = api.login(LoginRequest(email, password))
        if (response.isSuccessful) {
            return response.body() ?: throw Exception("AUTH_ERROR_EMPTY_BODY")
        } else {
            throw Exception("AUTH_ERROR_CODE_${response.code()}")
        }
    }

    /**
     * Registra un nou usuari amb les seves dades personals i documentació del conductor.
     *
     * @param nomComplet Nom i cognoms del client.
     * @param dni Document Nacional d'Identitat o NIE.
     * @param dataDoc Data de caducitat del document d'identitat.
     * @param tipusLic Tipus de llicència de conduir (ex. B, A1).
     * @param dataLic Data de caducitat de la llicència de conduir.
     * @param tarjeta Número de la targeta de crèdit per als pagaments.
     * @param adreca Adreça postal del conductor.
     * @param nac Nacionalitat de l'usuari.
     * @param email Correu electrònic per al compte.
     * @param pass Contrasenya per al compte.
     * @param fDoc Fitxer d'imatge del DNI.
     * @param fLic Fitxer d'imatge de la llicència de conduir.
     * @param fUsu Fitxer d'imatge de la foto de perfil.
     * @return [Result] amb èxit (Unit) o un error si el registre falla.
     */
    suspend fun register(
        nomComplet: String, dni: String, dataDoc: String, tipusLic: String,
        dataLic: String, tarjeta: String, adreca: String, nac: String,
        email: String, pass: String, fDoc: File?, fLic: File?, fUsu: File?
    ): Result<Unit> {
        return try {
            val response = api.register(
                nomComplet = MultipartHelper.createRequestBody(nomComplet),
                dni = MultipartHelper.createRequestBody(dni),
                dataCaducitatDocument = MultipartHelper.createRequestBody(dataDoc),
                tipusLlicencia = MultipartHelper.createRequestBody(tipusLic),
                dataCaducitatLlicencia = MultipartHelper.createRequestBody(dataLic),
                numeroTargetaCredit = MultipartHelper.createRequestBody(tarjeta),
                adreca = MultipartHelper.createRequestBody(adreca),
                nacionalitat = MultipartHelper.createRequestBody(nac),
                email = MultipartHelper.createRequestBody(email),
                password = MultipartHelper.createRequestBody(pass),
                fotoDocument = MultipartHelper.createFilePart("fotoDocument", fDoc),
                fotoLlicencia = MultipartHelper.createFilePart("fotoLlicencia", fLic),
                fotoUsuari = MultipartHelper.createFilePart("fotoUsuari", fUsu)
            )
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("AUTH_ERROR_REGISTER_${response.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obté les dades del perfil de l'usuari que ha iniciat la sessió.
     *
     * @return [Result] amb l'objecte [UserData] que conté la informació del perfil,
     * o un error si la càrrega falla.
     */
    suspend fun getCurrentUser(): Result<UserData> {
        return try {
            val response = api.getProfile()
            if (response.isSuccessful && response.body() != null) {
                val r = response.body()!!
                Result.success(
                    UserData(
                        nom = r.nomComplet ?: "",
                        dni = r.dni ?: "",
                        dataCaducitatDocument = r.dataCaducitatDocument ?: "",
                        tipusLlicencia = r.tipusLlicencia ?: "",
                        dataCaducitatLlicencia = r.dataCaducitatLlicencia ?: "",
                        numeroTargetaCredit = r.numeroTargetaCredit ?: "",
                        adreca = r.adreca ?: "",
                        nacionalitat = r.nacionalitat ?: "",
                        email = r.email ?: ""
                    )
                )
            } else {
                Result.failure(Exception("AUTH_ERROR_PROFILE_LOAD"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualitza la informació del perfil de l'usuari existent.
     *
     * Permet modificar tant dades de text com renovar les imatges de la documentació.
     *
     * @param nomComplet Nom actualitzat.
     * @param dni DNI actualitzat.
     * @param dataDoc Nova data de caducitat del DNI.
     * @param tipusLic Nova categoria de llicència.
     * @param dataLic Nova data de caducitat de llicència.
     * @param tarjeta Nova targeta de crèdit.
     * @param adreca Nova adreça de residència.
     * @param nac Nova nacionalitat.
     * @param email Nou correu electrònic.
     * @param pass Nova contrasenya.
     * @param fDoc Nova foto del DNI (opcional).
     * @param fLic Nova foto de la llicència (opcional).
     * @param fUsu Nova foto de perfil (opcional).
     * @return [Result] amb èxit (Unit) o un error si l'actualització falla.
     */
    suspend fun updateUser(
        nomComplet: String, dni: String, dataDoc: String, tipusLic: String,
        dataLic: String, tarjeta: String, adreca: String, nac: String,
        email: String, pass: String,
        fDoc: File?, fLic: File?, fUsu: File?
    ): Result<Unit> {
        return try {
            val response = api.updateProfile(
                nomComplet = MultipartHelper.createRequestBody(nomComplet),
                dni = MultipartHelper.createRequestBody(dni),
                dataCaducitatDocument = MultipartHelper.createRequestBody(dataDoc),
                tipusLlicencia = MultipartHelper.createRequestBody(tipusLic),
                dataCaducitatLlicencia = MultipartHelper.createRequestBody(dataLic),
                numeroTargetaCredit = MultipartHelper.createRequestBody(tarjeta),
                adreca = MultipartHelper.createRequestBody(adreca),
                nacionalitat = MultipartHelper.createRequestBody(nac),
                email = MultipartHelper.createRequestBody(email),
                password = MultipartHelper.createRequestBody(pass),
                fotoDocument = MultipartHelper.createFilePart("fotoDocument", fDoc),
                fotoLlicencia = MultipartHelper.createFilePart("fotoLlicencia", fLic),
                fotoUsuari = MultipartHelper.createFilePart("fotoUsuari", fUsu)
            )
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("AUTH_ERROR_UPDATE_${response.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Tanca la sessió de l'usuari.
     *
     * Crida l'API de logout i neteja totes les dades de la sessió local independentment
     * de si la crida a la xarxa ha tingut èxit o no.
     *
     * @return [Response] de la crida a l'API.
     * @throws Exception Si es produeix un error durant el procés, tot i que la sessió local es neteja igualment.
     */
    suspend fun logout(): Response<Unit> {
        return try {
            val response = api.logout()
            sessionManager.clearSession()
            response
        } catch (e: Exception) {
            sessionManager.clearSession()
            throw e
        }
    }
}