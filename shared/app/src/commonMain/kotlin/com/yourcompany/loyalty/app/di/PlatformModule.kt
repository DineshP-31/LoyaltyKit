package com.yourcompany.loyalty.app.di

import androidx.compose.runtime.Composable
import org.koin.core.module.Module

/** Bindings that need platform APIs, such as encrypted storage. */
@Composable
internal expect fun rememberPlatformModule(): Module
