package com.yourcompany.loyalty.core.domain.usecase

import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.User
import com.yourcompany.loyalty.core.domain.repository.AuthRepository

/** Signs the customer in to the current brand. */
class LoginUseCase(
    private val repository: AuthRepository,
    private val brandConfig: BrandConfig,
) {
    suspend operator fun invoke(email: String, password: String): Result<User> =
        repository.login(brandConfig.tenantId, email.trim(), password)
}
