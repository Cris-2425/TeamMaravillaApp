package com.example.teammaravillaapp.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.teammaravillaapp.ui.theme.LocalForestDark
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

/** Static section artwork with a contrast scrim; saved list backgrounds keep their original resource. */
@Composable
fun GeneralBackground(
    modifier: Modifier = Modifier,
    @DrawableRes bgRes: Int? = null,
    overlayColor: Color = MaterialTheme.colorScheme.surface,
    overlayAlpha: Float = 0.18f,
    showTopHalo: Boolean = true,
    haloHeight: Dp = 280.dp,
    haloAlpha: Float = 0.10f,
    content: @Composable BoxScope.() -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val backgroundRes = bgRes ?: ForestScene.HOME.resource()
    val isForest = ForestScene.entries.any { it.day == backgroundRes || it.night == backgroundRes }
    val dark = LocalForestDark.current
    // Keep saved list artwork visible; bright images need more contrast in the dark theme.
    val minimumScrim = when {
        !isForest && dark -> 0.60f
        !isForest -> 0.32f
        dark -> 0.50f
        else -> 0.38f
    }

    Box(modifier = modifier.fillMaxSize().background(cs.background)) {

        AsyncImage(
            model = backgroundRes,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (showTopHalo) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(haloHeight)
                    .background(
                        Brush.verticalGradient(
                            0f to cs.primary.copy(alpha = haloAlpha),
                            1f to Color.Transparent
                        )
                    )
            )
        }

        if (overlayAlpha > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(overlayColor.copy(alpha = overlayAlpha.coerceAtLeast(minimumScrim)))
            )
        }

        CompositionLocalProvider(LocalContentColor provides cs.onBackground) { content() }
    }
}

@Preview(showBackground = true)
@Composable
private fun GeneralBackgroundPreview() {
    TeamMaravillaAppTheme {
        GeneralBackground {
            Box(modifier = Modifier.fillMaxSize())
        }
    }
}