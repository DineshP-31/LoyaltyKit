package com.yourcompany.loyalty.core.data.repository

import com.yourcompany.loyalty.core.data.local.SessionStorage
import com.yourcompany.loyalty.core.data.remote.ApiException
import com.yourcompany.loyalty.core.data.remote.AuthApi
import com.yourcompany.loyalty.core.data.remote.AuthResponseDto
import com.yourcompany.loyalty.core.data.remote.LoginRequestDto
import com.yourcompany.loyalty.core.data.remote.RegisterRequestDto
import com.yourcompany.loyalty.core.data.remote.toDomain
import com.yourcompany.loyalty.core.domain.model.AuthException
import com.yourcompany.loyalty.core.domain.model.User
import com.yourcompany.loyalty.core.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException

class DefaultAuthRepository(
    private val api: AuthApi,
    private val sessionStorage: SessionStorage,
) : AuthRepository {

    override suspend fun currentUser(): User? = sessionStorage.load()?.user?.toDomain()

    override suspend fun login(tenantId: String, email: String, password: String): Result<User> =
        authenticate { api.login(tenantId, LoginRequestDto(email, password)) }

    override suspend fun register(tenantId: String, name: String, email: String, password: String): Result<User> =
        authenticate { api.register(tenantId, RegisterRequestDto(name, email, password)) }

    private suspend fun authenticate(call: suspend () -> AuthResponseDto): Result<User> =
        try {
            val session = call()
            sessionStorage.save(session)
            Result.success(session.user.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e.toAuthException())
        }

    private fun Exception.toAuthException(): AuthException = when (this) {
        is ApiException if statusCode == 401 -> AuthException.InvalidCredentials()
        is ApiException if statusCode == 409 -> AuthException.EmailAlreadyRegistered()
        is IOException -> AuthException.Network(this)
        else -> AuthException.Unexpected(this)
    }
}
