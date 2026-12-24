package com.yourcompany.loyalty.feature.splash

sealed interface SplashUiState {
    data object Loading : SplashUiState
    /** Initialisation finished; navigation to Home or Login has been requested. */
    data object Content : SplashUiState
    data object Error : SplashUiState
}

sealed interface SplashAction {
    data object Retry : SplashAction
}

sealed interface SplashEvent {
    data object NavigateToHome : SplashEvent
    data object NavigateToLogin : SplashEvent
}
