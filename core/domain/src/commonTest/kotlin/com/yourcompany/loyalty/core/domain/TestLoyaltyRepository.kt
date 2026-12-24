package com.yourcompany.loyalty.core.domain

import com.yourcompany.loyalty.core.domain.model.LoyaltyCard
import com.yourcompany.loyalty.core.domain.repository.LoyaltyRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration

/** Scriptable repository: returns [result] after [latency] and records every call. */
class TestLoyaltyRepository(
    var result: Result<LoyaltyCard>,
    private val latency: Duration = Duration.ZERO,
) : LoyaltyRepository {
    val calls = mutableListOf<Call>()

    data class Call(val tenantId: String, val forceRefresh: Boolean)

    override suspend fun getCard(tenantId: String, forceRefresh: Boolean): Result<LoyaltyCard> {
        calls += Call(tenantId, forceRefresh)
        delay(latency)
        return result
    }
}
