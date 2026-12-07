package com.example.teammaravillaapp.page.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.model.ThemeMode
import com.example.teammaravillaapp.ui.app.ThemeViewModel
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    vm: ThemeViewModel = hiltViewModel()
) {
    val mode by vm.themeMode.collectAsStateWithLifecycle()

    SettingsContent(
        mode = mode,
        onBack = onBack,
        onSelectMode = vm::setThemeMode
    )
}


@Preview(showBackground = true)
@Composable
private fun PreviewSettings_System() {
    TeamMaravillaAppTheme {
        SettingsContent(
            mode = ThemeMode.SYSTEM,
            onBack = {},
            onSelectMode = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSettings_Light() {
    TeamMaravillaAppTheme {
        SettingsContent(
            mode = ThemeMode.LIGHT,
            onBack = {},
            onSelectMode = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSettings_Dark() {
    TeamMaravillaAppTheme {
        SettingsContent(
            mode = ThemeMode.DARK,
            onBack = {},
            onSelectMode = {}
        )
    }
}