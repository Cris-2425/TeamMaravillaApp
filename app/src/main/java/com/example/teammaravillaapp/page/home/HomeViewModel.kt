package com.example.teammaravillaapp.page.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.local.prefs.user.RecentListsPrefs
import com.example.teammaravillaapp.data.repository.lists.ListProgress
import com.example.teammaravillaapp.data.repository.lists.ListsRepository
import com.example.teammaravillaapp.ui.events.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla Home.
 *
 * Responsabilidades:
 * - Exponer un [HomeUiState] reactivo para que la UI sea “tonta” (solo pinta).
 * - Aplicar la lógica de filtrado por búsqueda.
 * - Integrar datos de listas + progreso (items marcados/total) en un modelo de presentación [HomeListRow].
 * - Gestionar operaciones del usuario: abrir lista (persistir en recientes), borrar con “soft delete” (undo),
 *   renombrar y commit de borrado.
 * - Emitir eventos one-shot mediante [events] (por ejemplo Snackbar ante errores).
 *
 * Decisiones de diseño:
 * - “Borrado diferido” (pending deletes): al hacer swipe delete se oculta la lista del UIState,
 *   pero no se elimina hasta commit. Esto permite implementar Undo de forma sencilla y estable.
 *
 * @param listsRepository Repositorio de listas (source-of-truth).
 * @param recentListsPrefs Persistencia de listas recientes (DataStore).
 *
 * @see HomeUiState
 * @see HomeListRow
 * @see ListsRepository
 * @see RecentListsPrefs
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val listsRepository: ListsRepository,
    private val recentListsPrefs: RecentListsPrefs
) : ViewModel() {

    private val _search = MutableStateFlow("")


    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<HomeUiState> =
        combine(
            _search,
            listsRepository.lists,
            listsRepository.observeProgress()
        ) { q, lists, progressMap ->

            val trimmed = q.trim()

            val filtered = lists
                .let { base ->
                    if (trimmed.isBlank()) base
                    else base.filter { it.name.contains(trimmed, ignoreCase = true) }
                }

            val rows = filtered.map { list ->
                val id = list.id
                HomeListRow(
                    id = id,
                    list = list,
                    progress = progressMap[id] ?: ListProgress(0, 0)
                )
            }

            HomeUiState(search = q, rows = rows)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    init {
        viewModelScope.launch { listsRepository.seedIfEmpty() }
    }

    fun onSearchChange(newValue: String) {
        _search.value = newValue
    }

    fun onOpenList(id: String) {
        viewModelScope.launch { recentListsPrefs.push(id) }
    }

    fun commitDelete(id: String) {
        viewModelScope.launch {
            try {
                listsRepository.deleteById(id)
                recentListsPrefs.remove(id)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_action_failed))
            }
        }
    }

    fun renameList(id: String, newName: String) {
        viewModelScope.launch {
            runCatching { listsRepository.rename(id, newName) }
                .onFailure { _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_action_failed)) }
        }
    }
}