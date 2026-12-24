package com.yourcompany.loyalty.app.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.yourcompany.loyalty.core.data.local.KeychainSecureStore
import com.yourcompany.loyalty.core.data.local.SecureStore
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
internal actual fun rememberPlatformModule(): Module =
    remember { module { single<SecureStore> { KeychainSecureStore() } } }
