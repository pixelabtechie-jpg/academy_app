package com.arenaflow.academy.presentation.batches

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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.arenaflow.academy.core.ui.components.AcademySportIcon
import com.arenaflow.academy.core.ui.components.AcademyTopBar
import com.arenaflow.academy.core.ui.components.EmptyState
import com.arenaflow.academy.core.ui.components.ErrorScreen
import com.arenaflow.academy.core.ui.components.GlassCard
import com.arenaflow.academy.core.ui.components.GlassPalette
import com.arenaflow.academy.core.ui.components.LoadingScreen
import com.arenaflow.academy.domain.model.Batch
import com.arenaflow.academy.domain.model.Sport
import com.arenaflow.academy.domain.model.UserRole
import java.time.DayOfWeek

@Composable
fun BatchListScreen(
    onBatchClick: (String) -> Unit,
    onAddBatchClick: () -> Unit,
    onBack: (() -> Unit)? = null,
    showTopBar: Boolean = true,
    viewModel: BatchViewModel = hiltViewModel()
) {
    val state by viewModel.listState.collectAsState()
    var selectedLocation by remember { mutableStateOf("All Locations") }
    var selectedTimeSlot by remember { mutableStateOf("All") }

    val distinctLocations = remember(state.batches) {
        listOf("All Locations") + state.batches.map { it.courtId }.filter { it.isNotBlank() }.distinct()
    }

    val displayedBatches = remember(state.filteredBatches, selectedLocation, selectedTimeSlot) {
        state.filteredBatches.filter { batch ->
            val matchesLocation = selectedLocation == "All Locations" ||
                batch.courtId.equals(selectedLocation, ignoreCase = true)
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

    Scaffold(
        containerColor = if (showTopBar) Color(0xFFF8FAFC) else Color.Transparent,
        topBar = {
            if (showTopBar) {
                AcademyTopBar(
                    title = "Batches & Schedules",
                    onBack = onBack
                )
            }
        },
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
                    focusedContainerColor = Color.White.copy(alpha = 0.92f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.78f),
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
                    LazyColumn(
                        modifier = Modifier.weight(1f),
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
                                onClick = { onBatchClick(batch.id) }
                            )
                        }
                    }
                }
            }
        }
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
                if (selected) GlassPalette.ElectricBlue else Color.White.copy(alpha = 0.82f)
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
    onClick: () -> Unit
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
                                    if (active) GlassPalette.ElectricBlue else Color(0xFFF1F5F9)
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
                        .background(Color(0xFFF1F5F9))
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

            // Meta Chips: Coach, Location, Monthly Fee
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetaTag(
                    icon = Icons.Default.Person,
                    text = coachName ?: "Coach",
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (batch.courtId.isNotBlank()) {
                    MetaTag(
                        icon = Icons.Default.LocationOn,
                        text = batch.courtId,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GlassPalette.IceBlue)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "₹${batch.feeAmount.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ElectricBlue
                    )
                }
            }

            // Bottom Quick Action Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BatchActionPill(
                    icon = Icons.Default.CheckCircle,
                    label = "Attendance",
                    isPrimary = true,
                    onClick = onClick,
                    modifier = Modifier.weight(1f)
                )
                BatchActionPill(
                    icon = Icons.Default.DateRange,
                    label = "Schedule",
                    isPrimary = false,
                    onClick = onClick,
                    modifier = Modifier.weight(1f)
                )
                BatchActionPill(
                    icon = Icons.Default.Face,
                    label = "Students",
                    isPrimary = false,
                    onClick = onClick,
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
            .background(Color(0xFFF1F5F9))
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
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isPrimary) GlassPalette.IceBlue else Color(0xFFF8FAFC))
            .border(
                1.dp,
                if (isPrimary) GlassPalette.ElectricBlue.copy(alpha = 0.25f) else GlassPalette.Hairline,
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
            tint = if (isPrimary) GlassPalette.ElectricBlue else GlassPalette.DarkMuted,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isPrimary) GlassPalette.ElectricBlue else GlassPalette.ObsidianBlack,
            maxLines = 1
        )
    }
}
