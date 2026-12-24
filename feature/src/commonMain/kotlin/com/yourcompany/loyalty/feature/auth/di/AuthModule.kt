package com.yourcompany.loyalty.feature.auth.di

import com.yourcompany.loyalty.feature.auth.login.LoginViewModel
import com.yourcompany.loyalty.feature.auth.register.RegisterViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val authModule = module {
    viewModel { LoginViewModel(login = get(), brandConfig = get()) }
    viewModel { RegisterViewModel(register = get(), brandConfig = get()) }
}
