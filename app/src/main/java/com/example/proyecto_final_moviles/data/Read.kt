package com.example.proyecto_final_moviles.data

fun String?.normalizeWalkStatus(): String = this?.trim()?.uppercase() ?: "UNKNOWN"

fun String.walkStatusLabel(): String = when (this) {
    "PENDING" -> "Pendiente"
    "ACCEPTED" -> "Aceptado"
    "REJECTED" -> "Rechazado"
    "ONGOING" -> "En curso"
    "FINISHED" -> "Finalizado"
    else -> "Desconocido"
}
