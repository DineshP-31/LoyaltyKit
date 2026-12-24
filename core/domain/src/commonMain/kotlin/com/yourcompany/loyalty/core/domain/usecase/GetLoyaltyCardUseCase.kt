package com.yourcompany.loyalty.core.domain.usecase

import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.LoyaltyCard
import com.yourcompany.loyalty.core.domain.repository.LoyaltyRepository

/** Loads the current brand's loyalty card. */
class GetLoyaltyCardUseCase(
    private val repository: LoyaltyRepository,
    private val brandConfig: BrandConfig,
) {
    suspend operator fun invoke(forceRefresh: Boolean = false): Result<LoyaltyCard> =
        repository.getCard(brandConfig.tenantId, forceRefresh)
}
