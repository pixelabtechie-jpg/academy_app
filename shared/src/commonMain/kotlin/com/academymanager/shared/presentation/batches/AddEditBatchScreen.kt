package com.academymanager.shared.presentation.batches

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.domain.model.Sport
import kotlinx.datetime.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditBatchScreen(
    batchId: String? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit = onBack,
    viewModel: BatchViewModel = koinViewModel()
) {
    val formState by viewModel.formState.collectAsState()
    var timePickerTarget by remember { mutableStateOf<String?>(null) }

    var showAddCoachSheet by remember { mutableStateOf(false) }
    var locationExpanded by remember { mutableStateOf(false) }
    var additionalInfo by remember { mutableStateOf("") }

    LaunchedEffect(batchId) {
        viewModel.initAddEditBatch(batchId)
    }

    LaunchedEffect(formState.saveSuccess) {
        if (formState.saveSuccess) {
            viewModel.resetSaveSuccess()
            onSaved()
        }
    }

    LightGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Modern Header with Back + SAVE pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                            .border(1.dp, GlassPalette.Hairline, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = GlassPalette.ObsidianBlack
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (formState.isEditMode) "Edit Batch" else "Add New Batch",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                }

                Button(
                    onClick = viewModel::saveBatch,
                    enabled = !formState.isSaving,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("SAVE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            if (formState.isLoading) {
                LoadingScreen(modifier = Modifier.weight(1f))
                return@Column
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Card 1: Batch Name & Sport Pills
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    alpha = 0.82f
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionLabel("BATCH NAME *")
                        OutlinedTextField(
                            value = formState.name,
                            onValueChange = viewModel::onNameChange,
                            placeholder = { Text("e.g. Morning Batch", color = GlassPalette.MutedSlate) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        SectionLabel("SPORT *")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Sport.entries.take(8).forEach { sport ->
                                val selected = formState.sport.equals(sport.name, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (selected) GlassPalette.ElectricBlue
                                            else GlassPalette.PureWhite.copy(alpha = 0.85f)
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                            RoundedCornerShape(50)
                                        )
                                        .clickable { viewModel.onSportChange(sport.name) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "${sport.emoji} ${sport.displayName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                    )
                                }
                            }
                        }
                    }
                }

                // Card 2: Assigned Coaches + Add Coach Sheet Trigger
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    alpha = 0.82f
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionLabel("ASSIGNED COACHES")
                        Text(
                            text = "Each coach earns their own hourly rate × Split %. Add multiple for co-teaching or split pay.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )

                        val assignedCoach = formState.coaches.find { it.id == formState.coachId }
                        if (assignedCoach == null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.SubtleFill)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = GlassPalette.DarkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "No coaches assigned — batch stays under your account",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.IceBlue)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, null, tint = GlassPalette.ElectricBlue)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = assignedCoach.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = GlassPalette.ObsidianBlack
                                        )
                                        Text(
                                            text = "100% Split",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GlassPalette.ElectricBlue
                                        )
                                    }
                                }
                                IconButton(onClick = { viewModel.onCoachChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = GlassPalette.DarkMuted)
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.IceBlue)
                                .border(
                                    1.dp,
                                    GlassPalette.ElectricBlue.copy(alpha = 0.35f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { showAddCoachSheet = true }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = GlassPalette.ElectricBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add Coach",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ElectricBlue
                                )
                            }
                        }
                    }
                }

                // Card 3: Location & Timing
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    alpha = 0.82f
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionLabel("LOCATION & TIMING")

                        val selectedLocationName = formState.locations
                            .firstOrNull { it.id == formState.courtId }
                            ?.let { if (it.city.isNotBlank()) "${it.name} (${it.city})" else it.name }
                            ?: formState.courtId
                        ExposedDropdownMenuBox(
                            expanded = locationExpanded,
                            onExpandedChange = { locationExpanded = !locationExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedLocationName,
                                onValueChange = {},
                                readOnly = true,
                                placeholder = { Text("Select a location (optional)", color = GlassPalette.MutedSlate) },
                                leadingIcon = {
                                    Icon(Icons.Default.LocationOn, null, tint = GlassPalette.ElectricBlue)
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = locationExpanded,
                                onDismissRequest = { locationExpanded = false }
                            ) {
                                if (formState.locations.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("No locations available", color = GlassPalette.MutedSlate) },
                                        enabled = false,
                                        onClick = {}
                                    )
                                } else {
                                    formState.locations.forEach { loc ->
                                        val label = if (loc.city.isNotBlank()) "${loc.name} (${loc.city})" else loc.name
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                viewModel.onCourtChange(loc.id)
                                                locationExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = formState.startTime,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Start Time *") },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = GlassPalette.ElectricBlue
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable {
                                            timePickerTarget = "start"
                                        }
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = formState.endTime,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("End Time *") },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = GlassPalette.ElectricBlue
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable {
                                            timePickerTarget = "end"
                                        }
                                )
                            }
                        }
                    }
                }

                // Card 4: Batch Days (2-Column Grid with Blue Check Squares)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    alpha = 0.82f
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionLabel("BATCH DAYS *")
                        Text(
                            text = "Attendance can only be marked on selected days",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )

                        val days = DayOfWeek.entries
                        days.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { day ->
                                    val isSelected = formState.selectedDays.contains(day)
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { viewModel.onToggleDay(day) }
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(
                                                    if (isSelected) GlassPalette.ElectricBlue
                                                    else GlassPalette.SubtleFill
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                    RoundedCornerShape(7.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = day.name.take(3).lowercase()
                                                .replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Card 5: Monthly Fees, Capacity & Additional Info
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    alpha = 0.82f
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionLabel("MONTHLY FEES & CAPACITY")
                        Text(
                            text = "Leave fee blank to set per-student fees",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = formState.feeAmount,
                                onValueChange = viewModel::onFeeAmountChange,
                                label = { Text("Monthly Fees (₹)") },
                                placeholder = { Text("Monthly fees") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassFieldColors(),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = formState.capacity,
                                onValueChange = viewModel::onCapacityChange,
                                label = { Text("Max Capacity *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = additionalInfo,
                            onValueChange = { additionalInfo = it },
                            label = { Text("Additional Information") },
                            placeholder = { Text("Additional information (optional)") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                val errorMsg = formState.validationError ?: formState.error
                if (errorMsg != null) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = viewModel::saveBatch,
                    enabled = !formState.isSaving,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    if (formState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (formState.isEditMode) "Update Batch" else "Create Batch",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Add Coach Modal Bottom Sheet
    if (showAddCoachSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddCoachSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Coach",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    IconButton(onClick = { showAddCoachSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassPalette.DarkMuted)
                    }
                }

                if (formState.coaches.isEmpty()) {
                    Text(
                        text = "No coaches found in this academy yet. Add coaches from Manage Coaches.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlassPalette.DarkMuted,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    formState.coaches.forEach { coach ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.CoolWhite)
                                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.onCoachChange(coach.id)
                                    showAddCoachSheet = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(GlassPalette.IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, null, tint = GlassPalette.ElectricBlue)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = coach.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Text(
                                        text = coach.phone.ifBlank { "Coach" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GlassPalette.DarkMuted
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(GlassPalette.IceBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Assign",
                                    tint = GlassPalette.ElectricBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    timePickerTarget?.let { target ->
        val initialTime = if (target == "start") formState.startTime else formState.endTime
        BatchTimePickerDialog(
            initialTime = initialTime,
            onDismiss = { timePickerTarget = null },
            onConfirm = { formatted ->
                if (target == "start") viewModel.onStartTimeChange(formatted)
                else viewModel.onEndTimeChange(formatted)
                timePickerTarget = null
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = GlassPalette.DarkMuted,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun glassFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GlassPalette.ElectricBlue,
    unfocusedBorderColor = GlassPalette.Hairline,
    focusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.92f),
    unfocusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.70f),
    focusedTextColor = GlassPalette.ObsidianBlack,
    unfocusedTextColor = GlassPalette.ObsidianBlack
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BatchTimePickerDialog(
    initialTime: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val parts = initialTime.split(":")
    val initialHour = parts.getOrNull(0)?.toIntOrNull() ?: 9
    val initialMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val hh = state.hour.toString().padStart(2, '0')
                val mm = state.minute.toString().padStart(2, '0')
                onConfirm("$hh:$mm")
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        text = {
            TimePicker(state = state)
        }
    )
}
