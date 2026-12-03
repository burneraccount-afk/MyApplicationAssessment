package com.example.myapplicationassessment.model

data class AttendanceRecord(
    val recordID: String,
    val studentID: String,
    val sessionID: String,
    val moduleCode: String,
    val sessionDate: String,
    var isPresent: Boolean
) {
    companion object {
        fun calculateStudentPercentage(studentID: String, records: List<AttendanceRecord>): Float {
            val studentRecords = records.filter { it.studentID == studentID }
            if (studentRecords.isEmpty()) return 100f
            val attended = studentRecords.count { it.isPresent }
            return (attended.toFloat() / studentRecords.size.toFloat()) * 100f
        }
    }

    fun flagLowAttendance(thresholdPercent: Float = 75f): Boolean {
        return !isPresent // Flagged if absent or rate below threshold
    }
}
