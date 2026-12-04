package com.example.myapplicationassessment.model

import kotlinx.serialization.Serializable

@Serializable
data class Notification(
    val notificationID: String,
    val recipientID: String,
    val message: String,
    val category: String,
    val createdAt: String,
    var isRead: Boolean = false,
    var isUrgentUnder24h: Boolean = false
) {
    fun dispatchLiveAlert() {
        // Dispatch alert logic
    }

    fun queueForOfflineDevice() {
        // Queue logic
    }

    fun markAsRead() {
        isRead = true
    }
}
