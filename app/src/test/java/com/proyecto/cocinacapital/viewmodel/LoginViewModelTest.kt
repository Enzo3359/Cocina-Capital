package com.proyecto.cocinacapital.viewmodel

import com.proyecto.cocinacapital.model.RolUsuario
import com.proyecto.cocinacapital.model.Usuario
import com.proyecto.cocinacapital.network.SinConexionException
import com.proyecto.cocinacapital.repository.UsuarioRepository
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = mockk<UsuarioRepository>()
    private val sesionViewModel = SesionViewModel()
    private lateinit var viewModel: LoginViewModel

    @Before
    fun antes() {
        Dispatchers.setMain(dispatcher)
        viewModel = LoginViewModel(repository, sesionViewModel)
    }

    @After
    fun despues() {
        Dispatchers.resetMain()
    }

    @Test
    fun `no inicia sesion si el correo esta vacio`() = runTest {
        viewModel.onClaveChange("clave123")
        var llamado = false

        viewModel.iniciarSesion { llamado = true }

        assertFalse(llamado)
        assertEquals("El correo no puede estar vacío", viewModel.estado.value.errores.correo)
        coVerify(exactly = 0) { repository.iniciarSesion(any(), any()) }
    }

    @Test
    fun `no inicia sesion si la clave esta vacia`() = runTest {
        viewModel.onCorreoChange("ana@test.com")

        viewModel.iniciarSesion {}

        assertEquals("La contraseña no puede estar vacía", viewModel.estado.value.errores.clave)
    }

    @Test
    fun `inicia sesion correctamente y actualiza la sesion global`() = runTest {
        val usuario = Usuario(1, "Ana", "ana@test.com", RolUsuario.CLIENTE)
        coEvery { repository.iniciarSesion("ana@test.com", "clave123") } returns usuario
        viewModel.onCorreoChange("ana@test.com")
        viewModel.onClaveChange("clave123")
        var recibido: Usuario? = null

        viewModel.iniciarSesion { recibido = it }

        assertEquals(usuario, recibido)
        assertEquals(usuario, sesionViewModel.usuarioActual.value)
        assertFalse(viewModel.estado.value.cargando)
    }

    @Test
    fun `muestra error cuando las credenciales son incorrectas`() = runTest {
        coEvery { repository.iniciarSesion(any(), any()) } returns null
        viewModel.onCorreoChange("ana@test.com")
        viewModel.onClaveChange("mala")

        viewModel.iniciarSesion {}

        assertEquals("Correo o contraseña incorrectos", viewModel.estado.value.errores.clave)
        assertNull(sesionViewModel.usuarioActual.value)
    }

    @Test
    fun `muestra mensaje de sin conexion cuando falla la red`() = runTest {
        coEvery { repository.iniciarSesion(any(), any()) } throws SinConexionException()
        viewModel.onCorreoChange("ana@test.com")
        viewModel.onClaveChange("clave123")

        viewModel.iniciarSesion {}

        assertNotNull(viewModel.estado.value.errores.clave)
        assertFalse(viewModel.estado.value.cargando)
    }
}
