package com.proyecto.cocinacapital.network

import com.proyecto.cocinacapital.network.dto.LoginRequest
import com.proyecto.cocinacapital.network.dto.RegistroRequest
import com.proyecto.cocinacapital.network.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.POST

/** Endpoints de ms-usuarios (puerto 8081). */
interface UsuarioApi {

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body request: RegistroRequest): UsuarioDto

    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body request: LoginRequest): UsuarioDto
}
