package com.yourcompany.loyalty.core.domain.model

/** Per-brand configuration, provided by each brand module's Koin module. */
data class BrandConfig(
    val tenantId: String,
    val displayName: String,
    val loyaltyRule: LoyaltyRule,
)
