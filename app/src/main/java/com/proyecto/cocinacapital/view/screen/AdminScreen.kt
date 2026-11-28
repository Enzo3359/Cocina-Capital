package com.proyecto.cocinacapital.view.screen

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.proyecto.cocinacapital.model.DiaSemana
import com.proyecto.cocinacapital.model.Promocion
import com.proyecto.cocinacapital.navigation.Rutas
import com.proyecto.cocinacapital.view.components.EstadoCarga
import com.proyecto.cocinacapital.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdmin(
    navController: NavController,
    viewModel: AdminViewModel
) {
    val promociones by viewModel.promociones.collectAsState()
    val estado by viewModel.estado.collectAsState()
    val cargandoLista by viewModel.cargandoLista.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarPromociones()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administración de promociones") },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.cerrarSesion()
                            navController.navigate(Rutas.LOGIN) {
                                popUpTo(Rutas.ADMIN) { inclusive = true }
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.abrirFormularioNuevo() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Nueva promoción")
            }

            if (!estado.mostrandoFormulario) {
                EstadoCarga(
                    cargando = cargandoLista,
                    error = estado.error,
                    hayDatos = promociones.isNotEmpty(),
                    onReintentar = viewModel::cargarPromociones
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(promociones, key = { it.id }) { promocion ->
                    TarjetaPromocionAdmin(
                        promocion = promocion,
                        onEditar = { viewModel.abrirFormularioEditar(promocion) },
                        onEliminar = { viewModel.eliminar(promocion) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (estado.mostrandoFormulario) {
        var expandidoDia by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { viewModel.cerrarFormulario() },
            title = { Text(if (estado.editandoId == null) "Nueva promoción" else "Editar promoción") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = estado.comercio,
                        onValueChange = viewModel::onComercioChange,
                        label = { Text("Comercio") },
                        isError = estado.errores.comercio != null,
                        supportingText = {
                            estado.errores.comercio?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = estado.consumoPromedioPorPersona,
                        onValueChange = viewModel::onConsumoPromedioChange,
                        label = { Text("Consumo promedio por persona ($)") },
                        placeholder = { Text("Ej: 15000") },
                        isError = estado.errores.consumoPromedioPorPersona != null,
                        supportingText = {
                            estado.errores.consumoPromedioPorPersona?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column {
                        Text(
                            "Día de la semana",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box {
                            OutlinedButton(
                                onClick = { expandidoDia = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(DiaSemana.etiqueta(estado.diaSemana), modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expandidoDia,
                                onDismissRequest = { expandidoDia = false }
                            ) {
                                DiaSemana.valores.forEach { dia ->
                                    DropdownMenuItem(
                                        text = { Text(DiaSemana.etiqueta(dia)) },
                                        onClick = {
                                            viewModel.onDiaSemanaChange(dia)
                                            expandidoDia = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = estado.horaInicio,
                            onValueChange = viewModel::onHoraInicioChange,
                            label = { Text("Hora inicio") },
                            placeholder = { Text("19:00") },
                            isError = estado.errores.horaInicio != null,
                            supportingText = {
                                estado.errores.horaInicio?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = estado.horaFin,
                            onValueChange = viewModel::onHoraFinChange,
                            label = { Text("Hora fin") },
                            placeholder = { Text("23:00") },
                            isError = estado.errores.horaFin != null,
                            supportingText = {
                                estado.errores.horaFin?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = estado.porcentajeDescuento,
                        onValueChange = viewModel::onPorcentajeDescuentoChange,
                        label = { Text("% de descuento") },
                        placeholder = { Text("Ej: 20") },
                        isError = estado.errores.porcentajeDescuento != null,
                        supportingText = {
                            estado.errores.porcentajeDescuento?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = estado.direccion,
                        onValueChange = viewModel::onDireccionChange,
                        label = { Text("Dirección del comercio") },
                        placeholder = { Text("Ej: Avenida Perú 100, Viña del Mar") },
                        isError = estado.errores.direccion != null,
                        supportingText = {
                            estado.errores.direccion?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { viewModel.buscarUbicacion() },
                        enabled = !estado.buscandoUbicacion,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (estado.buscandoUbicacion) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Buscar ubicación")
                    }
                    estado.ubicacionEncontrada?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    estado.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.guardar() }, enabled = !estado.cargando) {
                    Crossfade(targetState = estado.cargando, label = "textoGuardar") { cargando ->
                        Text(if (cargando) "Guardando..." else "Guardar")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarFormulario() }, enabled = !estado.cargando) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaPromocionAdmin(
    promocion: Promocion,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(promocion.comercio, style = MaterialTheme.typography.titleMedium)
            Text(
                "${DiaSemana.etiqueta(promocion.diaSemana)} de ${promocion.horaInicio.take(5)} a ${promocion.horaFin.take(5)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "${promocion.porcentajeDescuento.toInt()}% de descuento · consumo promedio $${promocion.consumoPromedioPorPersona.toInt()} por persona",
                style = MaterialTheme.typography.bodyMedium
            )
            if (promocion.direccion.isNotBlank()) {
                Text(
                    promocion.direccion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEditar) { Text("Editar") }
                TextButton(onClick = onEliminar) { Text("Eliminar") }
            }
        }
    }
}
