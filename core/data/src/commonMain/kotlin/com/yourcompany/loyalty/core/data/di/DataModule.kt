package com.yourcompany.loyalty.core.data.di

import com.yourcompany.loyalty.core.data.local.SessionStorage
import com.yourcompany.loyalty.core.data.remote.ApiEnvironment
import com.yourcompany.loyalty.core.data.remote.AuthApi
import com.yourcompany.loyalty.core.data.remote.KtorAuthApi
import com.yourcompany.loyalty.core.data.remote.MockAuthApi
import com.yourcompany.loyalty.core.data.remote.createHttpClient
import com.yourcompany.loyalty.core.data.repository.DefaultAuthRepository
import com.yourcompany.loyalty.core.data.repository.FakeLoyaltyRepository
import com.yourcompany.loyalty.core.domain.repository.AuthRepository
import com.yourcompany.loyalty.core.domain.repository.LoyaltyRepository
import org.koin.dsl.module

/** Needs a [com.yourcompany.loyalty.core.data.local.SecureStore] from the platform. */
fun dataModule(environment: ApiEnvironment) = module {
    single { createHttpClient(environment.baseUrl) }
    single<AuthApi> { if (environment.useMockApi) MockAuthApi() else KtorAuthApi(client = get()) }
    single { SessionStorage(store = get()) }
    single<AuthRepository> { DefaultAuthRepository(api = get(), sessionStorage = get()) }

    // Swap for a Ktor-backed implementation when the API exists.
    single<LoyaltyRepository> { FakeLoyaltyRepository() }
}
