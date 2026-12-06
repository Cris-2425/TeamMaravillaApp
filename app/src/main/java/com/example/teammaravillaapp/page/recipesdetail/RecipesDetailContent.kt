package com.example.teammaravillaapp.page.recipesdetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.ForestEmpty
import com.example.teammaravillaapp.component.ForestScene
import com.example.teammaravillaapp.component.GeneralBackground
import com.example.teammaravillaapp.component.ProductBubble
import com.example.teammaravillaapp.component.resource

/** Presentación del detalle; todas las acciones se delegan a los callbacks existentes. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipesDetailContent(
    uiState: RecipesDetailUiState,
    onToggleFavorite: () -> Unit,
    onAddToShoppingList: (Int) -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    GeneralBackground(bgRes = ForestScene.RECIPES.resource()) {
        when {
            uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            uiState.isNotFound -> ForestEmpty(
                title = stringResource(R.string.recipe_not_found),
                image = R.drawable.cupito_error,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 16.dp)
            )
            else -> {
                val recipe = uiState.recipe ?: return@GeneralBackground
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp)
                ) {
                    item {
                        Surface(shape = MaterialTheme.shapes.extraLarge, color = colors.surface,
                            contentColor = colors.onSurface, shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()) {
                            Column {
                                val imageModifier = Modifier.fillMaxWidth().height(220.dp)
                                val image = recipe.imageRes?.takeIf { it != 0 }
                                when {
                                    !recipe.imageUrl.isNullOrBlank() -> {
                                        val fallback = image?.let { painterResource(it) }
                                        AsyncImage(model = recipe.imageUrl, placeholder = fallback, error = fallback,
                                            contentDescription = stringResource(R.string.recipe_image_content_description),
                                            modifier = imageModifier, contentScale = ContentScale.Crop)
                                    }
                                    image != null -> Image(painterResource(image),
                                        stringResource(R.string.recipe_image_content_description),
                                        imageModifier, contentScale = ContentScale.Crop)
                                    else -> Box(imageModifier.background(colors.secondaryContainer),
                                        contentAlignment = Alignment.Center) {
                                        Text(stringResource(R.string.recipe_image_placeholder), color = colors.onSecondaryContainer)
                                    }
                                }
                                Row(Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(recipe.title, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                                    IconToggleButton(checked = uiState.isFavorite, onCheckedChange = { onToggleFavorite() }) {
                                        Icon(if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            stringResource(if (uiState.isFavorite) R.string.recipe_favorite_remove_cd else R.string.recipe_favorite_add_cd),
                                            tint = colors.primary)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(stringResource(R.string.recipe_ingredients_title),
                                style = MaterialTheme.typography.titleLarge, color = colors.onBackground)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                uiState.ingredients.forEach { ProductBubble(it) }
                            }
                        }
                    }
                    if (recipe.instructions.isNotBlank()) {
                        item {
                            Surface(shape = MaterialTheme.shapes.large, color = colors.surface,
                                contentColor = colors.onSurface, shadowElevation = 1.dp) {
                                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Image(painterResource(R.drawable.cupito_chef), null, Modifier.size(48.dp))
                                        Text(stringResource(R.string.recipe_instructions_title), Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleLarge, color = colors.primary)
                                    }
                                    Text(recipe.instructions, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                    item {
                        Button(onClick = { onAddToShoppingList(recipe.id) }, modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)) {
                            Text(stringResource(R.string.recipe_add_ingredients_button), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
