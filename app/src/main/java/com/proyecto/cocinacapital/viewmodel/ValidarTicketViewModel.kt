package com.proyecto.cocinacapital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyecto.cocinacapital.network.mensajeParaUsuario
import com.proyecto.cocinacapital.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ResultadoValidacion(val mensaje: String, val valido: Boolean)

class ValidarTicketViewModel(
    private val ticketRepository: TicketRepository,
    private val sesionViewModel: SesionViewModel
) : ViewModel() {

    private val _resultado = MutableStateFlow<ResultadoValidacion?>(null)
    val resultado: StateFlow<ResultadoValidacion?> = _resultado.asStateFlow()

    private val _validando = MutableStateFlow(false)
    val validando: StateFlow<Boolean> = _validando.asStateFlow()

    fun validarCodigo(codigo: String) {
        val codigoNormalizado = codigo.trim().uppercase()
        if (codigoNormalizado.isEmpty()) {
            _resultado.value = ResultadoValidacion("Código no reconocido", valido = false)
            return
        }
        if (_validando.value) return

        viewModelScope.launch {
            _validando.value = true
            try {
                // El servidor decide el resultado y marca el ticket como utilizado de forma atómica
                val validacion = ticketRepository.validar(codigoNormalizado)
                _resultado.value = ResultadoValidacion(validacion.mensaje, validacion.valido)
            } catch (e: Exception) {
                _resultado.value = ResultadoValidacion(
                    e.mensajeParaUsuario("Ocurrió un error al validar, intentá de nuevo"),
                    valido = false
                )
            } finally {
                _validando.value = false
            }
        }
    }

    fun errorEscaneo() {
        _resultado.value = ResultadoValidacion(
            "No se pudo escanear el código, probá de nuevo o ingresalo manualmente",
            valido = false
        )
    }

    fun cerrarSesion() {
        sesionViewModel.cerrarSesion()
    }
}
