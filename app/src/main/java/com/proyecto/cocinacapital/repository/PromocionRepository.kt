package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.model.Promocion
import com.proyecto.cocinacapital.network.PromocionApi
import com.proyecto.cocinacapital.network.dto.aModelo
import com.proyecto.cocinacapital.network.dto.aRequest
import com.proyecto.cocinacapital.network.exigirExito
import com.proyecto.cocinacapital.network.llamadaApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Fuente de verdad: ms-promociones. Se guarda en memoria la última lista recibida
 * para que todas las pantallas que la observan se actualicen al crear, editar o eliminar.
 */
class PromocionRepository(private val api: PromocionApi) {

    private val _promociones = MutableStateFlow<List<Promocion>>(emptyList())
    val promociones: StateFlow<List<Promocion>> = _promociones.asStateFlow()

    suspend fun refrescar() {
        _promociones.value = llamadaApi { api.listar() }.map { it.aModelo() }
    }

    suspend fun crear(promocion: Promocion): Promocion {
        val creada = llamadaApi { api.crear(promocion.aRequest()) }.aModelo()
        _promociones.update { it + creada }
        return creada
    }

    suspend fun actualizar(promocion: Promocion): Promocion {
        val actualizada = llamadaApi { api.actualizar(promocion.id, promocion.aRequest()) }.aModelo()
        _promociones.update { lista -> lista.map { if (it.id == actualizada.id) actualizada else it } }
        return actualizada
    }

    suspend fun eliminar(promocion: Promocion) {
        llamadaApi { api.eliminar(promocion.id).exigirExito() }
        _promociones.update { lista -> lista.filterNot { it.id == promocion.id } }
    }
}
