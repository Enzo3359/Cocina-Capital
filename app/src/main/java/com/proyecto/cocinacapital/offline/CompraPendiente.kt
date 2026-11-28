package com.proyecto.cocinacapital.offline

/** Una compra de ticket que no se pudo enviar a ms-tickets por falta de conexión. */
data class CompraPendiente(
    val idPromocion: Int,
    val cantidadPersonas: Int,
    val comercio: String
)
