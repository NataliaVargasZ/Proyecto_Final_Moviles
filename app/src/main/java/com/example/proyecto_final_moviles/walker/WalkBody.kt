package com.example.proyecto_final_moviles.walker
import com.google.gson.annotations.SerializedName

data class WalkBody(
    @SerializedName("pet_id") val petId: Int,
    @SerializedName("walker_id") val walkerId: Int,
    @SerializedName("scheduled_at") val scheduledAt: String,
    @SerializedName("duration_minutes") val durationMinutes: Int,
    val notes: String?
)