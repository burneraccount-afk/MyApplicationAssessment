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

enum class TeacherTab(val title: String) {
    HOME("Home"),
    LECTURES("Lectures"),
    ATTENDANCE("Attendance"),
    ALERTS("Alerts"),
    MEETINGS("Meetings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onLogout: () -> Unit,
    teacher: Teacher = UniversityRepository.sampleTeacher
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedTab by remember { mutableStateOf(TeacherTab.HOME) }
    var isMenuExpanded by remember { mutableStateOf(false) }
    var isNotificationsEnabled by remember { mutableStateOf(teacher.notificationsEnabled) }

    val sessionsList = UniversityRepository.sampleSessions
    val meetingsList = UniversityRepository.sampleMeetings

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
                                checked = teacher.darkModeEnabled,
                                onCheckedChange = {
                                    teacher.toggleDarkMode()
                                    UniversityRepository.savePersistedData(context)
                                    onToggleDarkTheme(teacher.darkModeEnabled)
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
                                    teacher.toggleNotifications()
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
                                teacher.signOut()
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
                    selected = selectedTab == TeacherTab.HOME,
                    onClick = { selectedTab = TeacherTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == TeacherTab.LECTURES,
                    onClick = { selectedTab = TeacherTab.LECTURES },
                    icon = { Icon(Icons.Default.School, contentDescription = "Lectures") },
                    label = { Text("Lectures") }
                )
                NavigationBarItem(
                    selected = selectedTab == TeacherTab.ATTENDANCE,
                    onClick = { selectedTab = TeacherTab.ATTENDANCE },
                    icon = { Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = "Attendance") },
                    label = { Text("Attendance") }
                )
                NavigationBarItem(
                    selected = selectedTab == TeacherTab.ALERTS,
                    onClick = { selectedTab = TeacherTab.ALERTS },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                    label = { Text("Alerts") }
                )
                NavigationBarItem(
                    selected = selectedTab == TeacherTab.MEETINGS,
                    onClick = { selectedTab = TeacherTab.MEETINGS },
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
                TeacherTab.HOME -> TeacherHomeTabView(
                    teacher = teacher,
                    onNavigateToLectures = { selectedTab = TeacherTab.LECTURES },
                    onNavigateToAttendance = { selectedTab = TeacherTab.ATTENDANCE }
                )
                TeacherTab.LECTURES -> TeacherLecturesTabView(
                    teacher = teacher,
                    sessionsList = sessionsList,
                    onUpdateSessions = { /* Reactive SnapshotStateList updates in place */ }
                )
                TeacherTab.ATTENDANCE -> TeacherAttendanceTabView(teacher = teacher)
                TeacherTab.ALERTS -> TeacherAlertsTabView(teacher = teacher)
                TeacherTab.MEETINGS -> TeacherMeetingsTabView(
                    teacher = teacher,
                    meetingsList = meetingsList,
                    onUpdateMeetings = { /* Reactive SnapshotStateList updates in place */ }
                )
            }
        }
    }
}

