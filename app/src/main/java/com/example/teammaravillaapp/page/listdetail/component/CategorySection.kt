package com.example.teammaravillaapp.page.listdetail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.component.ProductBubble
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.model.ProductCategory
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
internal fun CategorySection(
    products: List<Product>,
    onAdd: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @OptIn(ExperimentalLayoutApi::class)
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        products.forEach { product ->
            ProductBubble(product = product, onClick = { onAdd(product.id) })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CategorySectionPreview() {
    TeamMaravillaAppTheme {
        CategorySection(
            products = listOf(
                Product(id = "p1", name = "Manzana", category = ProductCategory.FRUITS),
                Product(id = "p2", name = "Leche", category = ProductCategory.DAIRY),
                Product(id = "p3", name = "Pan", category = ProductCategory.BAKERY),
            ),
            onAdd = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
