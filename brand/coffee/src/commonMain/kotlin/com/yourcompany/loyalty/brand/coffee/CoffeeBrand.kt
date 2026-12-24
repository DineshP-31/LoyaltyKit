package com.yourcompany.loyalty.brand.coffee

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourcompany.loyalty.app.LoyaltyBrand
import com.yourcompany.loyalty.brand.coffee.resources.Res
import com.yourcompany.loyalty.brand.coffee.resources.fraunces
import com.yourcompany.loyalty.brand.coffee.resources.logo
import com.yourcompany.loyalty.brand.coffee.resources.stamp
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
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.koin.dsl.module

/** Bean House: warm, soft serif, very rounded, pill buttons. */
object CoffeeBrand : LoyaltyBrand {

    val config = BrandConfig(
        tenantId = "coffee",
        displayName = "Bean House",
        loyaltyRule = LoyaltyRule.Stamps(stampsRequired = 9),
    )

    override val koinModule = module { single { config } }

    private val shapes = LoyaltyShapes(
        card = RoundedCornerShape(28.dp),
        button = RoundedCornerShape(percent = 50),
        chip = RoundedCornerShape(percent = 50),
        sheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    )

    private val components = ComponentStyles(
        stampCard = StampCardStyle(columns = 5) { filled, _ -> DefaultStamp(filled, CircleShape) },
        primaryButton = ButtonStyle(height = 54.dp),
    )

    @Composable
    override fun tokens(darkTheme: Boolean) = BrandTokens(
        colors = if (darkTheme) CoffeeDarkColors else CoffeeLightColors,
        typography = typography(),
        shapes = shapes,
        spacing = LoyaltySpacing(),
        assets = LoyaltyAssets(logo = painterResource(Res.drawable.logo), stampIcon = painterResource(Res.drawable.stamp)),
        components = components,
    )

    @Composable
    private fun typography(): LoyaltyTypography {
        // Fraunces is a variable font; Compose picks the weight axis from `weight`.
        val fraunces = FontFamily(
            Font(Res.font.fraunces, FontWeight.Normal),
            Font(Res.font.fraunces, FontWeight.Medium),
            Font(Res.font.fraunces, FontWeight.SemiBold),
        )
        return LoyaltyTypography(
            display = TextStyle(fontFamily = fraunces, fontWeight = FontWeight.SemiBold, fontSize = 44.sp, lineHeight = 50.sp),
            headline = TextStyle(fontFamily = fraunces, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp),
            title = TextStyle(fontFamily = fraunces, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 26.sp),
            body = TextStyle(fontFamily = fraunces, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp),
            label = TextStyle(fontFamily = fraunces, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp),
            caption = TextStyle(fontFamily = fraunces, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 17.sp),
        )
    }
}
