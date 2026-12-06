package com.example.myapplicationassessment.model

import kotlinx.serialization.Serializable

@Serializable
data class TutorialLecture(
    val sessionID: String,
    val moduleCode: String,
    val title: String,
    val type: String,
    var startTime: String,
    var endTime: String,
    var roomNumber: String,
    var buildingName: String,
    var status: String = "SCHEDULED"
) {
    fun getChronologicalScore(): Long {
        val raw = startTime.lowercase().trim()

        // 1. Determine Date Rank
        val dateRank = when {
            raw.contains("today") -> 0
            raw.contains("tomorrow") -> 1
            raw.contains("dec 4") -> 2
            raw.contains("dec 5") -> 3
            raw.contains("dec 6") -> 4
            raw.contains("dec 8") || raw.contains("mon, dec 8") -> 5
            raw.contains("dec 9") || raw.contains("tue, dec 9") -> 6
            raw.contains("dec 10") || raw.contains("wed, dec 10") -> 7
            raw.contains("dec 11") || raw.contains("thu, dec 11") -> 8
            raw.contains("dec 12") || raw.contains("fri, dec 12") -> 9
            else -> {
                val dayMatch = Regex("""\b(\d{1,2})\b""").find(raw)
                val dayNum = dayMatch?.groupValues?.get(1)?.toIntOrNull() ?: 15
                10 + dayNum
            }
        }

        // 2. Determine Time of Day (Minutes from midnight)
        val isPm = raw.contains("pm")
        val timeMatch = Regex("""(\d{1,2}):(\d{2})""").find(raw)
        var minutes = 12 * 60

        if (timeMatch != null) {
            var hour = timeMatch.groupValues[1].toIntOrNull() ?: 12
            val min = timeMatch.groupValues[2].toIntOrNull() ?: 0

            if (isPm && hour < 12) {
                hour += 12
            } else if (!isPm && hour == 12) {
                hour = 0
            }
            minutes = hour * 60 + min
        }

        return (dateRank.toLong() * 10000L) + minutes.toLong()
    }

    fun saveToDatabase() {
        // Save logic
    }

    fun updateSchedule(dateTime: String, room: String) {
        startTime = dateTime
        roomNumber = room
        status = "RESCHEDULED"
    }

    fun cancelSession() {
        status = "CANCELLED"
    }
}
