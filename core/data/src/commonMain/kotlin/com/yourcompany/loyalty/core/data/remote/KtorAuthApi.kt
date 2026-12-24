package com.yourcompany.loyalty.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess

class KtorAuthApi(private val client: HttpClient) : AuthApi {

    override suspend fun login(tenantId: String, request: LoginRequestDto): AuthResponseDto =
        authenticate("auth/login", tenantId) { setBody(request) }

    override suspend fun register(tenantId: String, request: RegisterRequestDto): AuthResponseDto =
        authenticate("auth/register", tenantId) { setBody(request) }

    private suspend fun authenticate(
        path: String,
        tenantId: String,
        body: HttpRequestBuilder.() -> Unit,
    ): AuthResponseDto {
        val response = client.post(path) {
            header(TENANT_HEADER, tenantId)
            body()
        }
        if (!response.status.isSuccess()) throw ApiException(response.status.value)
        return response.body()
    }

    companion object {
        const val TENANT_HEADER = "X-Tenant-Id"
    }
}
