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
    val notificationsEnabled: Boolean = true,
    val isActivated: Boolean = false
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
        ).apply { isActivated = this@TeacherDto.isActivated }
    }

    companion object {
        fun fromDomain(teacher: Teacher): TeacherDto {
            return TeacherDto(
                userID = teacher.userID,
                fullName = teacher.fullName,
                email = teacher.email,
                passwordHash = teacher.passwordHash,
                department = teacher.department,
                assignedModules = teacher.assignedModules,
                darkModeEnabled = teacher.darkModeEnabled,
                notificationsEnabled = teacher.notificationsEnabled,
                isActivated = teacher.isActivated
            )
        }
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
    val notificationsEnabled: Boolean = true,
    val isActivated: Boolean = false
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
        ).apply { isActivated = this@StudentDto.isActivated }
    }

    companion object {
        fun fromDomain(student: Student): StudentDto {
            return StudentDto(
                userID = student.userID,
                fullName = student.fullName,
                email = student.email,
                passwordHash = student.passwordHash,
                courseCode = student.courseCode,
                overallAttendanceRate = student.overallAttendanceRate,
                darkModeEnabled = student.darkModeEnabled,
                notificationsEnabled = student.notificationsEnabled,
                isActivated = student.isActivated
            )
        }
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
    val notificationsEnabled: Boolean = true,
    val isActivated: Boolean = false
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
        ).apply { isActivated = this@AdministratorDto.isActivated }
    }

    companion object {
        fun fromDomain(admin: Administrator): AdministratorDto {
            return AdministratorDto(
                userID = admin.userID,
                fullName = admin.fullName,
                email = admin.email,
                passwordHash = admin.passwordHash,
                adminLevel = admin.adminLevel,
                darkModeEnabled = admin.darkModeEnabled,
                notificationsEnabled = admin.notificationsEnabled,
                isActivated = admin.isActivated
            )
        }
    }
}

@Serializable
data class UsersSeedDataDto(
    val teachers: List<TeacherDto>,
    val students: List<StudentDto>,
    val administrators: List<AdministratorDto>
)
