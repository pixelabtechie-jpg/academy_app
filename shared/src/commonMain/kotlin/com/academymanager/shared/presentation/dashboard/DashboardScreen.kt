package com.academymanager.shared.presentation.dashboard

import com.academymanager.shared.presentation.reports.ReportsTabContent

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.toFormattedDate

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import com.academymanager.core.ui.components.GlassPullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.SmallThemeModePillButton
import com.academymanager.core.ui.components.ThemeModePillToggle
import com.academymanager.core.ui.components.WalletPaymentIcon
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.UserRole
import com.academymanager.shared.presentation.batches.BatchListScreen
import com.academymanager.shared.presentation.fees.FeeListScreen
import com.academymanager.shared.presentation.students.StudentListScreen
import kotlinx.coroutines.launch

enum class HomeNavTab(val title: String, val barLabel: String) {
    HOME("Academy Manager", "Home"),
    BATCHES("Batches", "Batches"),
    STUDENTS("Students", "Students"),
    FEES("Fee Management", "Fees"),
    REPORTS("Reports", "Reports")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToStudents: () -> Unit = {},
    onNavigateToBatches: () -> Unit = {},
    onNavigateToFees: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToAddStudent: () -> Unit = {},
    onNavigateToAddBatch: () -> Unit = {},
    onNavigateToCoaches: () -> Unit = {},
    onNavigateToLocations: () -> Unit = {},
    onNavigateToOpsManagers: () -> Unit = {},
    onNavigateToEnquiries: () -> Unit = {},
    onNavigateToStaffAttendance: () -> Unit = {},
    onNavigateToAccountsManager: () -> Unit = {},
    onNavigateToMyAttendance: () -> Unit = {},
    onNavigateToAcademySettings: () -> Unit = {},
    onNavigateToAcademyUpdates: () -> Unit = {},
    onNavigateToOwnerPanel: () -> Unit = {},
    onNavigateToHolidays: () -> Unit = {},
    onNavigateToBilling: () -> Unit = {},
    onNavigateToSubscription: () -> Unit = {},
    onNavigateToCommunicator: () -> Unit = {},
    onNavigateToTournamentFees: () -> Unit = {},
    onNavigateToTournaments: () -> Unit = {},
    onNavigateToUniforms: () -> Unit = {},
    onNavigateToFeeLedger: () -> Unit = {},
    onNavigateToStudentAccounts: () -> Unit = {},
    onNavigateToRegistrationLinks: () -> Unit = {},
    onNavigateToCourses: () -> Unit = {},
    onNavigateToBrowse: () -> Unit = {},
    onNavigateToTrainingSchedules: () -> Unit = {},
    onNavigateToExams: () -> Unit = {},
    onNavigateToBatchSignups: () -> Unit = {},
    onNavigateToAppearanceSettings: () -> Unit = {},
    onNavigateToStudentBulkImport: () -> Unit = {},
    onNavigateToWhatsAppImport: () -> Unit = {},
    onNavigateToTournamentShare: () -> Unit = {},
    onNavigateToDropoutPool: () -> Unit = {},
    onNavigateToFeedback: () -> Unit = {},
    onNavigateToHelpFaq: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onStudentClick: (String) -> Unit = {},
    onFeeClick: (String) -> Unit = {},
    onBatchClick: (String) -> Unit = {},
    onEditBatch: (String) -> Unit = {},
    onMarkAttendance: (String) -> Unit = {},
    onAddEnquiry: (String) -> Unit = {},
    onAddStudentForBatch: (String) -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: DashboardViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val fileExporter = com.academymanager.shared.platform.rememberPlatformFileExporter()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableStateOf(HomeNavTab.HOME) }

    var activeDialogTitle by remember { mutableStateOf<String?>(null) }
    var activeDialogMessage by remember { mutableStateOf<String?>(null) }
    var showNotificationsPopup by remember { mutableStateOf(false) }
    var showAllSectionsSheet by remember { mutableStateOf(false) }

    if (showAllSectionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAllSectionsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            AllSectionsSheetContent(
                uiState = uiState,
                onDismiss = { showAllSectionsSheet = false },
                onSelectSection = { section ->
                    showAllSectionsSheet = false
                    when (section) {
                        "My Attendance" -> onNavigateToMyAttendance()
                        "Students" -> selectedTab = HomeNavTab.STUDENTS
                        "Dropout Pool" -> onNavigateToDropoutPool()
                        "Batches" -> selectedTab = HomeNavTab.BATCHES
                        "Fees" -> selectedTab = HomeNavTab.FEES
                        "Accounts" -> onNavigateToAccountsManager()
                        "Reports" -> selectedTab = HomeNavTab.REPORTS
                        "Team" -> onNavigateToCoaches()
                        "Enquiries" -> onNavigateToEnquiries()
                        "Staff Attendance" -> onNavigateToStaffAttendance()
                        "Communicator" -> onNavigateToCommunicator()
                        "Tournaments" -> onNavigateToTournaments()
                        "Tournament Fee" -> onNavigateToTournamentFees()
                        "Settings" -> onNavigateToAcademySettings()
                        else -> {
                            activeDialogTitle = section
                            activeDialogMessage = "$section module is ready to configure for your academy."
                        }
                    }
                }
            )
        }
    }

    if (showNotificationsPopup) {
        NotificationsPopupDialog(
            activities = uiState.recentActivities,
            onDismiss = { showNotificationsPopup = false },
            onOpenAll = {
                showNotificationsPopup = false
                onNavigateToNotifications()
            }
        )
    }

    if (activeDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { activeDialogTitle = null },
            containerColor = GlassPalette.PureWhite,
            title = {
                Text(
                    text = activeDialogTitle ?: "",
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack
                )
            },
            text = {
                Text(
                    text = activeDialogMessage ?: "",
                    color = GlassPalette.DarkMuted
                )
            },
            confirmButton = {
                TextButton(onClick = { activeDialogTitle = null }) {
                    Text("OK", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AcademyDrawerContent(
                uiState = uiState,
                onClose = { scope.launch { drawerState.close() } },
                onToggleCheckIn = {
                    scope.launch { drawerState.close() }
                    onNavigateToMyAttendance()
                },
                onMenuAction = { action ->
                    scope.launch { drawerState.close() }
                    when (action) {
                        "Students" -> selectedTab = HomeNavTab.STUDENTS
                        "Batches" -> selectedTab = HomeNavTab.BATCHES
                        "Fees" -> selectedTab = HomeNavTab.FEES
                        "Manage Coaches" -> onNavigateToCoaches()
                        "Locations" -> onNavigateToLocations()
                        "Communicator" -> onNavigateToCommunicator()
                        "Enquiries" -> onNavigateToEnquiries()
                        "Staff Attendance" -> onNavigateToStaffAttendance()
                        "Accounts Manager" -> onNavigateToAccountsManager()
                        "Academy Settings" -> onNavigateToAcademySettings()
                        "Owner Panel" -> onNavigateToOwnerPanel()
                        "Billing" -> onNavigateToBilling()
                        "Subscription" -> onNavigateToSubscription()
                        "Tournaments" -> onNavigateToTournaments()
                        "Tournament Fee" -> onNavigateToTournamentFees()
                        "Fee Ledger" -> onNavigateToFeeLedger()
                        "Student Accounts" -> onNavigateToStudentAccounts()
                        "Invite Link" -> onNavigateToRegistrationLinks()
                        "Courses" -> onNavigateToCourses()
                        "Browse" -> onNavigateToBrowse()
                        "Training Schedules" -> onNavigateToTrainingSchedules()
                        "Exams" -> onNavigateToExams()
                        "Batch Signups" -> onNavigateToBatchSignups()
                        "Appearance & Theme" -> onNavigateToAppearanceSettings()
                        "Student Bulk Import" -> onNavigateToStudentBulkImport()
                        "WhatsApp Import" -> onNavigateToWhatsAppImport()
                        "Tournament Share" -> onNavigateToTournamentShare()
                        "Holidays" -> onNavigateToHolidays()
                        "Dropout Pool" -> onNavigateToDropoutPool()
                        "Edit Profile" -> onNavigateToEditProfile()
                        "Give Feedback" -> onNavigateToFeedback()
                        "Help & FAQ" -> onNavigateToHelpFaq()
                        "My Attendance" -> onNavigateToMyAttendance()
                        "Logout" -> {
                            viewModel.signOut(onSignedOut = onLogout)
                        }
                        else -> {
                            activeDialogTitle = action
                            activeDialogMessage = "$action module is ready to configure for your academy."
                        }
                    }
                }
            )
        }
    ) {
        LightGlassBackdrop {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    PersistentShellTopBar(
                        title = selectedTab.title,
                        unreadNotificationCount = uiState.unreadNotificationCount,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onNotifications = { showNotificationsPopup = true }
                    )
                },
                floatingActionButton = {
                    if (selectedTab == HomeNavTab.HOME && uiState.userRole != UserRole.PARENT) {
                        FloatingActionButton(
                            onClick = { showAllSectionsSheet = true },
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "All Sections")
                        }
                    }
                },
                bottomBar = {
                    FloatingGlassBottomBar(
                        uiState = uiState,
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it }
                    )
                }
            ) { innerPadding ->
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(180, easing = FastOutSlowInEasing))
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    label = "navbar_tab_content"
                ) { tab ->
                    when (tab) {
                        HomeNavTab.HOME -> {
                            when {
                                uiState.isLoading -> LoadingScreen()
                                uiState.errorMessage != null -> ErrorScreen(
                                    message = uiState.errorMessage ?: "Failed to load dashboard",
                                    onRetry = { viewModel.refresh() }
                                )
                                else -> ModernHomeContent(
                                    uiState = uiState,
                                    onRefresh = { viewModel.refresh() },
                                    onSelectLocation = { viewModel.selectLocation(it) },
                                    onHideChecklist = { viewModel.hideSetupChecklist() },
                                    onToggleCheckIn = onNavigateToMyAttendance,
                                    onNavigateToStudents = { selectedTab = HomeNavTab.STUDENTS },
                                    onNavigateToAddStudent = onNavigateToAddStudent,
                                    onNavigateToBatches = { selectedTab = HomeNavTab.BATCHES },
                                    onNavigateToAddBatch = onNavigateToAddBatch,
                                    onNavigateToCoaches = onNavigateToCoaches,
                                    onNavigateToLocations = onNavigateToLocations,
                                    onNavigateToOpsManagers = onNavigateToOpsManagers,
                                    onNavigateToStaffAttendance = onNavigateToStaffAttendance,
                                    onNavigateToMyAttendance = onNavigateToMyAttendance,
                                    onNavigateToAcademySettings = onNavigateToAcademySettings,
                                    onNavigateToAcademyUpdates = onNavigateToAcademyUpdates,
                                    onNavigateToOwnerPanel = onNavigateToOwnerPanel,
                                    onNavigateToFees = { selectedTab = HomeNavTab.FEES },
                                    onNavigateToTournaments = onNavigateToTournaments,
                                    onNavigateToUniforms = onNavigateToUniforms,
                                    onBatchClick = onBatchClick,
                                    onShowDialog = { title, msg ->
                                        activeDialogTitle = title
                                        activeDialogMessage = msg
                                    }
                                )
                            }
                        }
                        HomeNavTab.BATCHES -> {
                            BatchListScreen(
                                onBatchClick = onBatchClick,
                                onAddBatchClick = onNavigateToAddBatch,
                                onEditBatch = onEditBatch,
                                onMarkAttendance = onMarkAttendance,
                                onAddEnquiry = onAddEnquiry,
                                onAddStudentForBatch = onAddStudentForBatch,
                                showTopBar = false
                            )
                        }
                        HomeNavTab.STUDENTS -> {
                            StudentListScreen(
                                onStudentClick = onStudentClick,
                                onAddStudentClick = onNavigateToAddStudent,
                                onImportClick = onNavigateToStudentBulkImport,
                                onInviteLinkClick = onNavigateToRegistrationLinks,
                                showTopBar = false
                            )
                        }
                        HomeNavTab.FEES -> {
                            FeeListScreen(
                                onInvoiceClick = onFeeClick,
                                showTopBar = false
                            )
                        }
                        HomeNavTab.REPORTS -> {
                            ReportsTabContent(
                                uiState = uiState,
                                onExportClick = { format ->
                                    val isPdf = format.contains("PDF", ignoreCase = true)
                                    val safeName = format.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "report" }
                                    val content = if (isPdf) {
                                        buildString {
                                            appendLine("Academy Performance Report (${uiState.currentDateFormatted})")
                                            appendLine("Location Filter: ${uiState.selectedLocation}")
                                            appendLine("----------------------------------------")
                                            appendLine("Total Students: ${uiState.stats.totalStudents}")
                                            appendLine("Today's Batches: ${uiState.todayBatches.size}")
                                            appendLine("Coaches: ${uiState.coaches.size}")
                                            appendLine("Total Revenue: INR ${uiState.totalRevenue.toLong()}")
                                            appendLine("Pending Dues: INR ${uiState.pendingDuesAmount.toLong()} (${uiState.pendingDuesCount} invoices)")
                                            if (uiState.todayBatches.isNotEmpty()) {
                                                appendLine()
                                                appendLine("Today's Batches:")
                                                uiState.todayBatches.forEach { b ->
                                                    appendLine("- ${b.name} (${b.schedule.startTime} - ${b.schedule.endTime})")
                                                }
                                            }
                                        }
                                    } else {
                                        buildString {
                                            appendLine("Metric,Value")
                                            appendLine("Date,\"${uiState.currentDateFormatted}\"")
                                            appendLine("Location,\"${uiState.selectedLocation}\"")
                                            appendLine("Total Students,${uiState.stats.totalStudents}")
                                            appendLine("Today's Batches,${uiState.todayBatches.size}")
                                            appendLine("Coaches,${uiState.coaches.size}")
                                            appendLine("Total Revenue,${uiState.totalRevenue}")
                                            appendLine("Pending Dues Amount,${uiState.pendingDuesAmount}")
                                            appendLine("Pending Dues Count,${uiState.pendingDuesCount}")
                                        }
                                    }
                                    fileExporter.exportAndShare(
                                        fileName = "academy_$safeName.${if (isPdf) "pdf" else "csv"}",
                                        mimeType = if (isPdf) "application/pdf" else "text/csv",
                                        content = content
                                    ) { _, msg ->
                                        activeDialogTitle = "Export $format"
                                        activeDialogMessage = msg
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersistentShellTopBar(
    title: String,
    unreadNotificationCount: Int,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                    .border(1.dp, GlassPalette.Hairline, CircleShape)
                    .clickable(onClick = onOpenMenu),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Menu",
                    tint = GlassPalette.ObsidianBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GlassPalette.IceBlue)
                    .border(
                        1.dp,
                        GlassPalette.ElectricBlue.copy(alpha = 0.20f),
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = GlassPalette.ElectricBlue,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ElectricBlue
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            SmallThemeModePillButton()
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                    .border(1.dp, GlassPalette.Hairline, CircleShape)
                    .clickable(onClick = onNotifications),
                contentAlignment = Alignment.Center
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotificationCount > 0) {
                            Badge(containerColor = GlassPalette.ElectricBlue) {
                                Text(
                                    text = unreadNotificationCount.coerceAtMost(99).toString(),
                                    color = Color.White,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = GlassPalette.ObsidianBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(GlassPalette.ElectricBlue)
                    .clickable(onClick = onOpenMenu),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AM",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ModernHomeContent(
    uiState: DashboardUiState,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit,
    onSelectLocation: (String) -> Unit,
    onHideChecklist: () -> Unit,
    onToggleCheckIn: () -> Unit,
    onNavigateToStudents: () -> Unit,
    onNavigateToAddStudent: () -> Unit,
    onNavigateToBatches: () -> Unit,
    onNavigateToAddBatch: () -> Unit,
    onNavigateToCoaches: () -> Unit,
    onNavigateToLocations: () -> Unit,
    onNavigateToOpsManagers: () -> Unit,
    onNavigateToStaffAttendance: () -> Unit,
    onNavigateToMyAttendance: () -> Unit,
    onNavigateToAcademySettings: () -> Unit,
    onNavigateToAcademyUpdates: () -> Unit,
    onNavigateToOwnerPanel: () -> Unit,
    onNavigateToFees: () -> Unit,
    onNavigateToTournaments: () -> Unit,
    onNavigateToUniforms: () -> Unit,
    onBatchClick: (String) -> Unit,
    onShowDialog: (String, String) -> Unit
) {
    val roleLabel = when (uiState.userRole) {
        UserRole.OWNER -> "Owner"
        UserRole.COACH -> "Coach"
        UserRole.PARENT -> "Parent"
        UserRole.STUDENT -> "Student"
    }

    GlassPullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // 1. Editorial Greeting Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${uiState.greeting}, $roleLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlassPalette.DarkMuted
                    )
                    Text(
                        text = "Academy Pulse",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                }
                Text(
                    text = uiState.currentDateFormatted,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = GlassPalette.DarkMuted
                )
            }
        }

        if (uiState.unavailable.isNotEmpty()) {
            item {
                Text(
                    text = "Couldn't load ${uiState.unavailable.joinToString()}. You may not have access, or the server didn't answer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDC2626),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // 2. Hero Electric-Blue Bento Overview Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)
                        )
                    )
            ) {
                // Subtle glossy bubble inside hero card
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = (-30).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                )

                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.userRole == UserRole.OWNER) "Revenue & Operations" else "Today's Overview",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        if (uiState.userRole == UserRole.COACH) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .clickable(onClick = onToggleCheckIn)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (uiState.isCheckedIn) "● Checked In" else "Check In →",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (uiState.userRole == UserRole.OWNER) {
                        Text(
                            text = "₹${uiState.totalRevenue.toInt()}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Collected · ₹${uiState.pendingDuesAmount.toInt()} pending dues",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    val sportsCount = uiState.todayBatches
                        .map { it.sport.trim() }
                        .filter { it.isNotBlank() }
                        .distinct()
                        .size
                        .coerceAtLeast(1)

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (uiState.hasPermission("STUDENTS")) {
                            item {
                                HeroMiniMetric(
                                    value = uiState.stats.totalStudents.toString(),
                                    label = "Students",
                                    onClick = onNavigateToStudents,
                                    modifier = Modifier.width(96.dp)
                                )
                            }
                        }
                        if (uiState.hasPermission("BATCHES")) {
                            item {
                                HeroMiniMetric(
                                    value = uiState.stats.todayBatchCount.coerceAtLeast(uiState.todayBatches.size).toString(),
                                    label = "Batches",
                                    onClick = onNavigateToBatches,
                                    modifier = Modifier.width(96.dp)
                                )
                            }
                        }
                        if (uiState.hasPermission("SUB_ACADEMIES")) {
                            item {
                                HeroMiniMetric(
                                    value = (uiState.locations.size - 1).coerceAtLeast(0).toString(),
                                    label = "Locations",
                                    onClick = onNavigateToLocations,
                                    modifier = Modifier.width(96.dp)
                                )
                            }
                        }
                        if (uiState.hasPermission("COACHES")) {
                            item {
                                HeroMiniMetric(
                                    value = uiState.coaches.size.toString(),
                                    label = "Coaches",
                                    onClick = onNavigateToCoaches,
                                    modifier = Modifier.width(96.dp)
                                )
                            }
                        }
                        if (uiState.hasPermission("BATCHES")) {
                            item {
                                HeroMiniMetric(
                                    value = sportsCount.toString(),
                                    label = "Sports",
                                    onClick = onNavigateToBatches,
                                    modifier = Modifier.width(96.dp)
                                )
                            }
                        }
                        if (uiState.userRole != UserRole.COACH && uiState.hasPermission("FEES")) {
                            item {
                                HeroMiniMetric(
                                    value = uiState.pendingDuesCount.toString(),
                                    label = "Fees Pending",
                                    onClick = onNavigateToFees,
                                    modifier = Modifier.width(104.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2b. Coach Geofence Check-In Banner (prominent at top for coaches)
        if (uiState.userRole == UserRole.COACH) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clickable(onClick = onNavigateToMyAttendance),
                    cornerRadius = 20.dp,
                    alpha = 0.90f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (uiState.isCheckedIn) GlassPalette.SuccessTint else GlassPalette.IceBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = if (uiState.isCheckedIn) Color(0xFF059669) else GlassPalette.ElectricBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isCheckedIn) "Geofence Checked In" else "Geofence Check-In",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GlassPalette.ObsidianBlack
                            )
                            Text(
                                text = uiState.checkInTime?.let { "Checked in today at $it" } ?: "Tap to mark your location attendance",
                                fontSize = 12.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (uiState.isCheckedIn) GlassPalette.SuccessTint else GlassPalette.ElectricBlue)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (uiState.isCheckedIn) "View →" else "Check In →",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.isCheckedIn) Color(0xFF059669) else Color.White
                            )
                        }
                    }
                }
            }
        }

        // 3. Location Filter Pills
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.locations) { loc ->
                    val selected = loc == uiState.selectedLocation
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.82f)
                            )
                            .border(
                                1.dp,
                                if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                RoundedCornerShape(50)
                            )
                            .clickable { onSelectLocation(loc) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = if (selected) Color.White else GlassPalette.ElectricBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = loc,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else GlassPalette.ObsidianBlack
                            )
                        }
                    }
                }
            }
        }

        // 4. Bento Quick Actions (filtered by role & permissions)
        if (uiState.userRole != UserRole.PARENT) {
            val quickActions = buildList {
                if (uiState.userRole == UserRole.COACH) {
                    add(Triple("My Attendance", "Geofenced check-in", Icons.Default.LocationOn) to onNavigateToMyAttendance)
                }
                if (uiState.hasPermission("SUB_ACADEMIES", "CREATE")) {
                    add(Triple("Add Location", "New training venue", Icons.Default.LocationOn) to onNavigateToLocations)
                }
                if (uiState.hasPermission("COACHES", "CREATE")) {
                    add(Triple("Add Coach", "Invite new staff", Icons.Default.Person) to onNavigateToCoaches)
                }
                if (uiState.hasPermission("STUDENTS", "CREATE")) {
                    add(Triple("Add Student", "Enroll new member", Icons.Default.Face) to onNavigateToAddStudent)
                }
                if (uiState.hasPermission("FEES")) {
                    add(Triple("Collect Fee", "Record payment", WalletPaymentIcon) to onNavigateToFees)
                }
                if (uiState.hasPermission("BATCHES")) {
                    add(Triple("Batches", "View schedule", Icons.Default.DateRange) to onNavigateToBatches)
                }
                if (uiState.hasPermission("ATTENDANCE") || uiState.hasPermission("BATCHES")) {
                    add(Triple("Mark Attendance", "Record today's session", Icons.Default.CheckCircle) to onNavigateToBatches)
                }
                if (uiState.hasPermission("MANAGERS")) {
                    add(Triple("Ops Managers", "Delegate operations", Icons.Default.AccountBox) to onNavigateToOpsManagers)
                }
                if (uiState.hasPermission("TOURNAMENTS")) {
                    add(Triple("Tournaments", "Events & brackets", Icons.Default.Star) to onNavigateToTournaments)
                }
                if (uiState.hasPermission("FEES") || uiState.hasPermission("STUDENTS")) {
                    add(Triple("Uniforms", "Uniform fees & kits", Icons.Default.ShoppingCart) to onNavigateToUniforms)
                }
            }
            if (quickActions.isNotEmpty()) {
                item {
                    SectionHeader(title = "Quick Actions")
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        quickActions.chunked(2).forEach { rowItems ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowItems.forEach { (meta, action) ->
                                    BentoActionTile(
                                        title = meta.first,
                                        subtitle = meta.second,
                                        icon = meta.third,
                                        onClick = action,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Onboarding Checklist (Compact Glass Card for Owner)
        if (uiState.userRole == UserRole.OWNER && uiState.showSetupChecklist) {
            item {
                OnboardingChecklistCard(
                    onHide = onHideChecklist,
                    onSetupPayments = {
                        onShowDialog(
                            "Payment Gateway",
                            "Simulated Razorpay / UPI checkout is already enabled in the Fees module."
                        )
                    }
                )
            }
        }

        // 6. Today's Batches Carousel
        if (uiState.hasPermission("BATCHES")) {
            item {
                SectionHeader(title = "Today's Batches", actionText = "View All →", onAction = onNavigateToBatches)
                Spacer(modifier = Modifier.height(10.dp))
                if (uiState.todayBatches.isEmpty()) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        cornerRadius = 20.dp,
                        alpha = 0.80f
                    ) {
                        Text(
                            text = "No batches scheduled for today.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GlassPalette.DarkMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.todayBatches) { batch ->
                            BatchGlassCard(batch = batch, onClick = { onBatchClick(batch.id) })
                        }
                    }
                }
            }
        }

        // 7. My Attendance (coaches check in against the academy geofence)
        if (uiState.userRole == UserRole.COACH) {
            item {
                SectionHeader(
                    title = "My Attendance",
                    actionText = "View All >",
                    onAction = onNavigateToMyAttendance
                )
                Spacer(modifier = Modifier.height(10.dp))
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clickable(onClick = onNavigateToMyAttendance),
                    cornerRadius = 18.dp,
                    alpha = 0.86f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = uiState.checkInTime?.let { "Checked in today at $it" } ?: "Not checked in today",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = GlassPalette.ObsidianBlack,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
                    }
                }
            }
        }

        // 8. Owner Panel Banner
        if (uiState.userRole == UserRole.OWNER && (uiState.hasPermission("SETTINGS") || uiState.hasPermission("USERS"))) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(GlassPalette.SlateBlack, GlassPalette.DeepNavy)
                            )
                        )
                        .clickable(onClick = onNavigateToOwnerPanel)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Settings, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Owner Panel", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        Text("Locations · Permissions · Settings", fontSize = 11.sp, color = Color.White.copy(alpha = 0.78f))
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
                }
            }
        }

        // 9. Your Coaches
        if (uiState.userRole == UserRole.OWNER) {
            item {
                SectionHeader(
                    title = "Your Coaches",
                    actionText = "Manage >",
                    onAction = onNavigateToCoaches
                )
                Spacer(modifier = Modifier.height(10.dp))
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    cornerRadius = 22.dp,
                    alpha = 0.86f
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        val coachesToShow = uiState.coaches.take(3)
                        if (coachesToShow.isEmpty()) {
                            Text(
                                text = "No coaches added yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GlassPalette.DarkMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        } else {
                            coachesToShow.forEachIndexed { idx, coach ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onNavigateToCoaches)
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(GlassPalette.ElectricBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = coach.name.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(coach.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                        Text(
                                            text = coach.phone.ifBlank { "Academy Coach" },
                                            fontSize = 11.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(GlassPalette.SuccessTint)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Active", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                                    }
                                }
                                if (idx < coachesToShow.lastIndex) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = GlassPalette.Hairline.copy(alpha = 0.6f))
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = GlassPalette.Hairline.copy(alpha = 0.6f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToCoaches)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add new coach", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ElectricBlue)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.ElectricBlue)
                        }
                    }
                }
            }
        }

        // 10. Latest Academy Updates
        item {
            SectionHeader(
                title = "Latest Academy Updates",
                actionText = "View All >",
                onAction = onNavigateToAcademyUpdates
            )
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                cornerRadius = 22.dp,
                alpha = 0.86f
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    if (uiState.latestUpdates.isEmpty()) {
                        Text(
                            text = "No updates yet.",
                            fontSize = 13.sp,
                            color = GlassPalette.DarkMuted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    uiState.latestUpdates.forEachIndexed { idx, (title, date) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToAcademyUpdates)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📢", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                Text(date, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
                        }
                        if (idx < uiState.latestUpdates.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = GlassPalette.Hairline.copy(alpha = 0.6f))
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = GlassPalette.Hairline.copy(alpha = 0.6f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onNavigateToAcademyUpdates)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "View All Updates →",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = GlassPalette.ElectricBlue
                        )
                    }
                }
            }
        }
    }
    }
}

