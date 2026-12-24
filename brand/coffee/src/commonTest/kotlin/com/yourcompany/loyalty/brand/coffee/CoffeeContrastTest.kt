package com.yourcompany.loyalty.brand.coffee

import com.yourcompany.loyalty.core.designsystem.util.contrastViolations
import kotlin.test.Test
import kotlin.test.assertEquals

/** Every text colour must meet WCAG AA (4.5:1) against the background it is drawn on. */
class CoffeeContrastTest {

    @Test
    fun lightColorsMeetWcagAa() {
        assertEquals(emptyList(), CoffeeLightColors.contrastViolations())
    }

    @Test
    fun darkColorsMeetWcagAa() {
        assertEquals(emptyList(), CoffeeDarkColors.contrastViolations())
    }
}
