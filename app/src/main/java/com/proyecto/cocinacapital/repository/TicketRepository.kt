package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.model.Ticket
import com.proyecto.cocinacapital.model.ValidacionTicket
import com.proyecto.cocinacapital.network.TicketApi
import com.proyecto.cocinacapital.network.dto.CompraRequest
import com.proyecto.cocinacapital.network.dto.ValidacionRequest
import com.proyecto.cocinacapital.network.dto.aModelo
import com.proyecto.cocinacapital.network.llamadaApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Fuente de verdad: ms-tickets. Guarda en memoria los tickets ya descargados de cada usuario. */
class TicketRepository(private val api: TicketApi) {

    private val ticketsPorUsuario = MutableStateFlow<Map<Int, List<Ticket>>>(emptyMap())

    fun obtenerTicketsDeUsuario(idUsuario: Int): Flow<List<Ticket>> =
        ticketsPorUsuario.map { it[idUsuario].orEmpty() }

    suspend fun refrescarTicketsDeUsuario(idUsuario: Int) {
        val tickets = llamadaApi { api.listarPorUsuario(idUsuario) }.map { it.aModelo() }
        ticketsPorUsuario.update { it + (idUsuario to tickets) }
    }

    /**
     * Compra un ticket. El servidor valida que el usuario y la promoción existan
     * y que no tenga ya un ticket de esa promoción (responde 409 en ese caso).
     */
    suspend fun comprarTicket(idUsuario: Int, idPromocion: Int): Ticket {
        val ticket = llamadaApi { api.comprar(CompraRequest(idUsuario, idPromocion)) }.aModelo()
        ticketsPorUsuario.update { actual ->
            actual + (idUsuario to (listOf(ticket) + actual[idUsuario].orEmpty()))
        }
        return ticket
    }

    /** El servidor decide el resultado y marca el ticket como utilizado de forma atómica. */
    suspend fun validar(codigo: String): ValidacionTicket =
        llamadaApi { api.validar(ValidacionRequest(codigo.trim().uppercase())) }.aModelo()
}
