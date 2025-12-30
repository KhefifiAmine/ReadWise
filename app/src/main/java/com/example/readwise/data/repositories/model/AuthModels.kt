package com.example.readwise.data.repositories.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val bio: String?,
    val profile_image_url: String?,
    val created_at: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val token: String?,
    val user: User?
)

data class UpdateProfileRequest(
    val name: String,
    val bio: String?
)
