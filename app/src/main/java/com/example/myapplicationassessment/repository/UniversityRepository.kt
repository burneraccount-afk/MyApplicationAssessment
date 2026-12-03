package com.example.myapplicationassessment.repository

import com.example.myapplicationassessment.model.*

object UniversityRepository {

    val sampleStudent = Student(
        userID = "s0123456",
        fullName = "Alex Morgan",
        email = "s0123456@staffs.ac.uk",
        passwordHash = "hash123",
        darkModeEnabled = false,
        notificationsEnabled = true,
        courseCode = "BSc Computer Science",
        overallAttendanceRate = 88.0f
    )

    val sampleTeacher = Teacher(
        userID = "t0199201",
        fullName = "Dr. Alex Smith",
        email = "staff@staffs.ac.uk",
        passwordHash = "hash123",
        darkModeEnabled = false,
        notificationsEnabled = true,
        department = "Computing & Digital Technologies",
        assignedModules = listOf("COMP5001", "COMP5002", "COMP5003", "COMP5004")
    )

    val sampleSessions = mutableListOf(
        TutorialLecture(
            sessionID = "S1",
            moduleCode = "COMP5001",
            title = "Mobile App Development",
            type = "Lecture",
            startTime = "Today @ 10:00 AM",
            endTime = "Today @ 12:00 PM",
            roomNumber = "K204",
            buildingName = "Mellor Building",
            status = "SCHEDULED"
        ),
        TutorialLecture(
            sessionID = "S2",
            moduleCode = "COMP5002",
            title = "Software Engineering",
            type = "Tutorial",
            startTime = "Today @ 2:00 PM",
            endTime = "Today @ 4:00 PM",
            roomNumber = "S102",
            buildingName = "Science Building",
            status = "SCHEDULED"
        ),
        TutorialLecture(
            sessionID = "S3",
            moduleCode = "COMP5003",
            title = "Database Systems",
            type = "Lecture",
            startTime = "Tomorrow @ 9:00 AM",
            endTime = "Tomorrow @ 11:00 AM",
            roomNumber = "L305",
            buildingName = "Main Campus",
            status = "SCHEDULED"
        ),
        TutorialLecture(
            sessionID = "S4",
            moduleCode = "COMP5004",
            title = "Cybersecurity Fundamentals",
            type = "Lab Session",
            startTime = "Friday, Dec 6 @ 1:00 PM",
            endTime = "Friday, Dec 6 @ 3:00 PM",
            roomNumber = "Tech Lab 4",
            buildingName = "Beacon Building",
            status = "SCHEDULED"
        )
    )

    val sampleMeetings = mutableListOf(
        Meeting(
            meetingID = "M1",
            studentID = "s0123456",
            teacherID = "t0199201",
            requestedDateTime = "Tomorrow @ 3:00 PM",
            confirmedDateTime = "Tomorrow @ 3:00 PM",
            roomNumber = "Office 312",
            buildingName = "Mellor Building",
            approvalStatus = "APPROVED"
        ),
        Meeting(
            meetingID = "M2",
            studentID = "s0144512",
            teacherID = "t0199201",
            requestedDateTime = "Friday @ 11:00 AM",
            confirmedDateTime = "Friday @ 11:00 AM",
            roomNumber = "Office 312",
            buildingName = "Mellor Building",
            approvalStatus = "PENDING"
        )
    )

    val sampleDeadlines = listOf(
        AssessmentDeadline(
            deadlineID = "D1",
            moduleCode = "COMP5002",
            title = "Software Engineering Report",
            dueDateTime = "Today @ 11:59 PM"
        )
    )

    val sampleAttendanceRecords = listOf(
        AttendanceRecord("A1", "s0123456", "S1", "COMP5001", "2026-12-01", true),
        AttendanceRecord("A2", "s0123456", "S2", "COMP5002", "2026-12-02", true),
        AttendanceRecord("A3", "s0199482", "S1", "COMP5001", "2026-12-01", false),
        AttendanceRecord("A4", "s0199482", "S2", "COMP5001", "2026-12-02", false),
        AttendanceRecord("A5", "s0188392", "S1", "COMP5002", "2026-12-01", false)
    )

    val sampleNotifications = mutableListOf(
        Notification(
            notificationID = "N1",
            recipientID = "s0123456",
            message = "Deadline: COMP5002 Assignment Submission @ 11:59 PM",
            category = "ASSESSMENT",
            createdAt = "Today, 10:30 AM",
            isRead = false,
            isUrgentUnder24h = true
        ),
        Notification(
            notificationID = "N2",
            recipientID = "s0123456",
            message = "Lecture Soonest Alert: COMP5001 starts in 30 minutes",
            category = "LECTURE",
            createdAt = "Today, 9:30 AM",
            isRead = false,
            isUrgentUnder24h = true
        )
    )
}
