package com.yourcompany.loyalty.brand.restaurant

import com.yourcompany.loyalty.core.designsystem.util.contrastViolations
import kotlin.test.Test
import kotlin.test.assertEquals

/** Every text colour must meet WCAG AA (4.5:1) against the background it is drawn on. */
class RestaurantContrastTest {

    @Test
    fun lightColorsMeetWcagAa() {
        assertEquals(emptyList(), RestaurantLightColors.contrastViolations())
    }

    @Test
    fun darkColorsMeetWcagAa() {
        assertEquals(emptyList(), RestaurantDarkColors.contrastViolations())
    }
}
