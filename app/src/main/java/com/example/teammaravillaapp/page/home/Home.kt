package com.example.teammaravillaapp.page.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.data.repository.lists.ListProgress
import com.example.teammaravillaapp.model.ListBackground
import com.example.teammaravillaapp.model.UserList
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun Home(
    requestFocusSearch: Boolean,
    onFocusSearchConsumed: () -> Unit = {},
    onNavigateCreateList: () -> Unit = {},
    onNavigateRecipes: () -> Unit = {},
    onNavigateHistory: () -> Unit = {},
    onOpenList: (String) -> Unit = {},
    onUiEvent: (UiEvent) -> Unit = {},
    vm: HomeViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.events.collectLatest { onUiEvent(it) }
    }

    HomeContent(
        uiState = uiState,
        requestFocusSearch = requestFocusSearch,
        onFocusSearchConsumed = onFocusSearchConsumed,
        onSearchChange = vm::onSearchChange,
        onNavigateCreateList = onNavigateCreateList,
        onNavigateRecipes = onNavigateRecipes,
        onNavigateHistory = onNavigateHistory,
        onOpenList = { id ->
            vm.onOpenList(id)
            onOpenList(id)
        },
        onDelete = vm::commitDelete,
        onRename = vm::renameList
    )
}

@Preview(showBackground = true, name = "Home - Vacía")
@Composable
private fun PreviewHome_Empty() {
    TeamMaravillaAppTheme {
        HomeContent(
            uiState = HomeUiState(search = "", rows = emptyList()),
            requestFocusSearch = false,
            onFocusSearchConsumed = {},
            onSearchChange = {},
            onNavigateCreateList = {},
            onNavigateRecipes = {},
            onNavigateHistory = {},
            onOpenList = {},
            onDelete = {},
            onRename = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "Home - Con listas")
@Composable
private fun PreviewHome_WithRows() {
    val list1 = UserList(
        id = "list-1",
        name = "Compra semanal",
        background = ListBackground.FONDO1,
        productIds = emptyList()
    )
    val list2 = UserList(
        id = "list-2",
        name = "BBQ sábado",
        background = ListBackground.FONDO4,
        productIds = emptyList()
    )

    TeamMaravillaAppTheme {
        HomeContent(
            uiState = HomeUiState(
                search = "com",
                rows = listOf(
                    HomeListRow(
                        id = list1.id,
                        list = list1,
                        progress = ListProgress(checkedCount = 2, totalCount = 12)
                    ),
                    HomeListRow(
                        id = list2.id,
                        list = list2,
                        progress = ListProgress(checkedCount = 0, totalCount = 0)
                    )
                )
            ),
            requestFocusSearch = false,
            onFocusSearchConsumed = {},
            onSearchChange = {},
            onNavigateCreateList = {},
            onNavigateRecipes = {},
            onNavigateHistory = {},
            onOpenList = {},
            onDelete = {},
            onRename = { _, _ -> }
        )
    }
}