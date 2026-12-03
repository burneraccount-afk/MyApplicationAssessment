package com.example.myapplicationassessment

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val usernameError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
) {
    val email: String
        get() = username

    val hasError: Boolean
        get() = errorMessage != null || usernameError != null
}
