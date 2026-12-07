package com.example.teammaravillaapp.page.createlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.repository.lists.ListsRepository
import com.example.teammaravillaapp.data.repository.products.ProductRepository
import com.example.teammaravillaapp.model.ListBackground
import com.example.teammaravillaapp.model.UserList
import com.example.teammaravillaapp.ui.events.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@HiltViewModel
class CreateListViewModel @Inject constructor(
    private val listsRepository: ListsRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateListUiState(isLoadingCatalog = true))
    val uiState: StateFlow<CreateListUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            productRepository.observeProducts().collect { products ->
                _uiState.update { state ->
                    state.copy(catalogProducts = products,
                        selectedProducts = products.filter { product -> state.selectedProducts.any { it.id == product.id } })
                }
            }
        }
        refreshCatalog()
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCatalog = true, catalogErrorResId = null) }
            try {
                productRepository.refreshProducts().getOrThrow()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(catalogErrorResId = R.string.catalog_refresh_failed) }
                _events.tryEmit(UiEvent.ShowSnackbar(R.string.catalog_refresh_failed))
            } finally {
                _uiState.update { it.copy(isLoadingCatalog = false) }
            }
        }
    }

    fun onNameChange(newName: String) {
        _uiState.update { it.copy(name = newName) }
    }

    fun onBackgroundSelect(bg: ListBackground) {
        _uiState.update { it.copy(selectedBackground = bg) }
    }

    fun onSuggestedPicked(pickedName: String, productIds: List<String>) {
        val catalog = _uiState.value.catalogProducts
        val byId = catalog.associateBy { it.id }
        val resolved = productIds.mapNotNull { byId[it] }

        _uiState.update {
            it.copy(
                name = pickedName,
                selectedProducts = resolved
            )
        }
    }

    fun save(onListCreated: (String) -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return
        _uiState.update { it.copy(isSaving = true) }
        val newList = UserList(
            id = "",
            name = state.trimmedName,
            background = state.selectedBackground,
            productIds = state.selectedProducts.map { it.id }
        )
        viewModelScope.launch {
            try {
                val id = listsRepository.add(newList)
                // Mantener el bloqueo hasta salir de la pantalla evita crear otra lista.
                onListCreated(id)
            } catch (cancelled: CancellationException) {
                _uiState.update { it.copy(isSaving = false) }
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false) }
                _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_action_failed))
            }
        }
    }
}
