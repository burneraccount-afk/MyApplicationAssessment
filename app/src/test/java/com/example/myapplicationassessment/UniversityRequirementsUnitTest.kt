package com.example.myapplicationassessment

import com.example.myapplicationassessment.model.*
import com.example.myapplicationassessment.repository.UniversityRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UniversityRequirementsUnitTest {

    private lateinit var teacher: Teacher
    private lateinit var student: Student
    private lateinit var admin: Administrator

    @Before
    fun setUp() {
        // Initialize domain objects for testing
        teacher = Teacher(
            userID = "t0199201",
            fullName = "Dr. Alex Smith",
            email = "staff@staffs.ac.uk",
            passwordHash = "hash123",
            darkModeEnabled = false,
            notificationsEnabled = true,
            department = "Computing & Digital Technologies",
            assignedModules = listOf("COMP5001", "COMP5002")
        )

        student = Student(
            userID = "s0123456",
            fullName = "Alex Morgan",
            email = "s0123456@staffs.ac.uk",
            passwordHash = "hash123",
            darkModeEnabled = false,
            notificationsEnabled = true,
            courseCode = "BSc Computer Science",
            overallAttendanceRate = 88.0f
        )

        admin = Administrator(
            userID = "a0100001",
            fullName = "Chief Administrator",
            email = "admin@staffs.ac.uk",
            passwordHash = "hash123",
            darkModeEnabled = false,
            notificationsEnabled = true,
            adminLevel = "SuperAdmin"
        )
    }

    /**
     * TEST 1: Verifies Unified Schedule Aggregation (FR-01) & Live Schedule Synchronization (FR-02)
     * 
     * Tests that:
     * 1. Lectures can be rescheduled and their status updates dynamically (FR-02).
     * 2. Timetables consolidate and sort sessions in strict chronological order (FR-01).
     */
    @Test
    fun testScheduleSynchronizationAndChronologicalAggregation() {
        // 1. Create initial lecture session
        val lecture = TutorialLecture(
            sessionID = "S101",
            moduleCode = "COMP5001",
            title = "Mobile App Architecture",
            type = "Lecture",
            startTime = "Today @ 10:00 AM",
            endTime = "Today @ 12:00 PM",
            roomNumber = "K204",
            buildingName = "Mellor Building",
            status = "SCHEDULED"
        )

        // 2. Perform Live Schedule Synchronization (Reschedule session via Teacher domain)
        teacher.editTutorialLecture(
            session = lecture,
            dateTime = "Tomorrow @ 2:00 PM",
            room = "S102"
        )

        // Assert Live Synchronization updates (FR-02)
        assertEquals("Tomorrow @ 2:00 PM", lecture.startTime)
        assertEquals("S102", lecture.roomNumber)
        assertEquals("RESCHEDULED", lecture.status)

        // 3. Test Unified Schedule Aggregation Chronological Sorting (FR-01)
        val laterLecture = TutorialLecture(
            sessionID = "S102",
            moduleCode = "COMP5002",
            title = "Software Principles",
            type = "Tutorial",
            startTime = "Friday, Dec 25 @ 9:00 AM",
            endTime = "Friday, Dec 25 @ 11:00 AM",
            roomNumber = "Tech Lab 4",
            buildingName = "Beacon Building",
            status = "SCHEDULED"
        )

        val unorganizedList = listOf(laterLecture, lecture)
        val sortedList = student.viewLecturesTutorialsSoonestFirst(unorganizedList)

        // Assert that the soonest session (Tomorrow) appears before the later session (Dec 12)
        assertEquals("S101", sortedList[0].sessionID)
        assertEquals("S102", sortedList[1].sessionID)
    }

    /**
     * TEST 2: Verifies Centralised Database Integration (FR-03) & Role-Based Access Control (FR-04)
     * 
     * Tests that:
     * 1. Centralized repository authenticates valid user accounts and rejects unregistered users (FR-03).
     * 2. Lecturers can only access module attendance and reports for their assigned modules (FR-04).
     */
    @Test
    fun testCentralizedDatabaseAuthAndRoleBasedAccessControl() {
        // 1. Centralized Database Credential Authentication (FR-03)
        val validStaffAuth = UniversityRepository.authenticateUser("staff@staffs.ac.uk")
        assertNotNull("Valid registered staff should be authenticated from central database", validStaffAuth)
        assertEquals("TEACHER", validStaffAuth?.role)

        val validStudentAuth = UniversityRepository.authenticateUser("s0123456")
        assertNotNull("Valid registered student should be authenticated from central database", validStudentAuth)
        assertEquals("STUDENT", validStudentAuth?.role)

        val invalidAuth = UniversityRepository.authenticateUser("unregistered_user@staffs.ac.uk")
        assertNull("Unregistered accounts must be denied access", invalidAuth)

        // 2. Role-Based Access Control (RBAC) Module Scope (FR-04)
        val attendanceRecords = listOf(
            AttendanceRecord("A1", "s0123456", "S1", "COMP5001", "2026-12-01", true),
            AttendanceRecord("A2", "s0123456", "S2", "COMP5001", "2026-12-02", false),
            AttendanceRecord("A3", "s0199482", "S3", "COMP9999", "2026-12-01", true) // Unassigned module
        )

        // Teacher views attendance scoped to their assigned module COMP5001
        val comp5001Records = teacher.viewModuleAttendance("COMP5001", attendanceRecords)
        assertEquals(2, comp5001Records.size)
        assertTrue(comp5001Records.all { it.moduleCode == "COMP5001" })

        // Generate yearly attendance report calculation (FR-04)
        val comp5001Average = teacher.generateYearlyAverageReport("COMP5001", attendanceRecords)
        assertEquals(50.0f, comp5001Average, 0.01f) // 1 present out of 2 records = 50%
    }

    /**
     * TEST 3: Verifies Lecture Cancellation & Student Cached Schedule Filtering
     * 
     * Tests that:
     * 1. Teacher domain method cancelTutorialLecture sets status to "CANCELLED".
     * 2. Student domain method loadCachedSchedule filters out cancelled sessions from active view.
     */
    @Test
    fun testLectureCancellationAndCachedScheduleFiltering() {
        val session1 = TutorialLecture(
            sessionID = "S201",
            moduleCode = "COMP5001",
            title = "Mobile App Design",
            type = "Lecture",
            startTime = "Today @ 10:00 AM",
            endTime = "Today @ 12:00 PM",
            roomNumber = "K204",
            buildingName = "Mellor Building",
            status = "SCHEDULED"
        )

        val session2 = TutorialLecture(
            sessionID = "S202",
            moduleCode = "COMP5002",
            title = "Software Design Patterns",
            type = "Tutorial",
            startTime = "Tomorrow @ 2:00 PM",
            endTime = "Tomorrow @ 4:00 PM",
            roomNumber = "S102",
            buildingName = "Science Building",
            status = "SCHEDULED"
        )

        // Teacher cancels session 1
        teacher.cancelTutorialLecture(session1)
        assertEquals("CANCELLED", session1.status)

        // Student loads active cached schedule
        val activeSchedule = student.loadCachedSchedule(listOf(session1, session2))
        
        // Assert that cancelled session S201 is excluded from active student schedule view
        assertEquals(1, activeSchedule.size)
        assertEquals("S202", activeSchedule[0].sessionID)
    }

    /**
     * TEST 4: Verifies Low-Attendance Threshold Detection & Notification Time Formatting
     * 
     * Tests that:
     * 1. AttendanceRecord correctly flags low attendance below threshold (< 75%).
     * 2. Notification.getFormattedTime calculates relative time ("Just now") vs exact formatted date.
     */
    @Test
    fun testAttendanceThresholdDetectionAndNotificationFormatting() {
        // 1. Calculate student percentage with 1 present out of 3 sessions (33.3% rate)
        val studentRecords = listOf(
            AttendanceRecord("A10", "s0199482", "S1", "COMP5001", "2026-12-01", true),
            AttendanceRecord("A11", "s0199482", "S2", "COMP5001", "2026-12-02", false),
            AttendanceRecord("A12", "s0199482", "S3", "COMP5001", "2026-12-03", false)
        )

        val percentage = AttendanceRecord.calculateStudentPercentage("s0199482", studentRecords)
        assertEquals(33.33f, percentage, 0.1f)

        val absentRecord = studentRecords[1]
        assertTrue("Absent session record should flag low attendance warning", absentRecord.flagLowAttendance(75f))

        // 2. Test Notification Relative Time Formatting
        val recentMillis = System.currentTimeMillis()
        val recentNotice = Notification(
            notificationID = "N101",
            recipientID = "s0123456",
            message = "Test Recent Alert",
            category = "LECTURE",
            createdAt = "Dec 10, 2026 @ 6:00 PM",
            timestampMillis = recentMillis,
            isRead = false,
            isUrgentUnder24h = true
        )
        // Notification under 2 minutes old formats as "Just now"
        assertEquals("Just now", recentNotice.getFormattedTime())

        val oldMillis = System.currentTimeMillis() - (5 * 60 * 1000L) // 5 minutes ago
        val oldNotice = Notification(
            notificationID = "N102",
            recipientID = "s0123456",
            message = "Test Past Alert",
            category = "ASSESSMENT",
            createdAt = "Dec 10, 2026 @ 5:55 PM",
            timestampMillis = oldMillis,
            isRead = false,
            isUrgentUnder24h = false
        )
        // Notification older than 2 minutes returns formatted date string
        assertEquals("Dec 10, 2026 @ 5:55 PM", oldNotice.getFormattedTime())
    }

    /**
     * TEST 5: Verifies Password Credential Validation & User Sign-Out
     * 
     * Tests that:
     * 1. User.signIn validates both username and correct password ("hash123").
     * 2. Incorrect password credentials fail authentication.
     * 3. User.signOut executes without throwing exceptions.
     */
    @Test
    fun testUserAccountPasswordValidationAndSignOut() {
        // Valid password check
        assertTrue("User.signIn should return true with correct username and password hash123", student.signIn("s0123456", "hash123"))
        assertTrue("User.signIn should return true with correct email and password hash123", student.signIn("s0123456@staffs.ac.uk", "hash123"))

        // Invalid password check
        assertFalse("User.signIn should return false with incorrect password", student.signIn("s0123456", "invalid_password"))

        // Repository authentication with password validation
        val validUser = UniversityRepository.authenticateUser("s0123456", "hash123")
        assertNotNull("Authentication should succeed with correct password", validUser)

        val invalidPasswordUser = UniversityRepository.authenticateUser("s0123456", "wrong_password")
        assertNull("Authentication must fail with incorrect password", invalidPasswordUser)

        // Sign Out execution
        student.signOut()
        teacher.signOut()
    }

    /**
     * TEST 6: Verifies Administrator Domain Capabilities & Audit Logging
     * 
     * Tests that:
     * 1. Administrator domain methods execute for system maintenance (addUser, viewUserActivityLogs).
     * 2. Admin logs unauthorized attempts and deploys system updates.
     */
    @Test
    fun testAdministratorUserManagementAndAuditLogging() {
        assertEquals("ADMINISTRATOR", admin.role)
        assertEquals("SuperAdmin", admin.adminLevel)

        // Test Activity Logs retrieval
        val logs = admin.viewUserActivityLogs("Computing", "COMP5001", "2026-12")
        assertNotNull("Admin activity logs should not be null", logs)
        assertTrue("Activity logs should contain entry for specified cohort", logs.any { it.contains("COMP5001") })

        // Test Administrative Audit Methods execution
        admin.logUnauthorizedAttempt("a0100001", "Invalid Login Spike")
        admin.deploySystemUpdate("v2.5.0")

        val newStudent = Student(
            userID = "s9999999",
            fullName = "New Student s9999999",
            email = "s9999999@staffs.ac.uk",
            passwordHash = "hash123",
            courseCode = "BSc Cybersecurity",
            overallAttendanceRate = 100.0f
        )
        admin.addUser(newStudent)

        // Verify newly created account exists in central database
        val createdUser = UniversityRepository.findUserByIdOrEmail("s9999999")
        assertNotNull("Admin created account s9999999 must exist in central repository", createdUser)
        assertEquals("New Student s9999999", createdUser?.fullName)

        // Simulate user activation: update password to custom password
        createdUser?.passwordHash = "customPass999"
        assertTrue("Created user can sign in with new custom password", createdUser?.signIn("s9999999", "customPass999") ?: false)

        admin.removeInactiveUser("s9999999")
    }
}
