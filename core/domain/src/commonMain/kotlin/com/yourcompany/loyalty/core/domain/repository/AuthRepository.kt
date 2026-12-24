package com.yourcompany.loyalty.core.domain.repository

import com.yourcompany.loyalty.core.domain.model.User

/** Failed results always carry an [com.yourcompany.loyalty.core.domain.model.AuthException]. */
interface AuthRepository {
    /** The customer whose session is saved on this device, or null when signed out. */
    suspend fun currentUser(): User?

    /** Signs in and saves the session. */
    suspend fun login(tenantId: String, email: String, password: String): Result<User>

    /** Creates an account, signs in to it and saves the session. */
    suspend fun register(tenantId: String, name: String, email: String, password: String): Result<User>
}
