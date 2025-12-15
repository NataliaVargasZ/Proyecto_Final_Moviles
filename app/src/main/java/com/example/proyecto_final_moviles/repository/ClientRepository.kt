package com.example.proyecto_final_moviles.repository

import com.example.proyecto_final_moviles.api.RetrofitClient
import com.example.proyecto_final_moviles.data.NearbyBody
import com.example.proyecto_final_moviles.data.Pet
import com.example.proyecto_final_moviles.data.PetBody
import com.example.proyecto_final_moviles.walker.Walk
import com.example.proyecto_final_moviles.walker.WalkBody
import com.example.proyecto_final_moviles.walker.Walker
import okhttp3.MultipartBody

class ClientRepository {
    private val api = RetrofitClient.api

    suspend fun getPets(): List<Pet> {
        val r = api.getPets()
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}")
        return r.body() ?: emptyList()
    }

    suspend fun createPet(body: PetBody): Pet {
        val r = api.createPet(body)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}")
        return r.body() ?: throw Exception("Pet vacío")
    }

    suspend fun updatePet(id: Int, body: PetBody): Pet {
        val r = api.updatePet(id, body)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}")
        return r.body() ?: throw Exception("Pet vacío")
    }

    suspend fun deletePet(id: Int) {
        val r = api.deletePet(id)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()}")
    }

    suspend fun uploadPetPhoto(petId: Int, photo: MultipartBody.Part): Pet {
        val r = api.uploadPetPhoto(petId, photo)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()}")
        return r.body() ?: throw Exception("Pet vacío")
    }

    suspend fun getWalks(): List<Walk> {
        val r = api.getWalks()
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}")
        return r.body() ?: emptyList()
    }

    suspend fun createWalk(body: WalkBody) {
        val r = api.createWalk(body)
        if (!r.isSuccessful) {
            throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()}")
        }
    }

    suspend fun getNearbyWalkers(latitude: Double, longitude: Double): List<Walker> {
        val r = api.walkersNearby(
            NearbyBody(latitude.toString(), longitude.toString())
        )
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}")
        return r.body() ?: emptyList()
    }
    suspend fun getWalkById(id: Int): Walk {
        val r = api.getWalkById(id)
        if (!r.isSuccessful) {
            throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()}")
        }
        return r.body() ?: throw Exception("Paseo vacío")
    }


}

