package com.example.myapplicationassessment.model

class Teacher(
    userID: String,
    fullName: String,
    email: String,
    passwordHash: String,
    darkModeEnabled: Boolean = false,
    notificationsEnabled: Boolean = true,
    val department: String,
    val assignedModules: List<String>
) : User(
    userID = userID,
    fullName = fullName,
    email = email,
    passwordHash = passwordHash,
    role = "TEACHER",
    darkModeEnabled = darkModeEnabled,
    notificationsEnabled = notificationsEnabled
) {
    fun viewLecturesTutorialsSoonestFirst(allSessions: List<TutorialLecture>): List<TutorialLecture> {
        return allSessions.sortedBy { it.getChronologicalScore() }
    }

    fun setTutorialLecture(session: TutorialLecture) {
        session.saveToDatabase()
    }

    fun editTutorialLecture(session: TutorialLecture, dateTime: String, room: String) {
        session.updateSchedule(dateTime, room)
    }

    fun cancelTutorialLecture(session: TutorialLecture) {
        session.cancelSession()
    }

    fun setAssessmentDeadline(deadline: AssessmentDeadline) {
        deadline.saveToDatabase()
    }

    fun approveMeeting(meeting: Meeting, dateTime: String, room: String) {
        meeting.updateStatus("APPROVED", dateTime, room)
    }

    fun declineMeeting(meeting: Meeting) {
        meeting.updateStatus("DECLINED", meeting.requestedDateTime, meeting.roomNumber)
    }

    fun viewModuleAttendance(moduleCode: String, records: List<AttendanceRecord>): List<AttendanceRecord> {
        return records.filter { it.moduleCode == moduleCode }
    }

    fun generateYearlyAverageReport(moduleCode: String, records: List<AttendanceRecord>): Float {
        val moduleRecords = viewModuleAttendance(moduleCode, records)
        if (moduleRecords.isEmpty()) return 100f
        val attended = moduleRecords.count { it.isPresent }
        return (attended.toFloat() / moduleRecords.size.toFloat()) * 100f
    }
}
