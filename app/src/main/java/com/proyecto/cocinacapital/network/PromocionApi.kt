package com.proyecto.cocinacapital.network

import com.proyecto.cocinacapital.network.dto.PromocionDto
import com.proyecto.cocinacapital.network.dto.PromocionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints de ms-promociones (puerto 8082). */
interface PromocionApi {

    @GET("api/promociones")
    suspend fun listar(): List<PromocionDto>

    @POST("api/promociones")
    suspend fun crear(@Body request: PromocionRequest): PromocionDto

    @PUT("api/promociones/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body request: PromocionRequest): PromocionDto

    @DELETE("api/promociones/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}
