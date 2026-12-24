package com.yourcompany.loyalty.brand.restaurant

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourcompany.loyalty.app.LoyaltyBrand
import com.yourcompany.loyalty.brand.restaurant.resources.Res
import com.yourcompany.loyalty.brand.restaurant.resources.cormorant_garamond
import com.yourcompany.loyalty.brand.restaurant.resources.logo
import com.yourcompany.loyalty.brand.restaurant.resources.stamp
import com.yourcompany.loyalty.core.designsystem.component.DefaultStamp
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
import com.yourcompany.loyalty.core.domain.model.RewardTier
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.koin.dsl.module

/** Olive Table: elegant, dark with a gold accent, gentle 8–12dp corners. */
object RestaurantBrand : LoyaltyBrand {

    val config = BrandConfig(
        tenantId = "restaurant",
        displayName = "Olive Table",
        loyaltyRule = LoyaltyRule.Points(
            pointsPerPound = 10,
            tiers = listOf(RewardTier(500, "Free dessert"), RewardTier(1000, "Dinner for two")),
        ),
    )

    override val koinModule = module { single { config } }

    private val shapes = LoyaltyShapes(
        card = RoundedCornerShape(12.dp),
        button = RoundedCornerShape(8.dp),
        chip = RoundedCornerShape(8.dp),
        sheet = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
    )

    private val components = ComponentStyles(
        stampCard = StampCardStyle(columns = 5) { filled, _ -> DefaultStamp(filled, RoundedCornerShape(10.dp)) },
        primaryButton = ButtonStyle(height = 52.dp, letterSpacing = 0.6.sp),
    )

    @Composable
    override fun tokens(darkTheme: Boolean) = BrandTokens(
        colors = if (darkTheme) RestaurantDarkColors else RestaurantLightColors,
        typography = typography(),
        shapes = shapes,
        spacing = LoyaltySpacing(md = 18.dp, lg = 28.dp),
        assets = LoyaltyAssets(logo = painterResource(Res.drawable.logo), stampIcon = painterResource(Res.drawable.stamp)),
        components = components,
    )

    @Composable
    private fun typography(): LoyaltyTypography {
        val cormorant = FontFamily(
            Font(Res.font.cormorant_garamond, FontWeight.Normal),
            Font(Res.font.cormorant_garamond, FontWeight.Medium),
            Font(Res.font.cormorant_garamond, FontWeight.SemiBold),
            Font(Res.font.cormorant_garamond, FontWeight.Bold),
        )
        // Cormorant has a small x-height, so sizes run a little larger than usual.
        return LoyaltyTypography(
            display = TextStyle(fontFamily = cormorant, fontWeight = FontWeight.Medium, fontSize = 48.sp, lineHeight = 52.sp),
            headline = TextStyle(fontFamily = cormorant, fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 40.sp),
            title = TextStyle(fontFamily = cormorant, fontWeight = FontWeight.SemiBold, fontSize = 23.sp, lineHeight = 28.sp),
            body = TextStyle(fontFamily = cormorant, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 25.sp),
            label = TextStyle(fontFamily = cormorant, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 22.sp),
            caption = TextStyle(fontFamily = cormorant, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 19.sp),
        )
    }
}
