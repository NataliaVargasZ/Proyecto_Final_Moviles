package com.example.proyecto_final_moviles.data

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val photoUrl: String? = null
)
