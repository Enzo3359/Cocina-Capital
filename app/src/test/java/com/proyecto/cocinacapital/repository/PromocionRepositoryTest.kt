package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.model.Promocion
import com.proyecto.cocinacapital.network.PromocionApi
import com.proyecto.cocinacapital.network.dto.PromocionDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class PromocionRepositoryTest {

    private val api = mockk<PromocionApi>()
    private val repository = PromocionRepository(api)

    private fun dto(id: Int, comercio: String) = PromocionDto(
        id = id,
        comercio = comercio,
        direccion = "Direccion $id",
        latitud = -33.4,
        longitud = -70.6,
        consumoPromedioPorPersona = 10000.0,
        diaSemana = "LUNES",
        horaInicio = "19:00:00",
        horaFin = "22:00:00",
        porcentajeDescuento = 20.0,
        activa = true
    )

    @Test
    fun `refrescar actualiza el StateFlow con la lista mapeada del servidor`() = runTest {
        coEvery { api.listar() } returns listOf(dto(1, "Sushi"), dto(2, "Pizza"))

        repository.refrescar()

        assertEquals(listOf("Sushi", "Pizza"), repository.promociones.value.map { it.comercio })
    }

    @Test
    fun `crear agrega la promocion creada a la lista en memoria`() = runTest {
        coEvery { api.crear(any()) } returns dto(3, "Burger House")

        val creada = repository.crear(
            Promocion(comercio = "Burger House", consumoPromedioPorPersona = 10000.0, diaSemana = "JUEVES", horaInicio = "19:00:00", horaFin = "22:00:00", porcentajeDescuento = 20.0)
        )

        assertEquals("Burger House", creada.comercio)
        assertTrue(repository.promociones.value.any { it.id == 3 })
    }

    @Test
    fun `actualizar reemplaza la promocion existente en la lista sin duplicarla`() = runTest {
        coEvery { api.listar() } returns listOf(dto(1, "Sushi"))
        repository.refrescar()
        coEvery { api.actualizar(1, any()) } returns dto(1, "Sushi Renovado")

        val actualizada = repository.actualizar(
            Promocion(id = 1, comercio = "Sushi Renovado", consumoPromedioPorPersona = 1.0, diaSemana = "LUNES", horaInicio = "19:00:00", horaFin = "20:00:00", porcentajeDescuento = 10.0)
        )

        assertEquals("Sushi Renovado", actualizada.comercio)
        assertEquals(1, repository.promociones.value.size)
        assertEquals("Sushi Renovado", repository.promociones.value.first().comercio)
    }

    @Test
    fun `eliminar quita la promocion de la lista en memoria`() = runTest {
        coEvery { api.listar() } returns listOf(dto(1, "Sushi"), dto(2, "Pizza"))
        repository.refrescar()
        coEvery { api.eliminar(1) } returns Response.success(Unit)

        repository.eliminar(Promocion(id = 1, comercio = "Sushi"))

        assertEquals(listOf(2), repository.promociones.value.map { it.id })
    }
}
