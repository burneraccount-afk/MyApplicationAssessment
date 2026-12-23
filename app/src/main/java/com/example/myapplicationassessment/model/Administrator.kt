package com.example.myapplicationassessment.model

import android.content.Context
import com.example.myapplicationassessment.repository.UniversityRepository

class Administrator(
    userID: String,
    fullName: String,
    email: String,
    passwordHash: String,
    darkModeEnabled: Boolean = false,
    notificationsEnabled: Boolean = true,
    val adminLevel: String
) : User(
    userID = userID,
    fullName = fullName,
    email = email,
    passwordHash = passwordHash,
    role = "ADMINISTRATOR",
    darkModeEnabled = darkModeEnabled,
    notificationsEnabled = notificationsEnabled
) {
    fun addUser(user: User, context: Context? = null) {
        UniversityRepository.registerNewUser(user, context)
    }

    fun removeInactiveUser(userID: String, context: Context? = null) {
        UniversityRepository.removeUser(userID, context)
    }

    fun viewUserActivityLogs(dept: String, cohort: String, dateRange: String): List<String> {
        return listOf("Log entry for $dept / $cohort ($dateRange)")
    }

    fun logUnauthorizedAttempt(adminID: String, reason: String) {
        // Log unauthorized attempt
    }

    fun deploySystemUpdate(version: String, context: Context? = null) {
        UniversityRepository.deploySystemUpdate(version, fullName, context)
    }
}
