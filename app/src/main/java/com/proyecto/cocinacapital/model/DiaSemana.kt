package com.proyecto.cocinacapital.model

/** Mismos valores que el enum DiaSemana de ms-promociones. */
object DiaSemana {
    val valores = listOf("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO")

    fun etiqueta(dia: String): String = when (dia) {
        "LUNES" -> "Lunes"
        "MARTES" -> "Martes"
        "MIERCOLES" -> "Miércoles"
        "JUEVES" -> "Jueves"
        "VIERNES" -> "Viernes"
        "SABADO" -> "Sábado"
        "DOMINGO" -> "Domingo"
        else -> dia
    }
}
