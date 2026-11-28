package com.proyecto.cocinacapital.model

object EstadoTicket {
    const val DISPONIBLE = "disponible"
    const val UTILIZADO = "utilizado"
    const val VENCIDO = "vencido"
    const val ANULADO = "anulado"
}

data class Ticket(
    val id: Int = 0,
    val idUsuario: Int,
    val idPromocion: Int,
    val codigo: String,
    val estado: String = EstadoTicket.DISPONIBLE,
    val fechaCompra: String = "",
    val fechaUso: String? = null
)

/** Resultado de validar un ticket en el comercio, decidido por el servidor. */
data class ValidacionTicket(
    val resultado: String,
    val mensaje: String,
    val valido: Boolean
)
