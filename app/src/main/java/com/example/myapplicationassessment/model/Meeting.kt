package com.example.myapplicationassessment.model

import kotlinx.serialization.Serializable

@Serializable
data class Meeting(
    val meetingID: String,
    val studentID: String,
    val teacherID: String,
    var requestedDateTime: String,
    var confirmedDateTime: String,
    var roomNumber: String,
    var buildingName: String,
    var approvalStatus: String = "PENDING"
) {
    fun saveToDatabase() {
        // Save logic
    }

    fun updateStatus(status: String, dateTime: String, room: String) {
        approvalStatus = status
        confirmedDateTime = dateTime
        roomNumber = room
    }
}
