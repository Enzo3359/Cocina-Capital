package com.proyecto.cocinacapital.network.dto

import com.google.gson.annotations.SerializedName
import com.proyecto.cocinacapital.model.Promocion
import com.proyecto.cocinacapital.model.Ticket
import com.proyecto.cocinacapital.model.Ubicacion
import com.proyecto.cocinacapital.model.Usuario
import com.proyecto.cocinacapital.model.ValidacionTicket

// ---------- ms-usuarios ----------

data class RegistroRequest(val nombre: String, val correo: String, val clave: String)

data class LoginRequest(val correo: String, val clave: String)

data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    val token: String
)

fun UsuarioDto.aModelo() = Usuario(id = id, nombre = nombre, correo = correo, rol = rol)

// ---------- ms-promociones ----------

data class PromocionRequest(
    val comercio: String,
    val beneficio: String,
    val condiciones: String,
    val periodo: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double
)

data class PromocionDto(
    val id: Int,
    val comercio: String,
    val beneficio: String,
    val condiciones: String,
    val periodo: String,
    val direccion: String?,
    val latitud: Double,
    val longitud: Double
)

fun PromocionDto.aModelo() = Promocion(
    id = id,
    comercio = comercio,
    beneficio = beneficio,
    condiciones = condiciones,
    periodo = periodo,
    direccion = direccion.orEmpty(),
    latitud = latitud,
    longitud = longitud
)

fun Promocion.aRequest() = PromocionRequest(
    comercio = comercio.trim(),
    beneficio = beneficio.trim(),
    condiciones = condiciones.trim(),
    periodo = periodo.trim(),
    direccion = direccion.trim(),
    latitud = latitud,
    longitud = longitud
)

// ---------- API externa: Nominatim (OpenStreetMap) ----------

/** Nominatim devuelve las coordenadas como texto. */
data class LugarNominatimDto(
    val lat: String?,
    val lon: String?,
    @SerializedName("display_name") val nombreCompleto: String?
)

fun LugarNominatimDto.aModelo(): Ubicacion? {
    val latitud = lat?.toDoubleOrNull() ?: return null
    val longitud = lon?.toDoubleOrNull() ?: return null
    return Ubicacion(descripcion = nombreCompleto.orEmpty(), latitud = latitud, longitud = longitud)
}

// ---------- ms-tickets ----------

data class CompraRequest(val idUsuario: Int, val idPromocion: Int)

data class ValidacionRequest(val codigo: String)

data class TicketDto(
    val id: Int,
    val idUsuario: Int,
    val idPromocion: Int,
    val codigo: String,
    val estado: String,
    val fechaCompra: String?,
    val fechaUso: String?
)

data class ValidacionDto(
    val resultado: String,
    val mensaje: String,
    val valido: Boolean,
    val ticket: TicketDto?
)

fun TicketDto.aModelo() = Ticket(
    id = id,
    idUsuario = idUsuario,
    idPromocion = idPromocion,
    codigo = codigo,
    estado = estado,
    fechaCompra = fechaCompra.orEmpty(),
    fechaUso = fechaUso
)

fun ValidacionDto.aModelo() = ValidacionTicket(resultado = resultado, mensaje = mensaje, valido = valido)

// ---------- errores (mismo formato en los tres microservicios) ----------

data class ErrorDto(
    val status: Int?,
    val mensaje: String?,
    val errores: Map<String, String>?
)
