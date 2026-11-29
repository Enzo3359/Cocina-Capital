package com.proyecto.cocinacapital.viewmodel

import com.proyecto.cocinacapital.model.RolUsuario
import com.proyecto.cocinacapital.model.Usuario
import com.proyecto.cocinacapital.network.SesionToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SesionViewModelTest {

    @Test
    fun `iniciarSesion guarda el usuario actual`() {
        val viewModel = SesionViewModel()
        val usuario = Usuario(1, "Ana", "ana@test.com", RolUsuario.ADMINISTRADOR)

        viewModel.iniciarSesion(usuario)

        assertEquals(usuario, viewModel.usuarioActual.value)
    }

    @Test
    fun `cerrarSesion limpia el usuario actual y el token guardado`() {
        val viewModel = SesionViewModel()
        viewModel.iniciarSesion(Usuario(1, "Ana", "ana@test.com"))
        SesionToken.token = "token-de-prueba"

        viewModel.cerrarSesion()

        assertNull(viewModel.usuarioActual.value)
        assertNull(SesionToken.token)
    }
}
