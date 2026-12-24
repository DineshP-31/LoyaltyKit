package com.yourcompany.loyalty.app.di

import com.yourcompany.loyalty.app.LoyaltyBrand
import com.yourcompany.loyalty.core.data.di.dataModule
import com.yourcompany.loyalty.core.data.remote.ApiEnvironment
import com.yourcompany.loyalty.core.domain.di.domainModule
import com.yourcompany.loyalty.feature.auth.di.authModule
import com.yourcompany.loyalty.feature.home.di.homeModule
import com.yourcompany.loyalty.feature.splash.di.splashModule
import org.koin.core.module.Module

/** All Koin modules for [brand] and [environment], layer by layer. */
fun appModules(brand: LoyaltyBrand, environment: ApiEnvironment): List<Module> = listOf(
    domainModule,
    dataModule(environment),
    splashModule,
    authModule,
    homeModule,
    brand.koinModule,
)
