package com.proyecto.cocinacapital.network

import com.google.gson.Gson
import com.proyecto.cocinacapital.network.dto.ErrorDto
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/** El servidor respondió con un código de error (4xx o 5xx). */
class ApiException(
    val codigo: Int,
    mensaje: String,
    val errores: Map<String, String> = emptyMap()
) : Exception(mensaje)

/** No se pudo llegar al servidor (sin internet, servicio apagado, tiempo agotado). */
class SinConexionException(causa: Throwable? = null) :
    Exception("No se pudo conectar con el servidor. Revisa tu conexión e intenta de nuevo.", causa)

private val gson = Gson()

/**
 * Ejecuta una llamada a la API y traduce los errores de red y HTTP
 * a excepciones propias con un mensaje que se puede mostrar al usuario.
 */
suspend fun <T> llamadaApi(bloque: suspend () -> T): T =
    try {
        bloque()
    } catch (e: HttpException) {
        throw e.aApiException()
    } catch (e: IOException) {
        throw SinConexionException(e)
    }

/** Para endpoints sin cuerpo (por ejemplo DELETE que responde 204). */
fun Response<Unit>.exigirExito() {
    if (!isSuccessful) throw HttpException(this)
}

fun HttpException.aApiException(): ApiException {
    val cuerpo = runCatching { response()?.errorBody()?.string() }.getOrNull()
    val error = cuerpo?.let { runCatching { gson.fromJson(it, ErrorDto::class.java) }.getOrNull() }
    return ApiException(
        codigo = code(),
        mensaje = error?.mensaje ?: "Error del servidor (${code()})",
        errores = error?.errores.orEmpty()
    )
}

/** Mensaje apto para la interfaz según el tipo de error. */
fun Throwable.mensajeParaUsuario(porDefecto: String): String = when (this) {
    is SinConexionException -> message ?: porDefecto
    is ApiException -> message ?: porDefecto
    else -> porDefecto
}
