package com.proyecto.cocinacapital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyecto.cocinacapital.model.Promocion
import com.proyecto.cocinacapital.network.ApiException
import com.proyecto.cocinacapital.network.mensajeParaUsuario
import com.proyecto.cocinacapital.repository.PromocionRepository
import com.proyecto.cocinacapital.repository.UbicacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: PromocionRepository,
    private val ubicacionRepository: UbicacionRepository,
    private val sesionViewModel: SesionViewModel
) : ViewModel() {

    val promociones: StateFlow<List<Promocion>> = repository.promociones

    private val _estado = MutableStateFlow(AdminUiState())
    val estado: StateFlow<AdminUiState> = _estado.asStateFlow()

    private val _cargandoLista = MutableStateFlow(false)
    val cargandoLista: StateFlow<Boolean> = _cargandoLista.asStateFlow()

    fun cargarPromociones() {
        if (_cargandoLista.value) return
        viewModelScope.launch {
            _cargandoLista.value = true
            _estado.update { it.copy(error = null) }
            try {
                repository.refrescar()
            } catch (e: Exception) {
                _estado.update { it.copy(error = e.mensajeParaUsuario("No se pudieron cargar las promociones")) }
            } finally {
                _cargandoLista.value = false
            }
        }
    }

    fun abrirFormularioNuevo() {
        _estado.value = AdminUiState(mostrandoFormulario = true)
    }

    fun abrirFormularioEditar(promocion: Promocion) {
        _estado.value = AdminUiState(
            mostrandoFormulario = true,
            editandoId = promocion.id,
            comercio = promocion.comercio,
            beneficio = promocion.beneficio,
            condiciones = promocion.condiciones,
            periodo = promocion.periodo,
            direccion = promocion.direccion,
            latitud = promocion.latitud,
            longitud = promocion.longitud,
            ubicacionEncontrada = if (tieneCoordenadas(promocion.latitud, promocion.longitud)) {
                "Ubicación guardada (%.4f, %.4f)".format(promocion.latitud, promocion.longitud)
            } else null
        )
    }

    fun cerrarFormulario() {
        _estado.value = AdminUiState()
    }

    fun onComercioChange(valor: String) =
        _estado.update { it.copy(comercio = valor, errores = it.errores.copy(comercio = null)) }

    fun onBeneficioChange(valor: String) =
        _estado.update { it.copy(beneficio = valor, errores = it.errores.copy(beneficio = null)) }

    fun onCondicionesChange(valor: String) =
        _estado.update { it.copy(condiciones = valor, errores = it.errores.copy(condiciones = null)) }

    fun onPeriodoChange(valor: String) =
        _estado.update { it.copy(periodo = valor, errores = it.errores.copy(periodo = null)) }

    /** Si cambia la dirección, la ubicación anterior deja de ser válida y hay que buscarla de nuevo. */
    fun onDireccionChange(valor: String) =
        _estado.update {
            it.copy(
                direccion = valor,
                latitud = 0.0,
                longitud = 0.0,
                ubicacionEncontrada = null,
                errores = it.errores.copy(direccion = null)
            )
        }

    /** Consulta la API externa Nominatim y guarda en el formulario las coordenadas encontradas. */
    fun buscarUbicacion() {
        val actual = _estado.value
        if (actual.buscandoUbicacion) return
        val errorDireccion = validarObligatorio(actual.direccion, "La dirección", 150)
        if (errorDireccion != null) {
            _estado.update { it.copy(errores = it.errores.copy(direccion = errorDireccion)) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(buscandoUbicacion = true, errores = it.errores.copy(direccion = null)) }
            try {
                val ubicacion = ubicacionRepository.buscar(actual.direccion)
                _estado.update {
                    if (ubicacion == null) {
                        it.copy(
                            buscandoUbicacion = false,
                            errores = it.errores.copy(
                                direccion = "No encontramos esa dirección, agrega la comuna o revisa el nombre"
                            )
                        )
                    } else {
                        it.copy(
                            buscandoUbicacion = false,
                            latitud = ubicacion.latitud,
                            longitud = ubicacion.longitud,
                            ubicacionEncontrada = ubicacion.descripcion
                        )
                    }
                }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        buscandoUbicacion = false,
                        errores = it.errores.copy(
                            direccion = e.mensajeParaUsuario("No se pudo buscar la dirección, intenta de nuevo")
                        )
                    )
                }
            }
        }
    }

    private fun tieneCoordenadas(latitud: Double, longitud: Double) = latitud != 0.0 || longitud != 0.0

    private fun validarObligatorio(valor: String, campo: String, maximo: Int): String? = when {
        valor.isBlank() -> "$campo no puede estar vacío"
        valor.trim().length > maximo -> "$campo admite hasta $maximo caracteres"
        else -> null
    }

    fun guardar() {
        val actual = _estado.value
        if (actual.cargando) return

        // Mismos límites que valida ms-promociones
        val errores = AdminErrores(
            comercio = validarObligatorio(actual.comercio, "El comercio", 80),
            beneficio = validarObligatorio(actual.beneficio, "El beneficio", 120),
            condiciones = validarObligatorio(actual.condiciones, "Las condiciones", 255),
            periodo = validarObligatorio(actual.periodo, "El periodo", 80),
            direccion = validarObligatorio(actual.direccion, "La dirección", 150)
                ?: if (!tieneCoordenadas(actual.latitud, actual.longitud)) {
                    "Toca \"Buscar ubicación\" para ubicar la dirección"
                } else null
        )
        _estado.update { it.copy(errores = errores, error = null) }
        if (errores != AdminErrores()) return

        val promocion = Promocion(
            id = actual.editandoId ?: 0,
            comercio = actual.comercio,
            beneficio = actual.beneficio,
            condiciones = actual.condiciones,
            periodo = actual.periodo,
            direccion = actual.direccion,
            latitud = actual.latitud,
            longitud = actual.longitud
        )

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            try {
                if (actual.editandoId == null) {
                    repository.crear(promocion)
                } else {
                    repository.actualizar(promocion)
                }
                cerrarFormulario()
            } catch (e: ApiException) {
                // Si el servidor rechaza un campo, se muestra bajo ese campo
                _estado.update {
                    it.copy(
                        cargando = false,
                        error = e.message,
                        errores = AdminErrores(
                            comercio = e.errores["comercio"],
                            beneficio = e.errores["beneficio"],
                            condiciones = e.errores["condiciones"],
                            periodo = e.errores["periodo"],
                            direccion = e.errores["direccion"]
                        )
                    )
                }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(cargando = false, error = e.mensajeParaUsuario("No se pudo guardar la promoción, intentá de nuevo"))
                }
            }
        }
    }

    fun eliminar(promocion: Promocion) {
        viewModelScope.launch {
            try {
                repository.eliminar(promocion)
            } catch (e: Exception) {
                _estado.update {
                    it.copy(error = e.mensajeParaUsuario("No se pudo eliminar la promoción, intentá de nuevo"))
                }
            }
        }
    }

    fun cerrarSesion() {
        sesionViewModel.cerrarSesion()
    }
}
