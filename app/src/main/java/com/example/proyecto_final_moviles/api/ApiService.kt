package com.example.proyecto_final_moviles.api

import com.example.proyecto_final_moviles.data.AuthResponse
import com.example.proyecto_final_moviles.data.AvailabilityBody
import com.example.proyecto_final_moviles.data.ClientRequest
import com.example.proyecto_final_moviles.data.LoginRequest
import com.example.proyecto_final_moviles.data.NearbyBody
import com.example.proyecto_final_moviles.data.Pet
import com.example.proyecto_final_moviles.data.PetBody
import com.example.proyecto_final_moviles.data.Review
import com.example.proyecto_final_moviles.data.ReviewBody
import com.example.proyecto_final_moviles.data.User
import com.example.proyecto_final_moviles.data.WalkerRequest
import com.example.proyecto_final_moviles.walker.LocationWalker
import com.example.proyecto_final_moviles.walker.Walk
import com.example.proyecto_final_moviles.walker.WalkBody
import com.example.proyecto_final_moviles.walker.Walker
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/clientlogin")
    suspend fun clientLogin(@Body body: LoginRequest): Response<AuthResponse>

    @POST("auth/walkerlogin")
    suspend fun walkerLogin(@Body body: LoginRequest): Response<AuthResponse>

    @POST("auth/clientregister")
    suspend fun clientRegister(@Body body: ClientRequest): Response<Unit>

    @POST("auth/walkerregister")
    suspend fun walkerRegister(@Body body: WalkerRequest): Response<Unit>

    @GET("me")
    suspend fun getCurrentUser(): Response<User>

    @GET("pets")
    suspend fun getPets(): Response<List<Pet>>

    @POST("pets")
    suspend fun createPet(@Body body: PetBody): Response<Pet>

    @PUT("pets/{id}")
    suspend fun updatePet(@Path("id") id: Int, @Body body: PetBody): Response<Pet>

    @DELETE("pets/{id}")
    suspend fun deletePet(@Path("id") id: Int): Response<Unit>

    @Multipart
    @POST("pets/{id}/photo")
    suspend fun uploadPetPhoto(@Path("id") id: Int, @Part photo: MultipartBody.Part): Response<Pet>

    @GET("walks")
    suspend fun getWalks(): Response<List<Walk>>

    @POST("walks")
    suspend fun createWalk(@Body body: WalkBody): Response<Unit>

    @GET("walks/{id}")
    suspend fun getWalkById(@Path("id") id: Int): Response<Walk>

    @POST("walks/{id}/review")
    suspend fun sendReview(@Path("id") walkId: Int, @Body body: ReviewBody): Response<Review>

    @POST("walkers/nearby")
    suspend fun walkersNearby(@Body body: NearbyBody): Response<List<Walker>>

    @POST("walkers/availability")
    suspend fun setWalkerAvailability(@Body body: AvailabilityBody): Response<Unit>

    @POST("walkers/location")
    suspend fun sendWalkerLocation(@Body body: LocationWalker): Response<Unit>

    @Multipart
    @POST("walkers/photo")
    suspend fun uploadWalkerPhoto(@Part photo: MultipartBody.Part): Response<User>

    @Multipart
    @POST("owners/photo")
    suspend fun uploadOwnerPhoto(@Part photo: MultipartBody.Part): Response<User>

    @GET("walks/pending")
    suspend fun getWalkerPendingWalks(): Response<List<Walk>>

    @GET("walks/accepted")
    suspend fun getWalkerAcceptedWalks(): Response<List<Walk>>

    @POST("walks/{id}/accept")
    suspend fun acceptWalk(@Path("id") id: Int): Response<Unit>

    @POST("walks/{id}/reject")
    suspend fun rejectWalk(@Path("id") id: Int): Response<Unit>

    @POST("walks/{id}/start")
    suspend fun startWalk(@Path("id") id: Int): Response<Unit>

    @POST("walks/{id}/end")
    suspend fun endWalk(@Path("id") id: Int): Response<Unit>
}
