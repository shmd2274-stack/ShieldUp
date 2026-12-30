// SplashViewModel.kt
package com.example.shieldup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.domain.usecase.CheckUserStatusUseCase
import com.example.shieldup.domain.usecase.GetOtpVerifiedUseCase
import com.example.shieldup.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getOtpVerifiedUseCase: GetOtpVerifiedUseCase,
    private val checkUserStatusUseCase: CheckUserStatusUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Loading)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        checkUserStatus()
    }

    private fun checkUserStatus() {
        viewModelScope.launch {
            // تأخير لعرض الأنيميشن
            delay(1800)

            val isLoggedIn = checkUserStatusUseCase()
            val isOtpVerified = if (isLoggedIn) getOtpVerifiedUseCase() else false

            val route = if (isLoggedIn && isOtpVerified) {
                Screen.Home.route
            } else {
                Screen.Welcome.route
            }

            _state.value = SplashState.NavigateTo(route)
        }
    }
}

sealed class SplashState {
    object Loading : SplashState()
    data class NavigateTo(val route: String) : SplashState()
}