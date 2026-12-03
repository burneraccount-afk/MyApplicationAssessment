package com.example.myapplicationassessment.model

data class AssessmentDeadline(
    val deadlineID: String,
    val moduleCode: String,
    val title: String,
    var dueDateTime: String
) {
    fun saveToDatabase() {
        // Save logic
    }

    fun updateDeadline(newDueDateTime: String) {
        dueDateTime = newDueDateTime
    }
}
