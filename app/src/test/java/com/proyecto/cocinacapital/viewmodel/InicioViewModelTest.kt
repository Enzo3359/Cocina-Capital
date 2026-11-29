package com.proyecto.cocinacapital.viewmodel

import com.proyecto.cocinacapital.model.Promocion
import com.proyecto.cocinacapital.model.RolUsuario
import com.proyecto.cocinacapital.model.Usuario
import com.proyecto.cocinacapital.network.SinConexionException
import com.proyecto.cocinacapital.offline.ColaComprasPendientes
import com.proyecto.cocinacapital.offline.CompraPendiente
import com.proyecto.cocinacapital.repository.PromocionRepository
import com.proyecto.cocinacapital.repository.TicketRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InicioViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val promocionRepository = mockk<PromocionRepository>()
    private val ticketRepository = mockk<TicketRepository>()
    private val sesionViewModel = SesionViewModel()
    private val colaComprasPendientes = mockk<ColaComprasPendientes>()
    private lateinit var viewModel: InicioViewModel

    private val promocion = Promocion(id = 1, comercio = "Sushi Kaizen", consumoPromedioPorPersona = 15000.0)

    @Before
    fun antes() {
        Dispatchers.setMain(dispatcher)
        every { promocionRepository.promociones } returns MutableStateFlow(emptyList())
        sesionViewModel.iniciarSesion(Usuario(1, "Ana", "ana@test.com", RolUsuario.CLIENTE))
        viewModel = InicioViewModel(promocionRepository, ticketRepository, sesionViewModel, colaComprasPendientes)
    }

    @After
    fun despues() {
        Dispatchers.resetMain()
    }

    @Test
    fun `comprarTicket muestra un mensaje de exito cuando el servidor confirma la compra`() = runTest {
        coEvery { ticketRepository.comprarTicket(1, 4) } returns mockk(relaxed = true)

        viewModel.comprarTicket(promocion, cantidadPersonas = 4)

        assertEquals("Ticket adquirido para Sushi Kaizen", viewModel.mensaje.value)
        assertEquals(emptySet<Int>(), viewModel.comprandoIds.value)
    }

    @Test
    fun `comprarTicket encola la compra localmente cuando no hay conexion`() = runTest {
        coEvery { ticketRepository.comprarTicket(any(), any()) } throws SinConexionException()
        coEvery { colaComprasPendientes.agregarYProgramarSincronizacion(any()) } returns Unit

        viewModel.comprarTicket(promocion, cantidadPersonas = 2)

        coVerify { colaComprasPendientes.agregarYProgramarSincronizacion(CompraPendiente(1, 2, "Sushi Kaizen")) }
        assertEquals("Sin conexión: la compra de Sushi Kaizen se completará cuando tengas WiFi", viewModel.mensaje.value)
    }

    @Test
    fun `comprarTicket muestra un error cuando el servidor rechaza la compra`() = runTest {
        coEvery { ticketRepository.comprarTicket(any(), any()) } throws RuntimeException("Ya tienes un ticket para esta promoción")

        viewModel.comprarTicket(promocion, cantidadPersonas = 2)

        assertNotNull(viewModel.error.value)
        assertNull(viewModel.mensaje.value)
    }

    @Test
    fun `comprarTicket no hace nada si no hay usuario con sesion iniciada`() = runTest {
        sesionViewModel.cerrarSesion()

        viewModel.comprarTicket(promocion, cantidadPersonas = 2)

        coVerify(exactly = 0) { ticketRepository.comprarTicket(any(), any()) }
    }

    @Test
    fun `cargarPromociones guarda el mensaje de error cuando falla`() = runTest {
        coEvery { promocionRepository.refrescar() } throws SinConexionException()

        viewModel.cargarPromociones()

        assertNotNull(viewModel.errorCarga.value)
    }
}
