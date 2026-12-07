package com.example.teammaravillaapp.page.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.model.ProfileOption
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun Profile(
    onBack: () -> Unit,
    onNavigate: (ProfileOption) -> Unit,
    onUiEvent: (UiEvent) -> Unit,
    username: String? = null,
    isLoggedIn: Boolean = false,
    vm: ProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val photoUriString by vm.photoUri.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.events.collect { onUiEvent(it) }
    }

    var showMenu by remember { mutableStateOf(false) }

    val pickers = rememberProfileImagePickers(
        context = context,
        onCropped = { uriString -> vm.savePhoto(uriString) },
        onCropError = vm::onCropError
    )

    ProfileContent(
        username = username,
        isLoggedIn = isLoggedIn,
        photoUriString = photoUriString,
        showPhotoMenu = showMenu,
        onShowPhotoMenuChange = { showMenu = it },
        onPickNewPhoto = {
            showMenu = false
            vm.beginPhotoPick { pickers.pickImage() }
        },
        onRemovePhoto = {
            showMenu = false
            vm.clearPhoto()
        },
        onLogout = vm::logout,
        onNavigate = onNavigate,
        onBack = onBack
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewProfile_LoggedOut_NoPhoto() {
    TeamMaravillaAppTheme {
        ProfileContent(
            username = null,
            isLoggedIn = false,
            photoUriString = null,
            showPhotoMenu = false,
            onShowPhotoMenuChange = {},
            onPickNewPhoto = {},
            onRemovePhoto = {},
            onLogout = {},
            onNavigate = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProfile_LoggedIn_WithPhotoMenuOpen() {
    TeamMaravillaAppTheme {
        ProfileContent(
            username = "Cristian",
            isLoggedIn = true,
            photoUriString = "content://fake/profile.jpg",
            showPhotoMenu = true,
            onShowPhotoMenuChange = {},
            onPickNewPhoto = {},
            onRemovePhoto = {},
            onLogout = {},
            onNavigate = {},
            onBack = {}
        )
    }
}