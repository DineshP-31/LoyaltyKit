package com.yourcompany.loyalty.app.di

import com.yourcompany.loyalty.app.InMemorySecureStore
import com.yourcompany.loyalty.app.TestBrand
import com.yourcompany.loyalty.core.data.local.SecureStore
import com.yourcompany.loyalty.core.data.remote.ApiEnvironment
import com.yourcompany.loyalty.core.data.remote.AuthApi
import com.yourcompany.loyalty.core.data.remote.KtorAuthApi
import com.yourcompany.loyalty.core.data.remote.MockAuthApi
import com.yourcompany.loyalty.core.domain.usecase.InitializeAppUseCase
import com.yourcompany.loyalty.core.domain.usecase.LoginUseCase
import com.yourcompany.loyalty.core.domain.usecase.RegisterUseCase
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertIs

class AppModulesTest {

    @Test
    fun everyEnvironmentResolvesWithTheRightApi() {
        for (environment in ApiEnvironment.entries) {
            val app = koinApplication {
                modules(appModules(TestBrand, environment) + module { single<SecureStore> { InMemorySecureStore() } })
            }
            try {
                val api = app.koin.get<AuthApi>()
                if (environment.useMockApi) assertIs<MockAuthApi>(api) else assertIs<KtorAuthApi>(api)
                app.koin.get<LoginUseCase>()
                app.koin.get<RegisterUseCase>()
                app.koin.get<InitializeAppUseCase>()
            } finally {
                app.close()
            }
        }
    }
}
