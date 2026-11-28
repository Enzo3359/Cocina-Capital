package com.proyecto.cocinacapital.viewmodel

import androidx.lifecycle.ViewModel
import com.proyecto.cocinacapital.model.Usuario
import com.proyecto.cocinacapital.network.SesionToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SesionViewModel : ViewModel() {
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    fun iniciarSesion(usuario: Usuario) {
        _usuarioActual.value = usuario
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        SesionToken.token = null
    }
}
