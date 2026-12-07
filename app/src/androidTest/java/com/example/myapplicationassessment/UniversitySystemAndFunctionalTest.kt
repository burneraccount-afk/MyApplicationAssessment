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
 * Functional and System Test Suite for Staffordshire University Portal.
 * Verifies end-to-end system operations against Functional Requirements (FR-01 to FR-04).
 */
@RunWith(AndroidJUnit4::class)
class UniversitySystemAndFunctionalTest {

    @Before
    fun setUp() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        UniversityRepository.initPersistence(appContext)
    }

    /**
     * FUNCTIONAL TEST: User Authentication, Timetable Aggregation & Role-Based Meeting Request (FR-01, FR-04)
     * 
     * Verifies end-user functional requirements:
     * 1. User authentication and role-based dashboard access control (FR-04).
     * 2. Student timetable aggregation of course lectures (FR-01).
     * 3. Student meeting request creation with lecturer validation.
     */
    @Test
    fun testFunctionalStudentWorkflowAndRoleAccessControl() {
        // 1. Functional Authentication Verification (FR-04)
        val studentUser = UniversityRepository.authenticateUser("s0123456")
        assertNotNull("Student credentials 's0123456' must authenticate successfully", studentUser)
        assertTrue("Authenticated user must be an instance of Student", studentUser is Student)
        val student = studentUser as Student
        assertEquals("BSc Computer Science", student.courseCode)

        // 2. Functional Timetable Aggregation (FR-01)
        val studentSchedule = student.loadCachedSchedule(UniversityRepository.sampleSessions)
        assertTrue("Student schedule must contain course-relevant sessions", studentSchedule.isNotEmpty())
        
        val sortedSchedule = student.viewLecturesTutorialsSoonestFirst(studentSchedule)
        assertNotNull("Timetable aggregation must produce a sorted list", sortedSchedule)
        assertTrue("First session in aggregated timetable must have a valid module code", sortedSchedule.first().moduleCode.isNotBlank())

        // 3. Functional Meeting Request Submission (FR-04)
        val targetTeacher = UniversityRepository.loadedTeachers.first { it.userID == "t0199201" }
        val meetingRequest = student.requestMeeting(
            teacherID = targetTeacher.userID,
            preferredDateTime = "Friday, Dec 18 @ 2:00 PM"
        )
        UniversityRepository.sampleMeetings.add(0, meetingRequest)

        // Functional Assertions
        val pendingMeeting = UniversityRepository.sampleMeetings.find { it.meetingID == meetingRequest.meetingID }
        assertNotNull("Submitted meeting request must exist in central meeting repository", pendingMeeting)
        assertEquals("PENDING", pendingMeeting?.approvalStatus)
        assertEquals("t0199201", pendingMeeting?.teacherID)
    }

    /**
     * SYSTEM TEST: Complete Multi-User System Lifecycle, Live Sync & Central Disk Persistence (FR-02, FR-03)
     * 
     * Verifies system-wide integration across all components and storage subsystems:
     * 1. Teacher bulk schedules a 10-week recurring class series.
     * 2. System updates live central repository & dispatches automated cohort alerts (FR-02).
     * 3. System persists complete application state to SharedPreferences disk database (FR-03).
     * 4. System executes full cold-start lifecycle restart (re-loading disk database).
     * 5. Enrolled student retrieves and verifies all 10 persisted weekly sessions and system alerts.
     */
    @Test
    fun testSystemWideLifecycleBulkSchedulingAndDiskPersistence() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val teacher = UniversityRepository.loadedTeachers.first { it.userID == "t0199201" }
        val student = UniversityRepository.loadedStudents.first { it.userID == "s0123456" }

        val initialSessionCount = UniversityRepository.sampleSessions.size
        val bulkWeeks = 10
        val baseMillis = System.currentTimeMillis()
        val sdfDate = java.text.SimpleDateFormat("EEE, MMM d, yyyy", java.util.Locale.getDefault())

        // 1. System Action: Teacher bulk schedules 10 weekly sessions for COMP5001
        for (w in 0 until bulkWeeks) {
            val weekMillis = baseMillis + (w * 7 * 24 * 60 * 60 * 1000L)
            val weekDateStr = sdfDate.format(java.util.Date(weekMillis))
            val startTimeStr = "$weekDateStr @ 10:00 AM"
            val endTimeStr = "$weekDateStr @ 12:00 PM"

            val recurringSession = TutorialLecture(
                sessionID = "SYS_TEST_S_$w",
                moduleCode = "COMP5001",
                title = "Advanced Software Architecture (Wk ${w + 1})",
                type = "Lecture",
                startTime = startTimeStr,
                endTime = endTimeStr,
                roomNumber = "K204",
                buildingName = "Mellor Building",
                status = "SCHEDULED"
            )
            teacher.setTutorialLecture(recurringSession)
            UniversityRepository.sampleSessions.add(0, recurringSession)
        }

        // Verify Live Schedule Synchronization (FR-02)
        assertEquals("Central repository must contain all 10 generated weekly sessions", initialSessionCount + bulkWeeks, UniversityRepository.sampleSessions.size)

        // 2. System Action: Dispatch automated cohort system alert (FR-02)
        val nowMillis = System.currentTimeMillis()
        val formattedDateStr = sdfDate.format(java.util.Date(nowMillis))
        val systemAlert = Notification(
            notificationID = "SYS_TEST_N1",
            recipientID = "COMP5001",
            message = "New Lecture Series Scheduled: [COMP5001] Advanced Software Architecture (10-Week Series)",
            category = "LECTURE",
            createdAt = formattedDateStr,
            timestampMillis = nowMillis,
            isRead = false,
            isUrgentUnder24h = true
        )
        UniversityRepository.sampleNotifications.add(0, systemAlert)

        // 3. System Action: Persist entire system database to local SharedPreferences disk (FR-03)
        UniversityRepository.savePersistedData(appContext)

        // 4. System Action: Execute System Cold-Start Lifecycle Restart
        UniversityRepository.sampleSessions.clear()
        UniversityRepository.sampleNotifications.clear()
        assertEquals("Memory lists must be empty before reloading from disk", 0, UniversityRepository.sampleSessions.size)

        // Reload database from disk (FR-03)
        UniversityRepository.initPersistence(appContext)

        // 5. System Verification: Enrolled student verifies persisted data after restart
        val restoredSchedule = student.loadCachedSchedule(UniversityRepository.sampleSessions)
        val comp5001Sessions = restoredSchedule.filter { it.moduleCode == "COMP5001" && it.sessionID.startsWith("SYS_TEST_S_") }
        assertEquals("System must restore all 10 bulk-scheduled sessions from disk (FR-03)", bulkWeeks, comp5001Sessions.size)

        val restoredAlerts = UniversityRepository.sampleNotifications.filter { it.recipientID == "COMP5001" || it.recipientID == student.userID }
        val targetSystemAlert = restoredAlerts.find { it.notificationID == "SYS_TEST_N1" }
        assertNotNull("System must restore dispatched cohort notification from disk (FR-03)", targetSystemAlert)
    }
}
