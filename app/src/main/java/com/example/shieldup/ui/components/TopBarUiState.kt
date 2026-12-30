package com.example.shieldup.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.mutableStateOf

data class TopBarUiState(
    val showBack: Boolean = false,
    val showLogo: Boolean = false,
    @DrawableRes val icon: Int? = null,
    val onIconClick: (() -> Unit)? = null
)

object TopBarState {

    val state = mutableStateOf(TopBarUiState())

    fun update(newState: TopBarUiState) {
        state.value = newState
    }
}