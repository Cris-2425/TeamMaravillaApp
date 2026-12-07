package com.example.teammaravillaapp.page.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun History(
    onBack: () -> Unit,
    onOpenList: (String) -> Unit,
    onUiEvent: (UiEvent) -> Unit,
    vm: HistoryViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.events.collect { onUiEvent(it) }
    }

    HistoryContent(
        uiState = uiState,
        onBack = onBack,
        onOpenList = onOpenList,
        onClearAll = vm::onClearAll,
        onRemove = vm::onRemove
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewHistory_Loading() {
    TeamMaravillaAppTheme {
        HistoryContent(
            uiState = HistoryUiState(isLoading = true),
            onBack = {},
            onOpenList = {},
            onClearAll = {},
            onRemove = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewHistory_Empty() {
    TeamMaravillaAppTheme {
        HistoryContent(
            uiState = HistoryUiState(isLoading = false, rows = emptyList()),
            onBack = {},
            onOpenList = {},
            onClearAll = {},
            onRemove = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewHistory_WithRows() {
    TeamMaravillaAppTheme {
        HistoryContent(
            uiState = HistoryUiState(
                isLoading = false,
                rows = listOf(
                    HistoryRow(id = "l1", name = "Compra semanal"),
                    HistoryRow(id = "l2", name = "BBQ sábado")
                )
            ),
            onBack = {},
            onOpenList = {},
            onClearAll = {},
            onRemove = {}
        )
    }
}