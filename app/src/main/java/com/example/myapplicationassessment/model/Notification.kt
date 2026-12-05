package com.example.myapplicationassessment.model

import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class Notification(
    val notificationID: String,
    val recipientID: String,
    val message: String,
    val category: String,
    val createdAt: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    var isRead: Boolean = false,
    var isUrgentUnder24h: Boolean = false
) {
    fun getFormattedTime(): String {
        val diffMillis = System.currentTimeMillis() - timestampMillis
        val twoMinutesMillis = 2 * 60 * 1000L
        return if (diffMillis >= 0 && diffMillis < twoMinutesMillis) {
            "Just now"
        } else {
            if (createdAt.equals("Just now", ignoreCase = true) || createdAt.isBlank()) {
                val sdf = SimpleDateFormat("MMM d, yyyy @ h:mm a", Locale.getDefault())
                sdf.format(Date(timestampMillis))
            } else {
                createdAt
            }
        }
    }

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
