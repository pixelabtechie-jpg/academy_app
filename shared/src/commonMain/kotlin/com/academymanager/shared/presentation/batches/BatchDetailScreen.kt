package com.academymanager.shared.presentation.batches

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.model.AttendanceStatus
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.Coach
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.model.Student
import com.academymanager.shared.presentation.attendance.AttendanceViewModel
import com.academymanager.shared.presentation.students.StudentAvatar
import com.academymanager.core.common.addDaysToMillis
import com.academymanager.core.common.toFormattedDate
import kotlinx.datetime.DayOfWeek
import com.academymanager.shared.util.toColor
import com.academymanager.shared.util.toLabel

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)

private enum class BatchDetailTab(val label: String) {
    DETAILS("Details"),
    STUDENTS("Students"),
    ATTENDANCE("Attendance"),
    FEES("Fees")
}

@Composable
fun BatchDetailScreen(
    batchId: String,
    onBack: () -> Unit,
    onEditBatch: (String) -> Unit,
    onMarkAttendance: (String) -> Unit = {},
    onViewAttendanceHistory: (String) -> Unit = {},
    onStudentClick: (String) -> Unit = {},
    onAddStudentForBatch: (String) -> Unit = {},
    viewModel: BatchViewModel = koinViewModel(),
    attendanceViewModel: AttendanceViewModel = koinViewModel()
) {
    val detailState by viewModel.detailState.collectAsState()
    val attendanceState by attendanceViewModel.markingState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by rememberSaveable { mutableStateOf(BatchDetailTab.DETAILS) }
    var showEnrollDialog by remember { mutableStateOf(false) }

    LaunchedEffect(batchId) {
        viewModel.loadBatchDetail(batchId)
        attendanceViewModel.loadBatchForMarking(batchId)
    }

    LaunchedEffect(detailState.deleteSuccess) {
        if (detailState.deleteSuccess) {
            viewModel.resetDeleteSuccess()
            onBack()
        }
    }

    LaunchedEffect(detailState.actionMessage) {
        detailState.actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    LaunchedEffect(attendanceState.error) {
        attendanceState.error?.let {
            snackbarHostState.showSnackbar(it)
            attendanceViewModel.clearMarkingError()
        }
    }

    LaunchedEffect(attendanceState.saveSuccess) {
        if (attendanceState.saveSuccess) {
            snackbarHostState.showSnackbar("Attendance saved successfully")
            attendanceViewModel.clearSaveSuccess()
        }
    }

    if (showEnrollDialog) {
        val batchBranchId = detailState.batch?.courtId.orEmpty()
        val batchBranchName = detailState.batch?.branchName.orEmpty().ifBlank { "this branch" }
        val availableStudents = detailState.allStudents.filter { s ->
            detailState.enrolledStudents.none { it.id == s.id } &&
                (batchBranchId.isBlank() || s.subAcademyId.isBlank() || s.subAcademyId == batchBranchId || s.batchIds.isEmpty())
        }
        AlertDialog(
            onDismissRequest = { showEnrollDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = {
                Text("Add Existing Student", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
            },
            text = {
                if (availableStudents.isEmpty()) {
                    Text(
                        "No unenrolled students available for $batchBranchName.",
                        color = GlassPalette.DarkMuted
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableStudents, key = { it.id }) { student ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.IceBlue)
                                    .clickable {
                                        viewModel.enrollStudentInBatch(student, batchId)
                                        showEnrollDialog = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudentAvatar(name = student.name, photoUrl = student.photoUrl, modifier = Modifier.size(34.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(student.name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                    Text(student.phone.ifBlank { "No phone" }, color = GlassPalette.DarkMuted, fontSize = 11.sp)
                                }
                                Icon(Icons.Default.Add, null, tint = GlassPalette.ElectricBlue)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEnrollDialog = false }) {
                    Text("Close", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(paddingValues)
            ) {
                // 1. Curved Blue Glass Header (extends into status bar)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    val batch = detailState.batch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = batch?.name ?: "Batch Details",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (batch != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Color.White.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${AcademySportIcon(batch.sport)} ${batch.sport}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${detailState.enrolledStudents.size} students" +
                                                if (batch.branchName.isNotBlank()) " · ${batch.branchName}" else "",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        if (batch != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .clickable { onEditBatch(batchId) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("EDIT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // 2. 4-Tab Bar (Details | Students | Attendance | Fees)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                        .border(0.5.dp, GlassPalette.Hairline)
                ) {
                    BatchDetailTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = tab },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = tab.label,
                                modifier = Modifier.padding(vertical = 13.dp),
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .background(if (isSelected) GlassPalette.ElectricBlue else Color.Transparent)
                            )
                        }
                    }
                }

                // 3. Body Content
                when {
                    detailState.isLoading -> {
                        LoadingScreen(modifier = Modifier.weight(1f))
                    }
                    detailState.error != null && detailState.batch == null -> {
                        ErrorScreen(
                            message = detailState.error ?: "Failed to load batch",
                            onRetry = { viewModel.loadBatchDetail(batchId) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    detailState.batch != null -> {
                        val batch = detailState.batch!!
                        val students = detailState.enrolledStudents
                        when (selectedTab) {
                            BatchDetailTab.DETAILS -> BatchDetailsTabContent(
                                batch = batch,
                                coach = detailState.coach,
                                enrolledCount = students.size,
                                onGoToAttendance = { selectedTab = BatchDetailTab.ATTENDANCE },
                                onGoToFees = { selectedTab = BatchDetailTab.FEES },
                                onAddStudent = { onAddStudentForBatch(batchId) },
                                modifier = Modifier.weight(1f)
                            )
                            BatchDetailTab.STUDENTS -> BatchStudentsTabContent(
                                batch = batch,
                                students = students,
                                onStudentClick = onStudentClick,
                                onExistingClick = { showEnrollDialog = true },
                                onNewClick = { onAddStudentForBatch(batchId) },
                                modifier = Modifier.weight(1f)
                            )
                            BatchDetailTab.ATTENDANCE -> BatchAttendanceTabContent(
                                attendanceState = attendanceState,
                                onDateSelected = { attendanceViewModel.onDateSelected(it) },
                                onMarkAllPresent = { attendanceViewModel.markAll(AttendanceStatus.PRESENT) },
                                onMarkRemainingAbsent = { attendanceViewModel.markRemainingAbsent() },
                                onSave = { attendanceViewModel.saveAttendance() },
                                onMarkStudent = { id, status -> attendanceViewModel.markStudentStatus(id, status) },
                                modifier = Modifier.weight(1f)
                            )
                            BatchDetailTab.FEES -> BatchFeesTabContent(
                                batch = batch,
                                students = students,
                                feeInvoices = detailState.feeInvoices,
                                markingStudentId = detailState.markingFeeStudentId,
                                onMarkPaid = { student -> viewModel.markStudentFeePaid(student, batch) },
                                onStudentClick = onStudentClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchDetailsTabContent(
    batch: Batch,
    coach: Coach?,
    enrolledCount: Int,
    onGoToAttendance: () -> Unit,
    onGoToFees: () -> Unit,
    onAddStudent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startUpper = batch.schedule.startTime.uppercase()
    val timeSlotLabel = when {
        startUpper.contains("AM") -> "Morning"
        startUpper.startsWith("12") || startUpper.startsWith("1:") ||
            startUpper.startsWith("2:") || startUpper.startsWith("3:") ||
            startUpper.startsWith("4:") -> "Afternoon"
        else -> "Evening"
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Card 1: Time Slot + Start/End Time
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPalette.IceBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Time Slot", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        Text(timeSlotLabel, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Start Time", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        Text(batch.schedule.startTime, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("End Time", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        Text(batch.schedule.endTime, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                    }
                }
            }
        }

        // Card 2: Schedule Days
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Schedule", fontSize = 12.sp, color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    allDays.forEach { (dayEnum, letter) ->
                        val active = dayEnum in batch.schedule.days
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (active) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                .border(
                                    1.dp,
                                    if (active) GlassPalette.ElectricBlue.copy(alpha = 0.4f) else Color.Transparent,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (active) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                            )
                        }
                    }
                }
            }
        }

        // Card 3: Sport + Coaches + Location
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPalette.DangerTintStrong),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(AcademySportIcon(batch.sport), fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Sport", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        Text(batch.sport, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Coaches", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "★ ${coach?.name ?: "Assigned Coach"}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = GlassPalette.ObsidianBlack
                        )
                        Text("Coach", fontSize = 11.sp, color = GlassPalette.ElectricBlue, fontWeight = FontWeight.SemiBold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Location", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = batch.branchName.ifBlank { "No location" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = GlassPalette.ObsidianBlack
                        )
                    }
                }
            }
        }

        // Card 4: Enrolled Students + Default Fees
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enrolled Students", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("$enrolledCount students", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Default Fees", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("₹${batch.feeAmount.toInt()}/mo", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                }
            }
        }

        // Bottom Quick Action Tiles
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DetailShortcutTile(
                icon = Icons.Default.CheckCircle,
                label = "Attendance",
                tint = GlassPalette.ElectricBlue,
                bg = GlassPalette.IceBlue,
                onClick = onGoToAttendance,
                modifier = Modifier.weight(1f)
            )
            DetailShortcutTile(
                icon = Icons.Default.DateRange,
                label = "Fees",
                tint = GlassPalette.PurpleAccent,
                bg = GlassPalette.PurpleTint,
                onClick = onGoToFees,
                modifier = Modifier.weight(1f)
            )
            DetailShortcutTile(
                icon = Icons.Default.Person,
                label = "Add Student",
                tint = EmeraldSuccess,
                bg = GlassPalette.SuccessTint,
                onClick = onAddStudent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BatchStudentsTabContent(
    batch: Batch,
    students: List<Student>,
    onStudentClick: (String) -> Unit,
    onExistingClick: () -> Unit,
    onNewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(students, searchQuery) {
        if (searchQuery.isBlank()) students
        else students.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.phone.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by name, phone or email...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filtered.size} students",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = GlassPalette.DarkMuted
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SmallPillButton("★ ASSESS ALL", Color(0xFFF59E0B)) {}
                SmallPillButton("EXISTING", Color(0xFF6366F1), onExistingClick)
                SmallPillButton("+ NEW", GlassPalette.ElectricBlue, onNewClick)
            }
        }

        if (filtered.isEmpty()) {
            EmptyState(
                icon = "👥",
                title = "No Students Found",
                subtitle = "Tap + NEW or EXISTING to add students to this batch.",
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { student ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStudentClick(student.id) },
                        cornerRadius = 18.dp,
                        alpha = 0.88f
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudentAvatar(
                                name = student.name,
                                photoUrl = student.photoUrl,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = student.name,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ObsidianBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = student.phone.ifBlank { "No phone" },
                                    fontSize = 12.sp,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${batch.feeAmount.toInt()}/mo",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = GlassPalette.ElectricBlue
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldSuccess)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GlassPalette.WarningTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Star, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchAttendanceTabContent(
    attendanceState: com.academymanager.shared.presentation.attendance.AttendanceMarkingUiState,
    onDateSelected: (Long) -> Unit,
    onMarkAllPresent: () -> Unit,
    onMarkRemainingAbsent: () -> Unit,
    onSave: () -> Unit,
    onMarkStudent: (String, AttendanceStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredStudents = remember(attendanceState.students, searchQuery) {
        if (searchQuery.isBlank()) attendanceState.students
        else attendanceState.students.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val days = remember(attendanceState.selectedDateMillis) {
        (-4..0).map { offset ->
            val m = addDaysToMillis(attendanceState.selectedDateMillis, offset)
            Triple(m.toFormattedDate("MMM").uppercase(), m.toFormattedDate("d"), m)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // 5-Day Date Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            days.forEachIndexed { index, (monthLabel, dayNum, millis) ->
                val isSelected = index == days.lastIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) GlassPalette.ElectricBlue else Color.Transparent)
                        .clickable { onDateSelected(millis) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = monthLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else GlassPalette.DarkMuted
                    )
                    Text(
                        text = dayNum,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) Color.White else GlassPalette.ObsidianBlack
                    )
                    if (isSelected) {
                        Text("TODAY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Counts + Bulk Actions + SAVE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniCountBadge("${attendanceState.presentCount}", EmeraldSuccess, GlassPalette.SuccessTint)
                    MiniCountBadge("${attendanceState.absentCount}", CrimsonError, GlassPalette.DangerTint)
                    MiniCountBadge("${attendanceState.totalCount}", GlassPalette.DarkMuted, GlassPalette.SubtleFill)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GlassPalette.SuccessTint)
                            .clickable(onClick = onMarkAllPresent)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, null, tint = EmeraldSuccess, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("All Present", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GlassPalette.DangerTint)
                            .clickable(onClick = onMarkRemainingAbsent)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Close, null, tint = CrimsonError, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remaining Absent", color = CrimsonError, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }

            Button(
                onClick = onSave,
                enabled = !attendanceState.isSaving && attendanceState.students.isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
            ) {
                if (attendanceState.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("SAVE", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search students...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredStudents, key = { it.id }) { student ->
                val status = attendanceState.attendanceMap[student.id]
                val isPresent = status == AttendanceStatus.PRESENT || status == AttendanceStatus.LATE
                val isAbsent = status == AttendanceStatus.ABSENT

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudentAvatar(name = student.name, photoUrl = student.photoUrl, modifier = Modifier.size(42.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (status != null && status != AttendanceStatus.PRESENT && status != AttendanceStatus.ABSENT) {
                                Text(
                                    text = "Marked: ${status.toLabel()}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = status.toColor()
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                                    Text(d, fontSize = 11.sp, color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassPalette.SubtleFill)
                                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(12.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (isAbsent) CrimsonError else Color.Transparent)
                                    .clickable { onMarkStudent(student.id, AttendanceStatus.ABSENT) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("× A", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isAbsent) Color.White else GlassPalette.MutedSlate)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (isPresent) EmeraldSuccess else Color.Transparent)
                                    .clickable { onMarkStudent(student.id, AttendanceStatus.PRESENT) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✓ P", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isPresent) Color.White else GlassPalette.MutedSlate)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchFeesTabContent(
    batch: Batch,
    students: List<Student>,
    feeInvoices: List<FeeInvoice>,
    markingStudentId: String?,
    onMarkPaid: (Student) -> Unit,
    onStudentClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var pendingOnly by remember { mutableStateOf(false) }

    val paidStudentIds = remember(students, feeInvoices) {
        students.filter { student ->
            val invoices = feeInvoices.filter { it.studentId == student.id }
            val hasPending = invoices.any { it.status == FeeStatus.PENDING || it.status == FeeStatus.OVERDUE }
            val hasPaid = invoices.any { it.status == FeeStatus.PAID }
            !hasPending && hasPaid
        }.map { it.id }.toSet()
    }

    val filtered = remember(students, searchQuery, pendingOnly, paidStudentIds) {
        students.filter { student ->
            val matchesSearch = searchQuery.isBlank() ||
                student.name.contains(searchQuery, ignoreCase = true) ||
                student.phone.contains(searchQuery, ignoreCase = true)
            val isPaid = student.id in paidStudentIds
            matchesSearch && (!pendingOnly || !isPaid)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by name, phone or email...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filtered.size} students",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = GlassPalette.DarkMuted
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (pendingOnly) GlassPalette.PurpleAccent else GlassPalette.IceBlue)
                    .clickable { pendingOnly = !pendingOnly }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (pendingOnly) "PENDING ONLY" else "PENDING",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (pendingOnly) Color.White else GlassPalette.ElectricBlue
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { student ->
                val isPaid = student.id in paidStudentIds
                val isMarking = markingStudentId == student.id
                val studentPendingAmount = feeInvoices
                    .firstOrNull { it.studentId == student.id && (it.status == FeeStatus.PENDING || it.status == FeeStatus.OVERDUE) }
                    ?.amount
                    ?: student.monthlyFee?.takeIf { it > 0.0 }
                    ?: batch.feeAmount
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStudentClick(student.id) },
                    cornerRadius = 18.dp,
                    alpha = 0.88f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudentAvatar(
                            name = student.name,
                            photoUrl = student.photoUrl,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(student.phone.ifBlank { "No phone" }, fontSize = 12.sp, color = GlassPalette.DarkMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "₹${studentPendingAmount.toInt()}/mo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isPaid) EmeraldSuccess else CrimsonError
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isPaid) GlassPalette.SuccessTint else GlassPalette.DangerTint)
                                    .border(
                                        1.dp,
                                        if (isPaid) EmeraldSuccess.copy(alpha = 0.35f) else CrimsonError.copy(alpha = 0.35f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(enabled = !isPaid && !isMarking) { onMarkPaid(student) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = when {
                                        isMarking -> "SAVING..."
                                        isPaid -> "✓ PAID"
                                        else -> "MARK PAID"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPaid) EmeraldSuccess else CrimsonError
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailShortcutTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(1.dp, tint.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = tint)
    }
}

@Composable
private fun SmallPillButton(label: String, bg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}

@Composable
private fun MiniCountBadge(count: String, color: Color, bg: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(5.dp))
        Text(count, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}
