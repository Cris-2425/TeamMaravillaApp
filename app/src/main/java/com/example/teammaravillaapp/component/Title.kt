package com.example.teammaravillaapp.component

import com.example.teammaravillaapp.ui.theme.LocalForestDark

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

/**
 * Título reutilizable con opción de mostrar el logo de la app.
 *
 * @param texto Texto del título a mostrar.
 * @param modifier Modificador de Compose para controlar layout.
 * @param showLogo Indica si se debe mostrar el logo a la izquierda del texto.
 *
 * Ejemplo de uso:
 * {@code
 * Title(
 *   texto = stringResource(R.string.app_title),
 *   showLogo = true
 * )
 * }
 */
@Composable
fun Title(
    texto: String,
    modifier: Modifier = Modifier,
    showLogo: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showLogo) {
            Image(
                painter = painterResource(if (LocalForestDark.current) R.drawable.michi_symbol_night else R.drawable.michi_symbol_day),
                contentDescription = stringResource(R.string.logo_content_description),
                modifier = Modifier
                    .size(36.dp)
                    .padding(end = 8.dp)
            )
        }


        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0f)
        ) {
            Text(
                text = texto,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TitlePreview() {
    TeamMaravillaAppTheme {
        Title(
            texto = stringResource(R.string.app_title),
            showLogo = true
        )
    }
}