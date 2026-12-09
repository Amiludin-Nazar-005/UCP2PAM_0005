package com.example.ternakku.data.remote

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Emulator Android  -> 10.0.2.2 (= localhost laptop)
    // HP fisik (1 WiFi) -> ganti dengan IP laptop, mis. "http://192.168.1.10:3000/api/v1/"
    const val BASE_URL = "http://localhost:3000/api/v1/"
    fun create(tokenProvider: () -> String?): ApiService {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

        // Interceptor: otomatis menyisipkan JWT ke setiap request
        val auth = Interceptor { chain ->
            val builder = chain.request().newBuilder()
            tokenProvider()?.let { builder.addHeader("Authorization", "Bearer $it") }
            chain.proceed(builder.build())
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(auth)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val gson = GsonBuilder().serializeNulls().create()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
