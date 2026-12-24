package com.yourcompany.loyalty.app

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.waitUntilAtLeastOneExists

/** Base class for Compose UI tests: runs them with Robolectric on Android and natively on iOS. */
expect abstract class UiTest()

/** The splash screen alone stays up for a real second, so allow plenty of headroom on busy machines. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.waitForText(text: String) = waitUntilAtLeastOneExists(hasText(text), timeoutMillis = 15_000)

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.click(text: String) {
    onNodeWithText(text).performScrollTo().performClick()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.type(label: String, value: String) {
    onNodeWithText(label).performScrollTo().performTextInput(value)
}
