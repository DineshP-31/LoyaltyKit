package com.yourcompany.loyalty.core.domain.usecase

import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.repository.AuthRepository
import com.yourcompany.loyalty.core.domain.repository.LoyaltyRepository

enum class LaunchState { SignedIn, SignedOut }

/**
 * Runs while the splash screen is visible. Checks for a saved session and, when there is one, warms
 * the card cache. Later this is also the place for token refresh, remote config, etc.
 */
class InitializeAppUseCase(
    private val authRepository: AuthRepository,
    private val loyaltyRepository: LoyaltyRepository,
    private val brandConfig: BrandConfig,
) {
    suspend operator fun invoke(): Result<LaunchState> {
        if (authRepository.currentUser() == null) return Result.success(LaunchState.SignedOut)
        return loyaltyRepository.getCard(brandConfig.tenantId, forceRefresh = true).map { LaunchState.SignedIn }
    }
}
