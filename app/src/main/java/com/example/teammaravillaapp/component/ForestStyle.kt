package com.example.teammaravillaapp.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.ui.theme.LocalForestDark

enum class ForestScene(@param:DrawableRes val day: Int, @param:DrawableRes val night: Int) {
    HOME(R.drawable.forest_day_home, R.drawable.forest_night_home),
    LISTS(R.drawable.forest_day_lists, R.drawable.forest_night_lists),
    RECIPES(R.drawable.forest_day_recipes, R.drawable.forest_night_recipes),
    FAVORITES(R.drawable.forest_day_favorites, R.drawable.forest_night_favorites),
    PROFILE(R.drawable.forest_day_profile, R.drawable.forest_night_profile),
    STATISTICS(R.drawable.forest_day_statistics, R.drawable.forest_night_statistics),
    AUTH(R.drawable.forest_day_splash, R.drawable.forest_night_splash)
}

@Composable
fun ForestScene.resource(): Int = if (LocalForestDark.current) night else day

@Composable
fun Modifier.forestGlass(): Modifier {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    return clip(shape).background(Brush.verticalGradient(listOf(
        colors.surface.copy(alpha = 0.97f), colors.surfaceContainer.copy(alpha = 0.94f)
    ))).border(1.dp, colors.outline.copy(alpha = 0.7f), shape)
}

@Composable
fun ForestBrand(modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.michi_logo), stringResource(R.string.app_name),
        modifier.fillMaxWidth().height(92.dp))
}

@Composable
fun ForestEmpty(
    title: String,
    modifier: Modifier = Modifier,
    @DrawableRes image: Int = R.drawable.cupito_empty,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    Column(modifier.fillMaxWidth().forestGlass().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(painterResource(image), null, Modifier.size(112.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface)
        content()
    }
}
