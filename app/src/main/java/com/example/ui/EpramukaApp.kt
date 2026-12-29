package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ConnectivityControlBar
import com.example.ui.components.PangkalanLogo
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.admin.AdminActivitiesScreen
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminMaterialsScreen
import com.example.ui.screens.admin.AdminStudentsScreen
import com.example.ui.screens.student.StudentActivitiesScreen
import com.example.ui.screens.student.StudentAttendanceScreen
import com.example.ui.screens.student.StudentHomeScreen
import com.example.ui.screens.student.StudentMaterialsScreen
import com.example.ui.screens.student.StudentUploadScreen
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.MaroonSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import kotlinx.coroutines.launch

@Composable
fun EpramukaApp(viewModel: EpramukaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = remember(snackbarHostState, scope) {
        { msg ->
            scope.launch {
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (state.isInitializing) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PangkalanLogo(size = 76.dp)
                Spacer(Modifier.size(16.dp))
                CircularProgressIndicator(color = MaroonPrimary)
            }
        }
        return
    }

    // Back handler for secondary tabs
    BackHandler(enabled = state.role == UserRole.STUDENT && state.studentTab != StudentTab.HOME) {
        viewModel.selectStudentTab(StudentTab.HOME)
    }
    BackHandler(enabled = state.role == UserRole.ADMIN && state.adminTab != AdminTab.DASHBOARD) {
        viewModel.selectAdminTab(AdminTab.DASHBOARD)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.role) {
            UserRole.NONE -> {
                Scaffold(
                    containerColor = CreamBackground,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { _ ->
                    LoginScreen(
                        sampleStudents = state.students,
                        errorMessage = state.loginError,
                        onClearError = viewModel::clearLoginError,
                        onLoginStudent = viewModel::loginAsStudent,
                        onLoginAdmin = viewModel::loginAsAdmin
                    )
                }
            }

            UserRole.STUDENT, UserRole.ADMIN -> {
                val isStudent = state.role == UserRole.STUDENT
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 700.dp

                    Scaffold(
                        containerColor = CreamBackground,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            EpramukaTopBar(
                                title = if (isStudent) "E PRAMUKA" else "E PRAMUKA • Admin",
                                subtitle = if (isStudent) {
                                    state.currentStudent?.let { "${it.fullName} • Regu ${it.regu}" }
                                        ?: stringResource(R.string.pangkalan_name)
                                } else {
                                    stringResource(R.string.pangkalan_name)
                                },
                                onLogout = viewModel::logout
                            )
                        },
                        bottomBar = {
                            if (!useRail) {
                                if (isStudent) {
                                    StudentBottomBar(
                                        currentTab = state.studentTab,
                                        onSelect = viewModel::selectStudentTab
                                    )
                                } else {
                                    AdminBottomBar(
                                        currentTab = state.adminTab,
                                        pendingDocsCount = state.pendingDocsCount,
                                        onSelect = viewModel::selectAdminTab
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                if (isStudent) {
                                    StudentNavRail(
                                        currentTab = state.studentTab,
                                        onSelect = viewModel::selectStudentTab
                                    )
                                } else {
                                    AdminNavRail(
                                        currentTab = state.adminTab,
                                        pendingDocsCount = state.pendingDocsCount,
                                        onSelect = viewModel::selectAdminTab
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 760.dp)
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    ConnectivityControlBar(
                                        isOffline = state.isOffline,
                                        pendingCount = state.pendingSyncCount,
                                        isSyncing = state.isSyncing,
                                        onToggleOffline = viewModel::toggleSimulatedOffline,
                                        onSyncNow = { viewModel.syncPendingQueue(false) }
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .widthIn(max = 760.dp)
                                ) {
                                    if (isStudent) {
                                        val student = state.currentStudent
                                        if (student != null) {
                                            val myAttendances = remember(state.attendances, student.id) {
                                                state.attendances.filter { it.studentId == student.id }
                                            }
                                            val myUploads = remember(state.documentations, student.id) {
                                                state.documentations.filter { it.studentId == student.id }
                                            }
                                            val monthStats = remember(state.attendances, student) {
                                                viewModel.computeStudentMonthStats(student)
                                            }

                                            Crossfade(
                                                targetState = state.studentTab,
                                                label = "student_tab_fade"
                                            ) { tab ->
                                                when (tab) {
                                                    StudentTab.HOME -> StudentHomeScreen(
                                                        student = student,
                                                        monthStats = monthStats,
                                                        myAttendances = myAttendances,
                                                        upcomingActivities = state.activities,
                                                        recentDocs = state.documentations,
                                                        onNavigateTab = viewModel::selectStudentTab
                                                    )

                                                    StudentTab.ATTENDANCE -> StudentAttendanceScreen(
                                                        student = student,
                                                        myAttendances = myAttendances,
                                                        isOffline = state.isOffline,
                                                        onCheckIn = viewModel::recordStudentAttendance
                                                    )

                                                    StudentTab.MATERIALS -> StudentMaterialsScreen(
                                                        materials = state.materials,
                                                        documentations = state.documentations,
                                                        onToggleComplete = viewModel::toggleMaterialComplete,
                                                        onShowMessage = showMessage
                                                    )

                                                    StudentTab.ACTIVITIES -> StudentActivitiesScreen(
                                                        activities = state.activities
                                                    )

                                                    StudentTab.UPLOAD -> StudentUploadScreen(
                                                        student = student,
                                                        activities = state.activities,
                                                        myUploads = myUploads,
                                                        uploadProgress = state.uploadProgress,
                                                        isOffline = state.isOffline,
                                                        resolveFileMeta = viewModel::resolveFileMeta,
                                                        onStartUpload = viewModel::startResumableUpload,
                                                        onShowMessage = showMessage
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        val topStudents = remember(state.students, state.attendances) {
                                            viewModel.computeTopStudents(3)
                                        }
                                        Crossfade(
                                            targetState = state.adminTab,
                                            label = "admin_tab_fade"
                                        ) { tab ->
                                            when (tab) {
                                                AdminTab.DASHBOARD -> AdminDashboardScreen(
                                                    students = state.students,
                                                    attendances = state.attendances,
                                                    documentations = state.documentations,
                                                    logs = state.logs,
                                                    topStudents = topStudents,
                                                    pendingDocsCount = state.pendingDocsCount,
                                                    onNavigateTab = viewModel::selectAdminTab,
                                                    onShowMessage = showMessage
                                                )

                                                AdminTab.MATERIALS -> AdminMaterialsScreen(
                                                    materials = state.materials,
                                                    onSaveMaterial = viewModel::saveMaterial,
                                                    onDeleteMaterial = viewModel::deleteMaterial
                                                )

                                                AdminTab.STUDENTS -> AdminStudentsScreen(
                                                    students = state.students,
                                                    attendances = state.attendances,
                                                    onSaveStudent = viewModel::saveStudent,
                                                    onDeleteStudent = viewModel::deleteStudent,
                                                    onManualAttendance = viewModel::recordManualAttendance,
                                                    onToggleVerifyAttendance = viewModel::toggleVerifyAttendance
                                                )

                                                AdminTab.ACTIVITIES -> AdminActivitiesScreen(
                                                    activities = state.activities,
                                                    documentations = state.documentations,
                                                    onSaveActivity = viewModel::saveActivity,
                                                    onToggleActivityDone = viewModel::toggleActivityDone,
                                                    onDeleteActivity = viewModel::deleteActivity,
                                                    onApproveDocumentation = viewModel::approveDocumentation,
                                                    onDeleteDocumentation = viewModel::deleteDocumentation
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpramukaTopBar(
    title: String,
    subtitle: String,
    onLogout: () -> Unit
) {
    Surface(
        color = PureWhite.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PangkalanLogo(size = 40.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaroonPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onLogout,
                modifier = Modifier.testTag("logout_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = stringResource(R.string.cd_logout),
                    tint = ScoutBrown
                )
            }
        }
    }
}

private fun studentIcon(tab: StudentTab, selected: Boolean): ImageVector = when (tab) {
    StudentTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    StudentTab.ATTENDANCE -> if (selected) Icons.Filled.EventAvailable else Icons.Outlined.EventAvailable
    StudentTab.MATERIALS -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    StudentTab.ACTIVITIES -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
    StudentTab.UPLOAD -> if (selected) Icons.Filled.CloudUpload else Icons.Outlined.CloudUpload
}

private fun adminIcon(tab: AdminTab, selected: Boolean): ImageVector = when (tab) {
    AdminTab.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
    AdminTab.MATERIALS -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    AdminTab.STUDENTS -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
    AdminTab.ACTIVITIES -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
}

@Composable
private fun StudentBottomBar(
    currentTab: StudentTab,
    onSelect: (StudentTab) -> Unit
) {
    NavigationBar(
        containerColor = PureWhite,
        tonalElevation = 4.dp
    ) {
        StudentTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    Icon(studentIcon(tab, selected), contentDescription = tab.label)
                },
                label = {
                    Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaroonPrimary,
                    selectedTextColor = MaroonPrimary,
                    indicatorColor = MaroonSoft,
                    unselectedIconColor = InkMuted,
                    unselectedTextColor = InkMuted
                ),
                modifier = Modifier.testTag("nav_student_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun AdminBottomBar(
    currentTab: AdminTab,
    pendingDocsCount: Int,
    onSelect: (AdminTab) -> Unit
) {
    NavigationBar(
        containerColor = PureWhite,
        tonalElevation = 4.dp
    ) {
        AdminTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    if (tab == AdminTab.ACTIVITIES && pendingDocsCount > 0) {
                        BadgedBox(
                            badge = { Badge(containerColor = MaroonPrimary) { Text(pendingDocsCount.toString()) } }
                        ) {
                            Icon(adminIcon(tab, selected), contentDescription = tab.label)
                        }
                    } else {
                        Icon(adminIcon(tab, selected), contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaroonPrimary,
                    selectedTextColor = MaroonPrimary,
                    indicatorColor = MaroonSoft,
                    unselectedIconColor = InkMuted,
                    unselectedTextColor = InkMuted
                ),
                modifier = Modifier.testTag("nav_admin_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun StudentNavRail(
    currentTab: StudentTab,
    onSelect: (StudentTab) -> Unit
) {
    NavigationRail(containerColor = PureWhite) {
        StudentTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = { Icon(studentIcon(tab, selected), contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaroonPrimary,
                    selectedTextColor = MaroonPrimary,
                    indicatorColor = MaroonSoft
                )
            )
        }
    }
}

@Composable
private fun AdminNavRail(
    currentTab: AdminTab,
    pendingDocsCount: Int,
    onSelect: (AdminTab) -> Unit
) {
    NavigationRail(containerColor = PureWhite) {
        AdminTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    if (tab == AdminTab.ACTIVITIES && pendingDocsCount > 0) {
                        BadgedBox(
                            badge = { Badge(containerColor = MaroonPrimary) { Text(pendingDocsCount.toString()) } }
                        ) {
                            Icon(adminIcon(tab, selected), contentDescription = tab.label)
                        }
                    } else {
                        Icon(adminIcon(tab, selected), contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaroonPrimary,
                    selectedTextColor = MaroonPrimary,
                    indicatorColor = MaroonSoft
                )
            )
        }
    }
}
