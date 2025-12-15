package com.example.proyecto_final_moviles.walker

data class Walker(
    val id: Int,
    val name: String,
    val email: String,
    val photoUrl: String?,
    val rating: Double?,
    val isAvailable: Boolean
)