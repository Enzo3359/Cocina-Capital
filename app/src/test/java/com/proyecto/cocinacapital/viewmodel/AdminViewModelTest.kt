package com.proyecto.cocinacapital.viewmodel

import com.proyecto.cocinacapital.model.Promocion
import com.proyecto.cocinacapital.model.Ubicacion
import com.proyecto.cocinacapital.network.SinConexionException
import com.proyecto.cocinacapital.repository.PromocionRepository
import com.proyecto.cocinacapital.repository.UbicacionRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = mockk<PromocionRepository>()
    private val ubicacionRepository = mockk<UbicacionRepository>()
    private val sesionViewModel = SesionViewModel()
    private lateinit var viewModel: AdminViewModel

    @Before
    fun antes() {
        Dispatchers.setMain(dispatcher)
        every { repository.promociones } returns MutableStateFlow(emptyList())
        viewModel = AdminViewModel(repository, ubicacionRepository, sesionViewModel)
    }

    @After
    fun despues() {
        Dispatchers.resetMain()
    }

    private fun llenarFormularioValido() {
        viewModel.onComercioChange("Sushi Kaizen")
        viewModel.onConsumoPromedioChange("15000")
        viewModel.onHoraInicioChange("19:00")
        viewModel.onHoraFinChange("22:00")
        viewModel.onPorcentajeDescuentoChange("20")
        viewModel.onDireccionChange("Av Providencia 123")
    }

    @Test
    fun `no guarda si el comercio esta vacio`() = runTest {
        llenarFormularioValido()
        viewModel.onComercioChange("")

        viewModel.guardar()

        assertNotNull(viewModel.estado.value.errores.comercio)
        coVerify(exactly = 0) { repository.crear(any()) }
    }

    @Test
    fun `no guarda si la hora de fin es anterior a la de inicio`() = runTest {
        llenarFormularioValido()
        viewModel.onHoraInicioChange("22:00")
        viewModel.onHoraFinChange("19:00")

        viewModel.guardar()

        assertEquals("La hora de fin debe ser posterior a la de inicio", viewModel.estado.value.errores.horaFin)
        coVerify(exactly = 0) { repository.crear(any()) }
    }

    @Test
    fun `no guarda con formato de hora invalido`() = runTest {
        llenarFormularioValido()
        viewModel.onHoraInicioChange("no-es-hora")

        viewModel.guardar()

        assertNotNull(viewModel.estado.value.errores.horaInicio)
    }

    @Test
    fun `no guarda un porcentaje de descuento fuera de rango`() = runTest {
        llenarFormularioValido()
        viewModel.onPorcentajeDescuentoChange("150")

        viewModel.guardar()

        assertEquals("El descuento debe estar entre 0 y 100", viewModel.estado.value.errores.porcentajeDescuento)
    }

    @Test
    fun `no guarda un consumo promedio negativo o no numerico`() = runTest {
        llenarFormularioValido()
        viewModel.onConsumoPromedioChange("-100")

        viewModel.guardar()

        assertNotNull(viewModel.estado.value.errores.consumoPromedioPorPersona)
    }

    @Test
    fun `no guarda sin haber buscado antes la ubicacion de la direccion`() = runTest {
        viewModel.onComercioChange("Sushi Kaizen")
        viewModel.onConsumoPromedioChange("15000")
        viewModel.onHoraInicioChange("19:00")
        viewModel.onHoraFinChange("22:00")
        viewModel.onPorcentajeDescuentoChange("20")
        viewModel.onDireccionChange("Av Providencia 123")

        viewModel.guardar()

        assertEquals("Toca \"Buscar ubicación\" para ubicar la dirección", viewModel.estado.value.errores.direccion)
    }

    @Test
    fun `guarda la promocion cuando todos los datos son validos`() = runTest {
        viewModel.abrirFormularioNuevo()
        coEvery { ubicacionRepository.buscar(any()) } returns Ubicacion("Av Providencia 123", -33.42, -70.61)
        llenarFormularioValido()
        viewModel.buscarUbicacion()
        val creada = Promocion(
            id = 1, comercio = "Sushi Kaizen", consumoPromedioPorPersona = 15000.0,
            diaSemana = "LUNES", horaInicio = "19:00", horaFin = "22:00", porcentajeDescuento = 20.0
        )
        coEvery { repository.crear(any()) } returns creada

        viewModel.guardar()

        coVerify { repository.crear(any()) }
        assertFalse(viewModel.estado.value.mostrandoFormulario)
    }

    @Test
    fun `buscarUbicacion muestra error cuando nominatim no encuentra la direccion`() = runTest {
        viewModel.onDireccionChange("Direccion que no existe")
        coEvery { ubicacionRepository.buscar(any()) } returns null

        viewModel.buscarUbicacion()

        assertNotNull(viewModel.estado.value.errores.direccion)
        assertFalse(viewModel.estado.value.buscandoUbicacion)
    }

    @Test
    fun `eliminar muestra un error cuando falla la conexion`() = runTest {
        coEvery { repository.eliminar(any()) } throws SinConexionException()

        viewModel.eliminar(Promocion(id = 1, comercio = "Sushi"))

        assertNotNull(viewModel.estado.value.error)
    }
}
