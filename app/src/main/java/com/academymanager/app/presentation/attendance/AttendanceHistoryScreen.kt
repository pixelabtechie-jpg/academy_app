package com.academymanager.app.presentation.attendance

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.academymanager.app.core.ui.components.AcademySportIcon
import com.academymanager.app.core.ui.components.AcademyTopBar
import com.academymanager.app.core.ui.components.EmptyState
import com.academymanager.app.core.ui.components.ErrorScreen
import com.academymanager.app.core.ui.components.LoadingScreen
import com.academymanager.app.core.ui.components.StatusBadge
import com.academymanager.app.core.ui.theme.AcademyGreen
import com.academymanager.app.core.ui.theme.AcademyOrange
import com.academymanager.app.core.ui.theme.AcademyRed
import com.academymanager.app.core.util.toColor
import com.academymanager.app.core.util.toFormattedDate
import com.academymanager.app.core.util.toLabel
import com.academymanager.app.domain.model.AttendanceSession
import com.academymanager.app.domain.model.AttendanceStatus

@Composable
fun AttendanceHistoryScreen(
    batchId: String,
    onBack: () -> Unit,
    onNavigateToMarking: ((String) -> Unit)? = null,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val uiState by viewModel.historyState.collectAsState()

    LaunchedEffect(batchId) {
        viewModel.loadAttendanceHistory(batchId)
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = uiState.batch?.name?.let { "$it History" } ?: "Attendance History",
                onBack = onBack
            )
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
                uiState.error != null -> {
                    ErrorScreen(
                        message = uiState.error ?: "Unable to load attendance history",
                        onRetry = { viewModel.loadAttendanceHistory(batchId) }
                    )
                }
                uiState.sessions.isEmpty() -> {
                    EmptyState(
                        icon = "📋",
                        title = "No Attendance Recorded",
                        subtitle = "Recorded attendance sessions for this batch will appear here."
                    )
                }
                else -> {
                    val filtered = uiState.filteredSessions
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            HistoryOverviewCard(uiState = uiState)
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HistoryFilter.entries.forEach { filter ->
                                    FilterChip(
                                        selected = uiState.selectedFilter == filter,
                                        onClick = { viewModel.setHistoryFilter(filter) },
                                        label = { Text(filter.label) }
                                    )
                                }
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No sessions found for ${uiState.selectedFilter.label.lowercase()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        } else {
                            items(
                                items = filtered,
                                key = { it.id.ifBlank { it.date.seconds.toString() } }
                            ) { session ->
                                SessionHistoryCard(
                                    session = session,
                                    studentNameMap = uiState.studentNameMap,
                                    onEditClick = onNavigateToMarking?.let { navigate ->
                                        { navigate(batchId) }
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
private fun HistoryOverviewCard(uiState: AttendanceHistoryUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            uiState.batch?.let { batch ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = AcademySportIcon(batch.sport),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = batch.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OverviewMetric(
                    label = "Sessions",
                    value = uiState.totalSessions.toString()
                )
                OverviewMetric(
                    label = "Avg Attendance",
                    value = "${uiState.averageAttendancePercent}%"
                )
                OverviewMetric(
                    label = "Present",
                    value = uiState.totalPresent.toString()
                )
                OverviewMetric(
                    label = "Absent",
                    value = uiState.totalAbsent.toString()
                )
            }
        }
    }
}

@Composable
private fun OverviewMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun SessionHistoryCard(
    session: AttendanceSession,
    studentNameMap: Map<String, String>,
    onEditClick: (() -> Unit)?
) {
    var expanded by remember { mutableStateOf(false) }

    val presentCount = session.records.count { it.status == AttendanceStatus.PRESENT }
    val lateCount = session.records.count { it.status == AttendanceStatus.LATE }
    val absentCount = session.records.count { it.status == AttendanceStatus.ABSENT }
    val totalCount = session.records.size
    val attendancePercent = if (totalCount > 0) ((presentCount + lateCount) * 100) / totalCount else 0

    val percentColor = when {
        attendancePercent >= 75 -> AcademyGreen
        attendancePercent >= 50 -> AcademyOrange
        else -> AcademyRed
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.date.toFormattedDate("EEE, dd MMM yyyy"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "P: $presentCount  •  L: $lateCount  •  A: $absentCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(
                        status = "$attendancePercent%",
                        color = percentColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))

                    if (session.records.isEmpty()) {
                        Text(
                            text = "No student records in this session.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    } else {
                        session.records.forEach { record ->
                            val studentName = studentNameMap[record.studentId] ?: "Student (${record.studentId.take(6)})"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = studentName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(
                                    status = record.status.toLabel(),
                                    color = record.status.toColor()
                                )
                            }
                        }
                    }

                    if (onEditClick != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onEditClick) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mark / Edit")
                            }
                        }
                    }
                }
            }
        }
    }
}
