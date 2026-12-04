package com.example.myapplicationassessment.model

import kotlinx.serialization.Serializable

@Serializable
data class TeacherDto(
    val userID: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val department: String,
    val assignedModules: List<String>,
    val darkModeEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true
) {
    fun toDomain(): Teacher {
        return Teacher(
            userID = userID,
            fullName = fullName,
            email = email,
            passwordHash = passwordHash,
            darkModeEnabled = darkModeEnabled,
            notificationsEnabled = notificationsEnabled,
            department = department,
            assignedModules = assignedModules
        )
    }
}

@Serializable
data class StudentDto(
    val userID: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val courseCode: String,
    val overallAttendanceRate: Float,
    val darkModeEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true
) {
    fun toDomain(): Student {
        return Student(
            userID = userID,
            fullName = fullName,
            email = email,
            passwordHash = passwordHash,
            darkModeEnabled = darkModeEnabled,
            notificationsEnabled = notificationsEnabled,
            courseCode = courseCode,
            overallAttendanceRate = overallAttendanceRate
        )
    }
}

@Serializable
data class AdministratorDto(
    val userID: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val adminLevel: String,
    val darkModeEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true
) {
    fun toDomain(): Administrator {
        return Administrator(
            userID = userID,
            fullName = fullName,
            email = email,
            passwordHash = passwordHash,
            darkModeEnabled = darkModeEnabled,
            notificationsEnabled = notificationsEnabled,
            adminLevel = adminLevel
        )
    }
}

@Serializable
data class UsersSeedDataDto(
    val teachers: List<TeacherDto>,
    val students: List<StudentDto>,
    val administrators: List<AdministratorDto>
)
