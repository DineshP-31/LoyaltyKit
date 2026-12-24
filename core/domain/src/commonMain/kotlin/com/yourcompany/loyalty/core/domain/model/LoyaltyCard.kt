package com.yourcompany.loyalty.core.domain.model

import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

/**
 * A customer's card for one tenant (brand).
 *
 * @property progress stamps, points balance or paid visits, depending on [rule].
 * @property rewardsAvailable rewards earned and not yet redeemed.
 */
data class LoyaltyCard(
    val customerName: String,
    val tenantId: String,
    val rule: LoyaltyRule,
    val progress: Int,
    val rewardsAvailable: Int,
    val lastActivity: Instant,
) {
    init { require(progress >= 0 && rewardsAvailable >= 0) }

    /** True when the customer can claim something right now. */
    val isRewardReady: Boolean
        get() = rewardsAvailable > 0 || when (rule) {
            is LoyaltyRule.Stamps -> progress >= rule.stampsRequired
            is LoyaltyRule.Visits -> progress >= rule.paidVisitsRequired
            is LoyaltyRule.Points -> rule.sortedTiers.first().points <= progress
        }

    /** For [LoyaltyRule.Visits]: whole days until the current visits expire, otherwise null. */
    fun daysUntilVisitsExpire(now: Instant): Int? {
        val visits = rule as? LoyaltyRule.Visits ?: return null
        val expiresAt = lastActivity + visits.expiryDays.days
        return (expiresAt - now).inWholeDays.toInt().coerceAtLeast(0)
    }
}
