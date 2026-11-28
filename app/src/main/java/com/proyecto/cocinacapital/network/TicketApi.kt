package com.proyecto.cocinacapital.network

import com.proyecto.cocinacapital.network.dto.CompraRequest
import com.proyecto.cocinacapital.network.dto.TicketDto
import com.proyecto.cocinacapital.network.dto.ValidacionDto
import com.proyecto.cocinacapital.network.dto.ValidacionRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Endpoints de ms-tickets (puerto 8083). */
interface TicketApi {

    @POST("api/tickets")
    suspend fun comprar(@Body request: CompraRequest): TicketDto

    @GET("api/tickets/usuario/{idUsuario}")
    suspend fun listarPorUsuario(@Path("idUsuario") idUsuario: Int): List<TicketDto>

    @POST("api/tickets/validar")
    suspend fun validar(@Body request: ValidacionRequest): ValidacionDto
}
