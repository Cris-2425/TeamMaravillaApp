package com.example.teammaravillaapp.regression

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.model.ThemeMode
import com.example.teammaravillaapp.page.login.LoginContent
import com.example.teammaravillaapp.page.login.LoginUiState
import com.example.teammaravillaapp.page.settings.SettingsContent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ForestUiTests {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun loginFitsAndKeepsActions(dark: Boolean) {
        var submitted = 0
        var registered = 0
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                TeamMaravillaAppTheme(darkTheme = dark) {
                    Box(Modifier.width(320.dp)) {
                        LoginContent(LoginUiState(username = "forest_user", password = "test-password-123"),
                            {}, {}, {}, { submitted++ }, { registered++ })
                    }
                }
            }
        }
        compose.onNodeWithContentDescription(context.getString(R.string.forest_password_show))
            .performScrollTo().performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.forest_password_hide)).assertExists()
        compose.onNode(hasText(context.getString(R.string.login_button_text)) and hasClickAction())
            .performScrollTo().assertIsEnabled().performClick()
        compose.onNode(hasText(context.getString(R.string.login_go_register)) and hasClickAction())
            .performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, submitted); assertEquals(1, registered) }
    }
    @Test fun dayLoginAtLargeFontKeepsSubmitAndRegistrationReachable() = loginFitsAndKeepsActions(false)
    @Test fun nightLoginAtLargeFontKeepsSubmitAndRegistrationReachable() = loginFitsAndKeepsActions(true)

    @Test fun themeSelectionDelegatesWithoutChangingStoredValues() {
        var mode by mutableStateOf(ThemeMode.LIGHT)
        compose.setContent {
            TeamMaravillaAppTheme(darkTheme = mode == ThemeMode.DARK) {
                SettingsContent(mode = mode, onBack = {}, onSelectMode = { mode = it })
            }
        }
        compose.onNode(hasText(context.getString(R.string.settings_theme_dark)) and hasClickAction())
            .performScrollTo().performClick()
        compose.runOnIdle { assertEquals(ThemeMode.DARK, mode) }
        compose.onNode(hasText(context.getString(R.string.settings_theme_light)) and hasClickAction())
            .performScrollTo().performClick()
        compose.runOnIdle { assertEquals(ThemeMode.LIGHT, mode) }
    }
}
