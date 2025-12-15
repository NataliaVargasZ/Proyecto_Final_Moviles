package com.example.proyecto_final_moviles.repository

import com.example.proyecto_final_moviles.api.ApiService
import com.example.proyecto_final_moviles.api.RetrofitClient
import com.example.proyecto_final_moviles.data.AuthResponse
import com.example.proyecto_final_moviles.data.ClientRequest
import com.example.proyecto_final_moviles.data.LoginRequest
import com.example.proyecto_final_moviles.data.User
import com.example.proyecto_final_moviles.data.WalkerRequest

class AuthRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun clientLogin(request: LoginRequest): Pair<AuthResponse, User> {
        val loginRes = api.clientLogin(request)
        if (!loginRes.isSuccessful) {
            throw Exception("HTTP ${loginRes.code()}: ${loginRes.errorBody()?.string() ?: loginRes.message()}")
        }

        val authResponse = loginRes.body() ?: throw Exception("Respuesta vacía en login")
        RetrofitClient.authToken = authResponse.finalToken

        val me = api.getCurrentUser()
        if (!me.isSuccessful) {
            throw Exception("HTTP ${me.code()}: ${me.errorBody()?.string() ?: me.message()}")
        }
        val currentUser = me.body() ?: throw Exception("Respuesta vacía en /me")

        return authResponse to currentUser
    }

    suspend fun walkerLogin(request: LoginRequest): Pair<AuthResponse, User> {
        val loginRes = api.walkerLogin(request)
        if (!loginRes.isSuccessful) {
            throw Exception("HTTP ${loginRes.code()}: ${loginRes.errorBody()?.string() ?: loginRes.message()}")
        }

        val authResponse = loginRes.body() ?: throw Exception("Respuesta vacía en login")
        RetrofitClient.authToken = authResponse.finalToken

        val me = api.getCurrentUser()
        if (!me.isSuccessful) {
            throw Exception("HTTP ${me.code()}: ${me.errorBody()?.string() ?: me.message()}")
        }
        val currentUser = me.body() ?: throw Exception("Respuesta vacía en /me")

        return authResponse to currentUser
    }

    suspend fun clientRegister(request: ClientRequest) {
        val r = api.clientRegister(request)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string() ?: r.message()}")
    }

    suspend fun walkerRegister(request: WalkerRequest) {
        val r = api.walkerRegister(request)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string() ?: r.message()}")
    }
}
