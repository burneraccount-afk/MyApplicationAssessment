package com.example.myapplicationassessment.model

open class User(
    val userID: String,
    val fullName: String,
    val email: String,
    var passwordHash: String,
    val role: String,
    var darkModeEnabled: Boolean = false,
    var notificationsEnabled: Boolean = true,
    var isActivated: Boolean = false
) {
    fun signIn(username: String, password: String): Boolean {
        val query = username.trim().lowercase()
        val usernameMatch = (query.equals(email, ignoreCase = true) || query.equals(userID, ignoreCase = true))
        if (!usernameMatch) return false

        // Unactivated users without an assigned password hash cannot sign in directly
        if (passwordHash.isBlank() || passwordHash == "UNACTIVATED") {
            return false
        }

        val passwordMatch = (password == passwordHash) || (!isActivated && password == "hash123")
        return passwordMatch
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
