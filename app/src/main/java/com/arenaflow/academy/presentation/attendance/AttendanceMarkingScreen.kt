package com.arenaflow.academy.presentation.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.arenaflow.academy.core.ui.components.AcademySportIcon
import com.arenaflow.academy.core.ui.components.AcademyTopBar
import com.arenaflow.academy.core.ui.components.EmptyState
import com.arenaflow.academy.core.ui.components.ErrorScreen
import com.arenaflow.academy.core.ui.components.LoadingScreen
import com.arenaflow.academy.core.ui.theme.AcademyGreen
import com.arenaflow.academy.core.ui.theme.AcademyOrange
import com.arenaflow.academy.core.ui.theme.AcademyRed
import com.arenaflow.academy.core.util.toColor
import com.arenaflow.academy.core.util.toFormattedDate
import com.arenaflow.academy.core.util.toLabel
import com.arenaflow.academy.domain.model.AttendanceStatus
import com.arenaflow.academy.domain.model.Batch
import com.arenaflow.academy.domain.model.Student

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceMarkingScreen(
    batchId: String,
    onBack: () -> Unit,
    onNavigateToHistory: ((String) -> Unit)? = null,
    viewModel: AttendanceViewModel = hiltViewModel()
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
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = uiState.batch?.name ?: "Mark Attendance",
                onBack = onBack,
                actions = {
                    if (onNavigateToHistory != null) {
                        IconButton(onClick = { onNavigateToHistory(batchId) }) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Attendance History"
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!uiState.isLoading && uiState.students.isNotEmpty()) {
                Surface(
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Button(
                        onClick = { viewModel.saveAttendance() },
                        enabled = !uiState.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saving...")
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.existingSessionId != null) {
                                    "Update Attendance"
                                } else {
                                    "Save Attendance"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingScreen()
                }
                uiState.error != null && uiState.batch == null -> {
                    ErrorScreen(
                        message = uiState.error ?: "Unable to load batch",
                        onRetry = { viewModel.loadBatchForMarking(batchId) }
                    )
                }
                uiState.students.isEmpty() -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        uiState.batch?.let { batch ->
                            BatchDateHeaderCard(
                                batch = batch,
                                selectedDateMillis = uiState.selectedDateMillis,
                                isEditingExisting = uiState.existingSessionId != null,
                                onDateClick = { showDatePicker = true }
                            )
                        }
                        EmptyState(
                            icon = "👥",
                            title = "No Students in Batch",
                            subtitle = "Add students to this batch before marking attendance."
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item {
                            uiState.batch?.let { batch ->
                                BatchDateHeaderCard(
                                    batch = batch,
                                    selectedDateMillis = uiState.selectedDateMillis,
                                    isEditingExisting = uiState.existingSessionId != null,
                                    onDateClick = { showDatePicker = true }
                                )
                            }
                        }

                        item {
                            AttendanceSummaryRow(
                                presentCount = uiState.presentCount,
                                lateCount = uiState.lateCount,
                                absentCount = uiState.absentCount,
                                totalCount = uiState.totalCount,
                                onMarkAllPresent = { viewModel.markAll(AttendanceStatus.PRESENT) },
                                onMarkAllAbsent = { viewModel.markAll(AttendanceStatus.ABSENT) }
                            )
                        }

                        items(
                            items = uiState.students,
                            key = { it.id }
                        ) { student ->
                            val currentStatus = uiState.attendanceMap[student.id] ?: AttendanceStatus.PRESENT
                            StudentAttendanceRow(
                                student = student,
                                selectedStatus = currentStatus,
                                onStatusSelected = { status ->
                                    viewModel.markStudentStatus(student.id, status)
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
private fun BatchDateHeaderCard(
    batch: Batch,
    selectedDateMillis: Long,
    isEditingExisting: Boolean,
    onDateClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = AcademySportIcon(batch.sport),
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = batch.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${batch.schedule.startTime} - ${batch.schedule.endTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    if (isEditingExisting) {
                        Text(
                            text = "Editing recorded session",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onDateClick,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Change Date",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = selectedDateMillis.toFormattedDate("dd MMM yyyy"),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun AttendanceSummaryRow(
    presentCount: Int,
    lateCount: Int,
    absentCount: Int,
    totalCount: Int,
    onMarkAllPresent: () -> Unit,
    onMarkAllAbsent: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryStatChip(
                label = "Present",
                count = presentCount,
                color = AcademyGreen,
                modifier = Modifier.weight(1f)
            )
            SummaryStatChip(
                label = "Late",
                count = lateCount,
                color = AcademyOrange,
                modifier = Modifier.weight(1f)
            )
            SummaryStatChip(
                label = "Absent",
                count = absentCount,
                color = AcademyRed,
                modifier = Modifier.weight(1f)
            )
            SummaryStatChip(
                label = "Total",
                count = totalCount,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onMarkAllPresent,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AcademyGreen),
                border = BorderStroke(1.dp, AcademyGreen.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Text("Mark All Present", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = onMarkAllAbsent,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AcademyRed),
                border = BorderStroke(1.dp, AcademyRed.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Text("Mark All Absent", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
    }
}

@Composable
private fun StudentAttendanceRow(
    student: Student,
    selectedStatus: AttendanceStatus,
    onStatusSelected: (AttendanceStatus) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val initials = student.name
                    .trim()
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifEmpty { "S" }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.name.ifBlank { "Unnamed Student" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (student.phone.isNotBlank()) {
                        Text(
                            text = student.phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AttendanceStatus.entries.forEach { status ->
                    val isSelected = status == selectedStatus
                    val statusColor = status.toColor()
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onStatusSelected(status) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) statusColor else statusColor.copy(alpha = 0.1f),
                        border = if (isSelected) null else BorderStroke(1.dp, statusColor.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = status.toLabel(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else statusColor
                            )
                        }
                    }
                }
            }
        }
    }
}
