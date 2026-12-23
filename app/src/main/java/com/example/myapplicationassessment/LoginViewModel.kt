package com.example.myapplicationassessment

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.myapplicationassessment.repository.UniversityRepository

class LoginViewModel : ViewModel() {
    private val _uiState = mutableStateOf(LoginUiState())
    val uiState: State<LoginUiState> = _uiState

    fun onUsernameChange(newValue: String) {
        _uiState.value = _uiState.value.copy(
            username = newValue,
            usernameError = null,
            errorMessage = null
        )
    }

    fun onPasswordChange(newValue: String) {
        _uiState.value = _uiState.value.copy(
            password = newValue,
            errorMessage = null
        )
    }

    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            isPasswordVisible = !_uiState.value.isPasswordVisible
        )
    }

    fun onLoginClick(onSuccess: (String) -> Unit) {
        val username = _uiState.value.username.trim()
        val password = _uiState.value.password

        if (username.isEmpty() || password.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                usernameError = "Username must be correctly formatted",
                errorMessage = "Invalid credentials. Please check your university username and password and try again."
            )
            return
        }

        val targetUser = UniversityRepository.findUserByIdOrEmail(username)
        if (targetUser != null && (!targetUser.isActivated && targetUser.passwordHash.isBlank())) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Account '${targetUser.userID}' is not activated yet. Please click 'Activate Account' below to set your password."
            )
            return
        }

        val authenticatedUser = UniversityRepository.authenticateUser(username, password)
        if (authenticatedUser != null) {
            onSuccess(authenticatedUser.role)
        } else {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Invalid credentials. Please check your university username and password and try again."
            )
        }
    }
}
