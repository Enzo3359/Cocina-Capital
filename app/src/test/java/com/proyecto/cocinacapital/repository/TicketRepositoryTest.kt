package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.network.TicketApi
import com.proyecto.cocinacapital.network.dto.CompraRequest
import com.proyecto.cocinacapital.network.dto.TicketDto
import com.proyecto.cocinacapital.network.dto.ValidarTicketRequest
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TicketRepositoryTest {

    private val api = mockk<TicketApi>()
    private val repository = TicketRepository(api)

    private fun dto(id: Int, estado: String = "DISPONIBLE") = TicketDto(
        id = id,
        idUsuario = 1,
        idPromocion = 1,
        comercio = "Sushi Kaizen",
        cantidadPersonas = 2,
        consumoPromedioPorPersona = 15000.0,
        porcentajeDescuento = 20.0,
        montoConsumoEstimado = 30000.0,
        precioTicket = 3000.0,
        montoDescuento = 6000.0,
        codigoQr = "ABC123",
        estado = estado,
        fechaCompra = "2026-11-28T10:00:00",
        fechaUso = null
    )

    @Test
    fun `refrescarMisTickets actualiza el StateFlow con los tickets del servidor`() = runTest {
        coEvery { api.misTickets() } returns listOf(dto(1))

        repository.refrescarMisTickets()

        assertEquals(1, repository.tickets.value.size)
    }

    @Test
    fun `comprarTicket agrega el nuevo ticket al inicio de la lista`() = runTest {
        coEvery { api.misTickets() } returns listOf(dto(1))
        repository.refrescarMisTickets()
        coEvery { api.comprar(CompraRequest(2, 4)) } returns dto(2)

        val ticket = repository.comprarTicket(idPromocion = 2, cantidadPersonas = 4)

        assertEquals(2, ticket.id)
        assertEquals(listOf(2, 1), repository.tickets.value.map { it.id })
    }

    @Test
    fun `validar devuelve el ticket marcado como utilizado por el servidor`() = runTest {
        coEvery { api.validar(ValidarTicketRequest("ABC123")) } returns dto(1, estado = "UTILIZADO")

        val ticket = repository.validar("ABC123")

        assertEquals("UTILIZADO", ticket.estado)
    }
}
