package com.proyecto.cocinacapital.network

/**
 * Token JWT de la sesión activa. El interceptor de [ApiClient] lo adjunta como
 * Authorization: Bearer <token> en las llamadas a ms-promociones y ms-tickets.
 */
object SesionToken {
    @Volatile
    var token: String? = null
}
