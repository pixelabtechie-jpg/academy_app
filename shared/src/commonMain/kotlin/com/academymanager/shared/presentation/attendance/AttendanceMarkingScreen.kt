package com.academymanager.shared.presentation.attendance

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.domain.model.AttendanceStatus
import com.academymanager.domain.model.Student
import com.academymanager.shared.presentation.students.StudentAvatar
import com.academymanager.core.common.addDaysToMillis
import com.academymanager.core.common.daysBetweenMillis
import com.academymanager.core.common.toFormattedDate
import com.academymanager.shared.util.toColor
import com.academymanager.shared.util.toLabel

private val EmeraldGreen = Color(0xFF10B981)
private val CrimsonRed = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceMarkingScreen(
    batchId: String,
    onBack: () -> Unit,
    onNavigateToHistory: ((String) -> Unit)? = null,
    viewModel: AttendanceViewModel = koinViewModel()
) {
    val uiState by viewModel.markingState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(batchId) {
        viewModel.loadBatchForMarking(batchId)
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            snackbarHostState.showSnackbar("Attendance saved successfully")
            viewModel.clearSaveSuccess()
        }
    }

    LaunchedEffect(uiState.error) {
        val err = uiState.error
        if (err != null && uiState.batch != null) {
            snackbarHostState.showSnackbar(err)
            viewModel.clearMarkingError()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.selectedDateMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.onDateSelected(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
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
                // 1. Curved Blue Glass Header with Save CTA (extends into status bar)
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
                                    text = uiState.batch?.name ?: "Batch Attendance",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Mark Attendance",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onNavigateToHistory != null) {
                                IconButton(
                                    onClick = { onNavigateToHistory(batchId) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "History",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                    .clickable(enabled = !uiState.isSaving && uiState.students.isNotEmpty()) {
                                        viewModel.saveAttendance()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (uiState.isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Save",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. 5-Day Horizontal Date Strip
                FiveDayDateStrip(
                    selectedDateMillis = uiState.selectedDateMillis,
                    onDateSelected = { viewModel.onDateSelected(it) },
                    onOpenCalendar = { showDatePicker = true }
                )

                when {
                    uiState.isLoading -> {
                        LoadingScreen(modifier = Modifier.weight(1f))
                    }
                    uiState.error != null && uiState.batch == null -> {
                        ErrorScreen(
                            message = uiState.error ?: "Unable to load batch",
                            onRetry = { viewModel.loadBatchForMarking(batchId) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    uiState.students.isEmpty() -> {
                        EmptyState(
                            icon = "👥",
                            title = "No Students in Batch",
                            subtitle = "Add students to this batch before marking attendance.",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    else -> {
                        // 3. Bulk Actions + Live Count Pills
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(GlassPalette.SuccessTint)
                                        .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(50))
                                        .clickable { viewModel.markAll(AttendanceStatus.PRESENT) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Check, null, tint = EmeraldGreen, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("All Present", color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(GlassPalette.DangerTint)
                                        .border(1.dp, CrimsonRed.copy(alpha = 0.35f), RoundedCornerShape(50))
                                        .clickable { viewModel.markRemainingAbsent() }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Close, null, tint = CrimsonRed, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Remaining Absent", color = CrimsonRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AttendanceCountPill(
                                    icon = Icons.Default.Check,
                                    text = "${uiState.presentCount} Present",
                                    color = EmeraldGreen,
                                    bg = GlassPalette.SuccessTint
                                )
                                AttendanceCountPill(
                                    icon = Icons.Default.Close,
                                    text = "${uiState.absentCount} Absent",
                                    color = CrimsonRed,
                                    bg = GlassPalette.DangerTint
                                )
                                AttendanceCountPill(
                                    icon = Icons.Default.Person,
                                    text = "${uiState.totalCount} Total",
                                    color = GlassPalette.ElectricBlue,
                                    bg = GlassPalette.IceBlue
                                )
                            }
                        }

                        // 4. Student List
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.students, key = { it.id }) { student ->
                                val status = uiState.attendanceMap[student.id]
                                StudentAttendanceGlassRow(
                                    student = student,
                                    selectedStatus = status,
                                    onStatusSelected = { newStatus ->
                                        viewModel.markStudentStatus(student.id, newStatus)
                                    }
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
private fun FiveDayDateStrip(
    selectedDateMillis: Long,
    onDateSelected: (Long) -> Unit,
    onOpenCalendar: () -> Unit
) {
    val days = remember(selectedDateMillis) {
        (-4..0).map { offset ->
            val m = addDaysToMillis(selectedDateMillis, offset)
            Triple(m.toFormattedDate("EEE"), m.toFormattedDate("d"), m)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GlassPalette.PureWhite.copy(alpha = 0.72f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEachIndexed { index, (dayLabel, dayNum, millis) ->
            val isSelected = index == days.lastIndex
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        val diff = daysBetweenMillis(selectedDateMillis, millis)
                        if (diff != 0L) onDateSelected(millis)
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dayLabel,
                    fontSize = 11.sp,
                    color = if (isSelected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) GlassPalette.ElectricBlue else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayNum,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isSelected) Color.White else GlassPalette.ObsidianBlack
                    )
                }
            }
        }

        IconButton(
            onClick = onOpenCalendar,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(GlassPalette.IceBlue)
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Pick Date",
                tint = GlassPalette.ElectricBlue,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AttendanceCountPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: Color,
    bg: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}

@Composable
private fun StudentAttendanceGlassRow(
    student: Student,
    selectedStatus: AttendanceStatus?,
    onStatusSelected: (AttendanceStatus) -> Unit
) {
    val isPresent = selectedStatus == AttendanceStatus.PRESENT || selectedStatus == AttendanceStatus.LATE
    val isAbsent = selectedStatus == AttendanceStatus.ABSENT

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        alpha = 0.88f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    text = student.name.ifBlank { "Unnamed Student" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (selectedStatus != null && selectedStatus != AttendanceStatus.PRESENT && selectedStatus != AttendanceStatus.ABSENT) {
                    Text(
                        text = "Marked: ${selectedStatus.toLabel()}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = selectedStatus.toColor()
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("M", "T", "W", "T", "F", "S").forEach { d ->
                        Text(
                            text = d,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GlassPalette.DarkMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Segmented A | P Toggle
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
                        .background(if (isAbsent) CrimsonRed else Color.Transparent)
                        .clickable { onStatusSelected(AttendanceStatus.ABSENT) }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Absent",
                        tint = if (isAbsent) Color.White else GlassPalette.MutedSlate,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "A",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAbsent) Color.White else GlassPalette.MutedSlate
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isPresent) EmeraldGreen else Color.Transparent)
                        .clickable { onStatusSelected(AttendanceStatus.PRESENT) }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Present",
                        tint = if (isPresent) Color.White else GlassPalette.MutedSlate,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "P",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPresent) Color.White else GlassPalette.MutedSlate
                    )
                }
            }
        }
    }
}
