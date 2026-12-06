package com.example.teammaravillaapp.page.listdetail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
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
    val colors = MaterialTheme.colorScheme
    val deleteLabel = stringResource(R.string.swipe_action_delete)
    val fontScale = LocalDensity.current.fontScale
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (item.checked) colors.secondaryContainer else colors.surface,
        contentColor = if (item.checked) colors.onSecondaryContainer else colors.onSurface,
        border = BorderStroke(1.dp, if (item.checked) colors.primary.copy(alpha = 0.45f) else colors.outlineVariant),
        shadowElevation = if (item.checked) 0.dp else 1.dp
    ) {
        BoxWithConstraints(Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
            val inline = maxWidth >= 520.dp * fontScale
            val besideImage = maxWidth >= 304.dp && fontScale <= 1.3f
            val check: @Composable () -> Unit = {
                Checkbox(item.checked, { onToggleChecked(pid) },
                    modifier = Modifier.semantics { contentDescription = item.product.name })
            }
            val remove: @Composable () -> Unit = {
                IconButton(onClick = { onRemove(pid) }) {
                    Icon(Icons.Outlined.DeleteOutline, deleteLabel, tint = colors.onSurfaceVariant)
                }
            }
            val quantity: @Composable () -> Unit = {
                QuantityControls(item.quantity, onDec = { onDec(pid) }, onInc = { onInc(pid) })
            }
            if (viewType == ListViewType.BUBBLES) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        check()
                        remove()
                    }
                    ItemPhoto(item, viewType, deleteLabel) { onRemove(pid) }
                    Text(item.product.name, style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None)
                    quantity()
                }
            } else if (inline || besideImage) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    check()
                    ItemPhoto(item, viewType, deleteLabel) { onRemove(pid) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ItemName(item)
                        if (!inline) quantity()
                    }
                    if (inline) quantity()
                    remove()
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        check()
                        ItemPhoto(item, viewType, deleteLabel) { onRemove(pid) }
                        ItemName(item, Modifier.weight(1f))
                        remove()
                    }
                    Row(Modifier.fillMaxWidth().padding(end = 4.dp), horizontalArrangement = Arrangement.End) {
                        quantity()
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemName(item: ListItemUi, modifier: Modifier = Modifier) {
    Text(item.product.name, modifier, style = MaterialTheme.typography.bodyLarge,
        textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None)
}

@Composable
private fun ItemPhoto(item: ListItemUi, viewType: ListViewType, deleteLabel: String, onRemove: () -> Unit) {
    if (viewType != ListViewType.COMPACT) {
        ProductImage(item.product.name, item.product.imageUrl, item.product.imageRes,
            modifier = Modifier.size(if (viewType == ListViewType.BUBBLES) 80.dp else 48.dp)
                .clip(if (viewType == ListViewType.BUBBLES) CircleShape else MaterialTheme.shapes.medium)
                .clickable(onClickLabel = deleteLabel, onClick = onRemove))
    }
}
