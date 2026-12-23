package com.example.myapplicationassessment.repository

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import com.example.myapplicationassessment.model.*
import com.example.myapplicationassessment.network.MongoNetworkModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object UniversityRepository {

    private const val PREFS_NAME = "university_portal_prefs"
    private const val KEY_MEETINGS = "persisted_meetings"
    private const val KEY_NOTIFICATIONS = "persisted_notifications"
    private const val KEY_SESSIONS = "persisted_sessions"
    private const val KEY_DARK_MODE_MAP = "user_dark_mode_map"
    private const val KEY_PASSWORD_MAP = "user_password_map"
    private const val KEY_CREATED_STUDENTS = "persisted_created_students"
    private const val KEY_CREATED_TEACHERS = "persisted_created_teachers"
    private const val KEY_CREATED_ADMINS = "persisted_created_admins"
    private const val KEY_DEPLOYMENTS = "persisted_deployments"
    private const val KEY_DELETED_USERS = "persisted_deleted_users"
    private const val KEY_USER_DELETED_NOTIFS = "persisted_user_deleted_notifs"

    val deletedUserIds: MutableSet<String> = mutableSetOf()
    val userDeletedNotificationsMap: SnapshotStateMap<String, SnapshotStateList<String>> = mutableStateMapOf()

    val rawUsersJson = """
    {
      "teachers": [
        {
          "userID": "t0199201",
          "fullName": "Dr. Alex Smith",
          "email": "staff@staffs.ac.uk",
          "passwordHash": "hash123",
          "department": "Computing & Digital Technologies",
          "assignedModules": ["COMP5001", "COMP5002", "COMP5003", "COMP5004"]
        },
        {
          "userID": "t0188310",
          "fullName": "Prof. Sarah Jenkins",
          "email": "s.jenkins@staffs.ac.uk",
          "passwordHash": "hash123",
          "department": "Software Engineering",
          "assignedModules": ["COMP5002", "COMP5005"]
        },
        {
          "userID": "t0177420",
          "fullName": "Dr. David Miller",
          "email": "d.miller@staffs.ac.uk",
          "passwordHash": "hash123",
          "department": "Cybersecurity",
          "assignedModules": ["COMP5004"]
        }
      ],
      "students": [
        {
          "userID": "s0123456",
          "fullName": "Alex Morgan",
          "email": "s0123456@staffs.ac.uk",
          "passwordHash": "hash123",
          "courseCode": "BSc Computer Science",
          "overallAttendanceRate": 88.0
        },
        {
          "userID": "s0199482",
          "fullName": "Sarah Jenkins",
          "email": "s0199482@staffs.ac.uk",
          "passwordHash": "hash123",
          "courseCode": "BSc Software Engineering",
          "overallAttendanceRate": 62.0
        },
        {
          "userID": "s0188392",
          "fullName": "Michael Brown",
          "email": "s0188392@staffs.ac.uk",
          "passwordHash": "hash123",
          "courseCode": "BSc Computer Science",
          "overallAttendanceRate": 70.0
        },
        {
          "userID": "s0177211",
          "fullName": "David Clark",
          "email": "s0177211@staffs.ac.uk",
          "passwordHash": "hash123",
          "courseCode": "BSc Cybersecurity",
          "overallAttendanceRate": 68.0
        },
        {
          "userID": "s0166543",
          "fullName": "Emily Taylor",
          "email": "s0166543@staffs.ac.uk",
          "passwordHash": "hash123",
          "courseCode": "BSc Data Science",
          "overallAttendanceRate": 94.0
        },
        {
          "userID": "s0155432",
          "fullName": "James Wilson",
          "email": "s0155432@staffs.ac.uk",
          "passwordHash": "hash123",
          "courseCode": "BSc Artificial Intelligence",
          "overallAttendanceRate": 85.0
        },
        {
          "userID": "s0144321",
          "fullName": "Jessica White",
          "email": "s0144321@staffs.ac.uk",
          "passwordHash": "hash123",
          "courseCode": "BSc Computer Science",
          "overallAttendanceRate": 91.0
        },
        {
          "userID": "s0133210",
          "fullName": "Daniel Harris",
          "email": "s0133210@staffs.ac.uk",
          "passwordHash": "hash123",
          "courseCode": "BSc Web Development",
          "overallAttendanceRate": 78.0
        }
      ],
      "administrators": [
        {
          "userID": "a0100001",
          "fullName": "Chief Administrator",
          "email": "admin@staffs.ac.uk",
          "passwordHash": "hash123",
          "adminLevel": "SuperAdmin"
        }
      ]
    }
    """.trimIndent()

    private val jsonParser = Json { ignoreUnknownKeys = true }

    val seedData: UsersSeedDataDto by lazy {
        jsonParser.decodeFromString<UsersSeedDataDto>(rawUsersJson)
    }

    val loadedTeachers: MutableList<Teacher> by lazy {
        seedData.teachers.map { it.toDomain() }.toMutableList()
    }

    val loadedStudents: MutableList<Student> by lazy {
        seedData.students.map { it.toDomain() }.toMutableList()
    }

    val loadedAdministrators: MutableList<Administrator> by lazy {
        seedData.administrators.map { it.toDomain() }.toMutableList()
    }

    var currentUser: User? = null

    val sampleStudent: Student
        get() = (currentUser as? Student) ?: loadedStudents.firstOrNull() ?: Student(
            userID = "s0123456",
            fullName = "Alex Morgan",
            email = "s0123456@staffs.ac.uk",
            passwordHash = "hash123",
            darkModeEnabled = false,
            notificationsEnabled = true,
            courseCode = "BSc Computer Science",
            overallAttendanceRate = 88.0f
        )

    val sampleTeacher: Teacher
        get() = (currentUser as? Teacher) ?: loadedTeachers.firstOrNull() ?: Teacher(
            userID = "t0199201",
            fullName = "Dr. Alex Smith",
            email = "staff@staffs.ac.uk",
            passwordHash = "hash123",
            darkModeEnabled = false,
            notificationsEnabled = true,
            department = "Computing & Digital Technologies",
            assignedModules = listOf("COMP5001", "COMP5002", "COMP5003", "COMP5004")
        )

    val sampleAdministrator: Administrator
        get() = (currentUser as? Administrator) ?: loadedAdministrators.firstOrNull() ?: Administrator(
            userID = "a0100001",
            fullName = "Chief Administrator",
            email = "admin@staffs.ac.uk",
            passwordHash = "hash123",
            darkModeEnabled = false,
            notificationsEnabled = true,
            adminLevel = "SuperAdmin"
        )

    fun authenticateUser(usernameInput: String, passwordInput: String = ""): User? {
        val query = usernameInput.trim().lowercase()
        if (query.isEmpty()) return null

        val studentMatch = loadedStudents.find {
            it.userID.equals(query, ignoreCase = true) || it.email.equals(query, ignoreCase = true)
        }
        if (studentMatch != null) {
            if (passwordInput.isEmpty() || studentMatch.signIn(query, passwordInput)) {
                currentUser = studentMatch
                return studentMatch
            }
            return null
        }

        val teacherMatch = loadedTeachers.find {
            it.userID.equals(query, ignoreCase = true) || it.email.equals(query, ignoreCase = true)
        }
        if (teacherMatch != null) {
            if (passwordInput.isEmpty() || teacherMatch.signIn(query, passwordInput)) {
                currentUser = teacherMatch
                return teacherMatch
            }
            return null
        }

        val adminMatch = loadedAdministrators.find {
            it.userID.equals(query, ignoreCase = true) || it.email.equals(query, ignoreCase = true)
        }
        if (adminMatch != null) {
            if (passwordInput.isEmpty() || adminMatch.signIn(query, passwordInput)) {
                currentUser = adminMatch
                return adminMatch
            }
            return null
        }

        // User is not on the registered list
        return null
    }

    val sampleSessions: SnapshotStateList<TutorialLecture> = mutableStateListOf(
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
            title = "Software Engineering Principles",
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
            startTime = "Friday, Dec 25 @ 1:00 PM",
            endTime = "Friday, Dec 25 @ 3:00 PM",
            roomNumber = "Tech Lab 4",
            buildingName = "Beacon Building",
            status = "SCHEDULED"
        ),
        TutorialLecture(
            sessionID = "S5",
            moduleCode = "COMP5005",
            title = "Advanced Software Architecture",
            type = "Lecture",
            startTime = "Thursday, Dec 24 @ 11:00 AM",
            endTime = "Thursday, Dec 24 @ 1:00 PM",
            roomNumber = "S201",
            buildingName = "Science Building",
            status = "SCHEDULED"
        ),
        TutorialLecture(
            sessionID = "S6",
            moduleCode = "COMP5006",
            title = "Artificial Intelligence & ML",
            type = "Lecture",
            startTime = "Wednesday, Dec 23 @ 10:00 AM",
            endTime = "Wednesday, Dec 23 @ 12:00 PM",
            roomNumber = "AI Lab 1",
            buildingName = "Beacon Building",
            status = "SCHEDULED"
        ),
        TutorialLecture(
            sessionID = "S7",
            moduleCode = "COMP5007",
            title = "Web Development & Frameworks",
            type = "Lab Session",
            startTime = "Friday, Dec 25 @ 9:00 AM",
            endTime = "Friday, Dec 25 @ 11:00 AM",
            roomNumber = "Web Lab 2",
            buildingName = "Mellor Building",
            status = "SCHEDULED"
        )
    )

    val sampleMeetings: SnapshotStateList<Meeting> = mutableStateListOf(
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

    val sampleAttendanceRecords = listOf(
        AttendanceRecord("A1", "s0123456", "S1", "COMP5001", "2026-12-01", true),
        AttendanceRecord("A2", "s0123456", "S2", "COMP5002", "2026-12-02", true),
        AttendanceRecord("A3", "s0199482", "S1", "COMP5001", "2026-12-01", false),
        AttendanceRecord("A4", "s0199482", "S2", "COMP5001", "2026-12-02", false),
        AttendanceRecord("A5", "s0188392", "S1", "COMP5002", "2026-12-01", false)
    )

    val sampleNotifications: SnapshotStateList<Notification> = mutableStateListOf(
        Notification(
            notificationID = "N1",
            recipientID = "s0123456",
            message = "Deadline: COMP5002 Assignment Submission due Today @ 11:59 PM",
            category = "ASSESSMENT",
            createdAt = "Today, 10:30 AM",
            isRead = false,
            isUrgentUnder24h = true
        ),
        Notification(
            notificationID = "N2",
            recipientID = "s0123456",
            message = "Lecture Alert: COMP5001 starts in 30 minutes in Room K204",
            category = "LECTURE",
            createdAt = "Today, 9:30 AM",
            isRead = false,
            isUrgentUnder24h = true
        ),
        Notification(
            notificationID = "N3",
            recipientID = "s0199482",
            message = "URGENT ATTENDANCE WARNING: Overall rate dropped to 62%! Contact tutor.",
            category = "ATTENDANCE",
            createdAt = "Today, 8:00 AM",
            isRead = false,
            isUrgentUnder24h = true
        ),
        Notification(
            notificationID = "N4",
            recipientID = "s0199482",
            message = "Deadline: COMP5005 Advanced Software Architecture Essay due Friday",
            category = "ASSESSMENT",
            createdAt = "Yesterday",
            isRead = false,
            isUrgentUnder24h = false
        ),
        Notification(
            notificationID = "N5",
            recipientID = "s0188392",
            message = "Attendance Notice: Overall rate is 70% (Below 75% threshold)",
            category = "ATTENDANCE",
            createdAt = "Today, 8:15 AM",
            isRead = false,
            isUrgentUnder24h = true
        ),
        Notification(
            notificationID = "N6",
            recipientID = "s0177211",
            message = "Attendance Notice: Overall rate is 68%. Please review log.",
            category = "ATTENDANCE",
            createdAt = "Yesterday",
            isRead = false,
            isUrgentUnder24h = true
        ),
        Notification(
            notificationID = "N7",
            recipientID = "s0177211",
            message = "Lab Relocation: COMP5004 Cybersecurity Lab moved to Tech Lab 4",
            category = "LECTURE",
            createdAt = "2 days ago",
            isRead = false,
            isUrgentUnder24h = false
        ),
        Notification(
            notificationID = "N8",
            recipientID = "s0166543",
            message = "Commendation: Outstanding 94% Attendance Record!",
            category = "ANNOUNCEMENT",
            createdAt = "3 days ago",
            isRead = true,
            isUrgentUnder24h = false
        ),
        Notification(
            notificationID = "N9",
            recipientID = "s0155432",
            message = "Event: AI & Quantum Computing Guest Lecture on Friday @ 2:00 PM",
            category = "LECTURE",
            createdAt = "Yesterday",
            isRead = false,
            isUrgentUnder24h = false
        ),
        Notification(
            notificationID = "N10",
            recipientID = "s0144321",
            message = "Project Milestone: COMP5001 Mobile App Prototype Due Tomorrow",
            category = "ASSESSMENT",
            createdAt = "Today, 11:00 AM",
            isRead = false,
            isUrgentUnder24h = true
        ),
        Notification(
            notificationID = "N11",
            recipientID = "s0133210",
            message = "Deadline: COMP5007 Web Frameworks Submission Due Friday @ 11:59 PM",
            category = "ASSESSMENT",
            createdAt = "Yesterday",
            isRead = false,
            isUrgentUnder24h = false
        ),
        Notification(
            notificationID = "N12",
            recipientID = "ALL",
            message = "Campus Library 24/7 Revision Hours active starting next week.",
            category = "ANNOUNCEMENT",
            createdAt = "3 days ago",
            isRead = true,
            isUrgentUnder24h = false
        )
    )

    val sampleDeployments: SnapshotStateList<String> = mutableStateListOf(
        "v2.0.0 Deployed Successfully",
        "v2.1.0 Security Patch Applied"
    )

    fun deploySystemUpdate(version: String, adminName: String, context: Context? = null) {
        val deploymentLog = "$version Deployed Successfully by $adminName"
        if (!sampleDeployments.contains(deploymentLog)) {
            sampleDeployments.add(0, deploymentLog)
        }

        val nowMillis = System.currentTimeMillis()
        val sdf = java.text.SimpleDateFormat("MMM d, yyyy @ h:mm a", java.util.Locale.getDefault())
        val formattedDateStr = sdf.format(java.util.Date(nowMillis))

        val deployNotice = Notification(
            notificationID = "N_$nowMillis",
            recipientID = "ALL",
            message = "SYSTEM UPDATE: Release Version $version deployed successfully (by $adminName).",
            category = "ANNOUNCEMENT",
            createdAt = formattedDateStr,
            timestampMillis = nowMillis,
            isRead = false,
            isUrgentUnder24h = true
        )

        sampleNotifications.add(0, deployNotice)

        context?.let { savePersistedData(it) }
    }

    fun initPersistence(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val meetingsJson = prefs.getString(KEY_MEETINGS, null)
        if (!meetingsJson.isNullOrBlank()) {
            try {
                val savedMeetings = jsonParser.decodeFromString<List<Meeting>>(meetingsJson)
                sampleMeetings.clear()
                sampleMeetings.addAll(savedMeetings)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val notificationsJson = prefs.getString(KEY_NOTIFICATIONS, null)
        if (!notificationsJson.isNullOrBlank()) {
            try {
                val savedNotifications = jsonParser.decodeFromString<List<Notification>>(notificationsJson)
                sampleNotifications.clear()
                sampleNotifications.addAll(savedNotifications)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val sessionsJson = prefs.getString(KEY_SESSIONS, null)
        if (!sessionsJson.isNullOrBlank()) {
            try {
                val savedSessions = jsonParser.decodeFromString<List<TutorialLecture>>(sessionsJson)
                sampleSessions.clear()
                sampleSessions.addAll(savedSessions)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val darkModeJson = prefs.getString(KEY_DARK_MODE_MAP, null)
        if (!darkModeJson.isNullOrBlank()) {
            try {
                val savedDarkModeMap = jsonParser.decodeFromString<Map<String, Boolean>>(darkModeJson)
                loadedStudents.forEach { student ->
                    savedDarkModeMap[student.userID]?.let { student.darkModeEnabled = it }
                }
                loadedTeachers.forEach { teacher ->
                    savedDarkModeMap[teacher.userID]?.let { teacher.darkModeEnabled = it }
                }
                loadedAdministrators.forEach { admin ->
                    savedDarkModeMap[admin.userID]?.let { admin.darkModeEnabled = it }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val passwordJson = prefs.getString(KEY_PASSWORD_MAP, null)
        if (!passwordJson.isNullOrBlank()) {
            try {
                val savedPasswordMap = jsonParser.decodeFromString<Map<String, String>>(passwordJson)
                loadedStudents.forEach { student ->
                    savedPasswordMap[student.userID]?.let { student.passwordHash = it }
                }
                loadedTeachers.forEach { teacher ->
                    savedPasswordMap[teacher.userID]?.let { teacher.passwordHash = it }
                }
                loadedAdministrators.forEach { admin ->
                    savedPasswordMap[admin.userID]?.let { admin.passwordHash = it }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val savedStudentsJson = prefs.getString(KEY_CREATED_STUDENTS, null)
        if (!savedStudentsJson.isNullOrBlank()) {
            try {
                val savedStudentDtos = jsonParser.decodeFromString<List<StudentDto>>(savedStudentsJson)
                savedStudentDtos.forEach { dto ->
                    if (!loadedStudents.any { it.userID.equals(dto.userID, ignoreCase = true) }) {
                        loadedStudents.add(0, dto.toDomain())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val savedTeachersJson = prefs.getString(KEY_CREATED_TEACHERS, null)
        if (!savedTeachersJson.isNullOrBlank()) {
            try {
                val savedTeacherDtos = jsonParser.decodeFromString<List<TeacherDto>>(savedTeachersJson)
                savedTeacherDtos.forEach { dto ->
                    if (!loadedTeachers.any { it.userID.equals(dto.userID, ignoreCase = true) }) {
                        loadedTeachers.add(0, dto.toDomain())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val savedAdminsJson = prefs.getString(KEY_CREATED_ADMINS, null)
        if (!savedAdminsJson.isNullOrBlank()) {
            try {
                val savedAdminDtos = jsonParser.decodeFromString<List<AdministratorDto>>(savedAdminsJson)
                savedAdminDtos.forEach { dto ->
                    if (!loadedAdministrators.any { it.userID.equals(dto.userID, ignoreCase = true) }) {
                        loadedAdministrators.add(0, dto.toDomain())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val savedDeploymentsJson = prefs.getString(KEY_DEPLOYMENTS, null)
        if (!savedDeploymentsJson.isNullOrBlank()) {
            try {
                val savedDeployments = jsonParser.decodeFromString<List<String>>(savedDeploymentsJson)
                sampleDeployments.clear()
                sampleDeployments.addAll(savedDeployments)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val savedDeletedJson = prefs.getString(KEY_DELETED_USERS, null)
        if (!savedDeletedJson.isNullOrBlank()) {
            try {
                val savedDeletedIds = jsonParser.decodeFromString<List<String>>(savedDeletedJson)
                deletedUserIds.clear()
                deletedUserIds.addAll(savedDeletedIds)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val savedUserDeletedNotifsJson = prefs.getString(KEY_USER_DELETED_NOTIFS, null)
        if (!savedUserDeletedNotifsJson.isNullOrBlank()) {
            try {
                val savedMap = jsonParser.decodeFromString<Map<String, List<String>>>(savedUserDeletedNotifsJson)
                userDeletedNotificationsMap.clear()
                savedMap.forEach { (uid, list) ->
                    val notifList = mutableStateListOf<String>()
                    notifList.addAll(list)
                    userDeletedNotificationsMap[uid] = notifList
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Purge any deleted users from loaded lists (including seed data users like s0144321)
        if (deletedUserIds.isNotEmpty()) {
            loadedStudents.removeAll { deletedUserIds.contains(it.userID.lowercase()) }
            loadedTeachers.removeAll { deletedUserIds.contains(it.userID.lowercase()) }
            loadedAdministrators.removeAll { deletedUserIds.contains(it.userID.lowercase()) }
        }

        fetchFromMongoDbCluster(context)
        syncWithMongoDbCluster(context)
    }

    fun registerNewUser(user: User, context: Context? = null) {
        when (user) {
            is Student -> if (!loadedStudents.any { it.userID.equals(user.userID, ignoreCase = true) }) loadedStudents.add(0, user)
            is Teacher -> if (!loadedTeachers.any { it.userID.equals(user.userID, ignoreCase = true) }) loadedTeachers.add(0, user)
            is Administrator -> if (!loadedAdministrators.any { it.userID.equals(user.userID, ignoreCase = true) }) loadedAdministrators.add(0, user)
        }

        context?.let { ctx ->
            if (MongoNetworkModule.isNetworkAvailable(ctx)) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val api = MongoNetworkModule.apiService
                        when (user) {
                            is Student -> api.registerStudent(StudentDto.fromDomain(user))
                            is Teacher -> api.registerTeacher(TeacherDto.fromDomain(user))
                            is Administrator -> api.registerAdministrator(AdministratorDto.fromDomain(user))
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    fun removeUser(userIDInput: String, context: Context? = null) {
        val query = userIDInput.trim().lowercase()
        if (query.isNotEmpty()) {
            deletedUserIds.add(query)
        }
        loadedStudents.removeAll { it.userID.lowercase() == query }
        loadedTeachers.removeAll { it.userID.lowercase() == query }
        loadedAdministrators.removeAll { it.userID.lowercase() == query }

        context?.let { ctx ->
            if (MongoNetworkModule.isNetworkAvailable(ctx)) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        MongoNetworkModule.apiService.deleteUser(userIDInput)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    fun findUserByIdOrEmail(queryInput: String): User? {
        val query = queryInput.trim().lowercase()
        if (query.isEmpty()) return null

        return loadedStudents.find { it.userID.equals(query, ignoreCase = true) || it.email.equals(query, ignoreCase = true) }
            ?: loadedTeachers.find { it.userID.equals(query, ignoreCase = true) || it.email.equals(query, ignoreCase = true) }
            ?: loadedAdministrators.find { it.userID.equals(query, ignoreCase = true) || it.email.equals(query, ignoreCase = true) }
    }

    fun updateUserPassword(userIDInput: String, newPassword: String, context: Context): Boolean {
        val targetUser = findUserByIdOrEmail(userIDInput) ?: return false
        targetUser.passwordHash = newPassword
        savePersistedData(context)

        if (MongoNetworkModule.isNetworkAvailable(context)) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    MongoNetworkModule.apiService.updateUserPassword(userIDInput, mapOf("passwordHash" to newPassword))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        return true
    }

    fun deleteNotificationForUser(userIDInput: String, notificationID: String, context: Context) {
        val key = userIDInput.trim().lowercase()
        val list = userDeletedNotificationsMap.getOrPut(key) { mutableStateListOf() }
        if (!list.contains(notificationID)) {
            list.add(notificationID)
        }
        savePersistedData(context)
    }

    fun isNotificationDeletedForUser(userIDInput: String, notificationID: String): Boolean {
        val key = userIDInput.trim().lowercase()
        return userDeletedNotificationsMap[key]?.contains(notificationID) == true
    }

    fun savePersistedData(context: Context) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val meetingsJson = jsonParser.encodeToString(sampleMeetings.toList())
            val notificationsJson = jsonParser.encodeToString(sampleNotifications.toList())
            val sessionsJson = jsonParser.encodeToString(sampleSessions.toList())

            val darkModeMap = mutableMapOf<String, Boolean>()
            loadedStudents.forEach { darkModeMap[it.userID] = it.darkModeEnabled }
            loadedTeachers.forEach { darkModeMap[it.userID] = it.darkModeEnabled }
            loadedAdministrators.forEach { darkModeMap[it.userID] = it.darkModeEnabled }
            val darkModeJson = jsonParser.encodeToString(darkModeMap)

            val passwordMap = mutableMapOf<String, String>()
            loadedStudents.forEach { passwordMap[it.userID] = it.passwordHash }
            loadedTeachers.forEach { passwordMap[it.userID] = it.passwordHash }
            loadedAdministrators.forEach { passwordMap[it.userID] = it.passwordHash }
            val passwordJson = jsonParser.encodeToString(passwordMap)

            val studentsJson = jsonParser.encodeToString(loadedStudents.map { StudentDto.fromDomain(it) })
            val teachersJson = jsonParser.encodeToString(loadedTeachers.map { TeacherDto.fromDomain(it) })
            val adminsJson = jsonParser.encodeToString(loadedAdministrators.map { AdministratorDto.fromDomain(it) })
            val deploymentsJson = jsonParser.encodeToString(sampleDeployments.toList())
            val deletedJson = jsonParser.encodeToString(deletedUserIds.toList())
            val userDeletedNotifsJson = jsonParser.encodeToString(userDeletedNotificationsMap.mapValues { it.value.toList() })

            prefs.edit()
                .putString(KEY_MEETINGS, meetingsJson)
                .putString(KEY_NOTIFICATIONS, notificationsJson)
                .putString(KEY_SESSIONS, sessionsJson)
                .putString(KEY_DARK_MODE_MAP, darkModeJson)
                .putString(KEY_PASSWORD_MAP, passwordJson)
                .putString(KEY_CREATED_STUDENTS, studentsJson)
                .putString(KEY_CREATED_TEACHERS, teachersJson)
                .putString(KEY_CREATED_ADMINS, adminsJson)
                .putString(KEY_DEPLOYMENTS, deploymentsJson)
                .putString(KEY_DELETED_USERS, deletedJson)
                .putString(KEY_USER_DELETED_NOTIFS, userDeletedNotifsJson)
                .apply()

            syncWithMongoDbCluster(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun fetchFromMongoDbCluster(context: Context) {
        if (!MongoNetworkModule.isNetworkAvailable(context)) return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val api = MongoNetworkModule.apiService

                MongoNetworkModule.safeApiCall { api.fetchStudents() }?.let { remoteStudents ->
                    remoteStudents.forEach { dto ->
                        if (!loadedStudents.any { it.userID.equals(dto.userID, ignoreCase = true) }) {
                            loadedStudents.add(0, dto.toDomain())
                        }
                    }
                }

                MongoNetworkModule.safeApiCall { api.fetchTeachers() }?.let { remoteTeachers ->
                    remoteTeachers.forEach { dto ->
                        if (!loadedTeachers.any { it.userID.equals(dto.userID, ignoreCase = true) }) {
                            loadedTeachers.add(0, dto.toDomain())
                        }
                    }
                }

                MongoNetworkModule.safeApiCall { api.fetchAdministrators() }?.let { remoteAdmins ->
                    remoteAdmins.forEach { dto ->
                        if (!loadedAdministrators.any { it.userID.equals(dto.userID, ignoreCase = true) }) {
                            loadedAdministrators.add(0, dto.toDomain())
                        }
                    }
                }

                MongoNetworkModule.safeApiCall { api.fetchSessions() }?.let { remoteSessions ->
                    if (remoteSessions.isNotEmpty()) {
                        sampleSessions.clear()
                        sampleSessions.addAll(remoteSessions)
                    }
                }

                MongoNetworkModule.safeApiCall { api.fetchMeetings() }?.let { remoteMeetings ->
                    if (remoteMeetings.isNotEmpty()) {
                        sampleMeetings.clear()
                        sampleMeetings.addAll(remoteMeetings)
                    }
                }

                MongoNetworkModule.safeApiCall { api.fetchNotifications() }?.let { remoteNotifications ->
                    if (remoteNotifications.isNotEmpty()) {
                        sampleNotifications.clear()
                        sampleNotifications.addAll(remoteNotifications)
                    }
                }

                MongoNetworkModule.safeApiCall { api.fetchDeployments() }?.let { remoteDeployments ->
                    if (remoteDeployments.isNotEmpty()) {
                        sampleDeployments.clear()
                        sampleDeployments.addAll(remoteDeployments)
                    }
                }

                MongoNetworkModule.safeApiCall { api.fetchUserDeletedNotifications() }?.let { remoteMap ->
                    if (remoteMap.isNotEmpty()) {
                        userDeletedNotificationsMap.clear()
                        remoteMap.forEach { (uid, list) ->
                            val notifList = mutableStateListOf<String>()
                            notifList.addAll(list)
                            userDeletedNotificationsMap[uid] = notifList
                        }
                    }
                }

                // Persist fresh MongoDB sessions and notifications to local disk cache (SharedPreferences)
                savePersistedData(context)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun syncWithMongoDbCluster(context: Context) {
        if (!MongoNetworkModule.isNetworkAvailable(context)) return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val api = MongoNetworkModule.apiService

                MongoNetworkModule.safeApiCall { api.saveSessions(sampleSessions.toList()) }
                MongoNetworkModule.safeApiCall { api.saveMeetings(sampleMeetings.toList()) }
                MongoNetworkModule.safeApiCall { api.saveNotifications(sampleNotifications.toList()) }
                MongoNetworkModule.safeApiCall { api.saveDeployments(sampleDeployments.toList()) }
                MongoNetworkModule.safeApiCall { api.saveUserDeletedNotifications(userDeletedNotificationsMap.mapValues { it.value.toList() }) }

                loadedStudents.forEach { student ->
                    MongoNetworkModule.safeApiCall { api.registerStudent(StudentDto.fromDomain(student)) }
                }
                loadedTeachers.forEach { teacher ->
                    MongoNetworkModule.safeApiCall { api.registerTeacher(TeacherDto.fromDomain(teacher)) }
                }
                loadedAdministrators.forEach { admin ->
                    MongoNetworkModule.safeApiCall { api.registerAdministrator(AdministratorDto.fromDomain(admin)) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
