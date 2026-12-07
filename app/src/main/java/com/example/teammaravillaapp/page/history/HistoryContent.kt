package com.example.teammaravillaapp.page.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.ForestEmpty
import com.example.teammaravillaapp.component.ForestScene
import com.example.teammaravillaapp.component.GeneralBackground
import com.example.teammaravillaapp.component.ListCard
import com.example.teammaravillaapp.component.SectionCard
import com.example.teammaravillaapp.component.resource
import com.example.teammaravillaapp.model.CardInfo

@Composable
fun HistoryContent(
    uiState: HistoryUiState,
    onBack: () -> Unit,
    onOpenList: (String) -> Unit,
    onClearAll: () -> Unit,
    onRemove: (String) -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        GeneralBackground(bgRes = ForestScene.STATISTICS.resource()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .verticalScroll(rememberScrollState()).padding(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(12.dp))

                SectionCard {
                    when {
                        uiState.isLoading -> {
                            Text(
                                text = stringResource(R.string.common_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        uiState.rows.isEmpty() -> {
                            ForestEmpty(stringResource(R.string.history_empty))
                        }

                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onClearAll) {
                                    Text(stringResource(R.string.history_clear))
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                uiState.rows.forEach { row ->
                                    ListCard(
                                        cardInfo = CardInfo(
                                            imageID = R.drawable.list_supermarket,
                                            imageDescription = row.name,
                                            title = row.name,
                                            subtitle = stringResource(R.string.history_open_again)
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = { onOpenList(row.id) }
                                    )

                                    TextButton(onClick = { onRemove(row.id) }) {
                                        Text(stringResource(R.string.history_remove))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}