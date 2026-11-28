package com.proyecto.cocinacapital.viewmodel

import com.proyecto.cocinacapital.model.DiaSemana

data class AdminUiState(
    val mostrandoFormulario: Boolean = false,
    val editandoId: Int? = null,
    val comercio: String = "",
    val consumoPromedioPorPersona: String = "",
    val diaSemana: String = DiaSemana.valores.first(),
    val horaInicio: String = "",
    val horaFin: String = "",
    val porcentajeDescuento: String = "",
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
