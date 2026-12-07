package com.example.teammaravillaapp.page.help

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.teammaravillaapp.BuildConfig
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.page.help.component.buildFeedbackEmailIntent
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun Help(
    onBack: () -> Unit,
    onUiEvent: (UiEvent) -> Unit
) {
    val context = LocalContext.current

    fun sendFeedbackEmail() {
        val intent = buildFeedbackEmailIntent(
            context = context,
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE
        )

        try {
            context.startActivity(
                Intent.createChooser(
                    intent,
                    context.getString(R.string.help_send_feedback_chooser)
                )
            )
        } catch (_: ActivityNotFoundException) {
            onUiEvent(UiEvent.ShowSnackbar(R.string.snackbar_email_no_app))
        } catch (_: SecurityException) {
            onUiEvent(UiEvent.ShowSnackbar(R.string.snackbar_action_failed))
        }
    }

    fun openManualPdf() {
        try {
            context.startActivity(
                Intent(context, HelpManualActivity::class.java)
            )
        } catch (e: Exception) {
            e.printStackTrace()
            onUiEvent(UiEvent.ShowSnackbar(R.string.snackbar_action_failed))
        }
    }

    HelpContent(
        versionName = BuildConfig.VERSION_NAME,
        onSendFeedback = ::sendFeedbackEmail,
        onOpenManual = ::openManualPdf,
        onBack = onBack
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewHelpScreen() {
    TeamMaravillaAppTheme {
        Help(onBack = {}, onUiEvent = {})
    }
}