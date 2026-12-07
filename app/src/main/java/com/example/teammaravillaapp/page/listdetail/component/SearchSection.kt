package com.example.teammaravillaapp.page.listdetail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.ProductBubble
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
internal fun SearchSection(
    query: String,
    isLoadingCatalog: Boolean,
    searchResults: List<Product>,
    onQueryChanged: (String) -> Unit,
    onAddFromSearch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(stringResource(R.string.list_detail_search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { onQueryChanged("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.common_clear)
                        )
                    }
                }
            }
        )

        if (query.isNotBlank()) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when {
                        isLoadingCatalog -> Text(
                            text = stringResource(R.string.list_detail_search_loading),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        searchResults.isEmpty() -> Text(
                            text = stringResource(R.string.list_detail_search_no_results),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        else -> {
                            Text(
                                text = stringResource(R.string.list_detail_search_results_title),
                                style = MaterialTheme.typography.titleSmall
                            )

                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                searchResults.forEach { product ->
                                    ProductBubble(
                                        product = product,
                                        onClick = { onAddFromSearch(product.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchSectionPreviewEmptyQuery() {
    TeamMaravillaAppTheme {
        SearchSection(
            query = "",
            isLoadingCatalog = false,
            searchResults = emptyList(),
            onQueryChanged = {},
            onAddFromSearch = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchSectionPreviewLoading() {
    TeamMaravillaAppTheme {
        SearchSection(
            query = "Tomatillos",
            isLoadingCatalog = true,
            searchResults = emptyList(),
            onQueryChanged = {},
            onAddFromSearch = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchSectionPreviewNoResults() {
    TeamMaravillaAppTheme {
        SearchSection(
            query = "Chuletón",
            isLoadingCatalog = false,
            searchResults = emptyList(),
            onQueryChanged = {},
            onAddFromSearch = {}
        )
    }
}
