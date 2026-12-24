package com.yourcompany.loyalty.core.data.remote

import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * In-app stand-in for the auth backend, used by debug builds while [ApiEnvironment.useMockApi] is on.
 * Accounts live in memory, so registrations are forgotten when the app restarts. The demo account
 * always works.
 */
class MockAuthApi(private val networkDelay: Duration = 800.milliseconds) : AuthApi {

    private class Account(val user: UserDto, val password: String)

    private val accounts = mutableMapOf(
        DEMO_EMAIL to Account(UserDto(id = "demo", name = "Demo", email = DEMO_EMAIL), DEMO_PASSWORD),
    )

    override suspend fun login(tenantId: String, request: LoginRequestDto): AuthResponseDto {
        delay(networkDelay)
        val account = accounts[request.email.lowercase()]
        if (account == null || account.password != request.password) throw ApiException(401)
        return account.toResponse()
    }

    override suspend fun register(tenantId: String, request: RegisterRequestDto): AuthResponseDto {
        delay(networkDelay)
        val email = request.email.lowercase()
        if (email in accounts) throw ApiException(409)
        val account = Account(UserDto("mock-${accounts.size}", request.name, email), request.password)
        accounts[email] = account
        return account.toResponse()
    }

    private fun Account.toResponse() = AuthResponseDto(accessToken = "mock-token-${user.id}", user = user)

    companion object {
        const val DEMO_EMAIL = "demo@loyalty.example"
        const val DEMO_PASSWORD = "password"
    }
}
