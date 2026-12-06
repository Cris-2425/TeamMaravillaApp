package com.example.teammaravillaapp.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.seed.ProductData
import com.example.teammaravillaapp.data.seed.RecipeData
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.model.Recipe
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

/**
 * Tarjeta de receta con imagen, título y listado de ingredientes en formato burbuja.
 *
 * Componente de presentación: no contiene lógica de negocio ni navegación.
 * La interacción se delega a [onClick] y [onToggleFavorite].
 *
 * @param modifier Modificador para controlar layout, padding y comportamiento.
 * @param recipe Receta a mostrar (título e imagen).
 * @param ingredients Ingredientes ya resueltos (modelo de dominio), renderizados como burbujas.
 * @param isFavorite Indica si la receta está marcada como favorita.
 * @param onToggleFavorite Acción al pulsar el icono de favorito.
 * @param onClick Acción al pulsar la tarjeta completa.
 *
 * Ejemplo de uso:
 * {@code
 * RecipeCard(
 *   recipe = recipe,
 *   ingredients = uiState.ingredients,
 *   isFavorite = uiState.isFavorite,
 *   onToggleFavorite = { viewModel.onToggleFavorite(recipe.id) },
 *   onClick = { navController.navigate(Screen.RecipeDetail.createRoute(recipe.id)) }
 * )
 * }
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeCard(
    modifier: Modifier = Modifier,
    recipe: Recipe,
    ingredients: List<Product>,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    val context = LocalContext.current

    val ingredientsTitle = stringResource(R.string.recipe_ingredients_title)
    val noIngredientsText = stringResource(R.string.recipe_no_ingredients)
    val favAddCd = stringResource(R.string.recipe_favorite_add_cd)
    val favRemoveCd = stringResource(R.string.recipe_favorite_remove_cd)

    val cs = MaterialTheme.colorScheme
    val imageShape = RoundedCornerShape(18.dp)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cs.surface.copy(alpha = 0.96f),
        contentColor = cs.onSurface,
        border = BorderStroke(1.dp, cs.outline),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(14.dp)) {

            // Header
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = Color.Transparent,
                contentColor = cs.onSurface
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp)
                ) {
                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        textAlign = TextAlign.Start
                    )

                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) favRemoveCd else favAddCd,
                            tint = if (isFavorite) cs.primary else cs.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Imagen (URL > RES > placeholder)
            when {
                !recipe.imageUrl.isNullOrBlank() -> {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(recipe.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(imageShape),
                        placeholder = painterResource(R.drawable.michi_symbol_day),
                        error = painterResource(R.drawable.michi_symbol_day)
                    )
                }

                recipe.imageRes != null && recipe.imageRes != 0 -> {
                    Image(
                        painter = painterResource(recipe.imageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(imageShape),
                        contentScale = ContentScale.Crop
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(imageShape)
                            .background(cs.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.recipe_image_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = ingredientsTitle,
                style = MaterialTheme.typography.titleSmall,
                color = cs.onSurface
            )

            Spacer(Modifier.height(6.dp))

            if (ingredients.isEmpty()) {
                Text(
                    text = noIngredientsText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurface
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ingredients.forEach { ingredient ->
                        ProductBubble(ingredient)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RecipeCardPreview() {
    val r = RecipeData.recipes.first()
    val byId = ProductData.allProducts.associateBy { it.id }
    val ing = r.productIds.mapNotNull { byId[it] }

    TeamMaravillaAppTheme {
        RecipeCard(
            recipe = r,
            ingredients = ing,
            isFavorite = true,
            onToggleFavorite = {},
            onClick = {}
        )
    }
}
