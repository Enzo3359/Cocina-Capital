package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.model.Ubicacion
import com.proyecto.cocinacapital.network.NominatimApi
import com.proyecto.cocinacapital.network.dto.aModelo
import com.proyecto.cocinacapital.network.llamadaApi

/** Busca direcciones en la API externa. No escribe en los microservicios propios. */
class UbicacionRepository(private val api: NominatimApi) {

    /** Devuelve null si la dirección no se encontró en Chile. */
    suspend fun buscar(direccion: String): Ubicacion? =
        llamadaApi { api.buscar(direccion.trim()) }.firstNotNullOfOrNull { it.aModelo() }
}
