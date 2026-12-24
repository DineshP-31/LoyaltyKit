package com.yourcompany.loyalty.feature.home.di

import com.yourcompany.loyalty.feature.home.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val homeModule = module {
    viewModel { HomeViewModel(getLoyaltyCard = get(), brandConfig = get()) }
}
