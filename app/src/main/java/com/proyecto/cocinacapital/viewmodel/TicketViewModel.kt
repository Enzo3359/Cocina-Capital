package com.proyecto.cocinacapital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyecto.cocinacapital.network.mensajeParaUsuario
import com.proyecto.cocinacapital.repository.PromocionRepository
import com.proyecto.cocinacapital.repository.TicketRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TicketViewModel(
    private val ticketRepository: TicketRepository,
    private val promocionRepository: PromocionRepository,
    private val sesionViewModel: SesionViewModel
) : ViewModel() {

    val tickets: StateFlow<List<TicketConPromocion>> = sesionViewModel.usuarioActual
        .flatMapLatest { usuario ->
            if (usuario == null) {
                flowOf(emptyList())
            } else {
                combine(
                    ticketRepository.obtenerTicketsDeUsuario(usuario.id),
                    promocionRepository.promociones
                ) { tickets, promociones ->
                    tickets.map { ticket ->
                        TicketConPromocion(
                            ticket = ticket,
                            promocion = promociones.find { it.id == ticket.idPromocion }
                        )
                    }
                }
            }
        }
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /**
     * Pide al servidor los tickets del usuario (el estado puede haber cambiado si el
     * comercio ya lo validó) y las promociones, para mostrar el nombre del comercio.
     */
    fun cargarTickets() {
        val usuario = sesionViewModel.usuarioActual.value ?: return
        if (_cargando.value) return
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                ticketRepository.refrescarTicketsDeUsuario(usuario.id)
                if (promocionRepository.promociones.value.isEmpty()) {
                    promocionRepository.refrescar()
                }
            } catch (e: Exception) {
                _error.value = e.mensajeParaUsuario("No se pudieron cargar tus tickets")
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cerrarSesion() {
        sesionViewModel.cerrarSesion()
    }
}
