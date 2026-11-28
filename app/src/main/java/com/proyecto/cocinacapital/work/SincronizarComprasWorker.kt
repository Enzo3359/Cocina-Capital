package com.proyecto.cocinacapital.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.proyecto.cocinacapital.network.ApiClient
import com.proyecto.cocinacapital.network.SinConexionException
import com.proyecto.cocinacapital.offline.ColaComprasPendientes
import com.proyecto.cocinacapital.repository.TicketRepository

/**
 * Corre cuando el dispositivo tiene WiFi: envía a ms-tickets las compras
 * que quedaron pendientes por falta de conexión.
 */
class SincronizarComprasWorker(contexto: Context, parametros: WorkerParameters) :
    CoroutineWorker(contexto, parametros) {

    private val cola = ColaComprasPendientes(contexto)
    private val ticketRepository = TicketRepository(ApiClient.ticketApi)

    override suspend fun doWork(): Result {
        val pendientes = cola.obtenerTodas()
        if (pendientes.isEmpty()) return Result.success()

        var siguePendienteAlguna = false
        for (compra in pendientes) {
            try {
                ticketRepository.comprarTicket(
                    idPromocion = compra.idPromocion,
                    cantidadPersonas = compra.cantidadPersonas
                )
                cola.quitar(compra)
            } catch (e: SinConexionException) {
                // Sin conexión todavía (o se perdió la de WiFi): se reintenta en la próxima corrida
                siguePendienteAlguna = true
            } catch (e: Exception) {
                // El servidor rechazó la compra (ej. ya tiene ticket de esa promoción): reintentar no sirve
                cola.quitar(compra)
            }
        }
        return if (siguePendienteAlguna) Result.retry() else Result.success()
    }

    companion object {
        private const val NOMBRE_TRABAJO = "sincronizar_compras_pendientes"

        /** Encola el trabajo si no hay uno ya esperando la conexión. */
        fun encolar(contexto: Context) {
            val restricciones = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.UNMETERED) // WiFi (o red no medida)
                .build()
            val solicitud = OneTimeWorkRequestBuilder<SincronizarComprasWorker>()
                .setConstraints(restricciones)
                .build()
            WorkManager.getInstance(contexto)
                .enqueueUniqueWork(NOMBRE_TRABAJO, ExistingWorkPolicy.KEEP, solicitud)
        }
    }
}
