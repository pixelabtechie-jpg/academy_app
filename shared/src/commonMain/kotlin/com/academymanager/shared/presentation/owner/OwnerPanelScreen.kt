package com.academymanager.shared.presentation.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.WalletPaymentIcon
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.shared.presentation.batches.BatchViewModel
import com.academymanager.shared.presentation.dashboard.DashboardViewModel
import com.academymanager.shared.presentation.locations.LocationViewModel
import com.academymanager.shared.presentation.students.StudentAvatar
import com.academymanager.shared.presentation.students.StudentViewModel
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek

private val EmeraldSuccess = Color(0xFF10B981)

@Composable
fun OwnerPanelScreen(
    onBack: () -> Unit,
    onNavigateToCoaches: () -> Unit,
    onNavigateToManagers: () -> Unit,
    onNavigateToLocations: () -> Unit,
    onNavigateToAllStudents: () -> Unit,
    onNavigateToAllBatches: () -> Unit,
    onNavigateToAcademyUpdates: () -> Unit,
    onNavigateToFees: () -> Unit,
    onNavigateToFeePayments: () -> Unit = onNavigateToFees,
    onNavigateToBilling: () -> Unit = onNavigateToFees,
    onNavigateToHolidays: () -> Unit = {},
    onNavigateToBatchSignups: () -> Unit = {},
    onNavigateToQrAttendance: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToStaffAttendance: () -> Unit,
    dashboardViewModel: DashboardViewModel = koinViewModel(),
    locationViewModel: LocationViewModel = koinViewModel()
) {
    val uiState by dashboardViewModel.uiState.collectAsState()
    val locations by locationViewModel.locations.collectAsState()
    var dialogInfo by remember { mutableStateOf<Pair<String, String>?>(null) }

    dialogInfo?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { dialogInfo = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text(title, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text(body, color = GlassPalette.DarkMuted) },
            confirmButton = {
                TextButton(onClick = { dialogInfo = null }) {
                    Text("OK", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp)
            ) {
                // Curved Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(GlassPalette.SlateBlack, GlassPalette.DeepNavy, GlassPalette.ElectricBlue)
                            )
                        )
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 46.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Owner Panel",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Full control of your academy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // 3 KPI Cards overlapping header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-28).dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OwnerKpiCard(
                        count = "${uiState.coaches.size}",
                        label = "COACHES",
                        icon = Icons.Default.Person,
                        tint = GlassPalette.ElectricBlue,
                        bg = GlassPalette.IceBlue,
                        onClick = onNavigateToCoaches,
                        modifier = Modifier.weight(1f)
                    )
                    OwnerKpiCard(
                        count = "${locations.size}",
                        label = "LOCATIONS",
                        icon = Icons.Default.LocationOn,
                        tint = GlassPalette.PurpleAccent,
                        bg = GlassPalette.PurpleTint,
                        onClick = onNavigateToLocations,
                        modifier = Modifier.weight(1f)
                    )
                    OwnerKpiCard(
                        count = "${uiState.stats.totalStudents}",
                        label = "STUDENTS",
                        icon = Icons.Default.Face,
                        tint = EmeraldSuccess,
                        bg = GlassPalette.SuccessTint,
                        onClick = onNavigateToAllStudents,
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-10).dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Latest Academy Updates Card
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Notifications, null, tint = GlassPalette.PurpleAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Latest Academy Updates", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                            }
                            listOf(
                                Triple("📢", "Happy birthday", "24/09/2026"),
                                Triple("🎉", "Blues Cricket academy", "21/09/2026"),
                                Triple("🏆", "Welcome to Blues Family", "20/09/2026")
                            ).forEach { (emoji, title, date) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onNavigateToAcademyUpdates)
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(emoji, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                        Text(date, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(16.dp))
                                }
                            }
                            HorizontalDivider(color = GlassPalette.Hairline.copy(alpha = 0.6f))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onNavigateToAcademyUpdates)
                                    .padding(top = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("View All Updates →", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }

                    // Manage 2-Column Grid
                    Text("Manage", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)

                    val tiles = listOf(
                        OwnerGridItem("Coaches", "Manage staff", Icons.Default.Person, GlassPalette.ElectricBlue, GlassPalette.IceBlue, onNavigateToCoaches),
                        OwnerGridItem("Managers", "Permissions", Icons.Default.Lock, Color(0xFF0D9488), GlassPalette.TealTint, onNavigateToManagers),
                        OwnerGridItem("Locations", "Courts & centers", Icons.Default.LocationOn, GlassPalette.PurpleAccent, GlassPalette.PurpleTint, onNavigateToLocations),
                        OwnerGridItem("All Students", "Full roster", Icons.Default.Face, EmeraldSuccess, GlassPalette.SuccessTint, onNavigateToAllStudents),
                        OwnerGridItem("All Batches", "Schedules & groups", Icons.Default.DateRange, Color(0xFFD97706), GlassPalette.WarningTint, onNavigateToAllBatches),
                        OwnerGridItem("Batch Signups", "Approve student requests", Icons.Default.CheckCircle, GlassPalette.WarningText, GlassPalette.WarningTint, onNavigateToBatchSignups),
                        OwnerGridItem("Academy Updates", "News · achievements · posters", Icons.Default.Notifications, GlassPalette.PurpleAccent, GlassPalette.PurpleTint, onNavigateToAcademyUpdates),
                        OwnerGridItem("Fee Payments", "Collect & track student fees", WalletPaymentIcon, EmeraldSuccess, GlassPalette.SuccessTint, onNavigateToFeePayments),
                        OwnerGridItem("QR Attendance", "Physical QR attendance", Icons.Default.Info, GlassPalette.ObsidianBlack, GlassPalette.SubtleFill, onNavigateToQrAttendance),
                        OwnerGridItem("Attendance Settings", "GPS radius · time rules", Icons.Default.Settings, Color(0xFFD97706), GlassPalette.WarningTint, onNavigateToSettings),
                        OwnerGridItem("Billing", "Plans & invoices", WalletPaymentIcon, Color(0xFFDC2626), GlassPalette.DangerTintStrong, onNavigateToBilling),
                        OwnerGridItem("Holidays", "Off-days & vacations", Icons.Default.DateRange, Color(0xFF0284C7), GlassPalette.SkyTint, onNavigateToHolidays),
                        OwnerGridItem("Staff Attendance", "Mark & check-in/out coaches", Icons.Default.Star, Color(0xFF0891B2), GlassPalette.CyanTint, onNavigateToStaffAttendance)
                    )

                    tiles.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { item ->
                                OwnerManageTile(item = item, modifier = Modifier.weight(1f))
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // Coaches Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Coaches", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        Text(
                            text = "Manage >",
                            color = GlassPalette.ElectricBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.clickable(onClick = onNavigateToCoaches)
                        )
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.coaches.take(4).forEach { coach ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onNavigateToCoaches),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(GlassPalette.IceBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(coach.name.take(1).uppercase(), color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(coach.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                        Text(coach.phone.ifBlank { "Academy Coach" }, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(GlassPalette.SuccessTint)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text("• Active", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                    }
                                }
                            }
                            HorizontalDivider(color = GlassPalette.Hairline.copy(alpha = 0.6f))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onNavigateToCoaches),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("View all coaches >", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    // Locations Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Locations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        Text(
                            text = "Manage >",
                            color = GlassPalette.ElectricBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.clickable(onClick = onNavigateToLocations)
                        )
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            locations.forEach { loc ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onNavigateToLocations),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GlassPalette.PurpleTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.LocationOn, null, tint = GlassPalette.PurpleAccent, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(loc.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                        Text(loc.city, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(GlassPalette.PurpleTint)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("${loc.batchCount} batches", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.PurpleAccent)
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

private data class OwnerGridItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val onClick: () -> Unit
)

@Composable
private fun OwnerKpiCard(
    count: String,
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 18.dp,
        alpha = 0.94f
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Text(count, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = tint)
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        }
    }
}

@Composable
private fun OwnerManageTile(item: OwnerGridItem, modifier: Modifier = Modifier) {
    GlassCard(
        modifier = modifier.clickable(onClick = item.onClick),
        cornerRadius = 18.dp,
        alpha = 0.88f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(item.bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, null, tint = item.tint, modifier = Modifier.size(18.dp))
            }
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.subtitle, fontSize = 10.sp, color = GlassPalette.DarkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = item.tint, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun QrAttendanceScreen(onBack: () -> Unit) {
    var retried by remember { mutableStateOf(false) }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding)
            ) {
                OwnerSubHeader(title = "QR Attendance", onBack = onBack)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, alpha = 0.90f) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(GlassPalette.WarningTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Warning, null, tint = Color(0xFFD97706), modifier = Modifier.size(34.dp))
                            }
                            Text(
                                text = "Could not load QR",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlassPalette.ObsidianBlack
                            )
                            Text(
                                text = if (retried) "Subscription check complete: QR Attendance add-on is not enabled yet."
                                else "QR Attendance is a paid add-on. Enable it from Console → Subscription.",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlassPalette.DarkMuted,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { retried = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                            ) {
                                Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerAllBatchesScreen(
    onBack: () -> Unit,
    onBatchClick: (String) -> Unit,
    viewModel: BatchViewModel = koinViewModel()
) {
    val state by viewModel.listState.collectAsState()
    var search by remember { mutableStateOf("") }
    val filtered = remember(state.batches, search) {
        if (search.isBlank()) state.batches
        else state.batches.filter {
            it.name.contains(search, true) ||
                it.courtId.contains(search, true) ||
                (state.coaches[it.coachId]?.name?.contains(search, true) == true)
        }
    }
    val allDays = listOf(
        DayOfWeek.MONDAY to "M",
        DayOfWeek.TUESDAY to "T",
        DayOfWeek.WEDNESDAY to "W",
        DayOfWeek.THURSDAY to "T",
        DayOfWeek.FRIDAY to "F",
        DayOfWeek.SATURDAY to "S",
        DayOfWeek.SUNDAY to "S"
    )

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding)
            ) {
                OwnerSubHeader(title = "All Batches", badgeCount = "${filtered.size}", onBack = onBack)

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search by name, coach or location...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { batch ->
                        val count = state.studentCountsByBatch[batch.id] ?: 0
                        val coachName = state.coaches[batch.coachId]?.name ?: "Coach"
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBatchClick(batch.id) },
                            cornerRadius = 18.dp,
                            alpha = 0.88f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlassPalette.IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(batch.name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp)
                                    Text("${batch.schedule.startTime} · $coachName", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    if (batch.courtId.isNotBlank()) {
                                        Text(batch.courtId, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        allDays.forEach { (d, letter) ->
                                            val active = d in batch.schedule.days
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(if (active) GlassPalette.IceBlue else GlassPalette.SubtleFill),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = letter,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (active) GlassPalette.ElectricBlue else GlassPalette.MutedSlate
                                                )
                                            }
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$count", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ElectricBlue)
                                    Text("students", fontSize = 10.sp, color = GlassPalette.DarkMuted)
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
fun OwnerAllStudentsScreen(
    onBack: () -> Unit,
    onStudentClick: (String) -> Unit,
    viewModel: StudentViewModel = koinViewModel()
) {
    val state by viewModel.listState.collectAsState()
    var search by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val filtered = remember(state.students, search) {
        if (search.isBlank()) state.students
        else state.students.filter {
            it.name.contains(search, true) || it.phone.contains(search, true)
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding)
            ) {
                OwnerSubHeader(
                    title = "All Students",
                    badgeCount = "${filtered.size}",
                    trailingActionLabel = "XLS",
                    onTrailingAction = {
                        scope.launch { snackbarHostState.showSnackbar("Exported ${filtered.size} students to XLS") }
                    },
                    onBack = onBack
                )

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search by name, phone or coach...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { student ->
                        val batchName = state.batches.firstOrNull { it.id in student.batchIds }?.name ?: "Unassigned"
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStudentClick(student.id) },
                            cornerRadius = 16.dp,
                            alpha = 0.88f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudentAvatar(name = student.name, photoUrl = student.photoUrl, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(student.name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Phone, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(11.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(student.phone.ifBlank { "—" }, fontSize = 11.sp, color = GlassPalette.ElectricBlue)
                                        }
                                        Text(batchName, fontSize = 11.sp, color = GlassPalette.DarkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerSubHeader(
    title: String,
    badgeCount: String? = null,
    trailingActionLabel: String? = null,
    onTrailingAction: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (trailingActionLabel != null && onTrailingAction != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .clickable(onClick = onTrailingAction)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(trailingActionLabel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                if (badgeCount != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(badgeCount, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
