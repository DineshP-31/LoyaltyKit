package com.yourcompany.loyalty.brand.restaurant

import androidx.compose.ui.window.ComposeUIViewController
import com.yourcompany.loyalty.app.LoyaltyApp
import platform.UIKit.UIViewController
import kotlin.experimental.ExperimentalNativeApi

/** Entry point for the iOS app (Swift: `MainViewControllerKt.MainViewController()` from BrandKit). */
@OptIn(ExperimentalNativeApi::class)
fun MainViewController(): UIViewController =
    ComposeUIViewController { LoyaltyApp(RestaurantBrand, isDebug = Platform.isDebugBinary) }
