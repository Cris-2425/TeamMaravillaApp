package com.example.teammaravillaapp.page.listdetail.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
internal fun ListDetailHeader(
    title: String,
    isCategoryFilterActive: Boolean,
    anyChecked: Boolean,
    canClear: Boolean,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onOpenCategoryFilter: () -> Unit,
    onClearCategoryFilter: () -> Unit,
    onRemoveChecked: () -> Unit,
    onUncheckAll: () -> Unit,
    onOpenClearListConfirm: () -> Unit,
    onOpenListViewTypes: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)

        Box {
            IconButton(onClick = { onMenuExpandedChange(true) }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.list_detail_menu_cd)
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { onMenuExpandedChange(false) }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.list_detail_menu_category_filter)) },
                    onClick = {
                        onMenuExpandedChange(false)
                        onOpenCategoryFilter()
                    }
                )

                DropdownMenuItem(
                    text = { Text(stringResource(R.string.list_detail_menu_clear_category_filter)) },
                    enabled = isCategoryFilterActive,
                    onClick = {
                        onMenuExpandedChange(false)
                        onClearCategoryFilter()
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    text = { Text(stringResource(R.string.list_detail_menu_remove_checked)) },
                    enabled = anyChecked,
                    onClick = {
                        onMenuExpandedChange(false)
                        onRemoveChecked()
                    }
                )

                DropdownMenuItem(
                    text = { Text(stringResource(R.string.list_detail_menu_uncheck_all)) },
                    enabled = anyChecked,
                    onClick = {
                        onMenuExpandedChange(false)
                        onUncheckAll()
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    text = { Text(stringResource(R.string.list_detail_menu_clear_list)) },
                    enabled = canClear,
                    onClick = {
                        onMenuExpandedChange(false)
                        onOpenClearListConfirm()
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    text = { Text(stringResource(R.string.list_detail_menu_view_type)) },
                    onClick = {
                        onMenuExpandedChange(false)
                        onOpenListViewTypes()
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ListDetailHeaderPreview() {
    TeamMaravillaAppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ListDetailHeader(
                title = "Compra semanal",
                isCategoryFilterActive = true,
                anyChecked = true,
                canClear = true,
                menuExpanded = true,
                onMenuExpandedChange = {},
                onOpenCategoryFilter = {},
                onClearCategoryFilter = {},
                onRemoveChecked = {},
                onUncheckAll = {},
                onOpenClearListConfirm = {},
                onOpenListViewTypes = {}
            )
        }
    }
}
