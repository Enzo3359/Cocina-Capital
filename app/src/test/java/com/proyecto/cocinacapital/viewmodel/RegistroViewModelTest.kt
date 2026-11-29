package com.proyecto.cocinacapital.viewmodel

import com.proyecto.cocinacapital.model.Usuario
import com.proyecto.cocinacapital.network.ApiException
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = mockk<UsuarioRepository>()
    private lateinit var viewModel: RegistroViewModel

    @Before
    fun antes() {
        Dispatchers.setMain(dispatcher)
        viewModel = RegistroViewModel(repository)
    }

    @After
    fun despues() {
        Dispatchers.resetMain()
    }

    private fun llenarFormularioValido() {
        viewModel.onNombreChange("Ana")
        viewModel.onCorreoChange("ana@test.com")
        viewModel.onClaveChange("clave123")
        viewModel.onConfirmarClaveChange("clave123")
        viewModel.onAceptaTerminosChange(true)
    }

    @Test
    fun `rechaza una clave sin digitos`() = runTest {
        llenarFormularioValido()
        viewModel.onClaveChange("sololetras")
        viewModel.onConfirmarClaveChange("sololetras")
        var exito = false

        viewModel.registrar { exito = true }

        assertFalse(exito)
        assertEquals("la contraseña debe contener al menos un dígito", viewModel.estado.value.errores.clave)
    }

    @Test
    fun `rechaza una clave muy corta`() = runTest {
        llenarFormularioValido()
        viewModel.onClaveChange("abc1")
        viewModel.onConfirmarClaveChange("abc1")

        viewModel.registrar {}

        assertEquals("la contraseña debe contener al menos 8 caracteres", viewModel.estado.value.errores.clave)
    }

    @Test
    fun `rechaza un correo con formato invalido`() = runTest {
        llenarFormularioValido()
        viewModel.onCorreoChange("no-es-un-correo")

        viewModel.registrar {}

        assertNotNull(viewModel.estado.value.errores.correo)
        coVerify(exactly = 0) { repository.registrar(any(), any(), any()) }
    }

    @Test
    fun `rechaza cuando las claves no coinciden`() = runTest {
        llenarFormularioValido()
        viewModel.onConfirmarClaveChange("otraClave123")

        viewModel.registrar {}

        assertEquals("La contraseña debe ser igual", viewModel.estado.value.errores.confirmarClave)
    }

    @Test
    fun `rechaza si no aceptan los terminos y condiciones`() = runTest {
        llenarFormularioValido()
        viewModel.onAceptaTerminosChange(false)

        viewModel.registrar {}

        assertNotNull(viewModel.estado.value.errores.aceptaTerminos)
    }

    @Test
    fun `registra correctamente cuando todos los datos son validos`() = runTest {
        llenarFormularioValido()
        coEvery { repository.registrar("Ana", "ana@test.com", "clave123") } returns Usuario(1, "Ana", "ana@test.com")
        var exito = false

        viewModel.registrar { exito = true }

        assertTrue(exito)
        assertFalse(viewModel.estado.value.cargando)
    }

    @Test
    fun `muestra mensaje de correo duplicado cuando el servidor responde 409`() = runTest {
        llenarFormularioValido()
        coEvery { repository.registrar(any(), any(), any()) } throws ApiException(409, "conflicto")

        viewModel.registrar {}

        assertEquals("Ya existe una cuenta con este correo", viewModel.estado.value.errores.correo)
    }
}
