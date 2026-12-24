package com.yourcompany.loyalty.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yourcompany.loyalty.app.BrandScreens
import com.yourcompany.loyalty.feature.auth.login.LoginRoute
import com.yourcompany.loyalty.feature.auth.register.RegisterRoute
import com.yourcompany.loyalty.feature.home.HomeRoute
import com.yourcompany.loyalty.feature.splash.SplashRoute

@Composable
fun LoyaltyNavHost(screens: BrandScreens, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = SplashDestination, modifier = modifier) {
        composable<SplashDestination> {
            SplashRoute(
                onNavigateToHome = {
                    navController.navigate(HomeDestination) {
                        // Back from Home should leave the app, not return to the splash.
                        popUpTo<SplashDestination> { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(LoginDestination) {
                        popUpTo<SplashDestination> { inclusive = true }
                    }
                },
                screen = { state, onAction -> screens.Splash(state, onAction) },
            )
        }
        // Login is always at the bottom of the signed-out stack, so popping it also removes Register.
        val navigateToHomeAfterAuth = {
            navController.navigate(HomeDestination) {
                popUpTo<LoginDestination> { inclusive = true }
            }
        }
        composable<LoginDestination> {
            LoginRoute(
                onNavigateToHome = navigateToHomeAfterAuth,
                onNavigateToRegister = { navController.navigate(RegisterDestination) { launchSingleTop = true } },
                screen = { state, onAction -> screens.Login(state, onAction) },
            )
        }
        composable<RegisterDestination> {
            RegisterRoute(
                onNavigateToHome = navigateToHomeAfterAuth,
                onNavigateToLogin = { navController.popBackStack<LoginDestination>(inclusive = false) },
                screen = { state, onAction -> screens.Register(state, onAction) },
            )
        }
        composable<HomeDestination> {
            HomeRoute(screen = { state, onAction -> screens.Home(state, onAction) })
        }
    }
}
