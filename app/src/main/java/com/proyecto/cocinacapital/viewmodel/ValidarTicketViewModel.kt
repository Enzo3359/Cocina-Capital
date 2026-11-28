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
                // El servidor decide si es válido y marca el ticket como utilizado de forma atómica;
                // si no, responde 409/404 y cae en el catch
                val ticket = ticketRepository.validar(codigoNormalizado)
                _resultado.value = ResultadoValidacion(
                    "Ticket válido: ${ticket.comercio}, ${ticket.cantidadPersonas} personas, " +
                        "descuento $${ticket.montoDescuento.toInt()}",
                    valido = true
                )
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
