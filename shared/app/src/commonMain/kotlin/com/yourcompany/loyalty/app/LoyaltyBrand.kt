package com.yourcompany.loyalty.app

import androidx.compose.runtime.Composable
import com.yourcompany.loyalty.core.designsystem.theme.Brand
import com.yourcompany.loyalty.feature.auth.login.LoginAction
import com.yourcompany.loyalty.feature.auth.login.LoginScreen
import com.yourcompany.loyalty.feature.auth.login.LoginUiState
import com.yourcompany.loyalty.feature.auth.register.RegisterAction
import com.yourcompany.loyalty.feature.auth.register.RegisterScreen
import com.yourcompany.loyalty.feature.auth.register.RegisterUiState
import com.yourcompany.loyalty.feature.home.HomeAction
import com.yourcompany.loyalty.feature.home.HomeScreen
import com.yourcompany.loyalty.feature.home.HomeUiState
import com.yourcompany.loyalty.feature.splash.SplashAction
import com.yourcompany.loyalty.feature.splash.SplashScreen
import com.yourcompany.loyalty.feature.splash.SplashUiState
import org.koin.core.module.Module

/**
 * Everything a white-label brand plugs into the app: its visual identity ([Brand.tokens]),
 * a Koin module that must provide its [com.yourcompany.loyalty.core.domain.model.BrandConfig],
 * and optional screen overrides.
 */
interface LoyaltyBrand : Brand {
    val koinModule: Module
    val screens: BrandScreens get() = DefaultBrandScreens
}

/**
 * Stateless screens for each destination. Override a function to give a brand its own layout;
 * state, actions and navigation stay in the shared ViewModels.
 */
interface BrandScreens {
    @Composable
    fun Splash(state: SplashUiState, onAction: (SplashAction) -> Unit) = SplashScreen(state, onAction)

    @Composable
    fun Login(state: LoginUiState, onAction: (LoginAction) -> Unit) = LoginScreen(state, onAction)

    @Composable
    fun Register(state: RegisterUiState, onAction: (RegisterAction) -> Unit) = RegisterScreen(state, onAction)

    @Composable
    fun Home(state: HomeUiState, onAction: (HomeAction) -> Unit) = HomeScreen(state, onAction)
}

object DefaultBrandScreens : BrandScreens
