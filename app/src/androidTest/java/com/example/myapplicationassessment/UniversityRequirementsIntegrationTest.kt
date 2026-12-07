package com.example.myapplicationassessment

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplicationassessment.model.*
import com.example.myapplicationassessment.repository.UniversityRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Integration Tests executing on Android Device / Emulator.
 * Tests component interactions across Repository, SharedPreferences disk persistence,
 * Domain Models (Student/Teacher), and Notification Dispatching.
 */
@RunWith(AndroidJUnit4::class)
class UniversityRequirementsIntegrationTest {

    private lateinit var teacher: Teacher
    private lateinit var student: Student

    @Before
    fun setUp() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        UniversityRepository.initPersistence(appContext)

        teacher = UniversityRepository.loadedTeachers.first { it.userID == "t0199201" }
        student = UniversityRepository.loadedStudents.first { it.userID == "s0123456" }
    }

    /**
     * INTEGRATION TEST 1: Teacher Class Creation, Student Timetable Sync & Disk Persistence (FR-01, FR-02, FR-03)
     * 
     * Integrates:
     * Teacher Domain -> UniversityRepository (SnapshotStateList) -> SharedPreferences Disk Persistence -> Student Schedule View
     */
    @Test
    fun testEndToEndTeacherClassCreationAndStudentScheduleSync() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext

        // 1. Teacher creates a new class for COMP5001
        val newLecture = TutorialLecture(
            sessionID = "INT_TEST_S101",
            moduleCode = "COMP5001",
            title = "Advanced Mobile Architecture",
            type = "Lecture",
            startTime = "Monday, Dec 15, 2026 @ 10:00 AM",
            endTime = "Monday, Dec 15, 2026 @ 12:00 PM",
            roomNumber = "K204",
            buildingName = "Mellor Building",
            status = "SCHEDULED"
        )

        teacher.setTutorialLecture(newLecture)
        UniversityRepository.sampleSessions.add(0, newLecture)

        // 2. Persist updated timetable state to disk
        UniversityRepository.savePersistedData(appContext)

        // 3. Re-initialize persistence from disk to simulate app restart
        UniversityRepository.initPersistence(appContext)

        // 4. Student views their cached schedule
        val studentSchedule = student.loadCachedSchedule(UniversityRepository.sampleSessions)
        val targetSession = studentSchedule.find { it.sessionID == "INT_TEST_S101" }

        // Assertions verifying integration across components
        assertNotNull("Newly created class must be restored from disk persistence (FR-03)", targetSession)
        assertEquals("COMP5001", targetSession?.moduleCode)
        assertEquals("K204", targetSession?.roomNumber)
        assertEquals("Mellor Building", targetSession?.buildingName)

        // Verify Unified Chronological Aggregation (FR-01 & FR-02)
        val sortedStudentSchedule = student.viewLecturesTutorialsSoonestFirst(studentSchedule)
        assertTrue("Student timetable incorporates newly created class in sorted order (FR-01)", sortedStudentSchedule.contains(targetSession))
    }

    /**
     * INTEGRATION TEST 2: Multi-Role Meeting Workflow, Targeted Notification & Persistence (FR-03, FR-04)
     * 
     * Integrates:
     * Student Request -> Meeting Approval -> Targeted Notification Dispatch -> SharedPreferences -> RBAC Access
     */
    @Test
    fun testMultiRoleMeetingApprovalAndNotificationIntegration() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext

        // 1. Student requests a meeting with Teacher
        val newMeeting = student.requestMeeting(
            teacherID = teacher.userID,
            preferredDateTime = "Dec 18, 2026 @ 3:00 PM"
        )
        UniversityRepository.sampleMeetings.add(0, newMeeting)

        // 2. Teacher approves the meeting request
        val confirmedTimeStr = "Dec 18, 2026 @ 3:00 PM"
        val confirmedRoom = "Office 312"
        teacher.approveMeeting(newMeeting, confirmedTimeStr, confirmedRoom)

        // 3. Dispatch targeted notification alert to Student
        val nowMillis = System.currentTimeMillis()
        val studentNotification = Notification(
            notificationID = "INT_TEST_N1",
            recipientID = student.userID,
            message = "Meeting ACCEPTED: ${teacher.fullName} confirmed your meeting for $confirmedTimeStr in $confirmedRoom.",
            category = "MEETING",
            createdAt = "Just now",
            timestampMillis = nowMillis,
            isRead = false,
            isUrgentUnder24h = true
        )
        UniversityRepository.sampleNotifications.add(0, studentNotification)

        // 4. Save state to disk and re-initialize to test integration persistence
        UniversityRepository.savePersistedData(appContext)
        UniversityRepository.initPersistence(appContext)

        // 5. Verify Meeting status restored from disk (FR-03)
        val persistedMeeting = UniversityRepository.sampleMeetings.find { it.meetingID == newMeeting.meetingID }
        assertNotNull("Meeting record must be persisted to disk (FR-03)", persistedMeeting)
        assertEquals("APPROVED", persistedMeeting?.approvalStatus)
        assertEquals("Office 312", persistedMeeting?.roomNumber)

        // 6. Verify Role-Based Notification Filtering (FR-04)
        val studentAlerts = UniversityRepository.sampleNotifications.filter {
            it.recipientID == student.userID || it.recipientID == "ALL"
        }
        val targetAlert = studentAlerts.find { it.notificationID == "INT_TEST_N1" }
        assertNotNull("Targeted notification must be delivered to student alert feed (FR-04)", targetAlert)
        assertEquals(student.userID, targetAlert?.recipientID)
    }
}
