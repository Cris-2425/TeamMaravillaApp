package com.example.teammaravillaapp.regression

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.model.ListViewType
import com.example.teammaravillaapp.page.listdetail.ListItemUi
import com.example.teammaravillaapp.page.listdetail.component.ListItemRow
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CompactItemTests {
    @get:Rule val compose = createComposeRule()
    @Test fun compactViewCanRemoveTheSelectedProduct() {
        var removed: String? = null
        compose.setContent { TeamMaravillaAppTheme {
            ListItemRow(viewType=ListViewType.COMPACT,
                item=ListItemUi(Product("pan","Pan"),false,1,0),
                onRemove={ removed=it }, onToggleChecked={}, onInc={}, onDec={})
        } }
        val context = ApplicationProvider.getApplicationContext<Context>()
        compose.onNodeWithContentDescription(context.getString(R.string.swipe_action_delete)).performClick()
        assertEquals("pan",removed)
    }
}
