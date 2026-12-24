package com.yourcompany.loyalty.android

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.yourcompany.loyalty.app.LoyaltyApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Native launch screen (brand colour + icon from the flavor's resources), then hand over to Compose.
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            // currentBrand() is defined once per flavor in src/<flavor>/kotlin/CurrentBrand.kt.
            LoyaltyApp(currentBrand(), isDebug = BuildConfig.DEBUG)
            Log.e("LoyaltyApp", "LoyaltyApp")
        }
    }
}
