package com.yourcompany.loyalty.app.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.yourcompany.loyalty.core.data.local.KeystoreSecureStore
import com.yourcompany.loyalty.core.data.local.SecureStore
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
internal actual fun rememberPlatformModule(): Module {
    val context = LocalContext.current.applicationContext
    return remember(context) { module { single<SecureStore> { KeystoreSecureStore(context) } } }
}
