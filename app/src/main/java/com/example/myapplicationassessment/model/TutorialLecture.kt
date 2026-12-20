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
        val raw = startTime.trim()

        // Extract Date Part and Time Part
        val parts = raw.split("@")
        val datePart = parts[0].trim().lowercase()
        val timePart = if (parts.size > 1) parts[1].trim() else ""

        var year = 2026
        var month = 12
        var day = 6

        val cal = java.util.Calendar.getInstance()

        when {
            datePart.contains("today") -> {
                year = cal.get(java.util.Calendar.YEAR)
                month = cal.get(java.util.Calendar.MONTH) + 1
                day = cal.get(java.util.Calendar.DAY_OF_MONTH)
            }
            datePart.contains("tomorrow") -> {
                cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
                year = cal.get(java.util.Calendar.YEAR)
                month = cal.get(java.util.Calendar.MONTH) + 1
                day = cal.get(java.util.Calendar.DAY_OF_MONTH)
            }
            else -> {
                // Parse Month
                when {
                    datePart.contains("jan") -> month = 1
                    datePart.contains("feb") -> month = 2
                    datePart.contains("mar") -> month = 3
                    datePart.contains("apr") -> month = 4
                    datePart.contains("may") -> month = 5
                    datePart.contains("jun") -> month = 6
                    datePart.contains("jul") -> month = 7
                    datePart.contains("aug") -> month = 8
                    datePart.contains("sep") -> month = 9
                    datePart.contains("oct") -> month = 10
                    datePart.contains("nov") -> month = 11
                    datePart.contains("dec") -> month = 12
                }

                // Parse Day Number
                val dayMatch = Regex("""\b(\d{1,2})\b""").find(datePart)
                if (dayMatch != null) {
                    day = dayMatch.groupValues[1].toIntOrNull() ?: day
                }

                // Parse Year
                val yearMatch = Regex("""\b(202\d)\b""").find(datePart)
                if (yearMatch != null) {
                    year = yearMatch.groupValues[1].toIntOrNull() ?: year
                } else {
                    val currentMonth = cal.get(java.util.Calendar.MONTH) + 1
                    if (month < currentMonth && currentMonth == 12) {
                        year = cal.get(java.util.Calendar.YEAR) + 1
                    } else {
                        year = cal.get(java.util.Calendar.YEAR)
                    }
                }
            }
        }

        // Parse Time of Day (Minutes from midnight)
        val isPm = timePart.lowercase().contains("pm")
        val timeMatch = Regex("""(\d{1,2}):(\d{2})""").find(timePart)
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

        val dayScore = (year * 365) + (month * 31) + day
        return (dayScore.toLong() * 10000L) + minutes.toLong()
    }

    fun isPastSession(): Boolean {
        val cal = java.util.Calendar.getInstance()
        val curYear = cal.get(java.util.Calendar.YEAR)
        val curMonth = cal.get(java.util.Calendar.MONTH) + 1
        val curDay = cal.get(java.util.Calendar.DAY_OF_MONTH)
        val todayScore = (curYear * 365) + (curMonth * 31) + curDay

        val score = getChronologicalScore()
        val sessionDayScore = (score / 10000L).toInt()

        return sessionDayScore < todayScore
    }

    fun getDynamicStartTime(): String {
        val raw = startTime.trim()
        if (!raw.contains("@")) return raw

        val parts = raw.split("@")
        val datePart = parts[0].trim()
        val timePart = parts[1].trim()

        val cal = java.util.Calendar.getInstance()
        val curYear = cal.get(java.util.Calendar.YEAR)
        val curMonth = cal.get(java.util.Calendar.MONTH) + 1
        val curDay = cal.get(java.util.Calendar.DAY_OF_MONTH)
        val todayScore = (curYear * 365) + (curMonth * 31) + curDay

        val score = getChronologicalScore()
        val sessionDayScore = (score / 10000L).toInt()

        val dayDiff = sessionDayScore - todayScore

        val dynamicDateLabel = when (dayDiff) {
            0 -> "Today"
            1 -> "Tomorrow"
            else -> datePart
        }

        return "$dynamicDateLabel @ $timePart"
    }

    fun getDynamicEndTime(): String {
        val raw = endTime.trim()
        if (!raw.contains("@")) return raw

        val parts = raw.split("@")
        val datePart = parts[0].trim()
        val timePart = parts[1].trim()

        val cal = java.util.Calendar.getInstance()
        val curYear = cal.get(java.util.Calendar.YEAR)
        val curMonth = cal.get(java.util.Calendar.MONTH) + 1
        val curDay = cal.get(java.util.Calendar.DAY_OF_MONTH)
        val todayScore = (curYear * 365) + (curMonth * 31) + curDay

        val score = getChronologicalScore()
        val sessionDayScore = (score / 10000L).toInt()

        val dayDiff = sessionDayScore - todayScore

        val dynamicDateLabel = when (dayDiff) {
            0 -> "Today"
            1 -> "Tomorrow"
            else -> datePart
        }

        return "$dynamicDateLabel @ $timePart"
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
