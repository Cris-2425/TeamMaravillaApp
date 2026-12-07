package com.example.teammaravillaapp.page.listdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
internal fun QuantityControls(
    quantity: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.width(136.dp).background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onDec) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = stringResource(R.string.common_minus)
            )
        }
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onInc) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.common_plus)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuantityControlsPreview() {
    TeamMaravillaAppTheme {
        QuantityControls(
            quantity = 2,
            onDec = {},
            onInc = {}
        )
    }
}