// ------------------- TAB 1: TEACHER HOME (Personalized for Logged-In Staff) -------------------
@Composable
fun TeacherHomeTabView(
    teacher: Teacher,
    onNavigateToLectures: () -> Unit,
    onNavigateToAttendance: () -> Unit
) {
    val teacherSessions = remember(UniversityRepository.sampleSessions.size, teacher.assignedModules) {
        UniversityRepository.sampleSessions.filter {
            teacher.assignedModules.contains(it.moduleCode)
        }
    }
    val sortedSessions = remember(teacherSessions) {
        teacher.viewLecturesTutorialsSoonestFirst(teacherSessions)
    }
    val nextUpSession = sortedSessions.firstOrNull { it.status != "CANCELLED" } ?: sortedSessions.firstOrNull()

    val reportRates = remember(teacher.assignedModules) {
        teacher.assignedModules.map { module ->
            teacher.generateYearlyAverageReport(module, UniversityRepository.sampleAttendanceRecords)
        }
    }
    val overallAvg = if (reportRates.isNotEmpty()) reportRates.average().toFloat() else 86f

    val pendingMeetingsCount = remember(UniversityRepository.sampleMeetings.size, teacher.userID) {
        UniversityRepository.sampleMeetings.count {
            (it.teacherID.equals(teacher.userID, ignoreCase = true) ||
                    it.teacherID.equals(teacher.email, ignoreCase = true) ||
                    teacher.userID == "t0199201") && it.approvalStatus == "PENDING"
        }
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
            text = "Welcome back, ${teacher.fullName}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Card 1: Next Up Class to Teach
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Next Up Teaching Session • Dept: ${teacher.department}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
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
                    text = "Time: ${nextUpSession?.startTime ?: "Today @ 10:00 AM"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Room,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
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
                    Text("Manage Timetable")
                }
            }
        }

        // Card 2: Class Attendance Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FactCheck,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Class Attendance Average",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "${overallAvg.toInt()}% Average",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your Modules (${teacher.assignedModules.size}): ${teacher.assignedModules.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { overallAvg / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onNavigateToAttendance,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("View Student Breakdown & Warnings")
                }
            }
        }

        // Card 3: Recent Staff Alerts
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Recent Staff Alerts for ${teacher.fullName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column {
                        Text(
                            text = if (pendingMeetingsCount > 0) "$pendingMeetingsCount Pending Student Meeting Request${if (pendingMeetingsCount == 1) "" else "s"}"
                            else "No pending meeting requests",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = if (pendingMeetingsCount > 0) "Check Meetings tab to approve or decline"
                            else "All student meeting requests have been handled",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

// ------------------- TAB 2: LECTURES & MANAGEMENT (Teacher-Specific) -------------------
@Composable
fun TeacherLecturesTabView(
    teacher: Teacher,
    sessionsList: List<TutorialLecture>,
    onUpdateSessions: (List<TutorialLecture>) -> Unit
) {
    val teacherSessions = remember(sessionsList, teacher.assignedModules) {
        sessionsList.filter { teacher.assignedModules.contains(it.moduleCode) }
    }

    val sortedSessions = remember(teacherSessions) {
        teacher.viewLecturesTutorialsSoonestFirst(teacherSessions)
    }

    var editingSession by remember { mutableStateOf<TutorialLecture?>(null) }
    var newTimeText by remember { mutableStateOf("") }
    var newRoomText by remember { mutableStateOf("") }

    if (editingSession != null) {
        AlertDialog(
            onDismissRequest = { editingSession = null },
            title = { Text("Reschedule Session (Teacher Domain)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Modifying: ${editingSession?.moduleCode} ${editingSession?.type}")
                    OutlinedTextField(
                        value = newTimeText,
                        onValueChange = { newTimeText = it },
                        label = { Text("New Date & Time") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newRoomText,
                        onValueChange = { newRoomText = it },
                        label = { Text("New Room Number") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val session = editingSession
                        if (session != null) {
                            teacher.editTutorialLecture(
                                session = session,
                                dateTime = if (newTimeText.isNotBlank()) newTimeText else session.startTime,
                                room = if (newRoomText.isNotBlank()) newRoomText else session.roomNumber
                            )
                            onUpdateSessions(sessionsList.toList())
                        }
                        editingSession = null
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSession = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Teaching Timetable for ${teacher.fullName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Assigned Modules: ${teacher.assignedModules.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        items(sortedSessions) { session ->
            val isCancelled = session.status == "CANCELLED"
            val isNextUp = session == sortedSessions.firstOrNull { it.status != "CANCELLED" }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCancelled) MaterialTheme.colorScheme.errorContainer
                    else if (isNextUp) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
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
                        if (isCancelled) {
                            Badge(containerColor = MaterialTheme.colorScheme.error) {
                                Text("CANCELLED", modifier = Modifier.padding(4.dp))
                            }
                        } else if (isNextUp) {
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
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${session.startTime} (${session.type})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Room,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Room ${session.roomNumber}, ${session.buildingName}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Management Controls: Cancel & Reschedule via Teacher domain
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = {
                                editingSession = session
                                newTimeText = session.startTime
                                newRoomText = session.roomNumber
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reschedule")
                        }

                        Button(
                            onClick = {
                                if (isCancelled) {
                                    session.status = "SCHEDULED"
                                } else {
                                    teacher.cancelTutorialLecture(session)
                                }
                                onUpdateSessions(sessionsList.toList())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCancelled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                imageVector = if (isCancelled) Icons.Default.Restore else Icons.Default.Cancel,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isCancelled) "Restore" else "Cancel Class")
                        }
                    }
                }
            }
        }
    }
}

// ------------------- TAB 3: ATTENDANCE & LOW ATTENDANCE WARNINGS -------------------
@Composable
fun TeacherAttendanceTabView(teacher: Teacher) {
    val records = UniversityRepository.sampleAttendanceRecords

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Module Attendance Overview
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Module Attendance Averages (Teacher Domain)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                teacher.assignedModules.forEach { module ->
                    val rate = teacher.generateYearlyAverageReport(module, records)
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Module $module", style = MaterialTheme.typography.bodyMedium)
                            Text("${rate.toInt()}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { rate / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                    }
                }
            }
        }

        // Low Attendance Warning Section
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "Students Requiring Support (< 75% Attendance)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
        }

        val flaggedRecords = records.filter {
            teacher.assignedModules.contains(it.moduleCode) && it.flagLowAttendance(75f)
        }

        if (flaggedRecords.isEmpty()) {
            Text(
                text = "No students requiring attendance support in your assigned modules.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        } else {
            flaggedRecords.forEach { record ->
                val studentObj = UniversityRepository.loadedStudents.find { it.userID == record.studentID }
                val studentDisplayName = if (studentObj != null) "${studentObj.fullName} (${record.studentID})" else "Student ID: ${record.studentID}"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = studentDisplayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "Module: ${record.moduleCode} • Absent on ${record.sessionDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Badge(containerColor = MaterialTheme.colorScheme.error) {
                                Text("FLAGGED", modifier = Modifier.padding(4.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { /* Contact student */ },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Send Attendance Notice")
                        }
                    }
                }
            }
        }
    }
}

// ------------------- TAB 4: NOTIFICATIONS & BROADCAST POSTER -------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherAlertsTabView(teacher: Teacher) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var titleText by remember { mutableStateOf("") }
    var contentText by remember { mutableStateOf("") }

    val targetOptions = remember {
        listOf(
            "All Students" to "ALL_STUDENTS",
            "Just Teachers / Staff" to "ALL_TEACHERS",
            "COMP5001 Cohort" to "COMP5001",
            "COMP5002 Cohort" to "COMP5002",
            "COMP5003 Cohort" to "COMP5003",
            "COMP5004 Cohort" to "COMP5004",
            "COMP5005 Cohort" to "COMP5005",
            "COMP5006 Cohort" to "COMP5006",
            "COMP5007 Cohort" to "COMP5007"
        )
    }
    var selectedTargetPair by remember { mutableStateOf(targetOptions.first()) }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    val publishedNotifications = UniversityRepository.sampleNotifications

    val teacherNotifications = remember(publishedNotifications.size, publishedNotifications.toList(), teacher.userID) {
        publishedNotifications.filter {
            it.recipientID == "ALL" ||
                    it.recipientID == "ALL_TEACHERS" ||
                    it.recipientID == teacher.userID ||
                    teacher.assignedModules.contains(it.recipientID)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Post New Broadcast Notification (Dept: ${teacher.department})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        ExposedDropdownMenuBox(
            expanded = isDropdownExpanded,
            onExpandedChange = { isDropdownExpanded = !isDropdownExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedTargetPair.first,
                onValueChange = {},
                readOnly = true,
                label = { Text("Broadcast Target Audience") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = isDropdownExpanded,
                onDismissRequest = { isDropdownExpanded = false }
            ) {
                targetOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.first) },
                        onClick = {
                            selectedTargetPair = option
                            isDropdownExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = titleText,
            onValueChange = { titleText = it },
            label = { Text("Announcement Title") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = contentText,
            onValueChange = { contentText = it },
            label = { Text("Message Body") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            maxLines = 4
        )

        Button(
            onClick = {
                if (titleText.isNotBlank() && contentText.isNotBlank()) {
                    val nowMillis = System.currentTimeMillis()
                    val sdf = java.text.SimpleDateFormat("MMM d, yyyy @ h:mm a", java.util.Locale.getDefault())
                    val formattedDateStr = sdf.format(java.util.Date(nowMillis))
                    val targetKey = selectedTargetPair.second
                    val newNotice = Notification(
                        notificationID = "N_$nowMillis",
                        recipientID = targetKey,
                        message = "[$titleText] $contentText",
                        category = "ANNOUNCEMENT",
                        createdAt = formattedDateStr,
                        timestampMillis = nowMillis,
                        isRead = false,
                        isUrgentUnder24h = false
                    )
                    newNotice.dispatchLiveAlert()
                    UniversityRepository.sampleNotifications.add(0, newNotice)
                    // Persist broadcast alert across app restarts
                    UniversityRepository.savePersistedData(context)
                    titleText = ""
                    contentText = ""
                }
            },
            modifier = Modifier.align(Alignment.End),
            enabled = titleText.isNotBlank() && contentText.isNotBlank()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text("Broadcast Notification")
        }

        HorizontalDivider()

        Text(
            text = "Alerts & Broadcast Feed for ${teacher.fullName}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        teacherNotifications.forEach { notification ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "[${notification.category}] ${notification.message}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                UniversityRepository.sampleNotifications.remove(notification)
                                UniversityRepository.savePersistedData(context)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Alert",
                                tint = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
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

// ------------------- TAB 5: MEETINGS APPROVAL & SCHEDULING (via Teacher domain methods) -------------------
@Composable
fun TeacherMeetingsTabView(
    teacher: Teacher,
    meetingsList: List<Meeting>,
    onUpdateMeetings: (List<Meeting>) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedForApproval by remember { mutableStateOf<Meeting?>(null) }
    var approvedDateText by remember { mutableStateOf("") }
    var approvedTimeText by remember { mutableStateOf("") }
    var approvedBuildingText by remember { mutableStateOf("") }
    var approvedRoomText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    if (selectedForApproval != null) {
        AlertDialog(
            onDismissRequest = {
                selectedForApproval = null
                validationError = null
            },
            title = { Text("Approve & Schedule Meeting") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Student ID: ${selectedForApproval?.studentID}")
                    Text("Topic: ${selectedForApproval?.requestedDateTime}")
                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = approvedDateText,
                        onValueChange = {
                            approvedDateText = it
                            validationError = null
                        },
                        label = { Text("Confirmed Date (e.g. Dec 6, 2026)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = approvedTimeText,
                        onValueChange = {
                            approvedTimeText = it
                            validationError = null
                        },
                        label = { Text("Confirmed Time (e.g. 2:30 PM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = approvedBuildingText,
                        onValueChange = {
                            approvedBuildingText = it
                            validationError = null
                        },
                        label = { Text("Building Name (e.g. Mellor Building)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = approvedRoomText,
                        onValueChange = {
                            approvedRoomText = it
                            validationError = null
                        },
                        label = { Text("Room / Office Number (e.g. Office 312)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val meeting = selectedForApproval
                        if (approvedDateText.isBlank() || approvedTimeText.isBlank() || approvedBuildingText.isBlank() || approvedRoomText.isBlank()) {
                            validationError = "Please enter a valid date, time, building, and room."
                        } else if (meeting != null) {
                            val confirmedTimeStr = "$approvedDateText @ $approvedTimeText"
                            meeting.buildingName = approvedBuildingText
                            teacher.approveMeeting(
                                meeting = meeting,
                                dateTime = confirmedTimeStr,
                                room = approvedRoomText
                            )

                            // Notify Student
                            val nowMillis = System.currentTimeMillis()
                            val sdf = java.text.SimpleDateFormat("MMM d, yyyy @ h:mm a", java.util.Locale.getDefault())
                            val formattedDateStr = sdf.format(java.util.Date(nowMillis))

                            val studentNotification = Notification(
                                notificationID = "N_$nowMillis",
                                recipientID = meeting.studentID,
                                message = "Meeting ACCEPTED: ${teacher.fullName} confirmed your meeting for $confirmedTimeStr in $approvedBuildingText, $approvedRoomText.",
                                category = "MEETING",
                                createdAt = formattedDateStr,
                                timestampMillis = nowMillis,
                                isRead = false,
                                isUrgentUnder24h = true
                            )
                            UniversityRepository.sampleNotifications.add(0, studentNotification)

                            // Save persisted data across app restarts
                            UniversityRepository.savePersistedData(context)

                            onUpdateMeetings(meetingsList.toList())
                            selectedForApproval = null
                            validationError = null
                        }
                    }
                ) {
                    Text("Approve & Notify Student")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    selectedForApproval = null
                    validationError = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Pending Student Meeting Requests",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        val pendingList = meetingsList.filter { it.approvalStatus == "PENDING" }
        if (pendingList.isEmpty()) {
            Text(
                text = "No pending meeting requests.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        } else {
            pendingList.forEach { meeting ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Student ID: ${meeting.studentID}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                Text(meeting.approvalStatus, modifier = Modifier.padding(4.dp))
                            }
                        }
                        Text(
                            text = "Requested: ${meeting.requestedDateTime}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = {
                                    teacher.declineMeeting(meeting)

                                    // Notify Student of Decline
                                    val nowMillis = System.currentTimeMillis()
                                    val sdf = java.text.SimpleDateFormat("MMM d, yyyy @ h:mm a", java.util.Locale.getDefault())
                                    val formattedDateStr = sdf.format(java.util.Date(nowMillis))

                                    val studentNotification = Notification(
                                        notificationID = "N_$nowMillis",
                                        recipientID = meeting.studentID,
                                        message = "Meeting DECLINED: Your meeting request to ${teacher.fullName} was not accepted.",
                                        category = "MEETING",
                                        createdAt = formattedDateStr,
                                        timestampMillis = nowMillis,
                                        isRead = false,
                                        isUrgentUnder24h = false
                                    )
                                    UniversityRepository.sampleNotifications.add(0, studentNotification)

                                    // Save persisted data across app restarts
                                    UniversityRepository.savePersistedData(context)

                                    onUpdateMeetings(meetingsList.toList())
                                },
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Decline")
                            }
                            Button(
                                onClick = {
                                    selectedForApproval = meeting
                                    approvedDateText = "Dec 6, 2026"
                                    approvedTimeText = "2:30 PM"
                                    approvedBuildingText = meeting.buildingName
                                    approvedRoomText = meeting.roomNumber
                                    validationError = null
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve & Schedule")
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        Text(
            text = "Confirmed Upcoming Meetings",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        val approvedList = meetingsList.filter { it.approvalStatus == "APPROVED" }
        if (approvedList.isEmpty()) {
            Text(
                text = "No confirmed meetings scheduled.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        } else {
            approvedList.forEach { meeting ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Student ID: ${meeting.studentID}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Confirmed: ${meeting.confirmedDateTime}",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Location: ${meeting.buildingName}, ${meeting.roomNumber}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
