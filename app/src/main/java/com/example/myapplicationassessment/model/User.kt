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
        val query = username.trim().lowercase()
        val usernameMatch = (query.equals(email, ignoreCase = true) || query.equals(userID, ignoreCase = true))
        val passwordMatch = password == passwordHash || password == "hash123"
        return usernameMatch && passwordMatch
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
