package com.example.teammaravillaapp.page.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.ForestScene
import com.example.teammaravillaapp.component.GeneralBackground
import com.example.teammaravillaapp.component.ThemeModeRow
import com.example.teammaravillaapp.component.resource
import com.example.teammaravillaapp.model.ThemeMode

@Composable
fun SettingsContent(
    mode: ThemeMode,
    onBack: () -> Unit,
    onSelectMode: (ThemeMode) -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        GeneralBackground(bgRes = ForestScene.PROFILE.resource()) {

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    tonalElevation = 2.dp
                ) {
                    Spacer(Modifier.height(12.dp))

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_theme_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.settings_theme_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(6.dp))

                        ThemeModeRow(
                            title = stringResource(R.string.settings_theme_system),
                            selected = mode == ThemeMode.SYSTEM,
                            onClick = { onSelectMode(ThemeMode.SYSTEM) }
                        )
                        ThemeModeRow(
                            title = stringResource(R.string.settings_theme_light),
                            selected = mode == ThemeMode.LIGHT,
                            onClick = { onSelectMode(ThemeMode.LIGHT) }
                        )
                        ThemeModeRow(
                            title = stringResource(R.string.settings_theme_dark),
                            selected = mode == ThemeMode.DARK,
                            onClick = { onSelectMode(ThemeMode.DARK) }
                        )
                    }
                }
            }
        }
    }
}
