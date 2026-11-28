package com.proyecto.cocinacapital.network.dto

import com.google.gson.annotations.SerializedName
import com.proyecto.cocinacapital.model.Promocion
import com.proyecto.cocinacapital.model.Ticket
import com.proyecto.cocinacapital.model.Ubicacion
import com.proyecto.cocinacapital.model.Usuario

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
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val consumoPromedioPorPersona: Double,
    val diaSemana: String,
    val horaInicio: String,
    val horaFin: String,
    val porcentajeDescuento: Double
)

data class PromocionDto(
    val id: Int,
    val comercio: String,
    val direccion: String?,
    val latitud: Double,
    val longitud: Double,
    val consumoPromedioPorPersona: Double,
    val diaSemana: String,
    val horaInicio: String,
    val horaFin: String,
    val porcentajeDescuento: Double,
    val activa: Boolean
)

fun PromocionDto.aModelo() = Promocion(
    id = id,
    comercio = comercio,
    direccion = direccion.orEmpty(),
    latitud = latitud,
    longitud = longitud,
    consumoPromedioPorPersona = consumoPromedioPorPersona,
    diaSemana = diaSemana,
    horaInicio = horaInicio,
    horaFin = horaFin,
    porcentajeDescuento = porcentajeDescuento,
    activa = activa
)

fun Promocion.aRequest() = PromocionRequest(
    comercio = comercio.trim(),
    direccion = direccion.trim(),
    latitud = latitud,
    longitud = longitud,
    consumoPromedioPorPersona = consumoPromedioPorPersona,
    diaSemana = diaSemana,
    horaInicio = horaInicio,
    horaFin = horaFin,
    porcentajeDescuento = porcentajeDescuento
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

data class CompraRequest(val idPromocion: Int, val cantidadPersonas: Int)

data class ValidarTicketRequest(val codigoQr: String)

data class TicketDto(
    val id: Int,
    val idUsuario: Int,
    val idPromocion: Int,
    val comercio: String,
    val cantidadPersonas: Int,
    val consumoPromedioPorPersona: Double,
    val porcentajeDescuento: Double,
    val montoConsumoEstimado: Double,
    val precioTicket: Double,
    val montoDescuento: Double,
    val codigoQr: String,
    val estado: String,
    val fechaCompra: String?,
    val fechaUso: String?
)

fun TicketDto.aModelo() = Ticket(
    id = id,
    idUsuario = idUsuario,
    idPromocion = idPromocion,
    comercio = comercio,
    cantidadPersonas = cantidadPersonas,
    consumoPromedioPorPersona = consumoPromedioPorPersona,
    porcentajeDescuento = porcentajeDescuento,
    montoConsumoEstimado = montoConsumoEstimado,
    precioTicket = precioTicket,
    montoDescuento = montoDescuento,
    codigoQr = codigoQr,
    estado = estado,
    fechaCompra = fechaCompra.orEmpty(),
    fechaUso = fechaUso
)

// ---------- errores (mismo formato en los tres microservicios) ----------

data class ErrorDto(
    val status: Int?,
    val mensaje: String?,
    val errores: Map<String, String>?
)
