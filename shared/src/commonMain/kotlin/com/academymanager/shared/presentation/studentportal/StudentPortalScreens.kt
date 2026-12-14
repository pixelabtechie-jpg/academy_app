package com.academymanager.shared.presentation.studentportal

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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.SmallThemeModePillButton
import com.academymanager.core.common.formatCurrencyInr
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.child
import com.academymanager.shared.util.count
import com.academymanager.shared.util.flag
import com.academymanager.shared.util.initialsOf
import com.academymanager.shared.util.prettyCode
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import com.academymanager.shared.util.texts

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
    val dashboard = rememberPortalData("/api/student/dashboard")
    val profile = dashboard.data.child("profile")
    val batches = profile.texts("batchNames")

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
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
                                    text = profile.text("academyName").ifBlank { "My Academy" },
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
                                        text = initialsOf(profile.text("fullName")),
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
                                    value = profile.text("fullName").ifBlank { "—" },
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
                                    value = "${batches.size}",
                                    label = if (batches.size == 1) "Batch" else "Batches",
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

                // 3. Today's attendance, KPIs and batches
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PortalContent(dashboard) { data ->
                            val attendance = data.child("attendanceSummary")
                            val fees = data.child("feeSummary")
                            val today = data.child("todayAttendance")
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PortalKpiCard(
                                        value = "${attendance.amount("attendancePercentage").toInt()}%",
                                        label = "Attendance",
                                        sub = "${attendance.count("totalWorkingDays")} days marked",
                                        tint = GlassPalette.ElectricBlue,
                                        modifier = Modifier.weight(1f)
                                    )
                                    val balance = fees.amount("remainingFees")
                                    PortalKpiCard(
                                        value = formatCurrencyInr(balance),
                                        label = "Balance",
                                        sub = if (fees.count("overdueCount") > 0) "${fees.count("overdueCount")} overdue" else "nothing overdue",
                                        tint = if (balance > 0) PortalAmber else PortalEmerald,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PortalKpiCard(
                                        value = isoToLocalLabel(fees.text("nextDueDate")).ifBlank { "—" },
                                        label = "Next Due",
                                        sub = if (fees.text("nextDueDate").isBlank()) "no dues" else "fee due date",
                                        tint = PortalPurple,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                PortalCard(title = "Today") {
                                    if (today.flag("marked")) {
                                        PortalRow(today.text("batchName").ifBlank { "Attendance" }, prettyCode(today.text("status")))
                                    } else {
                                        Text("Attendance isn't marked yet.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                                    }
                                }
                                PortalCard(title = "My batches") {
                                    if (batches.isEmpty()) {
                                        Text("You're not in a batch yet.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                                    }
                                    batches.forEach { PortalRow(it, profile.text("branchName")) }
                                }
                            }
                        }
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
                            subtitle = "Assessments & achievements",
                            onClick = onNavigateToProgress
                        )
                        PortalNavCard(
                            icon = Icons.Default.CheckCircle,
                            iconTint = PortalAmber,
                            title = "My Certificates",
                            subtitle = "Awarded by your academy",
                            onClick = onNavigateToCertificates
                        )
                    }
                }

                // 6. Updates and holidays
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (dashboard.data != null) {
                            PortalUpdatesCard(dashboard.data.rows("recentNotifications"), onNavigateToUpdates)
                        }
                        PortalNavCard(
                            icon = Icons.Default.DateRange,
                            iconTint = PortalPurple,
                            title = "Holidays",
                            subtitle = "Upcoming off-days & festivals",
                            onClick = onNavigateToHolidays
                        )
                    }
                }

                // 7. Attendance calendar and fees
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PortalAttendanceSection("/api/student")
                        PortalFeesSection("/api/student")
                    }
                }
            }
        }
    }
}

@Composable
fun StudentProgressScreen(
    basePath: String = "/api/student",
    onBack: () -> Unit
) {
    LightGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PortalHeader(title = "My Progress", subtitle = "Assessments and achievements", onBack = onBack)
            LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                item { PortalPerformanceSection(basePath) }
            }
        }
    }
}

@Composable
fun StudentCertificatesScreen(
    basePath: String = "/api/student",
    onBack: () -> Unit
) {
    val source = rememberPortalData("$basePath/certificates")
    val certificates = source.data.rows("certificates")

    LightGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PortalHeader(
                title = "Certificates",
                subtitle = if (source.data == null) "" else "${source.data.text("studentName")} · ${certificates.size} awarded",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (certificates.isEmpty()) {
                    item {
                        PortalContent(source) {
                            PortalCard(title = "No certificates awarded yet") {
                                Text(
                                    text = "When the academy uploads a certificate, it appears here.",
                                    fontSize = 13.sp,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                        }
                    }
                }
                items(certificates.size) { index ->
                    val certificate = certificates[index]
                    PortalCard(title = certificate.text("title")) {
                        PortalRow(prettyCode(certificate.text("category")), isoToLocalLabel(certificate.text("issuedOn")))
                        certificate.text("notes").takeIf { it.isNotBlank() }?.let {
                            Text(it, fontSize = 13.sp, color = GlassPalette.DarkMuted)
                        }
                        certificate.text("issuedByName").takeIf { it.isNotBlank() }?.let {
                            Text("Issued by $it", fontSize = 11.sp, color = GlassPalette.DarkMuted)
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
