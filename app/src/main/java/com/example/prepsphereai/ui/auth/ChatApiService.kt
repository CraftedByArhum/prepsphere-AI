package com.example.prepsphereai.ui.auth

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// 1. Data Model for Sending Data
data class ChatRequest(
    val question: String
)

// 2. Data Model for Receiving Data
data class ChatResponse(
    val answer: String
)

// 3. The API Interface
interface ChatApi {
    // ✅ CRITICAL UPDATE: Added "Bearer" before the secret key
    @Headers(
        "Content-Type: application/json",
        "Authorization: Bearer secret123"
    )
    @POST("chat")
    suspend fun sendMessage(@Body request: ChatRequest): ChatResponse
}

// 4. The Singleton Instance
object RetrofitClient {
    private const val BASE_URL = "https://thin-forwarder.onrender.com/"

    // Custom client to handle the 60-second Render.com sleep delay
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: ChatApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChatApi::class.java)
    }
}