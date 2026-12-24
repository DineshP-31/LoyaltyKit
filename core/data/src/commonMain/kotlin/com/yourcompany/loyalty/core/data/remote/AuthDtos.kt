package com.yourcompany.loyalty.core.data.remote

import com.yourcompany.loyalty.core.domain.model.User
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class RegisterRequestDto(val name: String, val email: String, val password: String)

@Serializable
data class AuthResponseDto(val accessToken: String, val user: UserDto)

@Serializable
data class UserDto(val id: String, val name: String, val email: String)

fun UserDto.toDomain() = User(id = id, name = name, email = email)
