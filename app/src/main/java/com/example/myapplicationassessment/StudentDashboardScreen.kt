package com.example.myapplicationassessment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplicationassessment.model.*
import com.example.myapplicationassessment.repository.UniversityRepository

enum class StudentTab(val title: String) {
    HOME("Home"),
    LECTURES("Lectures"),
    ATTENDANCE("Attendance"),
    ALERTS("Alerts"),
    MEETINGS("Meetings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboardScreen(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onLogout: () -> Unit,
    student: Student = UniversityRepository.sampleStudent
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedTab by remember { mutableStateOf(StudentTab.HOME) }
    var isMenuExpanded by remember { mutableStateOf(false) }
    var isNotificationsEnabled by remember { mutableStateOf(student.notificationsEnabled) }

    val sessionsList = UniversityRepository.sampleSessions
    val meetingsList = UniversityRepository.sampleMeetings

    LaunchedEffect(Unit) {
        UniversityRepository.fetchFromMongoDbCluster(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedTab.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    )
                },
                actions = {
                    IconButton(onClick = { isMenuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options Menu"
                        )
                    }

                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false }
                    ) {
                        // Dark Mode Toggle Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.NightsStay,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Text("Dark Mode")
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Switch(
                                checked = student.darkModeEnabled,
                                onCheckedChange = {
                                    student.toggleDarkMode()
                                    UniversityRepository.savePersistedData(context)
                                    onToggleDarkTheme(student.darkModeEnabled)
                                }
                            )
                        }

                        HorizontalDivider()

                        // Notifications Toggle Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Text("Notifications")
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Switch(
                                checked = isNotificationsEnabled,
                                onCheckedChange = {
                                    student.toggleNotifications()
                                    isNotificationsEnabled = it
                                }
                            )
                        }

                        HorizontalDivider()

                        // Sign Out Option
                        DropdownMenuItem(
                            text = { Text("Sign Out") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                isMenuExpanded = false
                                student.signOut()
                                onLogout()
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == StudentTab.HOME,
                    onClick = { selectedTab = StudentTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == StudentTab.LECTURES,
                    onClick = { selectedTab = StudentTab.LECTURES },
                    icon = { Icon(Icons.Default.School, contentDescription = "Lectures") },
                    label = { Text("Lectures") }
                )
                NavigationBarItem(
                    selected = selectedTab == StudentTab.ATTENDANCE,
                    onClick = { selectedTab = StudentTab.ATTENDANCE },
                    icon = { Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = "Attendance") },
                    label = { Text("Attendance") }
                )
                NavigationBarItem(
                    selected = selectedTab == StudentTab.ALERTS,
                    onClick = { selectedTab = StudentTab.ALERTS },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                    label = { Text("Alerts") }
                )
                NavigationBarItem(
                    selected = selectedTab == StudentTab.MEETINGS,
                    onClick = { selectedTab = StudentTab.MEETINGS },
                    icon = { Icon(Icons.Default.Groups, contentDescription = "Meetings") },
                    label = { Text("Meetings") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                StudentTab.HOME -> HomeTabView(
                    student = student,
                    onNavigateToLectures = { selectedTab = StudentTab.LECTURES },
                    onNavigateToAttendance = { selectedTab = StudentTab.ATTENDANCE }
                )
                StudentTab.LECTURES -> LecturesTabView(
                    student = student,
                    allSessions = sessionsList
                )
                StudentTab.ATTENDANCE -> AttendanceTabView(student = student)
                StudentTab.ALERTS -> AlertsTabView(
                    student = student,
                    isNotificationsEnabled = isNotificationsEnabled,
                    notifications = UniversityRepository.sampleNotifications
                )
                StudentTab.MEETINGS -> MeetingsTabView(
                    student = student,
                    meetingsList = meetingsList,
                    onRequestNewMeeting = { newMeeting ->
                        if (!UniversityRepository.sampleMeetings.contains(newMeeting)) {
                            UniversityRepository.sampleMeetings.add(newMeeting)
                        }
                    }
                )
            }
        }
    }
}

