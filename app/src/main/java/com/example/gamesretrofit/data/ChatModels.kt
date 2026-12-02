package com.example.gamesretrofit.data

data class UserDTO(
    val id: Int,
    val username: String
)

data class UserRequest(
    val username: String
)

data class MessageDTO(
    val id: Int,
    val user_id: Int,
    val content: String,
    val created_at: String?,
    val user: UserDTO?
)

data class MessageRequest(
    val user_id: Int,
    val content: String
)