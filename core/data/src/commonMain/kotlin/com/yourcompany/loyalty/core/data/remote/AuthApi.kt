package com.yourcompany.loyalty.core.data.remote

/** Auth endpoints. Calls throw [ApiException] when the server answers with a non-2xx status. */
interface AuthApi {
    suspend fun login(tenantId: String, request: LoginRequestDto): AuthResponseDto
    suspend fun register(tenantId: String, request: RegisterRequestDto): AuthResponseDto
}

class ApiException(val statusCode: Int) : Exception("Server responded with HTTP $statusCode")
