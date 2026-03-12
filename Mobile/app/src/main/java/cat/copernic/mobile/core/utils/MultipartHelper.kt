package cat.copernic.mobile.core.utils

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

object MultipartHelper {

    // ------------------- TEXTO -------------------
    /** Convierte un String a RequestBody tipo "text/plain" */
    fun createRequestBody(text: String): RequestBody =
        text.toRequestBody("text/plain".toMediaType())

    // Alias más intuitivo
    fun createTextPart(text: String): RequestBody = createRequestBody(text)

    // ------------------- ARCHIVOS -------------------
    /** Convierte un File en MultipartBody.Part con tipo "image" */
    fun createFilePart(name: String, file: File?): MultipartBody.Part? {
        return file?.let {
            val requestFile = it.asRequestBody("image/*".toMediaType())
            MultipartBody.Part.createFormData(name, it.name, requestFile)
        }
    }
}