package com.proyecto.cocinacapital.offline

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.proyecto.cocinacapital.work.SincronizarComprasWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStoreCompras by preferencesDataStore(name = "compras_pendientes")
private val LLAVE_COMPRAS = stringPreferencesKey("cola")
private val gson = Gson()
private val tipoListaCompras = object : TypeToken<List<CompraPendiente>>() {}.type

/**
 * Guarda en disco las compras de ticket que no se pudieron enviar por falta de conexión,
 * y dispara su sincronización con WorkManager apenas el teléfono tenga WiFi.
 */
class ColaComprasPendientes(private val contexto: Context) {

    val pendientes: Flow<List<CompraPendiente>> = contexto.dataStoreCompras.data.map { preferencias ->
        deserializar(preferencias[LLAVE_COMPRAS])
    }

    /** Encola la compra localmente y programa el trabajo que la reintentará con WiFi. */
    suspend fun agregarYProgramarSincronizacion(compra: CompraPendiente) {
        agregar(compra)
        SincronizarComprasWorker.encolar(contexto)
    }

    suspend fun obtenerTodas(): List<CompraPendiente> = pendientes.first()

    suspend fun quitar(compra: CompraPendiente) {
        contexto.dataStoreCompras.edit { preferencias ->
            val actuales = deserializar(preferencias[LLAVE_COMPRAS])
            preferencias[LLAVE_COMPRAS] = gson.toJson(actuales - compra)
        }
    }

    private suspend fun agregar(compra: CompraPendiente) {
        contexto.dataStoreCompras.edit { preferencias ->
            val actuales = deserializar(preferencias[LLAVE_COMPRAS])
            preferencias[LLAVE_COMPRAS] = gson.toJson(actuales + compra)
        }
    }

    private fun deserializar(json: String?): List<CompraPendiente> =
        json?.let { gson.fromJson<List<CompraPendiente>>(it, tipoListaCompras) }.orEmpty()
}
