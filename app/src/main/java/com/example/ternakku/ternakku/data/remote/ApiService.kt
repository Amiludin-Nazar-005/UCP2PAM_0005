package com.example.ternakku.data.remote

import com.example.ternakku.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getHewan(): Response<ApiResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): Response<ApiResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): Response<ApiResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<ApiResponse<Any>>
}
