package com.example.proyecto_final_moviles.repository

import com.example.proyecto_final_moviles.api.RetrofitClient
import com.example.proyecto_final_moviles.data.AvailabilityBody
import com.example.proyecto_final_moviles.data.User
import com.example.proyecto_final_moviles.walker.LocationWalker
import com.example.proyecto_final_moviles.walker.Walk

class WalkerRepository {
    private val api = RetrofitClient.api

    suspend fun getMe(): User {
        val r = api.getCurrentUser()
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}")
        return r.body() ?: throw Exception("Usuario vacío")
    }


    suspend fun activateWalker() {
        val r = api.setWalkerAvailability(AvailabilityBody(true))
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }

    suspend fun deactivateWalker() {
        val r = api.setWalkerAvailability(AvailabilityBody(false))
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }

    suspend fun sendLocation(latitude: Double, longitude: Double) {
        val r = api.sendWalkerLocation(
            LocationWalker(
                latitude = latitude.toString(),
                longitude = longitude.toString()
            )
        )
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }


    suspend fun getPendingWalks(): List<Walk> {
        val r = api.getWalkerPendingWalks()
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
        return r.body() ?: emptyList()
    }

    suspend fun getAcceptedWalks(): List<Walk> {
        val r = api.getWalkerAcceptedWalks()
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
        return r.body() ?: emptyList()
    }

    suspend fun getWalkById(id: Int): Walk {
        val r = api.getWalkById(id)
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
        return r.body() ?: throw Exception("Respuesta vacía al obtener detalle del paseo.")
    }

    suspend fun acceptWalk(id: Int) {
        val r = api.acceptWalk(id)
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }

    suspend fun rejectWalk(id: Int) {
        val r = api.rejectWalk(id)
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }

    suspend fun startWalk(id: Int) {
        val r = api.startWalk(id)
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }

    suspend fun endWalk(id: Int) {
        val r = api.endWalk(id)
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }
}

fun buildHttpError(code: Int, errorBody: String?, fallbackMsg: String?): String {
    val cleanBody = errorBody?.trim()
    return if (!cleanBody.isNullOrEmpty()) {
        "HTTP $code: $cleanBody"
    } else {
        "HTTP $code: ${fallbackMsg ?: "Error"}"
    }
}
