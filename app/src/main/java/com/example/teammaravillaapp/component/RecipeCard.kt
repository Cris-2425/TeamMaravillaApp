package com.example.teammaravillaapp.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.model.Recipe

@Composable
fun RecipeCard(
    modifier: Modifier = Modifier,
    recipe: Recipe,
    ingredients: List<Product>,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val imageModifier = Modifier.fillMaxWidth().height(180.dp)
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large, color = colors.surface,
        contentColor = colors.onSurface, shadowElevation = 3.dp,
        border = BorderStroke(1.dp, colors.outlineVariant)) {
        Column {
            Box {
                when {
                    !recipe.imageUrl.isNullOrBlank() -> AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current).data(recipe.imageUrl).crossfade(true).build(),
                        contentDescription = null, modifier = imageModifier, contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.michi_symbol_day),
                        error = painterResource(R.drawable.michi_symbol_day)
                    )
                    recipe.imageRes != null && recipe.imageRes != 0 -> Image(
                        painterResource(recipe.imageRes), null, imageModifier, contentScale = ContentScale.Crop)
                    else -> Surface(imageModifier, color = colors.surfaceContainer) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.recipe_image_placeholder), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Surface(modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                    shape = MaterialTheme.shapes.large, color = colors.surface,
                    shadowElevation = 1.dp) {
                    IconToggleButton(checked = isFavorite, onCheckedChange = { onToggleFavorite() }) {
                        Icon(if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(if (isFavorite) R.string.recipe_favorite_remove_cd else R.string.recipe_favorite_add_cd),
                            tint = if (isFavorite) colors.primary else colors.onSurfaceVariant)
                    }
                }
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(recipe.title, style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.recipe_ingredients_title), style = MaterialTheme.typography.labelLarge,
                    color = colors.primary)
                Text(if (ingredients.isEmpty()) stringResource(R.string.recipe_no_ingredients)
                    else ingredients.joinToString(" · ") { it.name },
                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
    }
}
