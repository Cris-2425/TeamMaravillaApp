package com.example.teammaravillaapp.page.recipes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun Recipes(
    onBack: () -> Unit = {},
    onRecipeClick: (Int) -> Unit = {},
    initiallyShowFavorites: Boolean = false,
    vm: RecipesViewModel = hiltViewModel()
) {
    LaunchedEffect(vm, initiallyShowFavorites) { vm.setShowMine(initiallyShowFavorites) }
    val uiState = vm.uiState.collectAsStateWithLifecycle().value

    RecipesContent(
        uiState = uiState,
        onShowAll = { vm.setShowMine(false) },
        onShowMine = { vm.setShowMine(true) },
        onToggleFavorite = vm::toggleFavorite,
        onRecipeClick = onRecipeClick,
        onBack = onBack
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewRecipesScreen_Minimal() {
    TeamMaravillaAppTheme {
        RecipesContent(
            uiState = RecipesUiState(isLoading = true),
            onShowAll = {},
            onShowMine = {},
            onToggleFavorite = {},
            onRecipeClick = {},
            onBack = {}
        )
    }
}