package com.academymanager.shared.presentation.dashboard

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
    onNavigateToDropoutPool: () -> Unit = {},
    onNavigateToFeedback: () -> Unit = {},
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
                onDismiss = { showAllSectionsSheet = false },
                onSelectSection = { section ->
                    showAllSectionsSheet = false
                    when (section) {
                        "Students" -> selectedTab = HomeNavTab.STUDENTS
                        "Dropout Pool" -> onNavigateToDropoutPool()
                        "Batches" -> selectedTab = HomeNavTab.BATCHES
                        "Fees", "Accounts" -> selectedTab = HomeNavTab.FEES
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
                onToggleCheckIn = { viewModel.toggleCheckIn() },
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
                        "Academy Settings" -> onNavigateToAcademySettings()
                        "Owner Panel" -> onNavigateToOwnerPanel()
                        "Billing" -> onNavigateToBilling()
                        "Subscription" -> onNavigateToSubscription()
                        "Tournaments" -> onNavigateToTournaments()
                        "Tournament Fee" -> onNavigateToTournamentFees()
                        "Holidays" -> onNavigateToHolidays()
                        "Dropout Pool" -> onNavigateToDropoutPool()
                        "Edit Profile" -> onNavigateToEditProfile()
                        "Give Feedback", "Help & FAQ" -> onNavigateToFeedback()
                        "My Attendance" -> onNavigateToMyAttendance()
                        "Logout" -> {
                            viewModel.signOut()
                            onLogout()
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
                        role = uiState.userRole,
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
                                    onSelectLocation = { viewModel.selectLocation(it) },
                                    onHideChecklist = { viewModel.hideSetupChecklist() },
                                    onToggleCheckIn = { viewModel.toggleCheckIn() },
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
                                    activeDialogTitle = "Export $format"
                                    activeDialogMessage =
                                        "$format report prepared for ${uiState.stats.totalStudents} students and ₹${uiState.totalRevenue.toInt()} collected."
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
    onBatchClick: (String) -> Unit,
    onShowDialog: (String, String) -> Unit
) {
    val roleLabel = when (uiState.userRole) {
        UserRole.OWNER -> "Owner"
        UserRole.COACH -> "Coach"
        UserRole.PARENT -> "Parent"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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
                        item {
                            HeroMiniMetric(
                                value = uiState.stats.totalStudents.toString(),
                                label = "Students",
                                onClick = onNavigateToStudents,
                                modifier = Modifier.width(96.dp)
                            )
                        }
                        item {
                            HeroMiniMetric(
                                value = uiState.stats.todayBatchCount.coerceAtLeast(uiState.todayBatches.size).toString(),
                                label = "Batches",
                                onClick = onNavigateToBatches,
                                modifier = Modifier.width(96.dp)
                            )
                        }
                        item {
                            HeroMiniMetric(
                                value = (uiState.locations.size - 1).coerceAtLeast(1).toString(),
                                label = "Locations",
                                onClick = onNavigateToLocations,
                                modifier = Modifier.width(96.dp)
                            )
                        }
                        item {
                            HeroMiniMetric(
                                value = uiState.coaches.size.toString(),
                                label = "Coaches",
                                onClick = onNavigateToCoaches,
                                modifier = Modifier.width(96.dp)
                            )
                        }
                        item {
                            HeroMiniMetric(
                                value = sportsCount.toString(),
                                label = "Sports",
                                onClick = onNavigateToBatches,
                                modifier = Modifier.width(96.dp)
                            )
                        }
                        if (uiState.userRole != UserRole.COACH) {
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

        // 4. Bento Quick Actions (2x3 Frosted White Glass + Blue Accents)
        if (uiState.userRole != UserRole.PARENT) {
            item {
                SectionHeader(title = "Quick Actions")
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BentoActionTile(
                            title = "Add Location",
                            subtitle = "New training venue",
                            icon = Icons.Default.LocationOn,
                            onClick = onNavigateToLocations,
                            modifier = Modifier.weight(1f)
                        )
                        BentoActionTile(
                            title = "Add Coach",
                            subtitle = "Invite new staff",
                            icon = Icons.Default.Person,
                            onClick = onNavigateToCoaches,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BentoActionTile(
                            title = "Add Student",
                            subtitle = "Enroll new member",
                            icon = Icons.Default.Face,
                            onClick = onNavigateToAddStudent,
                            modifier = Modifier.weight(1f)
                        )
                        if (uiState.userRole == UserRole.OWNER) {
                            BentoActionTile(
                                title = "Collect Fee",
                                subtitle = "Record payment",
                                icon = WalletPaymentIcon,
                                onClick = onNavigateToFees,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            BentoActionTile(
                                title = "Batches",
                                subtitle = "View schedule",
                                icon = Icons.Default.DateRange,
                                onClick = onNavigateToBatches,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BentoActionTile(
                            title = "Mark Attendance",
                            subtitle = "Record today's session",
                            icon = Icons.Default.CheckCircle,
                            onClick = onNavigateToBatches,
                            modifier = Modifier.weight(1f)
                        )
                        BentoActionTile(
                            title = "Ops Managers",
                            subtitle = "Delegate operations",
                            icon = Icons.Default.AccountBox,
                            onClick = onNavigateToOpsManagers,
                            modifier = Modifier.weight(1f)
                        )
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

        // 7. My Attendance (Venue Check-In Cards — max 3)
        item {
            val venues = remember(uiState.locations) {
                uiState.locations.filter { it != "All Locations" }.ifEmpty {
                    listOf("Main Sports Arena", "City Ground", "LR Bande Concept")
                }.take(3)
            }
            val checkInTimes = remember { mutableStateMapOf<String, String>() }
            val checkOutTimes = remember { mutableStateMapOf<String, String>() }

            SectionHeader(
                title = "My Attendance",
                actionText = "View All >",
                onAction = onNavigateToMyAttendance
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                venues.forEach { venue ->
                    val inTime = checkInTimes[venue]
                    val outTime = checkOutTimes[venue]
                    val isCheckedIn = inTime != null && outTime == null

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.86f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(venue, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlassPalette.SuccessTint)
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("In", fontSize = 11.sp, color = Color(0xFF059669), fontWeight = FontWeight.SemiBold)
                                    Text(inTime ?: "—", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlassPalette.DangerTint)
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Out", fontSize = 11.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.SemiBold)
                                    Text(outTime ?: "—", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isCheckedIn) Color(0xFFD97706) else Color(0xFF10B981))
                                        .clickable {
                                            val now = com.academymanager.core.common.currentTimeMillis().toFormattedDate("hh:mm a")
                                            if (isCheckedIn) {
                                                checkOutTimes[venue] = now
                                            } else {
                                                checkInTimes[venue] = now
                                                checkOutTimes.remove(venue)
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isCheckedIn) "OUT" else "IN",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. Owner Panel Banner
        if (uiState.userRole == UserRole.OWNER) {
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
                    val sampleUpdates = listOf(
                        Triple("📢", "Happy birthday", "24/09/2026"),
                        Triple("🎉", "Blues Cricket academy", "21/09/2026"),
                        Triple("🏆", "Welcome to Blues Family", "20/09/2026")
                    )
                    sampleUpdates.forEachIndexed { idx, (emoji, title, date) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToAcademyUpdates)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                Text(date, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
                        }
                        if (idx < sampleUpdates.lastIndex) {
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

@Composable
private fun ReportsTabContent(
    uiState: DashboardUiState,
    onExportClick: (String) -> Unit
) {
    var selectedPeriod by remember { mutableStateOf("Month") }
    val totalCollectible = (uiState.totalRevenue + uiState.pendingDuesAmount).coerceAtLeast(1.0)
    val collectionRate = ((uiState.totalRevenue / totalCollectible) * 100).toInt().coerceIn(0, 100)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Period Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Reports",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlassPalette.ObsidianBlack
                        )
                        Text(
                            text = "Performance & financial analytics",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onExportClick("PDF") },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, GlassPalette.Hairline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = GlassPalette.PureWhite,
                                contentColor = GlassPalette.ObsidianBlack
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("PDF", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onExportClick("Excel") },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassPalette.ElectricBlue,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Excel", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Period Segmented Glass Pill Switcher (Week | Month | Year)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPalette.PureWhite.copy(alpha = 0.80f))
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Week", "Month", "Year").forEach { period ->
                        val selected = selectedPeriod == period
                        val bg by animateColorAsState(
                            targetValue = if (selected) GlassPalette.ElectricBlue else Color.Transparent,
                            animationSpec = tween(220),
                            label = "period_bg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) Color.White else GlassPalette.DarkMuted,
                            animationSpec = tween(220),
                            label = "period_fg"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .clickable { selectedPeriod = period }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = period,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = fg
                            )
                        }
                    }
                }
            }
        }

        // Revenue Overview Ring Card
        if (uiState.userRole != UserRole.COACH) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    alpha = 0.84f
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "REVENUE OVERVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = selectedPeriod,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = GlassPalette.ElectricBlue
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier.size(136.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 14.dp.toPx()
                                drawArc(
                                    color = GlassPalette.Hairline,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = GlassPalette.ElectricBlue,
                                    startAngle = -90f,
                                    sweepAngle = 360f * (collectionRate / 100f),
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$collectionRate%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GlassPalette.ObsidianBlack
                                )
                                Text(
                                    text = "Collection Rate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.IceBlue)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("Collected", style = MaterialTheme.typography.labelSmall, color = GlassPalette.ElectricBlue)
                                    Text(
                                        text = "₹${uiState.totalRevenue.toInt()}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.SubtleFill)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("Expected", style = MaterialTheme.typography.labelSmall, color = GlassPalette.DarkMuted)
                                    Text(
                                        text = "₹${(uiState.totalRevenue + uiState.pendingDuesAmount).toInt()}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pending Revenue Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    alpha = 0.84f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PENDING REVENUE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "₹${uiState.pendingDuesAmount.toInt()}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlassPalette.ObsidianBlack
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(GlassPalette.IceBlue)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${uiState.pendingDuesCount} Invoices",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ElectricBlue
                            )
                        }
                    }
                }
            }
        }

        // Batch Occupancy / Attendance Summary
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                alpha = 0.84f
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "BATCH PERFORMANCE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.8.sp
                    )
                    if (uiState.todayBatches.isEmpty()) {
                        Text(
                            text = "No batch data available yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    } else {
                        uiState.todayBatches.take(4).forEach { batch ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = batch.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Text(
                                        text = "${batch.courtId.ifBlank { "Court 1" }} · ₹${batch.feeAmount.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GlassPalette.ElectricBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { 0.8f },
                                    color = GlassPalette.ElectricBlue,
                                    trackColor = GlassPalette.Hairline,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Student Summary Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                alpha = 0.84f
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "STUDENT SUMMARY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.IceBlue)
                                .padding(14.dp)
                        ) {
                            Column {
                                Text("Active Athletes", style = MaterialTheme.typography.labelSmall, color = GlassPalette.ElectricBlue)
                                Text(
                                    text = uiState.stats.totalStudents.toString(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GlassPalette.ObsidianBlack
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.SubtleFill)
                                .padding(14.dp)
                        ) {
                            Column {
                                Text("Active Batches", style = MaterialTheme.typography.labelSmall, color = GlassPalette.DarkMuted)
                                Text(
                                    text = uiState.stats.todayBatchCount.coerceAtLeast(uiState.todayBatches.size).toString(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GlassPalette.ObsidianBlack
                                )
                            }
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
    role: UserRole,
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
            FloatingNavItem(
                icon = Icons.Default.DateRange,
                label = HomeNavTab.BATCHES.barLabel,
                selected = selectedTab == HomeNavTab.BATCHES,
                onClick = { onSelectTab(HomeNavTab.BATCHES) }
            )
            if (role != UserRole.PARENT) {
                FloatingNavItem(
                    icon = Icons.Default.Face,
                    label = HomeNavTab.STUDENTS.barLabel,
                    selected = selectedTab == HomeNavTab.STUDENTS,
                    onClick = { onSelectTab(HomeNavTab.STUDENTS) }
                )
            }
            if (role != UserRole.COACH) {
                FloatingNavItem(
                    icon = WalletPaymentIcon,
                    label = HomeNavTab.FEES.barLabel,
                    selected = selectedTab == HomeNavTab.FEES,
                    onClick = { onSelectTab(HomeNavTab.FEES) }
                )
            }
            FloatingNavItem(
                icon = Icons.AutoMirrored.Filled.List,
                label = HomeNavTab.REPORTS.barLabel,
                selected = selectedTab == HomeNavTab.REPORTS,
                onClick = { onSelectTab(HomeNavTab.REPORTS) }
            )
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

            // Appearance: light / dark pill toggle
            DrawerSectionLabel("APPEARANCE")
            ThemeModePillToggle()

            // Section 1: Management (Owner)
            if (uiState.userRole == UserRole.OWNER) {
                DrawerSectionLabel("MANAGEMENT")
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    alpha = 0.90f
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        DrawerMenuItem(
                            icon = Icons.Default.CheckCircle,
                            title = "Owner Panel",
                            subtitle = "Permissions & academy control",
                            isHighlighted = true
                        ) { onMenuAction("Owner Panel") }
                        DrawerDivider()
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
                        DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.Person,
                            title = "Manage Coaches",
                            subtitle = "${uiState.coaches.size} coaches in academy"
                        ) { onMenuAction("Manage Coaches") }
                        DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.LocationOn,
                            title = "Locations",
                            subtitle = "Venues & geofence setup"
                        ) { onMenuAction("Locations") }
                        DrawerDivider()
                        DrawerMenuItem(
                            icon = WalletPaymentIcon,
                            title = "Fee Payments",
                            subtitle = "Collect & track student fees"
                        ) { onMenuAction("Fees") }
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
                    DrawerMenuItem(
                        icon = Icons.Default.LocationOn,
                        title = "My Attendance",
                        subtitle = "Geofenced check-in & check-out"
                    ) { onMenuAction("My Attendance") }
                    if (uiState.userRole == UserRole.OWNER) {
                        DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.CheckCircle,
                            title = "Staff Attendance",
                            subtitle = "Mark coaches & ops attendance"
                        ) { onMenuAction("Staff Attendance") }
                    }
                    DrawerDivider()
                    DrawerMenuItem(
                        icon = Icons.Default.DateRange,
                        title = "Batches",
                        subtitle = "Schedules & timetables"
                    ) { onMenuAction("Batches") }
                    if (uiState.userRole != UserRole.PARENT) {
                        DrawerDivider()
                        DrawerMenuItem(
                            icon = Icons.Default.Face,
                            title = "Students",
                            subtitle = "Enrolled athletes"
                        ) { onMenuAction("Students") }
                    }
                    DrawerDivider()
                    DrawerMenuItem(
                        icon = Icons.Default.Notifications,
                        title = "Communicator",
                        subtitle = "Notices & announcements"
                    ) { onMenuAction("Communicator") }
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
                    DrawerMenuItem(Icons.Default.Person, "Enquiries", "Track leads & follow ups") { onMenuAction("Enquiries") }
                    DrawerDivider()
                    DrawerMenuItem(Icons.Default.DateRange, "Holidays", "Academy off-days") { onMenuAction("Holidays") }
                    DrawerDivider()
                    DrawerMenuItem(Icons.Default.Star, "Tournaments", "Events across sports") { onMenuAction("Tournaments") }
                    DrawerDivider()
                    DrawerMenuItem(WalletPaymentIcon, "Tournament Fee", "Split cost across players") { onMenuAction("Tournament Fee") }
                    DrawerDivider()
                    DrawerMenuItem(Icons.Default.Settings, "Academy Settings", null) { onMenuAction("Academy Settings") }
                    DrawerDivider()
                    DrawerMenuItem(Icons.Default.Edit, "Edit Profile", null) { onMenuAction("Edit Profile") }
                    DrawerDivider()
                    DrawerMenuItem(Icons.Default.Info, "Give Feedback", null) { onMenuAction("Give Feedback") }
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
    onDismiss: () -> Unit,
    onOpenAll: () -> Unit
) {
    val alerts = remember {
        listOf(
            Triple("Mohammed Bilal — fee overdue", "₹3,000 · Due 01 Dec", true),
            Triple("Mohammed Hussain — fee overdue", "₹3,000 · Due 01 Dec", true),
            Triple("Mohammed Tahir — fee overdue", "₹3,000 · Due 01 Dec", true),
            Triple("AbdulGani — fee overdue", "₹3,000 · Due 01 Dec", true),
            Triple("Trivikram paid ₹3,000", "2 days ago", false),
            Triple("Aqueel khan paid ₹3,000", "2 days ago", false),
            Triple("Harshan paid ₹3,500", "5 days ago", false),
            Triple("Shreyas paid ₹3,000", "5 days ago", false)
        )
    }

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
                    alerts.forEachIndexed { index, (title, sub, isOverdue) ->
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
                                    text = title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ObsidianBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                        }
                        if (index < alerts.lastIndex) {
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
    onDismiss: () -> Unit,
    onSelectSection: (String) -> Unit
) {
    val sections = remember {
        listOf(
            listOf(
                Triple("Students", Icons.Default.Face, GlassPalette.ElectricBlue),
                Triple("Batches", Icons.Default.DateRange, Color(0xFF10B981)),
                Triple("Fees", WalletPaymentIcon, GlassPalette.PurpleAccent),
                Triple("Reports", Icons.AutoMirrored.Filled.List, Color(0xFFEA580C))
            ),
            listOf(
                Triple("Team", Icons.Default.Person, Color(0xFF0D9488)),
                Triple("Enquiries", Icons.Default.Notifications, GlassPalette.PurpleAccent),
                Triple("Tournaments", Icons.Default.Star, Color(0xFFD97706)),
                Triple("Staff Attendance", Icons.Default.CheckCircle, GlassPalette.ElectricBlue)
            ),
            listOf(
                Triple("Accounts", WalletPaymentIcon, Color(0xFF059669)),
                Triple("Communicator", Icons.Default.Notifications, Color(0xFFEA580C)),
                Triple("Dropout Pool", Icons.Default.Close, Color(0xFFDC2626)),
                Triple("Settings", Icons.Default.Settings, GlassPalette.DarkMuted)
            )
        )
    }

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
                    text = "12 accessible areas",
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
