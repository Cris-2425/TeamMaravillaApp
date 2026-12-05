package com.example.teammaravillaapp.page.listdetail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.ProductImage
import com.example.teammaravillaapp.model.ListViewType
import com.example.teammaravillaapp.page.listdetail.ListItemUi

@Composable
internal fun ListItemRow(
    viewType: ListViewType,
    item: ListItemUi,
    onToggleChecked: (String) -> Unit,
    onRemove: (String) -> Unit,
    onDec: (String) -> Unit,
    onInc: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pid = item.product.id
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
        color = if (item.checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(checked = item.checked, onCheckedChange = { onToggleChecked(pid) })
                if (viewType != ListViewType.COMPACT) {
                    ProductImage(name = item.product.name, imageUrl = item.product.imageUrl, imageRes = item.product.imageRes,
                        modifier = Modifier.size(if (viewType == ListViewType.BUBBLES) 72.dp else 48.dp)
                            .clickable { onRemove(pid) })
                }
                Text(item.product.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onRemove(pid) }) {
                    Icon(Icons.Default.Delete, stringResource(R.string.swipe_action_delete), tint = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.weight(1f))
                QuantityControls(item.quantity, onDec = { onDec(pid) }, onInc = { onInc(pid) })
            }
        }
    }
}
