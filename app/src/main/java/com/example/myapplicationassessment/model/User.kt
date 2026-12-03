package com.example.myapplicationassessment.model

open class User(
    val userID: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val role: String,
    var darkModeEnabled: Boolean = false,
    var notificationsEnabled: Boolean = true
) {
    fun signIn(username: String, password: String): Boolean {
        return (username.equals(email, ignoreCase = true) || username.equals(userID, ignoreCase = true)) && password.isNotEmpty()
    }

    fun signOut() {
        // Sign out logic
    }

    fun toggleDarkMode() {
        darkModeEnabled = !darkModeEnabled
    }

    fun toggleNotifications() {
        notificationsEnabled = !notificationsEnabled
    }
}
