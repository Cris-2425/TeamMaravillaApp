package com.example.teammaravillaapp.page.camera

import android.Manifest
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun CameraScreen(
    listId: String?,
    onBack: () -> Unit,
    onUiEvent: (UiEvent) -> Unit,
    vm: CameraViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by vm.uiState.collectAsState()

    LaunchedEffect(vm) { vm.events.collect { onUiEvent(it) } }

    val controller = remember { CameraXController(context) }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> vm.onPermissionResult(granted) }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(uiState.hasPermission, uiState.lensFacing, uiState.capturedUri) {
        if (uiState.hasPermission && uiState.capturedUri == null) {
            controller.bind(
                previewView = previewView,
                lifecycleOwner = lifecycleOwner,
                lensFacing = uiState.lensFacing,
                flashEnabled = uiState.flashEnabled,
                onError = vm::onCaptureFailed,
                onBound = { maxZoom ->
                    vm.onMaxZoomKnown(maxZoom)
                    vm.setZoomRatio(uiState.zoomRatio.coerceIn(1f, maxZoom.coerceAtLeast(1f)))
                }
            )
        }
    }

    LaunchedEffect(uiState.flashEnabled) { controller.updateFlash(uiState.flashEnabled) }
    LaunchedEffect(uiState.torchEnabled) { controller.setTorch(uiState.torchEnabled) }
    LaunchedEffect(uiState.zoomRatio) { controller.setZoomRatio(uiState.zoomRatio) }

    DisposableEffect(Unit) {
        onDispose { controller.unbind() }
    }

    CameraContent(
        uiState = uiState,
        onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
        onToggleLens = vm::toggleLens,
        onToggleFlash = vm::toggleFlash,
        onToggleTorch = vm::toggleTorch,
        onZoomChange = vm::setZoomRatio,
        onCapture = {
            vm.capture { file ->
                controller.takePicture(
                    ImageCapture.OutputFileOptions.Builder(file).build(),
                    onSuccess = { vm.onCaptured(file) },
                    onError = { vm.onCaptureFailed() }
                )
            }
        },
        onRetake = vm::retake,
        onSaveReceipt = { vm.saveReceipt(listId) },
        onBack = onBack,
        canSaveReceipt = true,
        previewContent = {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewCameraContent_NoPermission() {
    TeamMaravillaAppTheme {
        CameraContent(
            uiState = CameraUiState(hasPermission = false),
            onRequestPermission = {},
            onToggleLens = {},
            onToggleFlash = {},
            onToggleTorch = {},
            onZoomChange = {},
            onCapture = {},
            onRetake = {},
            onSaveReceipt = {},
            onBack = {},
            canSaveReceipt = false,
            previewContent = {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceVariant) {}
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewCameraContent_WithPermission_PreviewMode() {
    TeamMaravillaAppTheme {
        CameraContent(
            uiState = CameraUiState(hasPermission = true, flashEnabled = true),
            onRequestPermission = {},
            onToggleLens = {},
            onToggleFlash = {},
            onToggleTorch = {},
            onZoomChange = {},
            onCapture = {},
            onRetake = {},
            onSaveReceipt = {},
            onBack = {},
            canSaveReceipt = true,
            previewContent = {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.camera_preview_placeholder))
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewCameraContent_WithTorchZoom() {
    TeamMaravillaAppTheme {
        CameraContent(
            uiState = CameraUiState(
                hasPermission = true,
                torchEnabled = true,
                zoomRatio = 2.0f,
                maxZoomRatio = 6.0f
            ),
            onRequestPermission = {},
            onToggleLens = {},
            onToggleFlash = {},
            onToggleTorch = {},
            onZoomChange = {},
            onCapture = {},
            onRetake = {},
            onSaveReceipt = {},
            onBack = {},
            canSaveReceipt = true,
            previewContent = {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.camera_preview_placeholder))
                    }
                }
            }
        )
    }
}