/**
 * Modern Floating Pill Glass Navigation Bar aligned with White/Blue/Black theme.
 */
@Composable
private fun FloatingGlassBottomBar(
    uiState: DashboardUiState,
    selectedTab: HomeNavTab,
    onSelectTab: (HomeNavTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = GlassPalette.ElectricBlue.copy(alpha = 0.16f),
                    spotColor = GlassPalette.ElectricBlue.copy(alpha = 0.18f)
                )
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            GlassPalette.PureWhite.copy(alpha = 0.94f),
                            GlassPalette.PureWhite.copy(alpha = 0.86f)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White,
                            GlassPalette.SkyGlow.copy(alpha = 0.45f),
                            GlassPalette.Hairline
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingNavItem(
                icon = Icons.Default.Home,
                label = HomeNavTab.HOME.barLabel,
                selected = selectedTab == HomeNavTab.HOME,
                onClick = { onSelectTab(HomeNavTab.HOME) }
            )
            if (uiState.hasPermission("BATCHES")) {
                FloatingNavItem(
                    icon = Icons.Default.DateRange,
                    label = HomeNavTab.BATCHES.barLabel,
                    selected = selectedTab == HomeNavTab.BATCHES,
                    onClick = { onSelectTab(HomeNavTab.BATCHES) }
                )
            }
            if (uiState.userRole != UserRole.PARENT && uiState.hasPermission("STUDENTS")) {
                FloatingNavItem(
                    icon = Icons.Default.Face,
                    label = HomeNavTab.STUDENTS.barLabel,
                    selected = selectedTab == HomeNavTab.STUDENTS,
                    onClick = { onSelectTab(HomeNavTab.STUDENTS) }
                )
            }
            if (uiState.hasPermission("FEES")) {
                FloatingNavItem(
                    icon = WalletPaymentIcon,
                    label = HomeNavTab.FEES.barLabel,
                    selected = selectedTab == HomeNavTab.FEES,
                    onClick = { onSelectTab(HomeNavTab.FEES) }
                )
            }
            if (uiState.hasPermission("REPORTS")) {
                FloatingNavItem(
                    icon = Icons.AutoMirrored.Filled.List,
                    label = HomeNavTab.REPORTS.barLabel,
                    selected = selectedTab == HomeNavTab.REPORTS,
                    onClick = { onSelectTab(HomeNavTab.REPORTS) }
                )
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) GlassPalette.ElectricBlue else Color.Transparent,
        animationSpec = tween(220),
        label = "nav_bg"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) Color.White else GlassPalette.DarkMuted,
        animationSpec = tween(220),
        label = "nav_tint"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (selected) 14.dp else 10.dp,
                vertical = 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        if (selected) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeroMiniMetric(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun CountDetailGlassCard(
    icon: ImageVector,
    count: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 18.dp,
        alpha = 0.84f
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GlassPalette.IceBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = GlassPalette.ElectricBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = count,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = GlassPalette.ObsidianBlack
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = GlassPalette.DarkMuted,
                letterSpacing = 0.6.sp,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun BentoActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 20.dp,
        alpha = 0.82f
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GlassPalette.IceBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = GlassPalette.ElectricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = GlassPalette.MutedSlate,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = GlassPalette.ObsidianBlack
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = GlassPalette.DarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BatchGlassCard(batch: Batch, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        alpha = 0.82f
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AcademySportIcon(sport = batch.sport)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = batch.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${batch.schedule.startTime} - ${batch.schedule.endTime}",
                style = MaterialTheme.typography.bodySmall,
                color = GlassPalette.DarkMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GlassPalette.IceBlue)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = batch.courtId.ifBlank { "Court 1" },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = GlassPalette.ElectricBlue
                )
            }
        }
    }
}

