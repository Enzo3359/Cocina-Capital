package com.proyecto.cocinacapital.model

data class Promocion(
    val id: Int = 0,
    val comercio: String,
    val beneficio: String,
    val condiciones: String,
    val periodo: String,
    val direccion: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0
)
