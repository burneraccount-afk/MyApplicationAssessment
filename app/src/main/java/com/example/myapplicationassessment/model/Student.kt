package com.example.myapplicationassessment.model

class Student(
    userID: String,
    fullName: String,
    email: String,
    passwordHash: String,
    darkModeEnabled: Boolean = false,
    notificationsEnabled: Boolean = true,
    val courseCode: String,
    var overallAttendanceRate: Float
) : User(
    userID = userID,
    fullName = fullName,
    email = email,
    passwordHash = passwordHash,
    role = "STUDENT",
    darkModeEnabled = darkModeEnabled,
    notificationsEnabled = notificationsEnabled
) {
    fun viewLecturesTutorialsSoonestFirst(allSessions: List<TutorialLecture>): List<TutorialLecture> {
        return allSessions.sortedBy { it.getChronologicalScore() }
    }

    fun loadCachedSchedule(allSessions: List<TutorialLecture>): List<TutorialLecture> {
        return allSessions.filter { !it.status.equals("CANCELLED", ignoreCase = true) && !it.isPastSession() }
    }

    fun viewAttendanceHistory(records: List<AttendanceRecord>): List<AttendanceRecord> {
        return records.filter { it.studentID == userID }
    }

    fun requestMeeting(teacherID: String, preferredDateTime: String): Meeting {
        return Meeting(
            meetingID = "M_${System.currentTimeMillis()}",
            studentID = userID,
            teacherID = teacherID,
            requestedDateTime = preferredDateTime,
            confirmedDateTime = preferredDateTime,
            roomNumber = "Office 312",
            buildingName = "Mellor Building",
            approvalStatus = "PENDING"
        )
    }
}
