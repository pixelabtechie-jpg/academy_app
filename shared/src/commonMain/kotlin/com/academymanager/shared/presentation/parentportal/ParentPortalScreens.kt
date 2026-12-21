package com.academymanager.shared.presentation.parentportal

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.shared.platform.rememberPlatformNavigator
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import com.academymanager.core.common.formatCurrencyInr
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.child
import com.academymanager.shared.util.count
import com.academymanager.shared.util.initialsOf
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import com.academymanager.shared.util.texts
import com.academymanager.shared.presentation.studentportal.PortalAmber
import com.academymanager.shared.presentation.studentportal.PortalAttendanceSection
import com.academymanager.shared.presentation.studentportal.PortalCard
import com.academymanager.shared.presentation.studentportal.PortalContent
import com.academymanager.shared.presentation.studentportal.PortalEmerald
import com.academymanager.shared.presentation.studentportal.PortalFeesSection
import com.academymanager.shared.presentation.studentportal.PortalHeader
import com.academymanager.shared.presentation.studentportal.PortalPerformanceSection
import com.academymanager.shared.presentation.studentportal.PortalPurple
import com.academymanager.shared.presentation.studentportal.PortalUpdatesCard
import com.academymanager.shared.presentation.studentportal.rememberPortalData

@Composable
fun ParentPortalScreen(
    onNavigateToChildDetails: (studentId: String) -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToUpdates: () -> Unit,
    onNavigateToHolidays: () -> Unit,
    onLogout: () -> Unit
) {
    val family = rememberPortalData("/api/parent/dashboard")
    val notifications = rememberPortalData("/api/parent/notifications")
    val children = family.data.rows("linkedStudents")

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Welcome",
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.80f)
                                    )
                                    Text(
                                        text = family.data.text("parentName").ifBlank { "Parent" },
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = children.firstOrNull().text("academyName").ifBlank { "Academy" },
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .clickable(onClick = onNavigateToChangePassword),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Lock, "Change Password", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .clickable(onClick = onLogout),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Your Children Section
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Your Children",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlassPalette.ObsidianBlack
                        )
                        PortalContent(family) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (children.isEmpty()) {
                                    PortalCard {
                                        Text(
                                            text = "No children are linked to this account. Ask the academy to link them.",
                                            fontSize = 13.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                }
                                children.forEach { child ->
                                    ChildCard(child) { onNavigateToChildDetails(child.text("studentId")) }
                                }
                            }
                        }
                    }
                }

                // 3. Latest Academy Updates
                item {
                    PortalUpdatesCard(
                        updates = notifications.data.rows("items"),
                        onViewAll = onNavigateToUpdates,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // 4. Holidays Card
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable(onClick = onNavigateToHolidays),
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
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF3E8FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.DateRange, null, tint = Color(0xFF7C3AED), modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Holidays", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                Text("Academy off-days & festivals", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildCard(child: Map<*, *>, onClick: () -> Unit) {
    val summary = rememberPortalData("/api/parent/dashboard?studentId=${child.text("studentId")}").data
    val attendance = summary.child("attendanceSummary")
    val fees = summary.child("feeSummary")
    val performance = summary.child("performanceSummary")
    val selectedStudent = summary.child("selectedStudent")
    val academy = child.child("academy") ?: selectedStudent.child("academy")
    val managementName = academy.text("name")
        .ifBlank { child.text("academyName") }
        .ifBlank { selectedStudent.text("academyName") }
    val managementRole = listOf(
        "Management",
        child.text("branchName").ifBlank { selectedStudent.text("branchName") }
    ).filter { it.isNotBlank() }.joinToString(" · ")
    val managementPhone = academy.text("phone")
    val platformNavigator = rememberPlatformNavigator()

    PortalCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GlassPalette.IceBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(initialsOf(child.text("fullName")), fontWeight = FontWeight.ExtraBold, color = GlassPalette.ElectricBlue, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(child.text("fullName"), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
                Text(childSubtitle(child), fontSize = 12.sp, color = GlassPalette.DarkMuted)
            }
        }
        if (summary != null) {
            val balance = fees.amount("remainingFees")
            val nextDue = isoToLocalLabel(fees.text("nextDueDate"), "dd MMM")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChildMiniTile(
                    "${attendance.amount("attendancePercentage").toInt()}%",
                    "Attendance",
                    GlassPalette.ElectricBlue,
                    GlassPalette.IceBlue,
                    Modifier.weight(1f)
                )
                ChildMiniTile(
                    if (balance > 0) formatCurrencyInr(balance) else "Paid",
                    if (nextDue.isBlank()) "Fees" else "Due $nextDue",
                    if (balance > 0) PortalAmber else PortalEmerald,
                    if (balance > 0) GlassPalette.WarningTint else GlassPalette.SuccessTint,
                    Modifier.weight(1f)
                )
                ChildMiniTile(
                    if (performance.count("completedTestsCount") == 0) "—" else "${performance.amount("overallPercentage").toInt()}%",
                    "Progress",
                    PortalPurple,
                    GlassPalette.PurpleTint,
                    Modifier.weight(1f)
                )
            }
        }
        if (managementName.isNotBlank() || managementPhone.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPalette.SubtleFill)
                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.IceBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = GlassPalette.ElectricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = managementName.ifBlank { "Academy Management" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = GlassPalette.ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = managementRole,
                        fontSize = 11.sp,
                        color = GlassPalette.DarkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (managementPhone.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(GlassPalette.IceBlue)
                                .clickable { platformNavigator.openDialer(managementPhone) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "Call Management",
                                    tint = GlassPalette.ElectricBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Call",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ElectricBlue
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF16A34A))
                                .clickable {
                                    val digits = managementPhone.filter { it.isDigit() }
                                    val normalized = if (digits.length == 10) "91$digits" else digits
                                    if (normalized.isNotBlank()) {
                                        platformNavigator.openUrl("https://wa.me/$normalized")
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "WhatsApp Management",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "WhatsApp",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
        Text("View Details →", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
    }
}

private fun childSubtitle(child: Map<*, *>?): String =
    (child.texts("batchNames") + child.text("branchName")).filter { it.isNotBlank() }.joinToString(" · ")

@Composable
fun ParentChildDetailScreen(
    studentId: String,
    onBack: () -> Unit,
    onNavigateToCertificates: () -> Unit
) {
    val basePath = "/api/parent/students/$studentId"
    val child = rememberPortalData("/api/parent/dashboard?studentId=$studentId").data.child("selectedStudent")
    var selectedTab by remember { mutableStateOf("Attendance") }

    LightGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PortalHeader(title = child.text("fullName").ifBlank { "Child" }, subtitle = childSubtitle(child), onBack = onBack) {
                Text(
                    text = "Certificates",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable(onClick = onNavigateToCertificates)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassPalette.PureWhite)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Attendance", "Fees", "Progress").forEach { tab ->
                    val selected = selectedTab == tab
                    Text(
                        text = tab,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) GlassPalette.IceBlue else Color.Transparent)
                            .clickable { selectedTab = tab }
                            .padding(vertical = 10.dp)
                    )
                }
            }
            LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                item(key = selectedTab) {
                    when (selectedTab) {
                        "Attendance" -> PortalAttendanceSection(basePath)
                        "Fees" -> PortalFeesSection(basePath)
                        else -> PortalPerformanceSection(basePath)
                    }
                }
            }
        }
    }
}

