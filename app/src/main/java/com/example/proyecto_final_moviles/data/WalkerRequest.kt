package com.example.proyecto_final_moviles.data

import com.google.gson.annotations.SerializedName

data class WalkerRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("price_hour")
    val priceHour: String
)

data class AvailabilityBody(
    @SerializedName("is_available")
    val isAvailable: Boolean
)
