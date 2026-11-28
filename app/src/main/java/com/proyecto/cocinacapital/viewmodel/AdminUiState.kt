package com.proyecto.cocinacapital.viewmodel

data class AdminUiState(
    val mostrandoFormulario: Boolean = false,
    val editandoId: Int? = null,
    val comercio: String = "",
    val beneficio: String = "",
    val condiciones: String = "",
    val periodo: String = "",
    val direccion: String = "",
    // Se llenan al buscar la dirección en Nominatim; al editar se conservan las existentes
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val ubicacionEncontrada: String? = null,
    val buscandoUbicacion: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null,
    val errores: AdminErrores = AdminErrores()
)
