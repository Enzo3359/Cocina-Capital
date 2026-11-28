package com.proyecto.cocinacapital.model

data class Promocion(
    val id: Int = 0,
    val comercio: String,
    val direccion: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val consumoPromedioPorPersona: Double = 0.0,
    val diaSemana: String = "",
    val horaInicio: String = "",
    val horaFin: String = "",
    val porcentajeDescuento: Double = 0.0,
    val activa: Boolean = true
)
