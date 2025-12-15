package com.example.proyecto_final_moviles.walker

import com.example.proyecto_final_moviles.data.Pet
import com.google.gson.annotations.SerializedName

data class Walk(
    val id: Int,

    @SerializedName(value = "pet", alternate = ["mascota"])
    val pet: Pet? = null,

    @SerializedName(value = "walkerId", alternate = ["walker_id"])
    val walkerId: Int? = null,

    @SerializedName(value = "ownerId", alternate = ["owner_id"])
    val ownerId: Int? = null,

    @SerializedName(value = "status", alternate = ["estado"])
    val status: String? = null,

    @SerializedName(value = "date", alternate = ["fecha"])
    val date: String? = null,

    @SerializedName(value = "hour", alternate = ["hora"])
    val hour: String? = null,

    @SerializedName(value = "price", alternate = ["precio"])
    val price: Double? = null,

    @SerializedName(value = "latitude", alternate = ["lat"])
    val latitude: Double? = null,

    @SerializedName(value = "longitude", alternate = ["lng", "lon"])
    val longitude: Double? = null,

    @SerializedName(value = "durationMinutes", alternate = ["duration_minutes", "duracion_minutos"])
    val durationMinutes: Int? = null,

    @SerializedName(value = "photos", alternate = ["fotos"])
    val photos: List<String> = emptyList(),

    @SerializedName(value = "route", alternate = ["ruta"])
    val route: List<LocationWalk> = emptyList()
)
