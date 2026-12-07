package com.example.teammaravillaapp.page.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.teammaravillaapp.component.ForestScene
import com.example.teammaravillaapp.component.resource
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit = {}
) {
    SplashContent(
        imageRes = ForestScene.AUTH.resource()
    )
}


@Preview(showBackground = true)
@Composable
private fun PreviewSplash() {
    TeamMaravillaAppTheme {
        SplashContent(
            imageRes = ForestScene.AUTH.resource()
        )
    }
}