@Composable
fun ParentChangePasswordScreen(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val operationsRepository: OperationsRepository = koinInject()
    var isSaving by remember { mutableStateOf(false) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(12.dp))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = GlassPalette.ObsidianBlack)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassPalette.IceBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(30.dp))
                    }
                    Text("Change Password", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                    Text("Enter a new password for your account.", style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.92f) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Current Password", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        OutlinedTextField(
                            value = currentPassword,
                            onValueChange = { currentPassword = it },
                            placeholder = { Text("Enter current password", color = GlassPalette.MutedSlate) },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = GlassPalette.MutedSlate) },
                            trailingIcon = {
                                TextButton(onClick = { showNew = !showNew }) {
                                    Text(if (showNew) "Hide" else "Show", fontSize = 11.sp, color = GlassPalette.ElectricBlue)
                                }
                            },
                            visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GlassPalette.ElectricBlue,
                                unfocusedBorderColor = GlassPalette.Hairline,
                                focusedTextColor = GlassPalette.ObsidianBlack,
                                unfocusedTextColor = GlassPalette.ObsidianBlack
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("New Password", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            placeholder = { Text("Enter new password", color = GlassPalette.MutedSlate) },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = GlassPalette.MutedSlate) },
                            trailingIcon = {
                                TextButton(onClick = { showNew = !showNew }) {
                                    Text(if (showNew) "Hide" else "Show", fontSize = 11.sp, color = GlassPalette.ElectricBlue)
                                }
                            },
                            visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GlassPalette.ElectricBlue,
                                unfocusedBorderColor = GlassPalette.Hairline,
                                focusedTextColor = GlassPalette.ObsidianBlack,
                                unfocusedTextColor = GlassPalette.ObsidianBlack
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Confirm Password", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            placeholder = { Text("Confirm new password", color = GlassPalette.MutedSlate) },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = GlassPalette.MutedSlate) },
                            trailingIcon = {
                                TextButton(onClick = { showConfirm = !showConfirm }) {
                                    Text(if (showConfirm) "Hide" else "Show", fontSize = 11.sp, color = GlassPalette.ElectricBlue)
                                }
                            },
                            visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GlassPalette.ElectricBlue,
                                unfocusedBorderColor = GlassPalette.Hairline,
                                focusedTextColor = GlassPalette.ObsidianBlack,
                                unfocusedTextColor = GlassPalette.ObsidianBlack
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                scope.launch {
                                    when {
                                        currentPassword.isBlank() -> snackbarHostState.showSnackbar("Enter your current password.")
                                        newPassword.length < 8 -> snackbarHostState.showSnackbar("Password must be at least 8 characters.")
                                        newPassword != confirmPassword -> snackbarHostState.showSnackbar("Passwords do not match.")
                                        else -> {
                                            isSaving = true
                                            val result = operationsRepository.postPath(
                                                "/api/v1/auth/change-password",
                                                mapOf("currentPassword" to currentPassword, "newPassword" to newPassword)
                                            )
                                            isSaving = false
                                            result.onSuccess {
                                                snackbarHostState.showSnackbar("Password updated.")
                                                onBack()
                                            }.onFailure {
                                                snackbarHostState.showSnackbar(it.message ?: "Couldn't change your password.")
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("Set Password →", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildMiniTile(value: String, label: String, tint: Color, bg: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = tint, maxLines = 1)
        Text(label, fontSize = 9.sp, color = GlassPalette.DarkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
