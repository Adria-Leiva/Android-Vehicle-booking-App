package cat.copernic.mobile.model

import android.net.Uri
import java.time.LocalDate

data class Client(
    var nom: String = "",
    var dni: String = "",
    var adreca: String = "",
    var carnetConduir: String = "",
    var numeroTargetaCredit: String = "",
    var dataCaducitatDocument: LocalDate? = null,
    var dataCaducitatLlicencia: LocalDate? = null,
    var nacionalitat: String = "",
    var fotoDocumentUri: Uri? = null,
    var fotoLlicenciaUri: Uri? = null,
    var fotoUsuariUri: Uri? = null
) : Usuari() {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Client) return false
        return dni == other.dni
    }

    override fun hashCode(): Int = dni.hashCode()

    override fun toString(): String {
        return "Client(nom=$nom, dni=$dni, adreca=$adreca, carnetConduir=$carnetConduir, " +
                "numeroTargetaCredit=$numeroTargetaCredit, dataCaducitatDocument=$dataCaducitatDocument, " +
                "dataCaducitatLlicencia=$dataCaducitatLlicencia, nacionalitat=$nacionalitat, " +
                "email=$email, password=$password, fotoDocumentUri=$fotoDocumentUri, " +
                "fotoLlicenciaUri=$fotoLlicenciaUri, fotoUsuariUri=$fotoUsuariUri)"
    }
}