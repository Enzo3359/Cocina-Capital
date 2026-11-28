package com.proyecto.cocinacapital.repository

import com.proyecto.cocinacapital.model.Usuario
import com.proyecto.cocinacapital.network.ApiException
import com.proyecto.cocinacapital.network.SesionToken
import com.proyecto.cocinacapital.network.UsuarioApi
import com.proyecto.cocinacapital.network.dto.LoginRequest
import com.proyecto.cocinacapital.network.dto.RegistroRequest
import com.proyecto.cocinacapital.network.dto.aModelo
import com.proyecto.cocinacapital.network.llamadaApi
import java.net.HttpURLConnection

class UsuarioRepository(private val api: UsuarioApi) {

    /** Crea la cuenta en ms-usuarios. Lanza [ApiException] con código 409 si el correo ya existe. */
    suspend fun registrar(nombre: String, correo: String, clave: String): Usuario {
        val dto = llamadaApi { api.registrar(RegistroRequest(nombre.trim(), correo.trim(), clave)) }
        SesionToken.token = dto.token
        return dto.aModelo()
    }

    /** Devuelve el usuario si las credenciales son correctas, o null si son incorrectas. */
    suspend fun iniciarSesion(correo: String, clave: String): Usuario? =
        try {
            val dto = llamadaApi { api.iniciarSesion(LoginRequest(correo.trim(), clave)) }
            SesionToken.token = dto.token
            dto.aModelo()
        } catch (e: ApiException) {
            if (e.codigo == HttpURLConnection.HTTP_UNAUTHORIZED) null else throw e
        }
}
