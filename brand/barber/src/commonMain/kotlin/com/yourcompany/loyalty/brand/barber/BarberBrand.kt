package com.yourcompany.loyalty.brand.barber

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourcompany.loyalty.app.BrandScreens
import com.yourcompany.loyalty.app.LoyaltyBrand
import com.yourcompany.loyalty.brand.barber.resources.Res
import com.yourcompany.loyalty.brand.barber.resources.logo
import com.yourcompany.loyalty.brand.barber.resources.oswald
import com.yourcompany.loyalty.brand.barber.resources.stamp
import com.yourcompany.loyalty.core.designsystem.theme.BrandTokens
import com.yourcompany.loyalty.core.designsystem.theme.ButtonStyle
import com.yourcompany.loyalty.core.designsystem.theme.ComponentStyles
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyAssets
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyShapes
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltySpacing
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTypography
import com.yourcompany.loyalty.core.designsystem.theme.StampCardStyle
import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import com.yourcompany.loyalty.feature.home.HomeAction
import com.yourcompany.loyalty.feature.home.HomeUiState
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.koin.dsl.module

/** Sharp Cuts: bold, high contrast, condensed sans, square corners, uppercase buttons. */
object BarberBrand : LoyaltyBrand {

    val config = BrandConfig(
        tenantId = "barber",
        displayName = "Sharp Cuts",
        loyaltyRule = LoyaltyRule.Visits(visitsPerReward = 6, expiryDays = 365),
    )

    override val koinModule = module { single { config } }

    /** Barber proves the override mechanism: its own Home layout, default Splash. */
    override val screens = object : BrandScreens {
        @Composable
        override fun Home(state: HomeUiState, onAction: (HomeAction) -> Unit) = BarberHomeScreen(state, onAction)
    }

    private val shapes = LoyaltyShapes(
        card = RoundedCornerShape(2.dp),
        button = RoundedCornerShape(0.dp),
        chip = RoundedCornerShape(0.dp),
        sheet = RoundedCornerShape(4.dp),
    )

    private val components = ComponentStyles(
        stampCard = StampCardStyle(columns = 3, maxStampSize = 72.dp) { filled, index ->
            Box { BarberStamp(filled, index) }
        },
        primaryButton = ButtonStyle(height = 56.dp, uppercase = true, letterSpacing = 1.5.sp),
    )

    @Composable
    override fun tokens(darkTheme: Boolean) = BrandTokens(
        colors = if (darkTheme) BarberDarkColors else BarberLightColors,
        typography = typography(),
        shapes = shapes,
        spacing = LoyaltySpacing(),
        assets = LoyaltyAssets(logo = painterResource(Res.drawable.logo), stampIcon = painterResource(Res.drawable.stamp)),
        components = components,
    )

    @Composable
    private fun typography(): LoyaltyTypography {
        val oswald = FontFamily(
            Font(Res.font.oswald, FontWeight.Normal),
            Font(Res.font.oswald, FontWeight.Medium),
            Font(Res.font.oswald, FontWeight.SemiBold),
            Font(Res.font.oswald, FontWeight.Bold),
        )
        return LoyaltyTypography(
            display = TextStyle(fontFamily = oswald, fontWeight = FontWeight.Bold, fontSize = 56.sp, lineHeight = 60.sp),
            headline = TextStyle(fontFamily = oswald, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = 0.5.sp),
            title = TextStyle(fontFamily = oswald, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = 1.sp),
            body = TextStyle(fontFamily = oswald, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp),
            label = TextStyle(fontFamily = oswald, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp),
            caption = TextStyle(fontFamily = oswald, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = 0.5.sp),
        )
    }
}
