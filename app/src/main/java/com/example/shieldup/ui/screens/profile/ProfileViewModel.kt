package com.example.shieldup.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.domain.model.LoginState
import com.example.shieldup.domain.model.User
import com.example.shieldup.domain.repository.AuthRepository
import com.example.shieldup.domain.usecase.GetProfileUseCase
import com.example.shieldup.domain.usecase.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val getProfileUseCase: GetProfileUseCase,
    private val repo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = _state

    private val _profile = MutableStateFlow(User(""))
    val profile: StateFlow<User> = _profile

    fun loadProfile(uid: String) {

        viewModelScope.launch {

            try {

                _state.value = LoginState.Loading

                val user = getProfileUseCase(uid)

                _profile.value = user

                _state.value = LoginState.Success(null)

            } catch (e: Exception) {
                _state.value = LoginState.Error(e.message ?: "Error")
            }

        }
    }

    fun updateProfile(
        uid: String,
        phone: String,
        countryCode: String,
        childAge: Int,
        language: String
    ) {

        viewModelScope.launch {

            try {

                _state.value = LoginState.Loading

                updateProfileUseCase(
                    uid,
                    phone,
                    countryCode,
                    childAge,
                    language
                )

                _state.value = LoginState.Success(null)

            } catch (e: Exception) {
                _state.value = LoginState.Error(e.message ?: "Error")
            }

        }
    }

    fun logout() {
        repo.logout()
    }

}