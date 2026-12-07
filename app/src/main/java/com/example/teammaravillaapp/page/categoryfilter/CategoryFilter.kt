package com.example.teammaravillaapp.page.categoryfilter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.model.ProductCategory
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun CategoryFilter(
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onUiEvent: (UiEvent) -> Unit,
    vm: CategoryFilterViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.events.collect { onUiEvent(it) }
    }

    CategoryFilterContent(
        uiState = uiState,
        onCancel = onCancel,
        onSave = { vm.onSave(onSave) },
        onToggleAll = vm::onToggleAll,
        onToggle = vm::onToggle
    )
}

@Preview(showBackground = true, name = "CategoryFilter - Cargando")
@Composable
private fun PreviewCategoryFilter_Loading() {
    TeamMaravillaAppTheme {
        CategoryFilterContent(
            uiState = CategoryFilterUiState(isLoading = true),
            onSave = {},
            onCancel = {},
            onToggleAll = {},
            onToggle = {}
        )
    }
}

@Preview(showBackground = true, name = "CategoryFilter - Con selección")
@Composable
private fun PreviewCategoryFilter_Selected() {
    TeamMaravillaAppTheme {
        CategoryFilterContent(
            uiState = CategoryFilterUiState(
                isLoading = false,
                selected = setOf(ProductCategory.FRUITS, ProductCategory.DAIRY, ProductCategory.MEAT)
            ),
            onSave = {},
            onCancel = {},
            onToggleAll = {},
            onToggle = {}
        )
    }
}