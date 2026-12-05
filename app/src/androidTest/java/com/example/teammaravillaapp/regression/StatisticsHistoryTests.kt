package com.example.teammaravillaapp.regression

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import com.example.teammaravillaapp.data.local.repository.stats.StatsRepository
import com.example.teammaravillaapp.model.ListBackground
import com.example.teammaravillaapp.model.UserList
import com.example.teammaravillaapp.page.history.HistoryContent
import com.example.teammaravillaapp.page.history.HistoryRow
import com.example.teammaravillaapp.page.history.HistoryUiState
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class StatisticsHistoryTests {
    @get:Rule val compose = createComposeRule()

    @Test fun historyLastEntryCanBeReachedAndOpened() {
        var opened: String? = null
        compose.setContent { TeamMaravillaAppTheme {
            HistoryContent(HistoryUiState(false, (1..20).map { HistoryRow("$it", "List $it") }),
                onBack = {}, onOpenList = { opened = it }, onClearAll = {}, onRemove = {})
        } }
        compose.onNodeWithText("List 20").performScrollTo().performClick()
        assertEquals("20",opened)
    }

    @Test fun statisticsReactToEditsDeletionAndAccountWithoutCountingQuantitiesAsRows() = runBlocking {
        RegressionFixture().use { f ->
            f.accounts.activate(f.owner)
            val stats = StatsRepository(f.db)
            val values = Channel<com.example.teammaravillaapp.data.local.repository.stats.StatsSnapshot>(Channel.UNLIMITED)
            val collector = launch { stats.observeStats().collect { values.send(it) } }
            suspend fun expect(lists: Int, items: Int, checked: Int) = withTimeout(5_000) {
                var value = values.receive()
                while(value.lists != lists || value.totalItems != items || value.checkedItems != checked) value = values.receive()
                assertTrue(value.checkedItems <= value.totalItems)
            }
            try {
                expect(0,0,0)
                val id = f.lists.add(UserList(name="Stats",background=ListBackground.FONDO1,productIds=listOf("pan")))
                expect(1,1,0)
                f.lists.setQuantity(id,"pan",5); f.lists.toggleChecked(id,"pan")
                expect(1,1,1)
                f.accounts.activate(java.util.UUID.randomUUID().toString()); expect(0,0,0)
                f.accounts.activate(f.owner); expect(1,1,1)
                f.lists.deleteById(id); expect(0,0,0)
            } finally { collector.cancelAndJoin(); values.close() }
        }
    }
}
