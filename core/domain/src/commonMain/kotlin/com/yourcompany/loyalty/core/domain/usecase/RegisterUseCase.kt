package com.yourcompany.loyalty.core.domain.usecase

import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.User
import com.yourcompany.loyalty.core.domain.repository.AuthRepository

/** Creates an account with the current brand and signs in to it. */
class RegisterUseCase(
    private val repository: AuthRepository,
    private val brandConfig: BrandConfig,
) {
    suspend operator fun invoke(name: String, email: String, password: String): Result<User> =
        repository.register(brandConfig.tenantId, name.trim(), email.trim(), password)
}
