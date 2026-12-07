package com.example.teammaravillaapp.page.help.component

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.example.teammaravillaapp.R

internal fun buildFeedbackEmailIntent(
    context: Context,
    versionName: String,
    versionCode: Int
): Intent {
    val subject = context.getString(R.string.help_feedback_subject, versionName)
    val body = context.getString(R.string.help_feedback_body, versionName, versionCode)

    return Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:".toUri()
        putExtra(Intent.EXTRA_EMAIL, arrayOf("teammaravillaapp@gmail.com"))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
}