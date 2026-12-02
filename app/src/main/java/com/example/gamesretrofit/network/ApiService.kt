package com.example.gamesretrofit.network

import com.example.gamesretrofit.data.MessageDTO
import com.example.gamesretrofit.data.MessageRequest
import com.example.gamesretrofit.data.UserDTO
import com.example.gamesretrofit.data.UserRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("v1/users")
    suspend fun loginOrRegister(@Body request: UserRequest): Response<UserDTO>

    @GET("v1/messages")
    suspend fun getMessages(): Response<List<MessageDTO>>

    @POST("v1/messages")
    suspend fun sendMessage(@Body request: MessageRequest): Response<MessageDTO>
}