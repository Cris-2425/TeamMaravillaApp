package com.example.teammaravillaapp.ui.events

import androidx.annotation.StringRes

/** Eventos de interfaz que no deben repetirse en cada recomposición. */
sealed interface UiEvent {

    data class ShowSnackbar(
        @param:StringRes val messageResId: Int,
        val formatArgs: Array<Any> = emptyArray()
    ) : UiEvent

    data class ShowSnackbarAction(
        @param:StringRes val messageResId: Int,
        @param:StringRes val actionResId: Int,
        val formatArgs: Array<Any> = emptyArray(),
        val withDismissAction: Boolean = true,
        val onAction: () -> Unit,
        val onDismiss: () -> Unit = {}
    ) : UiEvent
}