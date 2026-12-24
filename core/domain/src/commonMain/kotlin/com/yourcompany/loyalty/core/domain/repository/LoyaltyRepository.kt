package com.yourcompany.loyalty.core.domain.repository

import com.yourcompany.loyalty.core.domain.model.LoyaltyCard

interface LoyaltyRepository {
    /**
     * Returns the signed-in customer's card for [tenantId].
     * Implementations may serve a cached card unless [forceRefresh] is true.
     */
    suspend fun getCard(tenantId: String, forceRefresh: Boolean = false): Result<LoyaltyCard>
}
