package com.example.proyecto_final_moviles.data

import com.google.gson.annotations.SerializedName

data class Pet(
    val id: Int,

    @SerializedName(value = "name", alternate = ["nombre"])
    val name: String,

    @SerializedName(value = "type", alternate = ["species", "petType", "tipo"])
    val type: String?,

    @SerializedName(value = "photoUrl", alternate = ["photo_url", "photo"])
    val photoUrl: String?,

    @SerializedName(value = "notes", alternate = ["notas", "nota", "note", "description", "descripcion"])
    val notes: String?,

    @SerializedName(value = "ownerId", alternate = ["owner_id", "idOwner", "id_dueno"])
    val ownerId: Int
)

data class PetBody(
    val name: String,

    @SerializedName(value = "type", alternate = ["species"])
    val type: String,

    @SerializedName(value = "notes", alternate = ["notas"])
    val notes: String?
)
data class NearbyBody(
    val latitude: String,
    val longitude: String
)