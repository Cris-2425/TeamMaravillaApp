package com.example.teammaravillaapp.regression

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.BackgroundGrid
import com.example.teammaravillaapp.component.FilterRecipes
import com.example.teammaravillaapp.data.seed.ListBackgrounds
import com.example.teammaravillaapp.model.ListBackground
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ForestPolishTests {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun illustratedBackgroundLabelsKeepPersistedChoicesInBothThemes() {
        var selected by mutableStateOf(ListBackground.FONDO1)
        var dark by mutableStateOf(false)
        val choices = listOf(
            R.string.forest_background_1 to ListBackground.FONDO1,
            R.string.forest_background_2 to ListBackground.FONDO2,
            R.string.forest_background_3 to ListBackground.FONDO3,
            R.string.forest_background_4 to ListBackground.FONDO4
        )
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                TeamMaravillaAppTheme(darkTheme = dark) {
                    Column(Modifier.width(320.dp).verticalScroll(rememberScrollState())) {
                        BackgroundGrid(selectedBg = selected,
                            imageResProvider = ListBackgrounds::getBackgroundRes,
                            onSelect = { selected = it })
                    }
                }
            }
        }
        for (night in listOf(false, true)) {
            compose.runOnIdle { dark = night }
            for ((label, value) in choices) {
                compose.onNode(hasText(context.getString(label)) and hasClickAction())
                    .performScrollTo().performClick().assertIsSelected()
                compose.runOnIdle { assertEquals(value, selected) }
            }
        }
    }

    @Test fun recipeFilterExposesSelectionAndKeepsCallback() {
        var selected by mutableStateOf(false)
        var clicks = 0
        compose.setContent {
            TeamMaravillaAppTheme {
                FilterRecipes(text = "Favorites", selected = selected,
                    onClick = { selected = !selected; clicks++ })
            }
        }
        val chip = compose.onNode(hasText("Favorites") and hasClickAction())
        chip.assertIsNotSelected().performClick().assertIsSelected()
        chip.performClick().assertIsNotSelected()
        compose.runOnIdle { assertEquals(2, clicks) }
    }
}
