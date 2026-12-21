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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.data.remote.defaultApiBaseUrl
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.shared.platform.rememberPlatformFileExporter
import com.academymanager.shared.platform.rememberPlatformNavigator
import com.academymanager.shared.presentation.owner.AnnouncementTemplate
import com.academymanager.shared.presentation.owner.AnnouncementTemplateStore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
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
    onImportClick: (() -> Unit)? = null,
    onInviteLinkClick: (() -> Unit)? = null,
    showTopBar: Boolean = true,
    viewModel: StudentViewModel = koinViewModel()
) {
    val state by viewModel.listState.collectAsState()
    var showExportDialog by remember { mutableStateOf(false) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var announcementMessage by remember { mutableStateOf("") }
    var selectedTemplate by remember { mutableStateOf<AnnouncementTemplate?>(null) }
    var templateDropdownExpanded by remember { mutableStateOf(false) }
    var isSendingAnnouncement by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val fileExporter = rememberPlatformFileExporter()
    val platformNavigator = rememberPlatformNavigator()
    val operationsRepository: OperationsRepository = koinInject()
    val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase = koinInject()
    val savedTemplates by AnnouncementTemplateStore.templates.collectAsState()

    LaunchedEffect(Unit) {
        val aid = getCurrentUserProfileUseCase().firstOrNull()?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
        AnnouncementTemplateStore.ensureLoaded(operationsRepository, aid)
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Export Students", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Text(
                    "Export ${state.filteredStudents.size} student(s) as a spreadsheet-ready CSV (opens in Excel/Sheets) or download the import template.",
                    color = GlassPalette.DarkMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExportDialog = false
                    val csv = buildString {
                        appendLine("Name,Phone,Parent Name,Parent Phone,Status,Monthly Fee,Joining Date,Admission No,Branch")
                        state.filteredStudents.forEach { s ->
                            fun esc(v: String) = "\"${v.replace("\"", "\"\"")}\""
                            appendLine(
                                listOf(
                                    esc(s.name),
                                    esc(s.phone),
                                    esc(s.parentName),
                                    esc(s.emergencyContact),
                                    esc(s.status.ifBlank { "ACTIVE" }),
                                    s.monthlyFee?.toString().orEmpty(),
                                    esc(s.joiningDate),
                                    esc(s.admissionNumber),
                                    esc(s.branchName)
                                ).joinToString(",")
                            )
                        }
                    }
                    fileExporter.exportAndShare(
                        fileName = "students_export.csv",
                        mimeType = "text/csv",
                        content = csv
                    ) { _, msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                }) {
                    Text("Export CSV", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showExportDialog = false
                    platformNavigator.openUrl("${defaultApiBaseUrl().trimEnd('/')}/api/v1/students/import/template?format=xlsx")
                }) {
                    Text("Import Template", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAnnouncementDialog) {
        val targetStudents = state.filteredStudents
        val uniquePhones = remember(targetStudents) {
            targetStudents.mapNotNull { it.phone.trim().takeIf { p -> p.isNotBlank() } }.distinct()
        }
        val emerald = Color(0xFF10B981)
        Dialog(onDismissRequest = { if (!isSendingAnnouncement) showAnnouncementDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GlassPalette.PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Announce · ${state.selectedStatusFilter.label}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = GlassPalette.ObsidianBlack
                            )
                            Text(
                                text = "Sends your custom template message to ${state.selectedStatusFilter.label.lowercase()} students.",
                                fontSize = 12.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                        IconButton(
                            onClick = { if (!isSendingAnnouncement) showAnnouncementDialog = false },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.SubtleFill)
                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${state.selectedStatusFilter.label} students", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                            Text("${targetStudents.size}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Unique phones", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                            Text("${uniquePhones.size}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        }
                        HorizontalDivider(color = GlassPalette.Hairline)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Will receive", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text("${uniquePhones.size}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = emerald)
                        }
                    }

                    Text(
                        text = "TEMPLATE (OPTIONAL)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.6.sp
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassPalette.SubtleFill)
                                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(12.dp))
                                .clickable { templateDropdownExpanded = true }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedTemplate?.title ?: "Select a saved template (or type below)",
                                fontSize = 13.sp,
                                fontWeight = if (selectedTemplate != null) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selectedTemplate != null) GlassPalette.ObsidianBlack else GlassPalette.DarkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.ArrowDropDown, "Templates", tint = GlassPalette.DarkMuted)
                        }
                        DropdownMenu(
                            expanded = templateDropdownExpanded,
                            onDismissRequest = { templateDropdownExpanded = false },
                            containerColor = GlassPalette.PureWhite
                        ) {
                            DropdownMenuItem(
                                text = { Text("Custom (type manually)", fontSize = 13.sp, color = GlassPalette.DarkMuted) },
                                onClick = {
                                    selectedTemplate = null
                                    templateDropdownExpanded = false
                                }
                            )
                            savedTemplates.forEach { tpl ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(tpl.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                            Text(
                                                tpl.body,
                                                fontSize = 11.sp,
                                                color = GlassPalette.DarkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedTemplate = tpl
                                        announcementMessage = tpl.body
                                        templateDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "YOUR MESSAGE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.6.sp
                    )
                    OutlinedTextField(
                        value = announcementMessage,
                        onValueChange = { if (it.length <= 900) announcementMessage = it },
                        placeholder = { Text("e.g. Practice session tomorrow starts at 6:30 AM sharp.", fontSize = 13.sp) },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Wrapped inside: \"Hello {name}, this is an important update from your academy. From {your academy}: {your message}.\"",
                        fontSize = 11.sp,
                        color = GlassPalette.DarkMuted
                    )
                    Text(
                        text = "${announcementMessage.length} / 900",
                        fontSize = 11.sp,
                        color = GlassPalette.DarkMuted,
                        modifier = Modifier.align(Alignment.End)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showAnnouncementDialog = false },
                            enabled = !isSendingAnnouncement,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Text("Cancel", color = GlassPalette.DarkMuted, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val textToSend = announcementMessage.trim()
                                isSendingAnnouncement = true
                                viewModel.sendFilterAnnouncement(targetStudents, textToSend) { ok, msg ->
                                    isSendingAnnouncement = false
                                    if (!ok && uniquePhones.size == 1 &&
                                        (msg.contains("not configured", true) || msg.contains("WHATSAPP", true))
                                    ) {
                                        val first = targetStudents.firstOrNull { it.phone.trim() == uniquePhones.first() }
                                        val clean = uniquePhones.first().filter { it.isDigit() }
                                        val body = "Hello ${first?.name ?: "there"}, this is an important update from your academy: $textToSend"
                                            .replace("%", "%25").replace(" ", "%20").replace("\n", "%0A")
                                        showAnnouncementDialog = false
                                        announcementMessage = ""
                                        platformNavigator.openUrl("https://wa.me/$clean?text=$body")
                                    } else {
                                        showAnnouncementDialog = false
                                        if (ok) announcementMessage = ""
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                }
                            },
                            enabled = !isSendingAnnouncement && announcementMessage.isNotBlank() && targetStudents.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = emerald,
                                disabledContainerColor = emerald.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            if (isSendingAnnouncement) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Send to ${uniquePhones.size}", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    val scaffoldContent: @Composable () -> Unit = {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (onInviteLinkClick != null) {
                        OutlinedButton(
                            onClick = onInviteLinkClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = GlassPalette.PureWhite,
                                contentColor = Color(0xFF16A34A)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Invite",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (onImportClick != null) {
                        OutlinedButton(
                            onClick = onImportClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = GlassPalette.PureWhite,
                                contentColor = GlassPalette.ElectricBlue
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Import",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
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

            if (state.filteredStudents.isNotEmpty()) {
                val filterAccent = when (state.selectedStatusFilter) {
                    StudentStatusFilter.ACTIVE -> Color(0xFF16A34A)
                    StudentStatusFilter.INACTIVE -> Color(0xFF64748B)
                    StudentStatusFilter.DROPOUT -> Color(0xFFDC2626)
                    StudentStatusFilter.ALL -> GlassPalette.ElectricBlue
                }
                Button(
                    onClick = { showAnnouncementDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = filterAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Announce to ${state.selectedStatusFilter.label} (${state.filteredStudents.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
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
