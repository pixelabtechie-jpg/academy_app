package com.academymanager.shared.presentation.studentportal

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.SmallThemeModePillButton
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.platform.rememberPlatformNavigator
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val PortalEmerald = Color(0xFF059669)
private val PortalAmber = Color(0xFFD97706)
private val PortalRed = Color(0xFFDC2626)

private data class StudentPaymentReceipt(
    val amount: String,
    val date: String,
    val mode: String
)

@Composable
fun StudentPortalScreen(
    onNavigateToEditProfile: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToCertificates: () -> Unit,
    onNavigateToUpdates: () -> Unit,
    onNavigateToHolidays: () -> Unit,
    onNavigateToQrAttendance: () -> Unit,
    onLogout: () -> Unit
) {
    val platformNavigator = rememberPlatformNavigator()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Attendance state for Dec 2026 (day -> true=Present, false=Absent)
    val dayMarks = remember { mutableStateMapOf<Int, Boolean>() }
    val presentCount = dayMarks.values.count { it }
    val absentCount = dayMarks.values.count { !it }
    val totalDaysMarked = dayMarks.size
    val attendancePercent = if (totalDaysMarked == 0) 0 else (presentCount * 100) / totalDaysMarked
    val checkedInToday = dayMarks[7] == true

    var selectedReceipt by remember { mutableStateOf<StudentPaymentReceipt?>(null) }

    val feeMonths = remember {
        listOf(
            "Aug 2026" to "₹5,000",
            "Sep 2026" to "₹5,000",
            "Oct 2026" to "₹5,000",
            "Nov 2026" to "₹5,000",
            "Dec 2026" to "₹5,000"
        )
    }

    val recentPayments = remember {
        androidx.compose.runtime.mutableStateListOf(
            StudentPaymentReceipt("₹5,000", "02 Dec 2026", "Cash"),
            StudentPaymentReceipt("₹5,000", "02 Nov 2026", "Cash"),
            StudentPaymentReceipt("₹5,000", "06 Oct 2026", "Cash"),
            StudentPaymentReceipt("₹5,000", "03 Sep 2026", "Cash"),
            StudentPaymentReceipt("₹5,000", "14 Aug 2026", "Cash")
        )
    }

    val updates = remember {
        androidx.compose.runtime.mutableStateListOf(
            Triple("U11 Tournament", "25/09/2026", "🏆"),
            Triple("Under 11", "23/09/2026", "⚽"),
            Triple("Women's b division", "26/11/2026", "📣")
        )
    }

    val operationsRepository: OperationsRepository = koinInject()
    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getPath("/api/student/dashboard").onSuccess { dash ->
            val payments = dash["recentPayments"] as? List<*>
            if (!payments.isNullOrEmpty()) {
                recentPayments.clear()
                payments.filterIsInstance<Map<*, *>>().forEach { p ->
                    val amt = (p["amount"] as? Number)?.toInt() ?: 0
                    val date = (p["paidAt"] as? String)?.take(10).orEmpty()
                    val mode = (p["paymentMethod"] as? String).orEmpty().ifBlank { "Online" }
                    recentPayments.add(StudentPaymentReceipt("₹$amt", date, mode))
                }
            }
            val notifs = dash["recentNotifications"] as? List<*>
            if (!notifs.isNullOrEmpty()) {
                updates.clear()
                notifs.filterIsInstance<Map<*, *>>().forEach { n ->
                    updates.add(
                        Triple(
                            (n["title"] as? String).orEmpty(),
                            (n["createdAt"] as? String)?.take(10).orEmpty(),
                            "📣"
                        )
                    )
                }
            }
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Hero Header
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF0F2952),
                                        GlassPalette.DeepBlue,
                                        GlassPalette.ElectricBlue
                                    )
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("⚽", fontSize = 16.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Blues Football Academy",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SmallThemeModePillButton()
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .clickable(onClick = onLogout)
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                            contentDescription = "Logout",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text("Logout", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Avatar
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.22f))
                                        .border(2.dp, Color.White, CircleShape)
                                        .clickable(onClick = onNavigateToEditProfile),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "SS",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(GlassPalette.ElectricBlue)
                                        .border(1.5.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                            }

                            // Name | Batch | Edit Profile Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HeroMetaCell(
                                    icon = Icons.Default.Person,
                                    value = "Sandesh S",
                                    label = "Name",
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(34.dp)
                                        .background(Color.White.copy(alpha = 0.22f))
                                )
                                HeroMetaCell(
                                    icon = Icons.Default.DateRange,
                                    value = "1",
                                    label = "Batch",
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(34.dp)
                                        .background(Color.White.copy(alpha = 0.22f))
                                )
                                HeroMetaCell(
                                    icon = Icons.Default.Edit,
                                    value = "Edit",
                                    label = "Profile",
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(onClick = onNavigateToEditProfile)
                                )
                            }
                        }
                    }
                }

                // 2. Scan Attendance QR CTA
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF0B132B), Color(0xFF1C2541))
                                )
                            )
                            .clickable(onClick = onNavigateToQrAttendance)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Scan Attendance QR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Point at the QR on the academy screen", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
                        }
                    }
                }

                // 4. 3-Column KPI Row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalKpiCard(
                            value = "$attendancePercent%",
                            label = "Attendance",
                            sub = "$presentCount/$totalDaysMarked days",
                            tint = GlassPalette.ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                        PortalKpiCard(
                            value = "₹5000",
                            label = "Monthly Fee",
                            sub = "per month",
                            tint = Color(0xFF7C3AED),
                            modifier = Modifier.weight(1f)
                        )
                        PortalKpiCard(
                            value = "01 Jan 2027",
                            label = "Next Due",
                            sub = "all clear",
                            tint = PortalEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 5. My Progress & My Certificates
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalNavCard(
                            icon = Icons.Default.Star,
                            iconTint = PortalAmber,
                            title = "My Progress",
                            subtitle = "View skills, badges & improvement",
                            onClick = onNavigateToProgress
                        )
                        PortalNavCard(
                            icon = Icons.Default.CheckCircle,
                            iconTint = PortalAmber,
                            title = "My Certificates",
                            subtitle = "Awards, achievements & completions",
                            onClick = onNavigateToCertificates
                        )
                    }
                }

                // 6. Latest Academy Updates
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                        alpha = 0.90f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Notifications, null, tint = Color(0xFF7C3AED), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Latest Academy Updates", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                            }
                            updates.forEachIndexed { idx, (title, date, emoji) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onNavigateToUpdates),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GlassPalette.IceBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 18.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                        Text(date, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(18.dp))
                                }
                                if (idx < updates.lastIndex) {
                                    HorizontalDivider(color = GlassPalette.Hairline)
                                }
                            }
                            Text(
                                text = "View All Updates →",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = GlassPalette.ElectricBlue,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onNavigateToUpdates)
                                    .padding(top = 4.dp)
                            )
                        }
                    }
                }

                // 7. Holidays & Mark Today's Attendance
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalNavCard(
                            icon = Icons.Default.DateRange,
                            iconTint = Color(0xFF7C3AED),
                            title = "Holidays",
                            subtitle = "Upcoming off-days & festivals",
                            onClick = onNavigateToHolidays
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (checkedInToday) {
                                            listOf(PortalEmerald, Color(0xFF10B981))
                                        } else {
                                            listOf(GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                                        }
                                    )
                                )
                                .clickable {
                                    dayMarks[7] = true
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Marked Present for today (07 Dec 2026).")
                                    }
                                }
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (checkedInToday) "Checked In for Today" else "Mark Today's Attendance",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = if (checkedInToday) "Marked Present · Dec 7, 2026" else "Tap to check in for today",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // 8. MY BATCHES
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MY BATCHES",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.DarkMuted,
                            letterSpacing = 0.8.sp
                        )
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassPalette.IceBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("⚽", fontSize = 18.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("Depot 18 Jayamahal Elite", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text("Football · 19:00 - 20:00", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                    }
                                }
                                HorizontalDivider(color = GlassPalette.Hairline)
                                ContactRow(
                                    label = "Sujith Kumar · Elite Coach",
                                    accent = PortalAmber,
                                    onCall = { platformNavigator.openDialer("9876543210") },
                                    onWhatsApp = { platformNavigator.openUrl("https://wa.me/919876543210") }
                                )
                                ContactRow(
                                    label = "Blues Football Academy",
                                    accent = GlassPalette.ElectricBlue,
                                    onCall = { platformNavigator.openDialer("8553159146") },
                                    onWhatsApp = { platformNavigator.openUrl("https://wa.me/918553159146") }
                                )
                            }
                        }
                    }
                }

                // 9. Attendance by Batch
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                        alpha = 0.90f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Attendance by Batch", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Depot 18 Jayamahal Elite", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                Text(
                                    text = if (totalDaysMarked == 0) "—" else "$attendancePercent%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ElectricBlue
                                )
                            }
                            Text(
                                text = "P: $presentCount   A: $absentCount   Total: $totalDaysMarked   ${if (totalDaysMarked == 0) "No sessions yet" else "Updated"}",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }
                }

                // 10. Dec 2026 Attendance Calendar Grid
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                        alpha = 0.90f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Dec 2026 Attendance", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                            val days = (1..31).toList()
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                days.chunked(8).forEach { weekRow ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        weekRow.forEach { day ->
                                            val mark = dayMarks[day]
                                            val isToday = day == 7
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        when (mark) {
                                                            true -> GlassPalette.SuccessTint
                                                            false -> GlassPalette.DangerTint
                                                            null -> GlassPalette.IceBlue.copy(alpha = 0.5f)
                                                        }
                                                    )
                                                    .border(
                                                        width = if (isToday) 1.5.dp else 0.5.dp,
                                                        color = if (isToday) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                        shape = RoundedCornerShape(8.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$day",
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isToday || mark != null) FontWeight.Bold else FontWeight.Medium,
                                                    color = when (mark) {
                                                        true -> PortalEmerald
                                                        false -> PortalRed
                                                        null -> if (isToday) GlassPalette.ElectricBlue else GlassPalette.ObsidianBlack
                                                    }
                                                )
                                            }
                                        }
                                        repeat(8 - weekRow.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                LegendDot("Present", PortalEmerald)
                                LegendDot("Absent", PortalRed)
                                LegendDot("No record", GlassPalette.MutedSlate)
                            }
                        }
                    }
                }

                // 11. Fee Breakdown
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                        alpha = 0.90f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Fee Breakdown", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                            feeMonths.forEach { (month, fee) ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(month, style = MaterialTheme.typography.bodySmall, color = GlassPalette.ObsidianBlack)
                                    Text(fee, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                }
                            }
                            HorizontalDivider(color = GlassPalette.Hairline)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Charged", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                Text("₹25,000", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Paid", style = MaterialTheme.typography.bodySmall, color = PortalEmerald, fontWeight = FontWeight.SemiBold)
                                Text("- ₹25,000", style = MaterialTheme.typography.bodySmall, color = PortalEmerald, fontWeight = FontWeight.SemiBold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Balance Due", style = MaterialTheme.typography.bodyMedium, color = PortalEmerald, fontWeight = FontWeight.ExtraBold)
                                Text("₹0", style = MaterialTheme.typography.bodyMedium, color = PortalEmerald, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // 12. Recent Payments
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                        alpha = 0.90f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Recent Payments", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                            recentPayments.forEachIndexed { idx, payment ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedReceipt = payment }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GlassPalette.SuccessTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, tint = PortalEmerald, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(payment.amount, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                        Text("${payment.date} · ${payment.mode.lowercase()}", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(18.dp))
                                }
                                if (idx < recentPayments.lastIndex) {
                                    HorizontalDivider(color = GlassPalette.Hairline)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Payment Receipt Dialog (Image 7)
    selectedReceipt?.let { receipt ->
        AlertDialog(
            onDismissRequest = { selectedReceipt = null },
            containerColor = GlassPalette.PureWhite,
            shape = RoundedCornerShape(24.dp),
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(GlassPalette.SuccessTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = PortalEmerald, modifier = Modifier.size(32.dp))
                    }
                    Text(receipt.amount, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                    Text("Payment Successful", fontSize = 13.sp, color = GlassPalette.DarkMuted)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.IceBlue)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Date", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                            Text(receipt.date, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Mode", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                            Text(receipt.mode, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        }
                    }

                    Button(
                        onClick = {
                            selectedReceipt = null
                            scope.launch { snackbarHostState.showSnackbar("Receipt downloaded for ${receipt.date}.") }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.IceBlue,
                            contentColor = GlassPalette.ElectricBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Download Receipt", fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { selectedReceipt = null }) {
                        Text("Close", color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
fun StudentProgressScreen(
    studentName: String = "Sandesh S",
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Overview") }
    val tabs = remember { listOf("Overview", "Skills", "Badges (0)", "Notes (0)") }
    val radarAxes = remember {
        listOf(
            "Tactical Skills\n(Game Understanding)" to 0f,
            "Physical Attributes\n(Fitness & Capacity)" to 0f,
            "Mental & Behavioral\n(Soft Skills)" to 0f,
            "Technical Skills\n(Ball Control & Execution)" to 0f,
            "Foundation Level\n(Physical Literacy)" to 0f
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
            ) {
                // Hero Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$studentName Progress",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text("0 assessments", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("0/5", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                }

                // Overall Rating Stars
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassPalette.PureWhite)
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(5) {
                            Icon(Icons.Default.Star, null, tint = PortalAmber.copy(alpha = 0.45f), modifier = Modifier.size(24.dp))
                        }
                    }
                    Text("Overall Rating", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                }

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassPalette.PureWhite)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    tabs.forEach { tab ->
                        val selected = selectedTab == tab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) GlassPalette.IceBlue else Color.Transparent)
                                .clickable { selectedTab = tab }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = tab,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                            )
                        }
                    }
                }
                HorizontalDivider(color = GlassPalette.Hairline)

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (selectedTab) {
                        "Overview" -> {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Star, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Skill Radar", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        }

                                        Box(
                                            modifier = Modifier.size(220.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val center = Offset(size.width / 2f, size.height / 2f)
                                                val radius = size.minDimension * 0.42f
                                                val levels = 5
                                                for (lvl in 1..levels) {
                                                    val r = radius * (lvl / levels.toFloat())
                                                    val path = Path()
                                                    for (i in 0 until 5) {
                                                        val angle = -PI / 2 + i * (2 * PI / 5)
                                                        val x = center.x + (r * cos(angle)).toFloat()
                                                        val y = center.y + (r * sin(angle)).toFloat()
                                                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                                    }
                                                    path.close()
                                                    drawPath(path, color = Color(0xFFCBD5E1), style = Stroke(width = 1.dp.toPx()))
                                                }
                                                for (i in 0 until 5) {
                                                    val angle = -PI / 2 + i * (2 * PI / 5)
                                                    val end = Offset(
                                                        center.x + (radius * cos(angle)).toFloat(),
                                                        center.y + (radius * sin(angle)).toFloat()
                                                    )
                                                    drawLine(Color(0xFFCBD5E1), center, end, strokeWidth = 1.dp.toPx())
                                                }
                                                drawCircle(Color(0xFF0284C7), radius = 6.dp.toPx(), center = center)
                                            }
                                        }

                                        radarAxes.forEach { (label, _) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(label.replace("\n", " "), fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                                Text("0/5", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("Recent Changes", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text("No changes since last assessment", fontSize = 13.sp, color = GlassPalette.MutedSlate)
                                    }
                                }
                            }
                        }
                        else -> {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("No $selectedTab recorded yet", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text("Coach evaluations and badges will appear here once recorded.", fontSize = 12.sp, color = GlassPalette.DarkMuted, textAlign = TextAlign.Center)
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
fun StudentCertificatesScreen(
    subtitle: String = "0 certificates awarded to you",
    onBack: () -> Unit
) {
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Certificates", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(GlassPalette.IceBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Star, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(30.dp))
                            }
                            Text("No certificates awarded yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text(
                                text = "When your coach uploads a certificate, it will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlassPalette.DarkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetaCell(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
    }
}

@Composable
private fun PortalKpiCard(
    value: String,
    label: String,
    sub: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, cornerRadius = 18.dp, alpha = 0.90f) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack, maxLines = 1)
            Text(sub, fontSize = 10.sp, color = GlassPalette.DarkMuted, maxLines = 1)
        }
    }
}

@Composable
private fun PortalNavCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        alpha = 0.90f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ContactRow(
    label: String,
    accent: Color,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.AccountCircle, null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = GlassPalette.ObsidianBlack, modifier = Modifier.weight(1f))
        IconButton(onClick = onCall, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Call, "Call", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(17.dp))
        }
        IconButton(onClick = onWhatsApp, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Phone, "WhatsApp", tint = PortalEmerald, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 11.sp, color = GlassPalette.DarkMuted)
    }
}
