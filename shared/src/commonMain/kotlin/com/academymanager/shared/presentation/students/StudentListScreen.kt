package com.academymanager.shared.presentation.students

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.shared.platform.AcademyAvatarImage
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassGradientHeader
import com.academymanager.core.ui.components.GlassPullToRefreshBox
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.common.toFormattedDate
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.Student

@Composable
fun StudentListScreen(
    onNavigateBack: (() -> Unit)? = null,
    onStudentClick: (String) -> Unit,
    onAddStudentClick: () -> Unit,
    showTopBar: Boolean = true,
    viewModel: StudentViewModel = koinViewModel()
) {
    val state by viewModel.listState.collectAsState()
    var showExportDialog by remember { mutableStateOf(false) }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Export Students", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Text(
                    "Prepared XLS summary for ${state.filteredStudents.size} students.",
                    color = GlassPalette.DarkMuted
                )
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("OK", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val scaffoldContent: @Composable () -> Unit = {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                if (showTopBar) {
                    FloatingActionButton(
                        onClick = onAddStudentClick,
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Student"
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopBar) {
                    GlassGradientHeader(
                        title = "Students",
                        onBack = onNavigateBack
                    )
                }
            // Modern Header Row with Count Badge + Quick Enroll Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Athletes",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    val countLabel = if (state.selectedStatusFilter == StudentStatusFilter.ALL) {
                        "${state.filteredStudents.size} total"
                    } else {
                        "${state.filteredStudents.size} ${state.selectedStatusFilter.label.lowercase()}"
                    }
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showExportDialog = true },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = GlassPalette.PureWhite,
                            contentColor = GlassPalette.ObsidianBlack
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "XLS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onAddStudentClick,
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
                            text = "Add",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Frosted Glass Search Input
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                placeholder = {
                    Text("Search by name or phone...", color = GlassPalette.MutedSlate)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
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

            // Pill Status Filter Chips: Active, Inactive, Dropout, All
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudentStatusFilter.entries.forEach { filter ->
                    val isSelected = state.selectedStatusFilter == filter
                    val activeColor = when (filter) {
                        StudentStatusFilter.ACTIVE -> Color(0xFF16A34A)
                        StudentStatusFilter.INACTIVE -> Color(0xFF64748B)
                        StudentStatusFilter.DROPOUT -> Color(0xFFDC2626)
                        StudentStatusFilter.ALL -> GlassPalette.ElectricBlue
                    }
                    StudentFilterPill(
                        label = if (isSelected && filter == StudentStatusFilter.ACTIVE) "• ${filter.label}" else filter.label,
                        selected = isSelected,
                        selectedColor = activeColor,
                        onClick = { viewModel.onStatusFilterSelected(filter) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            when {
                state.isLoading && state.students.isEmpty() -> {
                    LoadingScreen()
                }
                state.error != null && state.students.isEmpty() -> {
                    ErrorScreen(
                        message = state.error ?: "Unable to load students",
                        onRetry = { viewModel.refreshStudents() }
                    )
                }
                state.filteredStudents.isEmpty() -> {
                    val isFiltered = state.searchQuery.isNotBlank() || state.selectedStatusFilter != StudentStatusFilter.ALL
                    EmptyState(
                        icon = "🎓",
                        title = if (isFiltered) "No matching students" else "No students yet",
                        subtitle = if (isFiltered) {
                            "Try adjusting your search or status filter."
                        } else {
                            "Tap Add above to add your first athlete."
                        }
                    )
                }
                else -> {
                    val filteredStudents = remember(state.filteredStudents) { state.filteredStudents }
                    GlassPullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { viewModel.refreshStudents() },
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
                            items(filteredStudents, key = { it.id }) { student ->
                                val enrolledBatches = remember(student.batchIds, state.batches) {
                                    state.batches.filter { it.id in student.batchIds }
                                }
                                StudentListItemCard(
                                    student = student,
                                    enrolledBatches = enrolledBatches,
                                    onClick = { onStudentClick(student.id) }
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
private fun StudentFilterPill(
    label: String,
    selected: Boolean,
    selectedColor: Color = GlassPalette.ElectricBlue,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) selectedColor else GlassPalette.PureWhite.copy(alpha = 0.82f)
            )
            .border(
                1.dp,
                if (selected) selectedColor else GlassPalette.Hairline,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else GlassPalette.ObsidianBlack,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentListItemCard(
    student: Student,
    enrolledBatches: List<Batch>,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        alpha = 0.82f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudentAvatar(
                name = student.name,
                photoUrl = student.photoUrl,
                modifier = Modifier.size(52.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name.ifBlank { "Unnamed Student" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = GlassPalette.ElectricBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = student.phone.ifBlank { "No phone" },
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "· Joined ${student.joinDate.toFormattedDate()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.MutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (enrolledBatches.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        enrolledBatches.forEach { batch ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(GlassPalette.IceBlue)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${AcademySportIcon(batch.sport)} ${batch.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GlassPalette.ElectricBlue
                                )
                            }
                        }
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = GlassPalette.MutedSlate
            )
        }
    }
}

@Composable
internal fun StudentAvatar(
    name: String,
    photoUrl: String,
    modifier: Modifier = Modifier
) {
    val initials = name
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "S" }

    if (photoUrl.isNotBlank()) {
        AcademyAvatarImage(
            url = photoUrl,
            contentDescription = name,
            modifier = modifier
                .clip(CircleShape)
                .border(1.5.dp, Color.White, CircleShape)
                .background(GlassPalette.IceBlue)
        )
    } else {
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)
                    )
                )
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
