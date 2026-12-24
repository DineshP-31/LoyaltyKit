package com.yourcompany.loyalty.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.yourcompany.loyalty.app.di.appModules
import com.yourcompany.loyalty.app.di.rememberPlatformModule
import com.yourcompany.loyalty.app.navigation.LoyaltyNavHost
import com.yourcompany.loyalty.core.data.remote.ApiEnvironment
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTheme
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration

/**
 * Root of every branded app, on every platform.
 *
 * @param isDebug true for debug builds, which use [ApiEnvironment.Debug] instead of [ApiEnvironment.Prod].
 */
@Composable
fun LoyaltyApp(brand: LoyaltyBrand, isDebug: Boolean) {
    val platformModule = rememberPlatformModule()
    val koinConfig = remember(brand, isDebug, platformModule) {
        val environment = if (isDebug) ApiEnvironment.Debug else ApiEnvironment.Prod
        koinConfiguration { modules(appModules(brand, environment) + platformModule) }
    }
    KoinApplication(configuration = koinConfig) {
        LoyaltyTheme(brand) {
            LoyaltyNavHost(
                screens = brand.screens,
                modifier = Modifier.fillMaxSize().background(LoyaltyTheme.colors.background),
            )
        }
    }
}
