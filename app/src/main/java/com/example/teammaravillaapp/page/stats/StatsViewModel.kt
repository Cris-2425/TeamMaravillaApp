package com.example.teammaravillaapp.page.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.local.repository.stats.StatsRepository
import com.example.teammaravillaapp.ui.events.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel de estadísticas.
 *
 * Responsabilidades:
 * - Cargar un snapshot agregado de estadísticas mediante [StatsRepository].
 * - Exponer el estado como [StateFlow] para la UI.
 * - Emitir eventos one-shot (snackbar) ante errores recuperables.
 *
 * @param repository Fuente de datos de estadísticas (DB/local).
 * Restricciones:
 * - No nulo.
 *
 * @see StatsRepository
 * @see StatsUiState
 *
 * Ejemplo de uso:
 * {@code
 * val vm: StatsViewModel = hiltViewModel()
 * val state by vm.uiState.collectAsStateWithLifecycle()
 * }
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: StatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState(isLoading = false))
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var refreshJob: Job? = null

    init { refresh() }

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.observeStats()
                .catch { error ->
                    _uiState.value = StatsUiState(error = error)
                    _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_stats_load_failed))
                }
                .collect { snap ->
                    _uiState.value = StatsUiState(
                        lists = snap.lists, products = snap.products, recipes = snap.recipes,
                        favorites = snap.favorites, totalItems = snap.totalItems,
                        checkedItems = snap.checkedItems, listsLast7Days = snap.listsLast7Days,
                        itemsLast7Days = snap.itemsLast7Days, topProducts = snap.topProducts
                    )
                }
        }
    }
}
