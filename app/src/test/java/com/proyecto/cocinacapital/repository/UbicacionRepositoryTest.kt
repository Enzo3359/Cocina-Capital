package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.network.NominatimApi
import com.proyecto.cocinacapital.network.dto.LugarNominatimDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UbicacionRepositoryTest {

    private val api = mockk<NominatimApi>()
    private val repository = UbicacionRepository(api)

    @Test
    fun `buscar devuelve la ubicacion cuando nominatim encuentra resultados`() = runTest {
        coEvery { api.buscar(any(), any(), any(), any(), any()) } returns listOf(
            LugarNominatimDto(lat = "-33.45", lon = "-70.65", nombreCompleto = "Av Siempre Viva 742, Santiago")
        )

        val ubicacion = repository.buscar("Av Siempre Viva 742")

        assertEquals(-33.45, ubicacion?.latitud)
        assertEquals(-70.65, ubicacion?.longitud)
        assertEquals("Av Siempre Viva 742, Santiago", ubicacion?.descripcion)
    }

    @Test
    fun `buscar devuelve null cuando no hay resultados`() = runTest {
        coEvery { api.buscar(any(), any(), any(), any(), any()) } returns emptyList()

        val ubicacion = repository.buscar("Direccion inexistente")

        assertNull(ubicacion)
    }

    @Test
    fun `buscar devuelve null cuando las coordenadas no son numericas`() = runTest {
        coEvery { api.buscar(any(), any(), any(), any(), any()) } returns listOf(
            LugarNominatimDto(lat = null, lon = null, nombreCompleto = null)
        )

        val ubicacion = repository.buscar("algo")

        assertNull(ubicacion)
    }
}
