package com.example.myapplicationassessment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplicationassessment.model.*
import com.example.myapplicationassessment.repository.UniversityRepository

enum class AdminTab(val title: String) {
    HOME("Admin Control Center"),
    USERS("User Management"),
    LOGS("Activity & Audit Logs"),
    DEPLOYMENTS("System Deployments"),
    ALERTS("System Alerts")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onLogout: () -> Unit,
    admin: Administrator = UniversityRepository.sampleAdministrator
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(AdminTab.HOME) }
    var isMenuExpanded by remember { mutableStateOf(false) }
    var isNotificationsEnabled by remember { mutableStateOf(admin.notificationsEnabled) }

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
                                checked = admin.darkModeEnabled,
                                onCheckedChange = {
                                    admin.toggleDarkMode()
                                    UniversityRepository.savePersistedData(context)
                                    onToggleDarkTheme(admin.darkModeEnabled)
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
                                    admin.toggleNotifications()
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
                                admin.signOut()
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
                    selected = selectedTab == AdminTab.HOME,
                    onClick = { selectedTab = AdminTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.USERS,
                    onClick = { selectedTab = AdminTab.USERS },
                    icon = { Icon(Icons.Default.People, contentDescription = "Users") },
                    label = { Text("Users") }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.LOGS,
                    onClick = { selectedTab = AdminTab.LOGS },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Logs") },
                    label = { Text("Logs") }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.DEPLOYMENTS,
                    onClick = { selectedTab = AdminTab.DEPLOYMENTS },
                    icon = { Icon(Icons.Default.SystemUpdate, contentDescription = "Deploy") },
                    label = { Text("Deploy") }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.ALERTS,
                    onClick = { selectedTab = AdminTab.ALERTS },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                    label = { Text("Alerts") }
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
                AdminTab.HOME -> AdminHomeTabView(
                    admin = admin,
                    onNavigateToUsers = { selectedTab = AdminTab.USERS },
                    onNavigateToLogs = { selectedTab = AdminTab.LOGS },
                    onNavigateToDeployments = { selectedTab = AdminTab.DEPLOYMENTS }
                )
                AdminTab.USERS -> AdminUsersTabView(admin = admin)
                AdminTab.LOGS -> AdminLogsTabView(admin = admin)
                AdminTab.DEPLOYMENTS -> AdminDeploymentsTabView(admin = admin)
                AdminTab.ALERTS -> AdminAlertsTabView(admin = admin)
            }
        }
    }
}

// ------------------- TAB 1: ADMIN HOME -------------------
@Composable
fun AdminHomeTabView(
    admin: Administrator,
    onNavigateToUsers: () -> Unit,
    onNavigateToLogs: () -> Unit,
    onNavigateToDeployments: () -> Unit
) {
    val teacherCount = UniversityRepository.loadedTeachers.size
    val studentCount = UniversityRepository.loadedStudents.size
    val adminCount = UniversityRepository.loadedAdministrators.size
    val totalUsers = teacherCount + studentCount + adminCount
    val totalSessions = UniversityRepository.sampleSessions.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Banner
        Text(
            text = "Welcome back, ${admin.fullName}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Card 1: System Operational Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "System Operational • Level: ${admin.adminLevel}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Centralized University Repository Status: ALL SYSTEMS OPERATIONAL",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Database Seed: $totalUsers Users Registered • $totalSessions Timetable Sessions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onNavigateToDeployments) {
                        Text("Deploy Update")
                    }
                    OutlinedButton(onClick = onNavigateToLogs) {
                        Text("Audit Logs")
                    }
                }
            }
        }

        // Card 2: User Statistics Directory Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "User Directory & Account Statistics",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Students", style = MaterialTheme.typography.bodySmall)
                        Text("$studentCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Teachers", style = MaterialTheme.typography.bodySmall)
                        Text("$teacherCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Admins", style = MaterialTheme.typography.bodySmall)
                        Text("$adminCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total", style = MaterialTheme.typography.bodySmall)
                        Text("$totalUsers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = onNavigateToUsers,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Manage Accounts")
                }
            }
        }

        // Card 3: Security Monitoring Quick Links
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Security & Governance (UML Domain)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Enforces Role-Based Access Control (RBAC) & Data Privacy Partitioning across all student and teacher modules.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