@Composable
private fun OnboardingChecklistCard(
    onHide: () -> Unit,
    onSetupPayments: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        cornerRadius = 22.dp,
        alpha = 0.80f
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Get your academy live",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack
                )
                Text(
                    text = "5 of 6 done",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassPalette.ElectricBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { 5f / 6f },
                color = GlassPalette.ElectricBlue,
                trackColor = GlassPalette.Hairline,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = GlassPalette.ElectricBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Connect Payment Gateway",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = GlassPalette.ObsidianBlack
                    )
                }
                Button(
                    onClick = onSetupPayments,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Set up", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = onHide,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, GlassPalette.Hairline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = GlassPalette.PureWhite,
                    contentColor = GlassPalette.DarkMuted
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                modifier = Modifier
                    .align(Alignment.End)
                    .height(28.dp)
            ) {
                Text("Hide", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = GlassPalette.ObsidianBlack
        )
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = GlassPalette.ElectricBlue,
                modifier = Modifier.clickable(onClick = onAction)
            )
        }
    }
}

@Composable
private fun AcademyDrawerContent(
    uiState: DashboardUiState,
    onClose: () -> Unit,
    onToggleCheckIn: () -> Unit,
    onMenuAction: (String) -> Unit
) {
    val roleLabel = when (uiState.userRole) {
        UserRole.OWNER -> "Owner"
        UserRole.COACH -> "Coach"
        UserRole.PARENT -> "Parent"
        UserRole.STUDENT -> "Student"
    }

    ModalDrawerSheet(
        drawerContainerColor = GlassPalette.CoolWhite,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier.width(316.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar: Brand Pill + Circular Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GlassPalette.IceBlue)
                        .border(
                            1.dp,
                            GlassPalette.ElectricBlue.copy(alpha = 0.22f),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = GlassPalette.ElectricBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "MENU",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = GlassPalette.ElectricBlue
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.PureWhite)
                        .border(1.dp, GlassPalette.Hairline, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Menu",
                        tint = GlassPalette.ObsidianBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Modern Electric-Blue Profile Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 26.dp, y = (-26).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.20f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "AM",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Academy Manager",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$roleLabel · Champions Sports",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (uiState.userRole == UserRole.COACH) {
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.18f))
                                .clickable(onClick = onToggleCheckIn)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (uiState.isCheckedIn) Color(0xFF4ADE80)
                                        else Color(0xFFFCA5A5)
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.isCheckedIn) {
                                    "Checked in · ${uiState.checkInTime}"
                                } else {
                                    "Tap to Check In →"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Appearance: light / dark pill toggle
            DrawerSectionLabel("APPEARANCE")
            ThemeModePillToggle()

            // Section 1: Management (Owner)
            val canSeeAdminPanel = uiState.hasPermission("SETTINGS") || uiState.hasPermission("USERS")
            val canSeeBilling = uiState.hasPermission("BILLING") || uiState.hasPermission("SETTINGS")
            val canSeeCoaches = uiState.hasPermission("COACHES")
            val canSeeLocations = uiState.hasPermission("SUB_ACADEMIES") || uiState.hasPermission("LOCATIONS")
            val canSeeFees = uiState.hasPermission("FEES")
            val hasAnyManagement = uiState.userRole == UserRole.OWNER &&
                (canSeeAdminPanel || canSeeBilling || canSeeCoaches || canSeeLocations || canSeeFees)
            if (hasAnyManagement) {
                DrawerSectionLabel("MANAGEMENT")
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    alpha = 0.90f
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        var hasMgmtItem = false
                        if (canSeeAdminPanel) {
                            DrawerMenuItem(
                                icon = Icons.Default.CheckCircle,
                                title = "Owner Panel",
                                subtitle = "Permissions & academy control",
                                isHighlighted = true
                            ) { onMenuAction("Owner Panel") }
                            hasMgmtItem = true
                        }
                        if (canSeeBilling) {
                            if (hasMgmtItem) DrawerDivider()
                            DrawerMenuItem(
                                icon = WalletPaymentIcon,
                                title = "Billing",
                                subtitle = "Plans & monthly invoices"
                            ) { onMenuAction("Billing") }
                            DrawerDivider()
                            DrawerMenuItem(
                                icon = Icons.Default.Star,
                                title = "Subscription",
                                subtitle = "Add-ons & plan usage"
                            ) { onMenuAction("Subscription") }
                            hasMgmtItem = true
                        }
                        if (canSeeCoaches) {
                            if (hasMgmtItem) DrawerDivider()
                            DrawerMenuItem(
                                icon = Icons.Default.Person,
                                title = "Manage Coaches",
                                subtitle = "${uiState.coaches.size} coaches in academy"
                            ) { onMenuAction("Manage Coaches") }
                            hasMgmtItem = true
                        }
                        if (canSeeLocations) {
                            if (hasMgmtItem) DrawerDivider()
                            DrawerMenuItem(
                                icon = Icons.Default.LocationOn,
                                title = "Locations",
                                subtitle = "Venues & geofence setup"
                            ) { onMenuAction("Locations") }
                            hasMgmtItem = true
                        }
                        if (canSeeFees) {
                            if (hasMgmtItem) DrawerDivider()
                            DrawerMenuItem(
                                icon = WalletPaymentIcon,
                                title = "Fee Payments",
                                subtitle = "Collect & track student fees"
                            ) { onMenuAction("Fees") }
                        }
                    }
                }
            }

            // Section 2: Operations
            DrawerSectionLabel("OPERATIONS")
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.90f
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    var hasOpsItem = false
                    if (uiState.userRole == UserRole.COACH) {
                        DrawerMenuItem(
                            icon = Icons.Default.LocationOn,
                            title = "My Attendance",
                            subtitle = "Geofenced check-in"
                        ) { onMenuAction("My Attendance") }
                        hasOpsItem = true
                    }
                    if (uiState.hasPermission("STAFF_ATTENDANCE")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.CheckCircle,
                            title = "Staff Attendance",
                            subtitle = "Mark coaches & ops attendance"
                        ) { onMenuAction("Staff Attendance") }
                        hasOpsItem = true
                    }
                    if (uiState.hasPermission("ACCOUNTS")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = WalletPaymentIcon,
                            title = "Accounts Manager",
                            subtitle = "Income, expenses & reports"
                        ) { onMenuAction("Accounts Manager") }
                        hasOpsItem = true
                    }
                    if (uiState.hasPermission("BATCHES")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.DateRange,
                            title = "Batches",
                            subtitle = "Schedules & timetables"
                        ) { onMenuAction("Batches") }
                        hasOpsItem = true
                    }
                    if (uiState.userRole != UserRole.PARENT && uiState.hasPermission("STUDENTS")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.Face,
                            title = "Students",
                            subtitle = "Enrolled athletes"
                        ) { onMenuAction("Students") }
                        hasOpsItem = true
                    }
                    if (uiState.userRole == UserRole.COACH || uiState.hasPermission("NOTIFICATIONS")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.Notifications,
                            title = "Communicator",
                            subtitle = "Notices & announcements"
                        ) { onMenuAction("Communicator") }
                        hasOpsItem = true
                    }
                    if (uiState.hasPermission("FEES")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = WalletPaymentIcon,
                            title = "Fee Ledger",
                            subtitle = "Adjustments & waivers"
                        ) { onMenuAction("Fee Ledger") }
                        hasOpsItem = true
                    }
                    if (uiState.hasPermission("STUDENTS")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.Person,
                            title = "Student Accounts",
                            subtitle = "Logins & password reset"
                        ) { onMenuAction("Student Accounts") }
                        hasOpsItem = true
                    }
                    if (uiState.userRole == UserRole.COACH || uiState.hasPermission("STUDENTS")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.Add,
                            title = "Invite Link",
                            subtitle = "Send link to student"
                        ) { onMenuAction("Invite Link") }
                        hasOpsItem = true
                    }
                    if (uiState.hasPermission("COURSES") || uiState.hasPermission("BATCHES")) {
                        if (hasOpsItem) DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.DateRange,
                            title = "Courses",
                            subtitle = "Training tracks"
                        ) { onMenuAction("Courses") }
                        hasOpsItem = true
                    }
                    if (hasOpsItem) DrawerDivider()
                    DrawerMenuItem(
                        icon = Icons.Default.Search,
                        title = "Browse",
                        subtitle = "Global search"
                    ) { onMenuAction("Browse") }
                    if (uiState.hasPermission("BATCHES")) {
                        DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.DateRange,
                            title = "Training Schedules",
                            subtitle = "Drill plans & sessions"
                        ) { onMenuAction("Training Schedules") }
                        DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.CheckCircle,
                            title = "Exams",
                            subtitle = "Assessments & marks"
                        ) { onMenuAction("Exams") }
                    }
                    if (uiState.hasPermission("TOURNAMENTS")) {
                        DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.Star,
                            title = "Tournament Share",
                            subtitle = "Public registration links"
                        ) { onMenuAction("Tournament Share") }
                    }
                }
            }

            // Section 3: Academy & Support
            DrawerSectionLabel("ACADEMY & SUPPORT")
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.90f
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    var hasSupportItem = false
                    if (uiState.hasPermission("ENQUIRIES")) {
                        DrawerMenuItem(Icons.Default.Person, "Enquiries", "Track leads & follow ups") { onMenuAction("Enquiries") }
                        hasSupportItem = true
                    }
                    if (uiState.hasPermission("HOLIDAYS")) {
                        if (hasSupportItem) DrawerDivider()
                        DrawerMenuItem(Icons.Default.DateRange, "Holidays", "Academy off-days") { onMenuAction("Holidays") }
                        hasSupportItem = true
                    }
                    if (uiState.hasPermission("TOURNAMENTS")) {
                        if (hasSupportItem) DrawerDivider()
                        DrawerMenuItem(Icons.Default.Star, "Tournaments", "Events across sports") { onMenuAction("Tournaments") }
                        DrawerDivider()
                        DrawerMenuItem(WalletPaymentIcon, "Tournament Fee", "Split cost across players") { onMenuAction("Tournament Fee") }
                        hasSupportItem = true
                    }
                    if (uiState.hasPermission("SETTINGS")) {
                        if (hasSupportItem) DrawerDivider()
                        DrawerMenuItem(Icons.Default.Settings, "Academy Settings", null) { onMenuAction("Academy Settings") }
                        hasSupportItem = true
                    }
                    if (hasSupportItem) DrawerDivider()
                    DrawerMenuItem(Icons.Default.Edit, "Edit Profile", null) { onMenuAction("Edit Profile") }
                    DrawerDivider()
                    DrawerMenuItem(Icons.Default.Info, "Give Feedback", null) { onMenuAction("Give Feedback") }
                    DrawerDivider()
                    DrawerMenuItem(Icons.Default.Info, "Help & FAQ", "Guides & support") { onMenuAction("Help & FAQ") }
                }
            }

            // Modern Logout Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassPalette.DangerTint)
                    .border(1.dp, GlassPalette.DangerBorder, RoundedCornerShape(16.dp))
                    .clickable { onMenuAction("Logout") }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Logout",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Logout",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFDC2626)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = GlassPalette.DarkMuted,
        letterSpacing = 0.9.sp,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun DrawerDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 14.dp),
        color = GlassPalette.Hairline
    )
}

