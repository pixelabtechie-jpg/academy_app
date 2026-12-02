package com.arenaflow.academy.presentation.batches

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.arenaflow.academy.core.ui.components.AcademySportIcon
import com.arenaflow.academy.core.ui.components.AcademyTopBar
import com.arenaflow.academy.core.ui.components.ErrorScreen
import com.arenaflow.academy.core.ui.components.LoadingScreen
import com.arenaflow.academy.core.ui.components.StatusBadge
import com.arenaflow.academy.core.ui.theme.AcademyBlue
import com.arenaflow.academy.core.ui.theme.AcademyGreen
import com.arenaflow.academy.core.ui.theme.AcademyOrange
import com.arenaflow.academy.core.ui.theme.AcademyRed
import com.arenaflow.academy.domain.model.Batch
import com.arenaflow.academy.domain.model.Coach
import com.arenaflow.academy.domain.model.Sport
import com.arenaflow.academy.domain.model.Student
import java.time.DayOfWeek

@Composable
fun BatchDetailScreen(
    batchId: String,
    onBack: () -> Unit,
    onEditBatch: (String) -> Unit,
    onMarkAttendance: (String) -> Unit = {},
    onViewAttendanceHistory: (String) -> Unit = {},
    onStudentClick: (String) -> Unit = {},
    viewModel: BatchViewModel = hiltViewModel()
) {
    val detailState by viewModel.detailState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEnrollDialog by remember { mutableStateOf(false) }

    LaunchedEffect(batchId) {
        viewModel.loadBatchDetail(batchId)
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

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = detailState.batch?.name ?: "Batch Details",
                onBack = onBack,
                actions = {
                    if (detailState.batch != null) {
                        IconButton(onClick = { onEditBatch(batchId) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Batch"
                            )
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !detailState.isDeleting
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Batch"
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        when {
            detailState.isLoading -> {
                LoadingScreen(modifier = Modifier.padding(paddingValues))
            }
            detailState.error != null -> {
                ErrorScreen(
                    message = detailState.error ?: "Failed to load batch",
                    onRetry = { viewModel.loadBatchDetail(batchId) },
                    modifier = Modifier.padding(paddingValues)
                )
            }
            detailState.batch != null -> {
                val batch = detailState.batch!!
                val enrolledStudents = detailState.enrolledStudents

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        BatchOverviewCard(
                            batch = batch,
                            coach = detailState.coach,
                            enrolledCount = enrolledStudents.size
                        )
                    }

                    item {
                        BatchScheduleCard(batch = batch)
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { onMarkAttendance(batchId) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Mark Attendance")
                            }
                            OutlinedButton(
                                onClick = { onViewAttendanceHistory(batchId) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("History")
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Enrolled Students (${enrolledStudents.size}/${batch.capacity})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            FilledTonalButton(
                                onClick = { showEnrollDialog = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Student")
                            }
                        }
                    }

                    if (enrolledStudents.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Text(
                                    text = "No students enrolled in this batch yet. Tap 'Add Student' to enroll.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(enrolledStudents, key = { it.id }) { student ->
                            EnrolledStudentItem(
                                student = student,
                                onClick = { onStudentClick(student.id) },
                                onRemove = { viewModel.removeStudentFromBatch(student, batchId) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Batch") },
            text = {
                Text("Are you sure you want to delete \"${detailState.batch?.name}\"? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteBatch(batchId)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = AcademyRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showEnrollDialog) {
        val availableStudents = detailState.allStudents.filter { student ->
            !student.batchIds.contains(batchId)
        }
        EnrollStudentDialog(
            availableStudents = availableStudents,
            onDismiss = { showEnrollDialog = false },
            onSelectStudent = { student ->
                showEnrollDialog = false
                viewModel.enrollStudentInBatch(student, batchId)
            }
        )
    }
}

@Composable
private fun BatchOverviewCard(
    batch: Batch,
    coach: Coach?,
    enrolledCount: Int
) {
    val sportDisplay = Sport.entries.find { it.name.equals(batch.sport, ignoreCase = true) }?.displayName
        ?: batch.sport.ifBlank { "General" }
    val capacity = batch.capacity.coerceAtLeast(1)
    val occupancyFraction = (enrolledCount.toFloat() / capacity.toFloat()).coerceIn(0f, 1f)
    val capacityColor = when {
        occupancyFraction >= 1f -> AcademyRed
        occupancyFraction >= 0.8f -> AcademyOrange
        else -> AcademyGreen
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Text(
                        text = AcademySportIcon(batch.sport),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = batch.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (batch.courtId.isNotBlank()) {
                            Text(
                                text = "Venue: ${batch.courtId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
                StatusBadge(status = sportDisplay, color = AcademyBlue)
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Coach",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = coach?.name ?: "Unassigned",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    if (!coach?.phone.isNullOrBlank()) {
                        Text(
                            text = coach?.phone.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Monthly Fee",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = if (batch.feeAmount > 0) "₹${batch.feeAmount.toInt()}" else "Free",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Occupancy",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "$enrolledCount / ${batch.capacity} spots filled",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = capacityColor
                    )
                }
                LinearProgressIndicator(
                    progress = { occupancyFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = capacityColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BatchScheduleCard(batch: Batch) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Weekly Schedule",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DayOfWeek.entries.forEach { day ->
                    val isScheduled = batch.schedule.days.contains(day)
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (isScheduled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        }
                    ) {
                        Text(
                            text = day.name.take(3).lowercase().replaceFirstChar { it.uppercase() },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isScheduled) FontWeight.Bold else FontWeight.Normal,
                            color = if (isScheduled) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            }
                        )
                    }
                }
            }

            Text(
                text = "Timing: ${batch.schedule.startTime} – ${batch.schedule.endTime}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EnrolledStudentItem(
    student: Student,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (student.phone.isNotBlank()) {
                        Text(
                            text = student.phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove from batch",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun EnrollStudentDialog(
    availableStudents: List<Student>,
    onDismiss: () -> Unit,
    onSelectStudent: (Student) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enroll Student") },
        text = {
            if (availableStudents.isEmpty()) {
                Text(
                    text = "All registered students are already enrolled in this batch.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(availableStudents, key = { it.id }) { student ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectStudent(student) },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                if (student.phone.isNotBlank()) {
                                    Text(
                                        text = student.phone,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
