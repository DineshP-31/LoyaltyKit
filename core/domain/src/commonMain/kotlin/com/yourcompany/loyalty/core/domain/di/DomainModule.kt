package com.yourcompany.loyalty.core.domain.di

import com.yourcompany.loyalty.core.domain.usecase.GetLoyaltyCardUseCase
import com.yourcompany.loyalty.core.domain.usecase.InitializeAppUseCase
import com.yourcompany.loyalty.core.domain.usecase.LoginUseCase
import com.yourcompany.loyalty.core.domain.usecase.RegisterUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::GetLoyaltyCardUseCase)
    factoryOf(::InitializeAppUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::RegisterUseCase)
}
