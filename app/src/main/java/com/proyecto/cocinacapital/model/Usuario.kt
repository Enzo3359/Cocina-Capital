package com.proyecto.cocinacapital.model

object RolUsuario {
    const val CLIENTE = "cliente"
    const val PERSONAL = "personal"
    const val ADMINISTRADOR = "administrador"
}

// La clave nunca viaja de vuelta desde el servidor, por eso no forma parte del modelo
data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String = RolUsuario.CLIENTE
)