// ------------------- TAB 2: USER MANAGEMENT -------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersTabView(admin: Administrator) {
    val context = LocalContext.current
    var sevenDigitsInput by remember { mutableStateOf("") }
    var newFullNameText by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("STUDENT") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val moduleOptions = listOf("COMP5001", "COMP5002", "COMP5003", "COMP5004", "COMP5005", "COMP5006", "COMP5007")
    val courseOptions = listOf(
        "BSc Computer Science",
        "BSc Software Engineering",
        "BSc Cybersecurity",
        "BSc Data Science",
        "BSc Artificial Intelligence",
        "BSc Web Development"
    )

    var selectedModuleOrCourse by remember { mutableStateOf(courseOptions.first()) }
    var isModuleDropdownExpanded by remember { mutableStateOf(false) }

    val prefixLetter = when (selectedRole) {
        "TEACHER" -> "t"
        "ADMINISTRATOR" -> "a"
        else -> "s"
    }
    val generatedUserId = if (sevenDigitsInput.isNotBlank()) "$prefixLetter$sevenDigitsInput" else ""
    val generatedEmail = if (generatedUserId.isNotBlank()) "$generatedUserId@staffs.ac.uk" else ""

    val allUsers = remember {
        mutableStateListOf<User>().apply {
            addAll(UniversityRepository.loadedStudents)
            addAll(UniversityRepository.loadedTeachers)
            addAll(UniversityRepository.loadedAdministrators)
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
            text = "Register New Account (Admin Domain)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Role Selection Chips
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Role:", fontWeight = FontWeight.Bold)
            FilterChip(
                selected = selectedRole == "STUDENT",
                onClick = {
                    selectedRole = "STUDENT"
                    selectedModuleOrCourse = courseOptions.first()
                    validationError = null
                },
                label = { Text("Student (s)") }
            )
            FilterChip(
                selected = selectedRole == "TEACHER",
                onClick = {
                    selectedRole = "TEACHER"
                    selectedModuleOrCourse = moduleOptions.first()
                    validationError = null
                },
                label = { Text("Teacher (t)") }
            )
            FilterChip(
                selected = selectedRole == "ADMINISTRATOR",
                onClick = {
                    selectedRole = "ADMINISTRATOR"
                    selectedModuleOrCourse = "SuperAdmin"
                    validationError = null
                },
                label = { Text("Admin (a)") }
            )
        }

        // 7-Digit Decimal Number Input
        OutlinedTextField(
            value = sevenDigitsInput,
            onValueChange = { input ->
                val digitsOnly = input.filter { it.isDigit() }.take(7)
                sevenDigitsInput = digitsOnly
                validationError = null
                successMessage = null
            },
            label = { Text("7-Digit Decimal Number (e.g. 0123456)") },
            supportingText = { Text("${sevenDigitsInput.length}/7 Digits") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Full Name Input
        OutlinedTextField(
            value = newFullNameText,
            onValueChange = {
                newFullNameText = it
                validationError = null
                successMessage = null
            },
            label = { Text("New User Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Mandatory Module/Course Selector Dropdown
        if (selectedRole != "ADMINISTRATOR") {
            val isTeacher = selectedRole == "TEACHER"
            val dropdownOptions = if (isTeacher) moduleOptions else courseOptions
            val dropdownLabel = if (isTeacher) "Assign Primary Module Code" else "Assign Degree Course Program"

            ExposedDropdownMenuBox(
                expanded = isModuleDropdownExpanded,
                onExpandedChange = { isModuleDropdownExpanded = !isModuleDropdownExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedModuleOrCourse,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(dropdownLabel) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isModuleDropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = isModuleDropdownExpanded,
                    onDismissRequest = { isModuleDropdownExpanded = false }
                ) {
                    dropdownOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedModuleOrCourse = option
                                isModuleDropdownExpanded = false
                                validationError = null
                            }
                        )
                    }
                }
            }
        }

        // Auto-Generated Credentials Preview Card
        if (sevenDigitsInput.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Auto-Generated Credentials & Assignment Preview:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Generated User ID: $generatedUserId",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Generated Email: $generatedEmail",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    if (selectedRole != "ADMINISTRATOR") {
                        Text(
                            text = if (selectedRole == "TEACHER") "Assigned Module: $selectedModuleOrCourse" else "Assigned Course: $selectedModuleOrCourse",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (validationError != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = validationError!!,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        if (successMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = successMessage!!,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Button(
            onClick = {
                if (sevenDigitsInput.length != 7) {
                    validationError = "Please enter a valid 7-digit decimal number."
                } else if (newFullNameText.isBlank()) {
                    validationError = "Please enter the new user's full name."
                } else if (selectedRole != "ADMINISTRATOR" && selectedModuleOrCourse.isBlank()) {
                    validationError = "Please assign a valid module or course."
                } else {
                    validationError = null
                    val newUser: User = when (selectedRole) {
                        "TEACHER" -> Teacher(
                            userID = generatedUserId,
                            fullName = newFullNameText,
                            email = generatedEmail,
                            passwordHash = "",
                            department = "Computing & Digital Technologies",
                            assignedModules = listOf(selectedModuleOrCourse)
                        ).apply { isActivated = false }
                        "ADMINISTRATOR" -> Administrator(
                            userID = generatedUserId,
                            fullName = newFullNameText,
                            email = generatedEmail,
                            passwordHash = "",
                            adminLevel = "StandardAdmin"
                        ).apply { isActivated = false }
                        else -> Student(
                            userID = generatedUserId,
                            fullName = newFullNameText,
                            email = generatedEmail,
                            passwordHash = "",
                            courseCode = selectedModuleOrCourse,
                            overallAttendanceRate = 100.0f
                        ).apply { isActivated = false }
                    }

                    admin.addUser(newUser, context)
                    allUsers.add(0, newUser)
                    UniversityRepository.savePersistedData(context)

                    val assignmentDetail = if (selectedRole == "TEACHER") "Assigned Module: $selectedModuleOrCourse" else if (selectedRole == "STUDENT") "Course: $selectedModuleOrCourse" else ""
                    successMessage = "Account ${newUser.fullName} (${newUser.userID}) created successfully! $assignmentDetail"
                    sevenDigitsInput = ""
                    newFullNameText = ""
                }
            },
            enabled = sevenDigitsInput.length == 7 && newFullNameText.isNotBlank() && (selectedRole == "ADMINISTRATOR" || selectedModuleOrCourse.isNotBlank()),
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Create User Account")
        }

        HorizontalDivider()

        Text(
            text = "Active Registered User Directory (${allUsers.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        allUsers.forEach { user ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${user.fullName} (${user.userID})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val extraInfo = when (user) {
                            is Teacher -> "Assigned Modules: ${user.assignedModules.joinToString(", ")}"
                            is Student -> "Course: ${user.courseCode}"
                            is Administrator -> "Level: ${user.adminLevel}"
                            else -> ""
                        }
                        Text(
                            text = "Role: ${user.role} • ${user.email} • $extraInfo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    if (user.role != "ADMINISTRATOR") {
                        IconButton(
                            onClick = {
                                admin.removeInactiveUser(user.userID, context)
                                allUsers.remove(user)
                                UniversityRepository.savePersistedData(context)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove User",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

// ------------------- TAB 3: LOGS & AUDIT -------------------
@Composable
fun AdminLogsTabView(admin: Administrator) {
    var deptInput by remember { mutableStateOf("Computing") }
    var cohortInput by remember { mutableStateOf("COMP5001") }
    var dateRangeInput by remember { mutableStateOf("2026-12") }

    var logReasonText by remember { mutableStateOf("") }
    var logSuccessMessage by remember { mutableStateOf<String?>(null) }

    val auditLogs = remember(deptInput, cohortInput, dateRangeInput) {
        admin.viewUserActivityLogs(deptInput, cohortInput, dateRangeInput)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Log Unauthorized Attempt (Admin Security)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = logReasonText,
            onValueChange = {
                logReasonText = it
                logSuccessMessage = null
            },
            label = { Text("Security Incident Reason (e.g. Invalid Login Spike)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                if (logReasonText.isNotBlank()) {
                    admin.logUnauthorizedAttempt(admin.userID, logReasonText)
                    logSuccessMessage = "Incident logged successfully for Admin ${admin.userID}."
                    logReasonText = ""
                }
            },
            enabled = logReasonText.isNotBlank(),
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Log Security Event")
        }

        if (logSuccessMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = logSuccessMessage!!,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        HorizontalDivider()

        Text(
            text = "Search Activity Audit Logs",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = deptInput,
                onValueChange = { deptInput = it },
                label = { Text("Department") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = cohortInput,
                onValueChange = { cohortInput = it },
                label = { Text("Cohort") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "System Activity Logs:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                auditLogs.forEach { logEntry ->
                    Text(
                        text = "• $logEntry",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

// ------------------- TAB 4: DEPLOYMENTS -------------------
@Composable
fun AdminDeploymentsTabView(admin: Administrator) {
    val context = LocalContext.current
    var versionText by remember { mutableStateOf("v2.5.0") }
    var deployStatusMessage by remember { mutableStateOf<String?>(null) }
    val deploymentHistory = UniversityRepository.sampleDeployments

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Deploy System Update (Admin Domain)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = versionText,
            onValueChange = {
                versionText = it
                deployStatusMessage = null
            },
            label = { Text("Target Release Version (e.g. v2.5.0)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                if (versionText.isNotBlank()) {
                    admin.deploySystemUpdate(versionText)
                    deploymentHistory.add(0, "$versionText Deployed Successfully by ${admin.fullName}")

                    // Dispatch system deployment alert to all users
                    val nowMillis = System.currentTimeMillis()
                    val sdf = java.text.SimpleDateFormat("MMM d, yyyy @ h:mm a", java.util.Locale.getDefault())
                    val formattedDateStr = sdf.format(java.util.Date(nowMillis))

                    val deployNotice = Notification(
                        notificationID = "N_$nowMillis",
                        recipientID = "ALL",
                        message = "SYSTEM UPDATE: Release Version $versionText deployed successfully (by ${admin.fullName}).",
                        category = "ANNOUNCEMENT",
                        createdAt = formattedDateStr,
                        timestampMillis = nowMillis,
                        isRead = false,
                        isUrgentUnder24h = true
                    )
                    UniversityRepository.sampleNotifications.add(0, deployNotice)
                    UniversityRepository.savePersistedData(context)

                    deployStatusMessage = "System Update $versionText deployed successfully across all client nodes."
                }
            },
            enabled = versionText.isNotBlank(),
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Deploy System Update")
        }

        if (deployStatusMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = deployStatusMessage!!,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        HorizontalDivider()

        Text(
            text = "System Deployment History Log",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        deploymentHistory.forEach { log ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = log, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ------------------- TAB 5: SYSTEM BROADCAST ALERTS -------------------
@Composable
fun AdminAlertsTabView(admin: Administrator) {
    val context = LocalContext.current
    var titleText by remember { mutableStateOf("") }
    var contentText by remember { mutableStateOf("") }

    val publishedNotifications = UniversityRepository.sampleNotifications

    val adminNotifications = remember(publishedNotifications.size, publishedNotifications.toList(), admin.fullName, UniversityRepository.userDeletedNotificationsMap[admin.userID]?.size) {
        publishedNotifications.filter { notification ->
            if (UniversityRepository.isNotificationDeletedForUser(admin.userID, notification.notificationID)) {
                return@filter false
            }
            !notification.message.contains("by ${admin.fullName}")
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
            text = "Post System-Wide Admin Notification",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = titleText,
            onValueChange = { titleText = it },
            label = { Text("System Announcement Title") },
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
                    val newNotice = Notification(
                        notificationID = "N_$nowMillis",
                        recipientID = "ALL",
                        message = "SYSTEM NOTICE: [$titleText] $contentText",
                        category = "ANNOUNCEMENT",
                        createdAt = formattedDateStr,
                        timestampMillis = nowMillis,
                        isRead = false,
                        isUrgentUnder24h = true
                    )
                    newNotice.dispatchLiveAlert()
                    UniversityRepository.sampleNotifications.add(0, newNotice)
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
            Text("Broadcast System Alert")
        }

        HorizontalDivider()

        Text(
            text = "Published System Notifications Feed",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        adminNotifications.forEach { notification ->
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
                                UniversityRepository.deleteNotificationForUser(admin.userID, notification.notificationID, context)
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
