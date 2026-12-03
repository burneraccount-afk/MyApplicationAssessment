package com.example.myapplicationassessment

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.State

class LoginViewModel : ViewModel() {
    private val _uiState = mutableStateOf(LoginUiState())
    val uiState: State<LoginUiState> = _uiState

    fun onEmailChange(newValue: String) {
        _uiState.value = _uiState.value.copy(email = newValue)
    }

    fun onPasswordChange(newValue: String) {
        _uiState.value = _uiState.value.copy(password = newValue)
    }

    fun onLoginClick(onSuccess: (String) -> Unit) {
        // Mock logic: If email contains "staff", they are a teacher
        val role = if (_uiState.value.email.contains("staff")) "TEACHER" else "STUDENT"
        onSuccess(role)
    }
}