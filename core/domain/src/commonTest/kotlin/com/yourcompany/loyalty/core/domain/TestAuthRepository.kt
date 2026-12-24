package com.yourcompany.loyalty.core.domain

import com.yourcompany.loyalty.core.domain.model.User
import com.yourcompany.loyalty.core.domain.repository.AuthRepository

/** Scriptable repository: login and register return [result] and record their arguments. */
class TestAuthRepository(
    private val currentUser: User? = null,
    var result: Result<User> = Result.success(User("1", "Amara", "amara@example.com")),
) : AuthRepository {
    val calls = mutableListOf<List<String>>()

    override suspend fun currentUser(): User? = currentUser

    override suspend fun login(tenantId: String, email: String, password: String): Result<User> {
        calls += listOf(tenantId, email, password)
        return result
    }

    override suspend fun register(tenantId: String, name: String, email: String, password: String): Result<User> {
        calls += listOf(tenantId, name, email, password)
        return result
    }
}
