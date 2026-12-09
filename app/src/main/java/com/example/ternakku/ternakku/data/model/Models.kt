package com.example.ternakku.data.model

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val username: String, val email: String, val password: String)

data class UserDto(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class LoginResponse(val message: String? = null, val token: String, val user: UserDto)
data class RegisterResponse(val message: String? = null, val data: UserDto? = null)

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Int,
    val status: String
)

data class ApiResponse<T>(
    val success: Boolean? = null,
    val message: String? = null,
    val data: T? = null
)
