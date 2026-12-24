package com.yourcompany.loyalty.feature.splash.di

import com.yourcompany.loyalty.feature.splash.SplashViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val splashModule = module {
    viewModel { SplashViewModel(initializeApp = get()) }
}
