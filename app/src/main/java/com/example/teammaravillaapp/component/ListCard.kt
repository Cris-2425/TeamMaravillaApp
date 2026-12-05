package com.example.teammaravillaapp.component

import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight

import androidx.compose.material.icons.Icons

import androidx.compose.material3.Icon

import androidx.compose.ui.layout.ContentScale

import androidx.compose.foundation.BorderStroke

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.model.CardInfo
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

/**
 * Tarjeta reutilizable para mostrar una lista (o elemento similar) en formato “card”.
 *
 * Presenta una imagen/ícono, título y subtítulo. Es un componente puramente visual:
 * no contiene lógica de negocio ni navegación, delegando la interacción al callback [onClick].
 *
 * @param modifier Modificador de Compose para controlar layout, padding y comportamiento.
 * @param cardInfo Información a renderizar (imagen, título, subtítulo y descripción accesible).
 * @param onClick Acción a ejecutar cuando el usuario pulsa la tarjeta.
 *
 * Ejemplo de uso:
 * {@code
 * ListCard(
 *   cardInfo = uiState.cards[i],
 *   onClick = { viewModel.onListClicked(uiState.cards[i].id) }
 * )
 * }
 */
@Composable
fun ListCard(
    modifier: Modifier = Modifier,
    cardInfo: CardInfo,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = cs.surface.copy(alpha = 0.96f),
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, cs.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = cs.surfaceVariant,
                modifier = Modifier.size(72.dp),
                tonalElevation = 0.dp
            ) {
                Image(
                    painter = painterResource(id = cardInfo.imageID),
                    contentScale = ContentScale.Crop,
                    contentDescription = cardInfo.imageDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(0.dp)
                )
            }

            Column(Modifier.weight(1f)) {
                Text(
                    text = cardInfo.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.padding(top = 2.dp))
                Text(
                    text = cardInfo.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant.copy(alpha = 0.90f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = cs.primary)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ListCardPreview() {
    TeamMaravillaAppTheme {
        ListCard(
            cardInfo = CardInfo(
                imageID = R.drawable.list_supermarket,
                imageDescription = "Lista supermercado",
                title = "Compra semanal",
                subtitle = "2/12 comprados"
            ),
            modifier = Modifier.padding(16.dp),
            onClick = {}
        )
    }
}