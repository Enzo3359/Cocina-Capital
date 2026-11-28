package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.model.Ticket
import com.proyecto.cocinacapital.network.TicketApi
import com.proyecto.cocinacapital.network.dto.CompraRequest
import com.proyecto.cocinacapital.network.dto.ValidarTicketRequest
import com.proyecto.cocinacapital.network.dto.aModelo
import com.proyecto.cocinacapital.network.llamadaApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Fuente de verdad: ms-tickets. Guarda en memoria los tickets ya descargados del usuario actual. */
class TicketRepository(private val api: TicketApi) {

    private val _tickets = MutableStateFlow<List<Ticket>>(emptyList())
    val tickets: StateFlow<List<Ticket>> = _tickets.asStateFlow()

    /** El usuario sale del JWT (lo agrega el interceptor), no se pide por parámetro. */
    suspend fun refrescarMisTickets() {
        _tickets.value = llamadaApi { api.misTickets() }.map { it.aModelo() }
    }

    /**
     * Compra un ticket. El servidor valida que la promoción exista y esté activa,
     * y que el usuario no tenga ya un ticket disponible de esa promoción (409 en ese caso).
     */
    suspend fun comprarTicket(idPromocion: Int, cantidadPersonas: Int): Ticket {
        val ticket = llamadaApi { api.comprar(CompraRequest(idPromocion, cantidadPersonas)) }.aModelo()
        _tickets.update { listOf(ticket) + it }
        return ticket
    }

    /** El servidor decide el resultado y marca el ticket como utilizado de forma atómica. */
    suspend fun validar(codigoQr: String): Ticket =
        llamadaApi { api.validar(ValidarTicketRequest(codigoQr)) }.aModelo()
}
