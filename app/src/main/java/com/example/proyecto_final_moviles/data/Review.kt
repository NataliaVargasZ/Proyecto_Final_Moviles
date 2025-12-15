package com.example.proyecto_final_moviles.data

data class Review(
    val id: Int,
    val walkId: Int,
    val rating: Int,
    val comment: String?,
    val createAt: String,
    val reviewerName: String? = null

)

data class ReviewBody(
    val rating: Int,
    val comment: String?
)