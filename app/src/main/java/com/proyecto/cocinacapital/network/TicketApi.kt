package com.proyecto.cocinacapital.network

import com.proyecto.cocinacapital.network.dto.CompraRequest
import com.proyecto.cocinacapital.network.dto.TicketDto
import com.proyecto.cocinacapital.network.dto.ValidarTicketRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Endpoints de ms-tickets (puerto 8083). El usuario se identifica por el JWT, no por la URL. */
interface TicketApi {

    @POST("api/tickets/comprar")
    suspend fun comprar(@Body request: CompraRequest): TicketDto

    @GET("api/tickets/mis-tickets")
    suspend fun misTickets(): List<TicketDto>

    @POST("api/tickets/validar")
    suspend fun validar(@Body request: ValidarTicketRequest): TicketDto
}
