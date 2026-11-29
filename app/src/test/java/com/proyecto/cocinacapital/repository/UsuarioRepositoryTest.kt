package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.network.ApiException
import com.proyecto.cocinacapital.network.SesionToken
import com.proyecto.cocinacapital.network.UsuarioApi
import com.proyecto.cocinacapital.network.dto.UsuarioDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsuarioRepositoryTest {

    private val api = mockk<UsuarioApi>()
    private val repository = UsuarioRepository(api)

    @After
    fun limpiarToken() {
        SesionToken.token = null
    }

    @Test
    fun `registrar devuelve el usuario y guarda el token de sesion`() = runTest {
        coEvery { api.registrar(any()) } returns UsuarioDto(1, "Ana", "ana@test.com", "cliente", "token-123")

        val usuario = repository.registrar("Ana", "ana@test.com", "clave123")

        assertEquals("Ana", usuario.nombre)
        assertEquals("cliente", usuario.rol)
        assertEquals("token-123", SesionToken.token)
    }

    @Test
    fun `iniciarSesion devuelve el usuario cuando las credenciales son correctas`() = runTest {
        coEvery { api.iniciarSesion(any()) } returns UsuarioDto(1, "Ana", "ana@test.com", "administrador", "token-456")

        val usuario = repository.iniciarSesion("ana@test.com", "clave123")

        assertEquals("administrador", usuario?.rol)
        assertEquals("token-456", SesionToken.token)
    }

    @Test
    fun `iniciarSesion devuelve null cuando el servidor responde 401`() = runTest {
        coEvery { api.iniciarSesion(any()) } throws ApiException(401, "Credenciales invalidas")

        val usuario = repository.iniciarSesion("ana@test.com", "mala")

        assertNull(usuario)
    }

    @Test(expected = ApiException::class)
    fun `iniciarSesion propaga errores distintos de 401`() = runTest {
        coEvery { api.iniciarSesion(any()) } throws ApiException(500, "Error del servidor")

        repository.iniciarSesion("ana@test.com", "clave123")
    }
}
