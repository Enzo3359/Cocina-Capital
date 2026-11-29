package com.proyecto.cocinacapital.viewmodel

import com.proyecto.cocinacapital.model.RolUsuario
import com.proyecto.cocinacapital.model.Usuario
import com.proyecto.cocinacapital.network.SinConexionException
import com.proyecto.cocinacapital.repository.PromocionRepository
import com.proyecto.cocinacapital.repository.TicketRepository
import io.mockk.coEvery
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TicketViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val ticketRepository = mockk<TicketRepository>()
    private val promocionRepository = mockk<PromocionRepository>()
    private val sesionViewModel = SesionViewModel()
    private lateinit var viewModel: TicketViewModel

    @Before
    fun antes() {
        Dispatchers.setMain(dispatcher)
        every { ticketRepository.tickets } returns MutableStateFlow(emptyList())
        every { promocionRepository.promociones } returns MutableStateFlow(emptyList())
        viewModel = TicketViewModel(ticketRepository, promocionRepository, sesionViewModel)
    }

    @After
    fun despues() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarTickets no hace nada si no hay usuario con sesion iniciada`() = runTest {
        viewModel.cargarTickets()

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun `cargarTickets refresca los tickets cuando hay usuario logueado`() = runTest {
        sesionViewModel.iniciarSesion(Usuario(1, "Ana", "ana@test.com", RolUsuario.CLIENTE))
        coEvery { ticketRepository.refrescarMisTickets() } returns Unit
        coEvery { promocionRepository.refrescar() } returns Unit

        viewModel.cargarTickets()

        assertFalse(viewModel.cargando.value)
        assertFalse(viewModel.error.value != null)
    }

    @Test
    fun `cargarTickets muestra un error cuando falla la conexion`() = runTest {
        sesionViewModel.iniciarSesion(Usuario(1, "Ana", "ana@test.com", RolUsuario.CLIENTE))
        coEvery { ticketRepository.refrescarMisTickets() } throws SinConexionException()

        viewModel.cargarTickets()

        assertNotNull(viewModel.error.value)
    }
}
