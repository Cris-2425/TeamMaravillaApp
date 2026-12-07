package com.example.teammaravillaapp.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.model.SearchFieldData
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

/** Si se proporciona onSearch, la acción del teclado ejecuta la búsqueda. */
@Composable
fun SearchField(
    searchData: SearchFieldData,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit,
    onSearch: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = searchData.value,
        onValueChange = onValueChange,
        placeholder = { Text(searchData.placeholder) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        keyboardOptions = KeyboardOptions(imeAction = if (onSearch != null) ImeAction.Search else ImeAction.Done),
        keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() })
    )
}

@Preview(showBackground = true)
@Composable
private fun SearchFieldPreviewEmpty() {
    TeamMaravillaAppTheme {
        SearchField(
            searchData = SearchFieldData(
                value = "",
                placeholder = stringResource(R.string.search_placeholder_products_lists)
            ),
            onValueChange = {},
            onSearch = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchFieldPreviewTyped() {
    TeamMaravillaAppTheme {
        SearchField(
            searchData = SearchFieldData(
                value = "pasta",
                placeholder = stringResource(R.string.search_placeholder_products_lists)
            ),
            onValueChange = {},
            onSearch = {}
        )
    }
}