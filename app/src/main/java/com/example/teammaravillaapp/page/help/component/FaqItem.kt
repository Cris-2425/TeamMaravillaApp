package com.example.teammaravillaapp.page.help.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
internal fun FaqItem(question: String, answer: String) {
    val expanded = rememberSaveable { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            TextButton(
                onClick = { expanded.value = !expanded.value },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(question, style = MaterialTheme.typography.titleSmall)
            }

            if (expanded.value) {
                Spacer(Modifier.height(6.dp))
                Text(
                    answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}






@Preview(showBackground = true)
@Composable
private fun PreviewFaqItemCollapsed() {
    TeamMaravillaAppTheme {
        FaqItem(question = "¿Cómo funciona?", answer = "Pulsa para desplegar la respuesta.")
    }
}