// ------------------- TAB 1: HOME -------------------
@Composable
fun HomeTabView(
    student: Student,
    onNavigateToLectures: () -> Unit,
    onNavigateToAttendance: () -> Unit
) {
    val courseFilteredSessions = remember(student.courseCode) {
        val course = student.courseCode.lowercase()
        UniversityRepository.sampleSessions.filter { session ->
            when {
                course.contains("software engineering") -> session.moduleCode in listOf("COMP5001", "COMP5002", "COMP5005")
                course.contains("cybersecurity") -> session.moduleCode in listOf("COMP5004", "COMP5001", "COMP5003")
                course.contains("data science") -> session.moduleCode in listOf("COMP5003", "COMP5006")
                course.contains("artificial intelligence") -> session.moduleCode in listOf("COMP5006", "COMP5001")
                course.contains("web development") -> session.moduleCode in listOf("COMP5007", "COMP5003")
                else -> session.moduleCode in listOf("COMP5001", "COMP5002", "COMP5003", "COMP5004")
            }
        }
    }

    val nextUpSession = remember(courseFilteredSessions) {
        student.viewLecturesTutorialsSoonestFirst(student.loadCachedSchedule(courseFilteredSessions)).firstOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Greeting
        Text(
            text = "Welcome back, ${student.fullName}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Card 1: Next Up Lecture
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Next Up • ${student.courseCode}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = nextUpSession?.moduleCode ?: "COMP5001",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${nextUpSession?.title ?: "Mobile App Development"} (${nextUpSession?.type ?: "Lecture"})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Time: ${nextUpSession?.getDynamicStartTime() ?: "Today @ 10:00 AM"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Room,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Room ${nextUpSession?.roomNumber ?: "K204"}, ${nextUpSession?.buildingName ?: "Mellor Building"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onNavigateToLectures,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("View Full Timetable")
                }
            }
        }

        // Card 2: Attendance Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (student.overallAttendanceRate < 75f) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (student.overallAttendanceRate < 75f) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (student.overallAttendanceRate < 75f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Attendance Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "${student.overallAttendanceRate.toInt()}% Attended",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { student.overallAttendanceRate / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = if (student.overallAttendanceRate < 75f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onNavigateToAttendance,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("View Full History")
                }
            }
        }

        // Card 3: Personalized Recent Alerts
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Recent Alerts for ${student.fullName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (student.overallAttendanceRate < 75f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Column {
                            Text(
                                text = "Low Attendance Notice (${student.overallAttendanceRate.toInt()}%)",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "Your attendance is below 75%. Please contact your module tutor.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column {
                        val relevantModule = nextUpSession?.moduleCode ?: "COMP5001"
                        Text(
                            text = "Coursework Deadline: $relevantModule",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Upcoming assignment submission due @ 11:59 PM",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

// ------------------- TAB 2: LECTURES (Course-Specific Soonest First) -------------------
@Composable
fun LecturesTabView(
    student: Student,
    allSessions: List<TutorialLecture>
) {
    val courseFilteredSessions = remember(allSessions, student.courseCode) {
        val course = student.courseCode.lowercase()
        allSessions.filter { session ->
            when {
                course.contains("software engineering") -> session.moduleCode in listOf("COMP5001", "COMP5002", "COMP5005")
                course.contains("cybersecurity") -> session.moduleCode in listOf("COMP5004", "COMP5001", "COMP5003")
                course.contains("data science") -> session.moduleCode in listOf("COMP5003", "COMP5006")
                course.contains("artificial intelligence") -> session.moduleCode in listOf("COMP5006", "COMP5001")
                course.contains("web development") -> session.moduleCode in listOf("COMP5007", "COMP5003")
                else -> session.moduleCode in listOf("COMP5001", "COMP5002", "COMP5003", "COMP5004") // Computer Science
            }
        }
    }

    val sortedSessions = remember(courseFilteredSessions) {
        student.viewLecturesTutorialsSoonestFirst(student.loadCachedSchedule(courseFilteredSessions))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "${student.courseCode} Timetable (Soonest First)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(sortedSessions) { session ->
            val isNextUp = session == sortedSessions.firstOrNull()
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isNextUp) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = session.moduleCode,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (isNextUp) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                Text("SOONEST", modifier = Modifier.padding(4.dp))
                            }
                        }
                    }
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${session.getDynamicStartTime()} - ${session.getDynamicEndTime()} (${session.type})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Room,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Room ${session.roomNumber}, ${session.buildingName}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

// ------------------- TAB 3: ATTENDANCE -------------------
@Composable
fun AttendanceTabView(student: Student) {
    var isCheckedIn by remember { mutableStateOf(false) }

    val attendanceRecords = remember {
        student.viewAttendanceHistory(UniversityRepository.sampleAttendanceRecords)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Attendance Overview Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Overall Attendance Rate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${student.overallAttendanceRate.toInt()}%",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Calculated across registered sessions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        // Quick Session Check-in Button
        Button(
            onClick = { isCheckedIn = true },
            enabled = !isCheckedIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(
                imageVector = if (isCheckedIn) Icons.Default.CheckCircle else Icons.Default.QrCodeScanner,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(if (isCheckedIn) "Checked In (COMP5001 - 10:00 AM)" else "Check-in to Current Session")
        }

        Text(
            text = "Recorded Attendance Log",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        attendanceRecords.forEach { record ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Module ${record.moduleCode}", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (record.isPresent) "PRESENT" else "ABSENT",
                            fontWeight = FontWeight.Bold,
                            color = if (record.isPresent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Session Date: ${record.sessionDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

// ------------------- TAB 4: ALERTS / NOTIFICATIONS (Student-Specific) -------------------
@Composable
fun AlertsTabView(
    student: Student,
    isNotificationsEnabled: Boolean,
    notifications: List<Notification>
) {
    val studentNotifications = remember(notifications.size, notifications.toList(), student.userID, student.courseCode, UniversityRepository.userDeletedNotificationsMap[student.userID]?.size) {
        val course = student.courseCode.lowercase()
        notifications.filter { notification ->
            if (UniversityRepository.isNotificationDeletedForUser(student.userID, notification.notificationID)) {
                return@filter false
            }
            val recipient = notification.recipientID
            when {
                recipient == "ALL" || recipient == "ALL_STUDENTS" || recipient == student.userID -> true
                recipient == "ALL_TEACHERS" -> false
                course.contains("software engineering") && recipient in listOf("COMP5001", "COMP5002", "COMP5005") -> true
                course.contains("cybersecurity") && recipient in listOf("COMP5004", "COMP5001", "COMP5003") -> true
                course.contains("data science") && recipient in listOf("COMP5003", "COMP5006") -> true
                course.contains("artificial intelligence") && recipient in listOf("COMP5006", "COMP5001") -> true
                course.contains("web development") && recipient in listOf("COMP5007", "COMP5003") -> true
                course.contains("computer science") && recipient in listOf("COMP5001", "COMP5002", "COMP5003", "COMP5004") -> true
                else -> false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Alerts & Notifications for ${student.fullName}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (!isNotificationsEnabled) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Notifications are currently turned OFF in the header menu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        if (studentNotifications.isEmpty()) {
            Text(
                text = "No notifications for your account at this time.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        } else {
            val context = androidx.compose.ui.platform.LocalContext.current
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(studentNotifications) { notification ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notification.isUrgentUnder24h) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "[${notification.category}] ${notification.message}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (notification.isUrgentUnder24h) MaterialTheme.colorScheme.onErrorContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        UniversityRepository.deleteNotificationForUser(student.userID, notification.notificationID, context)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Alert",
                                        tint = if (notification.isUrgentUnder24h) MaterialTheme.colorScheme.onErrorContainer
                                        else MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = notification.getFormattedTime(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}

// ------------------- TAB 5: MEETINGS -------------------
@Composable
fun MeetingsTabView(
    student: Student,
    meetingsList: List<Meeting>,
    onRequestNewMeeting: (Meeting) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var teacherIdInput by remember { mutableStateOf("") }
    var preferredTimeInput by remember { mutableStateOf("") }
    var requestError by remember { mutableStateOf<String?>(null) }
    var requestSuccess by remember { mutableStateOf<String?>(null) }

    val studentMeetings = meetingsList.filter { it.studentID == student.userID }
    val soonestMeeting = studentMeetings.firstOrNull { it.approvalStatus == "APPROVED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Soonest Meeting Card
        if (soonestMeeting != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Soonest Upcoming Meeting",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Teacher ID: ${soonestMeeting.teacherID}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Confirmed: ${soonestMeeting.confirmedDateTime}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Location: Room ${soonestMeeting.roomNumber}, ${soonestMeeting.buildingName}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        HorizontalDivider()

        // Request Meeting Section
        Text(
            text = "Request a New Meeting (UML Domain)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = teacherIdInput,
            onValueChange = {
                teacherIdInput = it
                requestError = null
            },
            label = { Text("Teacher ID / Email / Name (e.g. t0199201 / staff@staffs.ac.uk)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = preferredTimeInput,
            onValueChange = { preferredTimeInput = it },
            label = { Text("Preferred Date & Time (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (requestError != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = requestError!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        if (requestSuccess != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = requestSuccess!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Button(
            onClick = {
                if (teacherIdInput.isNotBlank()) {
                    val query = teacherIdInput.trim().lowercase()
                    val targetTeacher = UniversityRepository.loadedTeachers.find {
                        it.userID.equals(query, ignoreCase = true) ||
                                it.email.equals(query, ignoreCase = true) ||
                                it.fullName.contains(query, ignoreCase = true)
                    }

                    if (targetTeacher == null) {
                        requestError = "Error: '$teacherIdInput' is not a registered staff member. Please enter a valid Teacher ID or Email."
                        requestSuccess = null
                    } else {
                        requestError = null
                        val timeStr = if (preferredTimeInput.isBlank()) "To be arranged with tutor" else preferredTimeInput
                        val newMeeting = student.requestMeeting(
                            teacherID = targetTeacher.userID,
                            preferredDateTime = timeStr
                        )
                        onRequestNewMeeting(newMeeting)

                        val nowMillis = System.currentTimeMillis()
                        val sdf = java.text.SimpleDateFormat("MMM d, yyyy @ h:mm a", java.util.Locale.getDefault())
                        val formattedDateStr = sdf.format(java.util.Date(nowMillis))

                        val teacherNotification = Notification(
                            notificationID = "N_$nowMillis",
                            recipientID = targetTeacher.userID,
                            message = "New Meeting Request from ${student.fullName} (${student.userID}) ($timeStr)",
                            category = "MEETING",
                            createdAt = formattedDateStr,
                            timestampMillis = nowMillis,
                            isRead = false,
                            isUrgentUnder24h = true
                        )
                        UniversityRepository.sampleNotifications.add(0, teacherNotification)

                        // Save persisted state across restarts
                        UniversityRepository.savePersistedData(context)

                        requestSuccess = "Meeting request sent to ${targetTeacher.fullName} (${targetTeacher.userID})!"
                        teacherIdInput = ""
                        preferredTimeInput = ""
                    }
                }
            },
            enabled = teacherIdInput.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text("Submit Meeting Request")
        }

        Text(
            text = "Your Requested Meetings List",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        studentMeetings.forEach { meeting ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Teacher ID: ${meeting.teacherID}",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Badge(
                            containerColor = if (meeting.approvalStatus == "APPROVED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        ) {
                            Text(meeting.approvalStatus, modifier = Modifier.padding(4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Time: ${meeting.confirmedDateTime}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
