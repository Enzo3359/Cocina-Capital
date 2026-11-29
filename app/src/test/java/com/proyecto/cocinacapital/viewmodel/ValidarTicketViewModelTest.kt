package com.proyecto.cocinacapital.viewmodel

import com.proyecto.cocinacapital.model.Ticket
import com.proyecto.cocinacapital.network.ApiException
import com.proyecto.cocinacapital.repository.TicketRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ValidarTicketViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val ticketRepository = mockk<TicketRepository>()
    private val sesionViewModel = SesionViewModel()
    private lateinit var viewModel: ValidarTicketViewModel

    @Before
    fun antes() {
        Dispatchers.setMain(dispatcher)
        viewModel = ValidarTicketViewModel(ticketRepository, sesionViewModel)
    }

    @After
    fun despues() {
        Dispatchers.resetMain()
    }

    @Test
    fun `no valida un codigo vacio`() = runTest {
        viewModel.validarCodigo("   ")

        assertFalse(viewModel.resultado.value!!.valido)
        coVerify(exactly = 0) { ticketRepository.validar(any()) }
    }

    @Test
    fun `muestra el ticket como valido cuando el servidor lo acepta`() = runTest {
        val ticket = Ticket(
            id = 1, idUsuario = 2, idPromocion = 3, comercio = "Sushi Kaizen", cantidadPersonas = 2,
            consumoPromedioPorPersona = 15000.0, porcentajeDescuento = 20.0, montoConsumoEstimado = 30000.0,
            precioTicket = 3000.0, montoDescuento = 6000.0, codigoQr = "ABC123", estado = "UTILIZADO"
        )
        coEvery { ticketRepository.validar("ABC123") } returns ticket

        viewModel.validarCodigo("abc123")

        assertTrue(viewModel.resultado.value!!.valido)
        assertFalse(viewModel.validando.value)
    }

    @Test
    fun `muestra un error cuando el servidor rechaza el codigo`() = runTest {
        coEvery { ticketRepository.validar(any()) } throws ApiException(409, "Este ticket ya fue utilizado")

        viewModel.validarCodigo("ABC123")

        assertFalse(viewModel.resultado.value!!.valido)
    }

    @Test
    fun `errorEscaneo muestra un resultado invalido`() {
        viewModel.errorEscaneo()

        assertFalse(viewModel.resultado.value!!.valido)
    }
}
