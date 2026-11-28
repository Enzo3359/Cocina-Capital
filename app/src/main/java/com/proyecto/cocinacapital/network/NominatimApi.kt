package com.proyecto.cocinacapital.network

import com.proyecto.cocinacapital.network.dto.LugarNominatimDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API externa Nominatim (OpenStreetMap): convierte una dirección en coordenadas.
 * Pública y sin clave; su política exige un User-Agent que identifique la app
 * y como máximo una consulta por segundo (aquí solo se consulta al tocar un botón).
 */
interface NominatimApi {

    @GET("search")
    suspend fun buscar(
        @Query("q") direccion: String,
        @Query("format") formato: String = "jsonv2",
        @Query("limit") limite: Int = 1,
        @Query("countrycodes") pais: String = "cl",
        @Query("accept-language") idioma: String = "es"
    ): List<LugarNominatimDto>
}
