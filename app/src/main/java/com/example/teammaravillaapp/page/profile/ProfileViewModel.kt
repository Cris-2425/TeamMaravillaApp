package com.example.teammaravillaapp.page.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.local.prefs.user.ProfilePhotoPrefs
import com.example.teammaravillaapp.data.repository.users.UsersRepository
import com.example.teammaravillaapp.data.session.AccountStore
import com.example.teammaravillaapp.ui.events.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val photoPrefs: ProfilePhotoPrefs,
    private val authRepository: UsersRepository,
    private val accounts: AccountStore,
    private val savedState: SavedStateHandle
) : ViewModel() {

    val photoUri: StateFlow<String?> =
        photoPrefs.observeUri()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)

    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    fun beginPhotoPick(launch: () -> Unit) {
        viewModelScope.launch {
            val owner = accounts.current() ?: return@launch
            savedState["photoOwner"] = owner
            launch()
        }
    }

    fun savePhoto(uriString: String) {
        val owner = savedState.get<String>("photoOwner")
        if (owner == null) {
            viewModelScope.launch { photoPrefs.discardCrop(uriString) }
            return
        }
        savedState.remove<String>("photoOwner")
        viewModelScope.launch {
            runCatching { photoPrefs.saveUri(uriString, owner) }
                .onFailure { _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_action_failed)) }
        }
    }

    fun clearPhoto() {
        viewModelScope.launch {
            runCatching { photoPrefs.clear() }
                .onFailure { _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_action_failed)) }
        }
    }

    fun onCropError() {
        _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_action_failed))
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { authRepository.logout() }
                .onSuccess {
                    _events.tryEmit(
                        UiEvent.ShowSnackbar(R.string.profile_logout_success)
                    )
                }
                .onFailure {
                    _events.tryEmit(
                        UiEvent.ShowSnackbar(R.string.snackbar_action_failed)
                    )
                }
        }
    }
}
