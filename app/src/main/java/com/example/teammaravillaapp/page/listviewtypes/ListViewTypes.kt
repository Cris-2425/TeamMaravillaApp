package com.example.teammaravillaapp.page.listviewtypes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.model.ListViewType
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun ListViewTypes(
    onCancel: () -> Unit,
    onSaved: () -> Unit,
    onUiEvent: (UiEvent) -> Unit,
    vm: ListViewTypesViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.events.collect { onUiEvent(it) }
    }

    ListViewTypesContent(
        uiState = uiState,
        onCancel = onCancel,
        onSelect = vm::onSelect,
        onSave = { vm.onSave(onSaved) }
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewListViewTypes_Loading() {
    TeamMaravillaAppTheme {
        ListViewTypesContent(
            uiState = ListViewTypesUiState(isLoading = true, selected = ListViewType.BUBBLES),
            onCancel = {},
            onSelect = {},
            onSave = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewListViewTypes_SelectedBubbles() {
    TeamMaravillaAppTheme {
        ListViewTypesContent(
            uiState = ListViewTypesUiState(isLoading = false, selected = ListViewType.BUBBLES),
            onCancel = {},
            onSelect = {},
            onSave = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewListViewTypes_SelectedCompact() {
    TeamMaravillaAppTheme {
        ListViewTypesContent(
            uiState = ListViewTypesUiState(isLoading = false, selected = ListViewType.COMPACT),
            onCancel = {},
            onSelect = {},
            onSave = {}
        )
    }
}