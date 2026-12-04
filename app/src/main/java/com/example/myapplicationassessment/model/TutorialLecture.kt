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
