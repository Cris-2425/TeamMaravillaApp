package com.example.teammaravillaapp.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

/**
 * Chip de filtro seleccionable para la pantalla de recetas.
 *
 * Este componente es puramente de presentación: no gestiona estado interno.
 * El estado de selección se recibe mediante [selected] y la interacción se delega a [onClick].
 *
 * @param modifier Modificador de Compose para controlar padding, tamaño o posición.
 * @param text Texto que se muestra en el chip. Recomendado: corto para evitar truncados.
 * @param selected Indica si el chip está seleccionado (aplica estilos de énfasis).
 * @param onClick Acción a ejecutar cuando el usuario pulsa el chip.
 *
 * Ejemplo de uso:
 * {@code
 * FilterRecipes(
 *   text = stringResource(R.string.recipes_filter_favorites),
 *   selected = uiState.onlyFavorites,
 *   onClick = { viewModel.onToggleFavorites() }
 * )
 * }
 */
@Composable
fun FilterRecipes(
    modifier: Modifier = Modifier,
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        label = {
            Text(text, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        },
        leadingIcon = if (selected) {
            { Icon(Icons.Default.Check, contentDescription = null) }
        } else null
    )
}

@Preview(showBackground = true)
@Composable
private fun FilterRecipesSelectedPreview() {
    TeamMaravillaAppTheme {
        FilterRecipes(
            text = "Vegetarianas",
            selected = true,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterRecipesUnselectedPreview() {
    TeamMaravillaAppTheme {
        FilterRecipes(
            text = "Vegetarianas",
            selected = false,
            onClick = {}
        )
    }
}
