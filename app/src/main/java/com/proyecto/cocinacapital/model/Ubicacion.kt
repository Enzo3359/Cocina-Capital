package com.proyecto.cocinacapital.model

/** Resultado de buscar una dirección en la API externa (Nominatim). */
data class Ubicacion(
    val descripcion: String,
    val latitud: Double,
    val longitud: Double
)
