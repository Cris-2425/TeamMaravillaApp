package com.example.teammaravillaapp.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier.fillMaxWidth().forestGlass().padding(16.dp), content = content)
}

@Preview(showBackground = true)
@Composable
private fun SectionCardPreview() {
    TeamMaravillaAppTheme {
        SectionCard {
            Text("Título de sección")
            Text("Contenido de ejemplo")
        }
    }
}