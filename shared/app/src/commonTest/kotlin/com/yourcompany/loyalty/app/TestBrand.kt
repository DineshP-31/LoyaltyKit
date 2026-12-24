package com.yourcompany.loyalty.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.yourcompany.loyalty.core.data.local.SecureStore
import com.yourcompany.loyalty.core.designsystem.theme.BrandTokens
import com.yourcompany.loyalty.core.designsystem.theme.ButtonStyle
import com.yourcompany.loyalty.core.designsystem.theme.ComponentStyles
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyAssets
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyColors
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyShapes
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltySpacing
import com.yourcompany.loyalty.core.designsystem.theme.LoyaltyTypography
import com.yourcompany.loyalty.core.designsystem.theme.StampCardStyle
import com.yourcompany.loyalty.core.domain.model.BrandConfig
import com.yourcompany.loyalty.core.domain.model.LoyaltyRule
import org.koin.dsl.module

/** Plain brand without fonts or images. Uses the "coffee" tenant so the fake repository has a card for it. */
object TestBrand : LoyaltyBrand {
    override val koinModule = module {
        single { BrandConfig("coffee", "Test Brand", LoyaltyRule.Stamps(stampsRequired = 9)) }
    }

    private val shape = RoundedCornerShape(4.dp)

    @Composable
    override fun tokens(darkTheme: Boolean) = BrandTokens(
        colors = LoyaltyColors(
            background = Color.White,
            surface = Color.White,
            surfaceVariant = Color.LightGray,
            onSurface = Color.Black,
            onSurfaceMuted = Color.DarkGray,
            primary = Color.Black,
            onPrimary = Color.White,
            accent = Color.Blue,
            outline = Color.Gray,
            error = Color.Red,
            stampFilled = Color.Black,
            stampEmpty = Color.LightGray,
            rewardReady = Color.Green,
        ),
        typography = TextStyle.Default.let { LoyaltyTypography(it, it, it, it, it, it) },
        shapes = LoyaltyShapes(card = shape, button = shape, chip = shape, sheet = shape),
        spacing = LoyaltySpacing(),
        assets = LoyaltyAssets(logo = ColorPainter(Color.Black), stampIcon = ColorPainter(Color.Black)),
        components = ComponentStyles(
            stampCard = StampCardStyle(columns = 5) { _, _ -> Box(Modifier.size(8.dp)) },
            primaryButton = ButtonStyle(),
        ),
    )
}

class InMemorySecureStore(var value: String? = null) : SecureStore {
    override suspend fun read() = value
    override suspend fun write(value: String) { this.value = value }
}
