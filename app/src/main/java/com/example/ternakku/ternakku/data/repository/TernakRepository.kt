package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.RetrofitClient
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.first
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class ApiException(val code: Int, message: String) : Exception(message)

class TernakRepository(private val tokenManager: TokenManager) {

    @Volatile
    private var cachedToken: String? = null

    private val api: ApiService = RetrofitClient.create { cachedToken }

    // ---------- Session ----------
    suspend fun loadSession(): Boolean {
        cachedToken = tokenManager.token.first()
        return cachedToken != null
    }

    suspend fun logout() {
        cachedToken = null
        tokenManager.clear()
    }

    // ---------- Auth ----------
    suspend fun login(email: String, password: String): Result<LoginResponse> =
        safeCall { api.login(LoginRequest(email, password)) }.onSuccess {
            cachedToken = it.token
            tokenManager.save(it.token, it.user.username ?: "")
        }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> =
        safeCall { api.register(RegisterRequest(username, email, password)) }

    // ---------- Hewan (CRUD) ----------
    suspend fun getAll() = safeCall { api.getHewan() }
    suspend fun getById(id: Int) = safeCall { api.getHewanById(id) }
    suspend fun create(body: HewanRequest) = safeCall { api.createHewan(body) }
    suspend fun update(id: Int, body: HewanRequest) = safeCall { api.updateHewan(id, body) }
    suspend fun delete(id: Int) = safeCall { api.deleteHewan(id) }

    // ---------- Helper error handling ----------
    private suspend fun <T> safeCall(block: suspend () -> Response<T>): Result<T> = try {
        val response = block()
        val body = response.body()
        if (response.isSuccessful && body != null) Result.success(body)
        else Result.failure(parseError(response))
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Result.failure(ApiException(0, "Tidak dapat terhubung ke server. Pastikan XAMPP (MySQL) dan backend sedang berjalan."))
    } catch (e: Exception) {
        Result.failure(ApiException(-1, e.message ?: "Terjadi kesalahan tidak terduga"))
    }

    private fun <T> parseError(response: Response<T>): ApiException {
        val raw = try { response.errorBody()?.string() } catch (e: Exception) { null }
        var message = "Terjadi kesalahan (kode ${response.code()})"
        if (!raw.isNullOrBlank()) {
            try {
                val obj = JsonParser.parseString(raw).asJsonObject
                val errors = obj.get("errors")
                if (errors != null && errors.isJsonArray && errors.asJsonArray.size() > 0) {
                    // format express-validator: { errors: [ { msg: "..." } ] }
                    message = errors.asJsonArray.joinToString("\n") {
                        it.asJsonObject.get("msg")?.asString ?: ""
                    }
                } else if (obj.has("message")) {
                    message = obj.get("message").asString
                }
            } catch (_: Exception) { /* bukan JSON, pakai pesan default */ }
        }
        return ApiException(response.code(), message)
    }
}
