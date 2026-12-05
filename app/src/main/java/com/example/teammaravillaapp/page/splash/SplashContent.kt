package com.example.teammaravillaapp.page.splash

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.ForestBrand
import com.example.teammaravillaapp.component.GeneralBackground

@Composable
fun SplashContent(@DrawableRes imageRes: Int) {
    GeneralBackground(bgRes = imageRes) {
        Column(Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally) {
            ForestBrand()
            Text(stringResource(R.string.forest_tagline), color = MaterialTheme.colorScheme.onBackground)
            CircularProgressIndicator()
        }
    }
}
