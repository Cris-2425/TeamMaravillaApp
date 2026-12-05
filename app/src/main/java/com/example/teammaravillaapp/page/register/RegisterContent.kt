package com.example.teammaravillaapp.page.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.ForestBrand
import com.example.teammaravillaapp.component.ForestScene
import com.example.teammaravillaapp.component.GeneralBackground
import com.example.teammaravillaapp.component.SectionCard
import com.example.teammaravillaapp.component.resource

@Composable
fun RegisterContent(
    uiState: RegisterUiState,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onRegister: () -> Unit,
    onBackToLogin: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    GeneralBackground(bgRes = ForestScene.AUTH.resource()) {
        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ForestBrand(Modifier.widthIn(max = 440.dp))
            Row(Modifier.widthIn(max = 480.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.register_title), style = MaterialTheme.typography.headlineMedium)
                    Text(stringResource(R.string.forest_tagline), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground)
                }
                Image(painterResource(R.drawable.cupito_default), null, Modifier.size(96.dp))
            }
            SectionCard(Modifier.widthIn(max = 480.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(stringResource(R.string.register_subtitle), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant),
                        value = uiState.username, onValueChange = onUsernameChange,
                        label = { Text(stringResource(R.string.register_username)) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !uiState.isLoading,
                        shape = MaterialTheme.shapes.medium,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                OutlinedTextField(
                        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant),
                    value = uiState.email, onValueChange = onEmailChange,
                    label = { Text(stringResource(R.string.register_email)) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !uiState.isLoading,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                )
                    OutlinedTextField(
                        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant),
                        value = uiState.password, onValueChange = onPasswordChange,
                        label = { Text(stringResource(R.string.register_password)) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !uiState.isLoading,
                        shape = MaterialTheme.shapes.medium,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }, enabled = !uiState.isLoading) {
                            Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                stringResource(if (passwordVisible) R.string.forest_password_hide else R.string.forest_password_show))
                        } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (uiState.isRegisterEnabled) { focus.clearFocus(); onRegister() } })
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(uiState.rememberMe, onRememberMeChange, enabled = !uiState.isLoading)
                        Text(stringResource(R.string.login_remember_me), style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(onClick = { focus.clearFocus(); onRegister() }, enabled = uiState.isRegisterEnabled,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(16.dp)) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(stringResource(if (uiState.isLoading) R.string.common_loading else R.string.register_button))
                    }
                    TextButton(onClick = onBackToLogin, enabled = !uiState.isLoading, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.register_back_to_login))
                    }
                }
            }
        }
    }
}