@Composable
private fun DrawerMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    isHighlighted: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isHighlighted) GlassPalette.ElectricBlue else GlassPalette.IceBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isHighlighted) Color.White else GlassPalette.ElectricBlue,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = GlassPalette.ObsidianBlack
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassPalette.DarkMuted
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = GlassPalette.MutedSlate
        )
    }
}

@Composable
private fun NotificationsPopupDialog(
    activities: List<DashboardActivity>,
    onDismiss: () -> Unit,
    onOpenAll: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            alpha = 0.96f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (activities.isEmpty()) {
                        Text("Nothing new.", color = GlassPalette.DarkMuted, fontSize = 13.sp)
                    }
                    activities.forEachIndexed { index, activity ->
                        val isOverdue = activity.type == ActivityType.OVERDUE
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isOverdue) GlassPalette.DangerTintStrong else GlassPalette.IceBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isOverdue) Icons.Default.Info else WalletPaymentIcon,
                                    contentDescription = null,
                                    tint = if (isOverdue) Color(0xFFDC2626) else GlassPalette.ElectricBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activity.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ObsidianBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${activity.subtitle} · ${activity.formattedTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                        }
                        if (index < activities.lastIndex) {
                            HorizontalDivider(color = GlassPalette.Hairline.copy(alpha = 0.6f))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassPalette.IceBlue)
                        .clickable(onClick = onOpenAll)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View All & Announcements",
                        color = GlassPalette.ElectricBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AllSectionsSheetContent(
    uiState: DashboardUiState,
    onDismiss: () -> Unit,
    onSelectSection: (String) -> Unit
) {
    val allItems = remember(uiState.userRole, uiState.permissions, uiState.permissionsLoaded) {
        buildList {
            if (uiState.userRole == UserRole.COACH) {
                add(Triple("My Attendance", Icons.Default.LocationOn, Color(0xFF059669)))
            }
            if (uiState.userRole != UserRole.PARENT && uiState.hasPermission("STUDENTS")) {
                add(Triple("Students", Icons.Default.Face, GlassPalette.ElectricBlue))
            }
            if (uiState.hasPermission("BATCHES")) {
                add(Triple("Batches", Icons.Default.DateRange, Color(0xFF10B981)))
            }
            if (uiState.hasPermission("FEES")) {
                add(Triple("Fees", WalletPaymentIcon, GlassPalette.PurpleAccent))
            }
            if (uiState.hasPermission("REPORTS")) {
                add(Triple("Reports", Icons.AutoMirrored.Filled.List, Color(0xFFEA580C)))
            }
            if (uiState.hasPermission("COACHES")) {
                add(Triple("Team", Icons.Default.Person, Color(0xFF0D9488)))
            }
            if (uiState.hasPermission("ENQUIRIES")) {
                add(Triple("Enquiries", Icons.Default.Notifications, GlassPalette.PurpleAccent))
            }
            if (uiState.hasPermission("TOURNAMENTS")) {
                add(Triple("Tournaments", Icons.Default.Star, Color(0xFFD97706)))
            }
            if (uiState.hasPermission("STAFF_ATTENDANCE")) {
                add(Triple("Staff Attendance", Icons.Default.CheckCircle, GlassPalette.ElectricBlue))
            }
            if (uiState.hasPermission("ACCOUNTS")) {
                add(Triple("Accounts", WalletPaymentIcon, Color(0xFF059669)))
            }
            if (uiState.userRole == UserRole.COACH || uiState.hasPermission("NOTIFICATIONS")) {
                add(Triple("Communicator", Icons.Default.Notifications, Color(0xFFEA580C)))
            }
            if (uiState.userRole == UserRole.OWNER && uiState.hasPermission("STUDENTS")) {
                add(Triple("Dropout Pool", Icons.Default.Close, Color(0xFFDC2626)))
            }
            if (uiState.hasPermission("SETTINGS")) {
                add(Triple("Settings", Icons.Default.Settings, GlassPalette.DarkMuted))
            }
        }
    }
    val sections = remember(allItems) { allItems.chunked(4) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "All Sections",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlassPalette.ObsidianBlack
                )
                Text(
                    text = "${allItems.size} accessible areas",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassPalette.DarkMuted
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(GlassPalette.SubtleFill)
            ) {
                Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
            }
        }

        sections.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { (label, icon, tint) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(GlassPalette.CoolWhite)
                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(18.dp))
                            .clickable { onSelectSection(label) }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
                        }
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}