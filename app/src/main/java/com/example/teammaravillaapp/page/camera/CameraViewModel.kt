package com.example.teammaravillaapp.page.camera

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.local.photos.PhotoStorage
import com.example.teammaravillaapp.data.local.prefs.user.ReceiptsPrefs
import com.example.teammaravillaapp.data.session.AccountStore
import com.example.teammaravillaapp.ui.events.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val receiptsPrefs: ReceiptsPrefs,
    private val photos: PhotoStorage,
    private val accounts: AccountStore,
    private val savedState: SavedStateHandle
) : ViewModel() {

    private var closed = false
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            accounts.owner.collect { owner ->
                val captureOwner = savedState.get<String>("captureOwner")
                if (captureOwner != null && owner != captureOwner) retake()
                else if (owner != null && !_uiState.value.isCapturing) {
                    val file = savedState.get<String>("capturePath")?.let { File(it) }
                    if (file != null && file.isFile && file.length() > 0) {
                        _uiState.update { it.copy(capturedUri = Uri.fromFile(file)) }
                    }
                }
            }
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasPermission = granted) }
        if (!granted) _events.tryEmit(UiEvent.ShowSnackbar(R.string.camera_permission_denied))
    }

    fun toggleLens() {
        _uiState.update {
            val next =
                if (it.lensFacing == CameraUiState.LENS_BACK) CameraUiState.LENS_FRONT
                else CameraUiState.LENS_BACK

            it.copy(
                lensFacing = next,
                torchEnabled = false,
                zoomRatio = 1f
            )
        }
    }

    fun toggleFlash() {
        _uiState.update { it.copy(flashEnabled = !it.flashEnabled) }
    }

    fun capture(take: (File) -> Unit) {
        if (_uiState.value.isCapturing) return
        _uiState.update { it.copy(isCapturing = true) }
        viewModelScope.launch {
            try {
                val owner = accounts.current() ?: error("Sin cuenta")
                val file = photos.captureFile()
                savedState["captureOwner"] = owner
                savedState["capturePath"] = file.absolutePath
                savedState.remove<String>("publishedUri")
                take(file)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { onCaptureFailed() }
        }
    }

    fun onCaptured(file: File) {
        if (closed) { photos.discardCapture(file.path); return }
        if (file.length() == 0L) { onCaptureFailed(); return }
        viewModelScope.launch {
            if (accounts.current() != savedState.get<String>("captureOwner") || file.absolutePath != savedState.get<String>("capturePath")) {
                photos.discardCapture(file.path)
                _uiState.update { it.copy(isCapturing = false) }
            } else _uiState.update { it.copy(capturedUri = Uri.fromFile(file), isCapturing = false) }
        }
    }

    fun onCaptureFailed() {
        photos.discardCapture(savedState.get<String>("capturePath"))
        savedState.remove<String>("capturePath")
        _uiState.update { it.copy(isCapturing = false) }
        _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_action_failed))
    }

    fun retake() {
        photos.discardCapture(savedState.get<String>("capturePath"))
        savedState.remove<String>("capturePath")
        savedState.remove<String>("publishedUri")
        _uiState.update { it.copy(capturedUri = null) }
    }

    fun saveReceipt(listId: String?) {
        if (_uiState.value.isSaving) return
        val path = savedState.get<String>("capturePath") ?: return
        val owner = savedState.get<String>("captureOwner") ?: return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                check(accounts.current() == owner)
                // Conservar la URI publicada evita duplicar la foto al pulsar Guardar otra vez.
                val uri = savedState.get<String>("publishedUri")?.let(Uri::parse)
                    ?: kotlinx.coroutines.withContext(Dispatchers.IO) { photos.publishCapture(path) }
                        .also { savedState["publishedUri"] = it.toString() }
                if (!listId.isNullOrBlank()) receiptsPrefs.saveReceiptUri(listId, uri, owner)
                _events.tryEmit(UiEvent.ShowSnackbar(R.string.camera_saved_ok))
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { _events.tryEmit(UiEvent.ShowSnackbar(R.string.snackbar_action_failed)) }
            finally { _uiState.update { it.copy(isSaving = false) } }
        }
    }

    override fun onCleared() {
        closed = true
        photos.discardCapture(savedState.get<String>("capturePath"))
    }

    fun toggleTorch() {
        _uiState.update { it.copy(torchEnabled = !it.torchEnabled) }
    }

    fun setZoomRatio(value: Float) {
        _uiState.update { it.copy(zoomRatio = value) }
    }

    fun onMaxZoomKnown(max: Float) {
        _uiState.update { it.copy(maxZoomRatio = max.coerceAtLeast(1f)) }
    }
}
