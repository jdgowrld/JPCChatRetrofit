package com.example.gamesretrofit.repository

import com.example.gamesretrofit.data.MessageDTO
import com.example.gamesretrofit.data.MessageRequest
import com.example.gamesretrofit.data.UserDTO
import com.example.gamesretrofit.data.UserRequest
import com.example.gamesretrofit.network.RetrofitClient

class ChatRepository {
    suspend fun loginOrRegister(username: String): Result<UserDTO> {
        return try {
            val response = RetrofitClient.instance.loginOrRegister(UserRequest(username.trim()))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error del servidor (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión con el servidor"))
        }
    }

    suspend fun getMessages(): Result<List<MessageDTO>> {
        return try {
            val response = RetrofitClient.instance.getMessages()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener mensajes (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red al actualizar chat"))
        }
    }

    suspend fun sendMessage(userId: Int, content: String): Result<MessageDTO> {
        return try {
            val response = RetrofitClient.instance.sendMessage(MessageRequest(userId, content.trim()))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("No se pudo enviar (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red al enviar mensaje"))
        }
    }
}