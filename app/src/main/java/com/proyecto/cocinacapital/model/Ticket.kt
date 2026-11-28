package com.proyecto.cocinacapital.model

object EstadoTicket {
    const val DISPONIBLE = "DISPONIBLE"
    const val UTILIZADO = "UTILIZADO"
    const val VENCIDO = "VENCIDO"
}

data class Ticket(
    val id: Int = 0,
    val idUsuario: Int,
    val idPromocion: Int,
    val comercio: String,
    val cantidadPersonas: Int,
    val consumoPromedioPorPersona: Double,
    val porcentajeDescuento: Double,
    val montoConsumoEstimado: Double,
    val precioTicket: Double,
    val montoDescuento: Double,
    val codigoQr: String,
    val estado: String = EstadoTicket.DISPONIBLE,
    val fechaCompra: String = "",
    val fechaUso: String? = null
)
