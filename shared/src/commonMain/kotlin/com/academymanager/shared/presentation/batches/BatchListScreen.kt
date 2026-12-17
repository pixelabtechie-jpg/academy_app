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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassGradientHeader
import com.academymanager.core.ui.components.GlassPullToRefreshBox
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.Sport
import com.academymanager.domain.model.UserRole
import kotlinx.datetime.DayOfWeek

@Composable
fun BatchListScreen(
    onBatchClick: (String) -> Unit,
    onAddBatchClick: () -> Unit,
    onEditBatch: (String) -> Unit = onBatchClick,
    onMarkAttendance: (String) -> Unit = onBatchClick,
    onAddEnquiry: (String) -> Unit = onBatchClick,
    onAddStudentForBatch: (String) -> Unit = {},
    onBack: (() -> Unit)? = null,
    showTopBar: Boolean = true,
    viewModel: BatchViewModel = koinViewModel()
) {
    val state by viewModel.listState.collectAsState()
    var selectedLocation by remember { mutableStateOf("All Locations") }
    var selectedTimeSlot by remember { mutableStateOf("All") }
    var batchToDelete by remember { mutableStateOf<Batch?>(null) }

    batchToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { batchToDelete = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Delete Batch", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text("Are you sure you want to delete ${target.name}?", color = GlassPalette.DarkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteBatch(target.id)
                        batchToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { batchToDelete = null }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    val distinctLocations = remember(state.batches) {
        listOf("All Locations") + state.batches.map { it.branchName }.filter { it.isNotBlank() }.distinct()
    }

    val displayedBatches = remember(state.filteredBatches, selectedLocation, selectedTimeSlot) {
        state.filteredBatches.filter { batch ->
            val matchesLocation = selectedLocation == "All Locations" ||
                batch.branchName.equals(selectedLocation, ignoreCase = true)
            val startUpper = batch.schedule.startTime.uppercase()
            val matchesTime = when (selectedTimeSlot) {
                "Morning" -> startUpper.contains("AM")
                "Afternoon" -> startUpper.contains("PM") &&
                    (startUpper.startsWith("12") || startUpper.startsWith("1:") ||
                        startUpper.startsWith("2:") || startUpper.startsWith("3:") ||
                        startUpper.startsWith("4:"))
                "Evening" -> startUpper.contains("PM") &&
                    !(startUpper.startsWith("12") || startUpper.startsWith("1:") ||
                        startUpper.startsWith("2:") || startUpper.startsWith("3:") ||
                        startUpper.startsWith("4:"))
                else -> true
            }
            matchesLocation && matchesTime
        }
    }

    val scaffoldContent: @Composable () -> Unit = {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                if (showTopBar && state.userRole == UserRole.OWNER) {
                    FloatingActionButton(
                        onClick = onAddBatchClick,
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create Batch"
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (showTopBar) {
                    GlassGradientHeader(
                        title = "Batches & Schedules",
                        onBack = onBack
                    )
                }
            // Modern Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Batches",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    Text(
                        text = "${displayedBatches.size} total",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                }
                if (state.userRole == UserRole.OWNER) {
                    Button(
                        onClick = onAddBatchClick,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "New",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Location Filter Pills
            if (distinctLocations.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(distinctLocations) { loc ->
                        BatchFilterPill(
                            label = loc,
                            selected = selectedLocation == loc,
                            onClick = { selectedLocation = loc }
                        )
                    }
                }
            }

            // Time-of-Day Filter Pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("All", "Morning", "Afternoon", "Evening")) { slot ->
                    BatchFilterPill(
                        label = slot,
                        selected = selectedTimeSlot == slot,
                        onClick = { selectedTimeSlot = slot }
                    )
                }
                items(Sport.entries) { sport ->
                    val isSelected = state.selectedSportFilter.equals(sport.name, ignoreCase = true)
                    BatchFilterPill(
                        label = "${sport.emoji} ${sport.displayName}",
                        selected = isSelected,
                        onClick = {
                            viewModel.onSportFilterSelected(if (isSelected) null else sport.name)
                        }
                    )
                }
            }

            // Frosted Glass Search Bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                placeholder = {
                    Text("Search batches by name, coach, sport, location...", color = GlassPalette.MutedSlate)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = GlassPalette.ElectricBlue
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = GlassPalette.DarkMuted
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GlassPalette.ElectricBlue,
                    unfocusedBorderColor = GlassPalette.Hairline,
                    focusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.92f),
                    unfocusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.78f),
                    focusedTextColor = GlassPalette.ObsidianBlack,
                    unfocusedTextColor = GlassPalette.ObsidianBlack
                )
            )

            when {
                state.isLoading -> {
                    LoadingScreen(modifier = Modifier.weight(1f))
                }
                state.error != null -> {
                    ErrorScreen(
                        message = state.error ?: "Unable to load batches",
                        onRetry = viewModel::loadBatches,
                        modifier = Modifier.weight(1f)
                    )
                }
                displayedBatches.isEmpty() -> {
                    val isFiltered = state.searchQuery.isNotBlank() ||
                        state.selectedSportFilter != null ||
                        selectedLocation != "All Locations" ||
                        selectedTimeSlot != "All"
                    EmptyState(
                        icon = "📅",
                        title = if (isFiltered) "No matching batches" else "No batches yet",
                        subtitle = if (isFiltered) {
                            "Try clearing your search or filters."
                        } else {
                            "Tap + New above to create your first training batch."
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> {
                    GlassPullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { viewModel.refresh() },
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 6.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(displayedBatches, key = { it.id }) { batch ->
                                val coachName = state.coaches[batch.coachId]?.name
                                val enrolledCount = state.studentCountsByBatch[batch.id] ?: 0
                                BatchGlassListCard(
                                    batch = batch,
                                    coachName = coachName,
                                    enrolledCount = enrolledCount,
                                    onClick = { onBatchClick(batch.id) },
                                    onEdit = { onEditBatch(batch.id) },
                                    onDelete = { batchToDelete = batch },
                                    onAttendance = { onMarkAttendance(batch.id) },
                                    onEnquiry = { onAddEnquiry(batch.id) },
                                    onAddStudent = { onAddStudentForBatch(batch.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
    if (showTopBar) {
        LightGlassBackdrop { scaffoldContent() }
    } else {
        scaffoldContent()
    }
}

@Composable
private fun BatchFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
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
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else GlassPalette.ObsidianBlack
        )
    }
}

@Composable
private fun BatchGlassListCard(
    batch: Batch,
    coachName: String?,
    enrolledCount: Int,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAttendance: () -> Unit,
    onEnquiry: () -> Unit,
    onAddStudent: () -> Unit
) {
    val allDays = listOf(
        DayOfWeek.MONDAY to "M",
        DayOfWeek.TUESDAY to "T",
        DayOfWeek.WEDNESDAY to "W",
        DayOfWeek.THURSDAY to "T",
        DayOfWeek.FRIDAY to "F",
        DayOfWeek.SATURDAY to "S",
        DayOfWeek.SUNDAY to "S"
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 22.dp,
        alpha = 0.82f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Sport Icon + Name + Time Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPalette.IceBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = AcademySportIcon(batch.sport),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = batch.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GlassPalette.IceBlue)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${batch.schedule.startTime} - ${batch.schedule.endTime}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = GlassPalette.ElectricBlue
                    )
                }
            }

            // Weekly Day Circles + Headcount Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    allDays.forEach { (dayEnum, letter) ->
                        val active = dayEnum in batch.schedule.days
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) GlassPalette.ElectricBlue else GlassPalette.SubtleFill
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else GlassPalette.MutedSlate
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GlassPalette.SubtleFill)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$enrolledCount / ${batch.capacity}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack
                    )
                }
            }

            // Meta Chips: Coach, Location, Monthly Fee + Edit/Delete icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaTag(
                        icon = Icons.Default.Person,
                        text = coachName ?: "Coach",
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (batch.branchName.isNotBlank()) {
                        MetaTag(
                            icon = Icons.Default.LocationOn,
                            text = batch.branchName,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GlassPalette.SuccessTint)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "₹${batch.feeAmount.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(GlassPalette.SubtleFill)
                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(8.dp))
                            .clickable(onClick = onEdit),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Batch",
                            tint = GlassPalette.DarkMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(GlassPalette.DangerTint)
                            .border(1.dp, GlassPalette.DangerBorder, RoundedCornerShape(8.dp))
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Batch",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Bottom Quick Action Pills: Attendance, Enquiry, + Student
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BatchActionPill(
                    icon = Icons.Default.CheckCircle,
                    label = "Attendance",
                    tint = GlassPalette.ElectricBlue,
                    bg = GlassPalette.IceBlue,
                    onClick = onAttendance,
                    modifier = Modifier.weight(1f)
                )
                BatchActionPill(
                    icon = Icons.Default.Email,
                    label = "Enquiry",
                    tint = Color(0xFFD97706),
                    bg = GlassPalette.WarningTintSoft,
                    onClick = onEnquiry,
                    modifier = Modifier.weight(1f)
                )
                BatchActionPill(
                    icon = Icons.Default.Face,
                    label = "+ Student",
                    tint = Color(0xFF059669),
                    bg = GlassPalette.SuccessTint,
                    onClick = onAddStudent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetaTag(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GlassPalette.SubtleFill)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GlassPalette.ElectricBlue,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = GlassPalette.ObsidianBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BatchActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(
                1.dp,
                tint.copy(alpha = 0.22f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = tint,
            maxLines = 1
        )
    }
}
