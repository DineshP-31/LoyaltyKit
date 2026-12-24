package com.yourcompany.loyalty.core.data.repository

import com.yourcompany.loyalty.core.domain.model.LoyaltyCard
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.core.domain.model.RewardTier
import com.yourcompany.loyalty.core.domain.repository.LoyaltyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

/**
 * In-memory stand-in for the loyalty backend. It simulates network latency and keeps a small
 * in-memory cache, the same contract a real implementation should honour.
 *
 * To go live, add a `RemoteLoyaltyRepository(api: LoyaltyApi)` backed by Ktor (DTOs + mappers in
 * `core/data/remote`) and change the binding in [com.yourcompany.loyalty.core.data.di.dataModule].
 * Nothing outside this module needs to change.
 */
class FakeLoyaltyRepository(
    private val networkDelay: Duration = 800.milliseconds,
    private val clock: Clock = Clock.System,
) : LoyaltyRepository {

    private val mutex = Mutex()
    private val cache = mutableMapOf<String, LoyaltyCard>()

    override suspend fun getCard(tenantId: String, forceRefresh: Boolean): Result<LoyaltyCard> {
        if (!forceRefresh) mutex.withLock { cache[tenantId] }?.let { return Result.success(it) }

        delay(networkDelay)
        val card = sampleCard(tenantId)
            ?: return Result.failure(NoSuchElementException("No loyalty programme for tenant '$tenantId'"))
        mutex.withLock { cache[tenantId] = card }
        return Result.success(card)
    }

    private fun sampleCard(tenantId: String): LoyaltyCard? {
        val now = clock.now()
        return when (tenantId) {
            TENANT_COFFEE -> LoyaltyCard(
                customerName = "Amara",
                tenantId = tenantId,
                rule = LoyaltyRule.Stamps(stampsRequired = 9),
                progress = 7,
                rewardsAvailable = 0,
                lastActivity = now - 2.days,
            )
            TENANT_RESTAURANT -> LoyaltyCard(
                customerName = "Oliver",
                tenantId = tenantId,
                rule = RESTAURANT_RULE,
                progress = 640,
                rewardsAvailable = 1,
                lastActivity = now - 9.days,
            )
            TENANT_BARBER -> LoyaltyCard(
                customerName = "Marcus",
                tenantId = tenantId,
                rule = LoyaltyRule.Visits(visitsPerReward = 6, expiryDays = 365),
                progress = 3,
                rewardsAvailable = 0,
                lastActivity = now - 41.days - 3.hours,
            )
            else -> null
        }
    }

    companion object {
        const val TENANT_COFFEE = "coffee"
        const val TENANT_RESTAURANT = "restaurant"
        const val TENANT_BARBER = "barber"

        private val RESTAURANT_RULE = LoyaltyRule.Points(
            pointsPerPound = 10,
            tiers = listOf(
                RewardTier(points = 500, name = "Free dessert"),
                RewardTier(points = 1000, name = "Dinner for two"),
            ),
        )
    }
}
