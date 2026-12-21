package com.academymanager.shared.presentation.fees

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import com.academymanager.core.common.currentTimeMillis
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.academymanager.shared.platform.rememberPlatformNavigator
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassDatePickerDialog
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassGradientHeader
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.GlassPullToRefreshBox
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.core.common.toFormattedDate
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.model.Student
import com.academymanager.core.common.formatCurrencyInr

@Composable
fun FeeListScreen(
    onInvoiceClick: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    showTopBar: Boolean = true,
    viewModel: FeeViewModel = koinViewModel()
) {
    val uiState by viewModel.listUiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isSendingReminder by viewModel.isSendingReminder.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var showGenerateDialog by remember { mutableStateOf(false) }
    var generateMonthInput by remember { mutableStateOf(currentTimeMillis().toFormattedDate("yyyy-MM")) }
    var isGenerating by remember { mutableStateOf(false) }
    var generationRuns by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val platformNavigator = rememberPlatformNavigator()

    val scaffoldContent: @Composable () -> Unit = {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                val successState = uiState as? FeeListUiState.Success
                if (showTopBar && successState != null && successState.isOwner && successState.studentsMap.isNotEmpty()) {
                    FloatingActionButton(
                        onClick = { showCreateDialog = true },
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Create Invoice")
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
                        title = "Fee Management",
                        onBack = onBack,
                        actions = {
                            IconButton(
                                onClick = { viewModel.loadFees() },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh fees",
                                    tint = Color.White
                                )
                            }
                        }
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (val state = uiState) {
                        is FeeListUiState.Loading -> LoadingScreen()
                        is FeeListUiState.Error -> ErrorScreen(
                            message = state.message,
                            onRetry = { viewModel.loadFees() }
                        )
                        is FeeListUiState.Success -> {
                            FeeListContent(
                                state = state,
                                isRefreshing = isRefreshing,
                                isSendingReminder = isSendingReminder,
                                onRefresh = viewModel::refresh,
                                onFilterSelected = viewModel::onFilterSelected,
                                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                                onInvoiceClick = onInvoiceClick,
                                onOpenCreateDialog = { showCreateDialog = true },
                                onOpenGenerateDialog = {
                                    viewModel.loadGenerationRuns { runs -> generationRuns = runs }
                                    showGenerateDialog = true
                                },
                                onSendPendingReminders = {
                                    val pendingInvoices = state.filteredInvoices
                                    val studentIds = pendingInvoices.map { it.studentId }.distinct()
                                    val singleInvoice = pendingInvoices.firstOrNull()
                                    val singleStudent = singleInvoice?.let { state.studentsMap[it.studentId] }
                                    viewModel.sendWhatsAppFeeReminders(
                                        studentIds = studentIds,
                                        onResult = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                        onFallbackOpenWhatsApp = if (studentIds.size == 1 && singleInvoice != null) {
                                            {
                                                val waUrl = buildWhatsAppFeeUrl(singleStudent, singleInvoice)
                                                if (waUrl != null) {
                                                    platformNavigator.openUrl(waUrl)
                                                } else {
                                                    scope.launch { snackbarHostState.showSnackbar("Student phone number not available") }
                                                }
                                            }
                                        } else null
                                    )
                                },
                                onSendSingleReminder = { invoice, student ->
                                    viewModel.sendWhatsAppFeeReminders(
                                        studentIds = listOf(invoice.studentId),
                                        onResult = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                        onFallbackOpenWhatsApp = {
                                            val waUrl = buildWhatsAppFeeUrl(student, invoice)
                                            if (waUrl != null) {
                                                platformNavigator.openUrl(waUrl)
                                            } else {
                                                scope.launch { snackbarHostState.showSnackbar("Student phone number not available") }
                                            }
                                        }
                                    )
                                }
                            )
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

    if (showGenerateDialog) {
        var showMonthPicker by remember { mutableStateOf(false) }
        if (showMonthPicker) {
            GlassDatePickerDialog(
                onDismiss = { showMonthPicker = false },
                pattern = "yyyy-MM",
                onDateSelected = { generateMonthInput = it }
            )
        }
        AlertDialog(
            onDismissRequest = { if (!isGenerating) showGenerateDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Generate Monthly Fees", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Bills every ACTIVE student with a monthly fee above zero for the selected month. Safe to re-run (skips already billed or paused students).",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = generateMonthInput,
                            onValueChange = { generateMonthInput = it.take(7) },
                            label = { Text("Billing Month (YYYY-MM)") },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { showMonthPicker = true }) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Pick Billing Month", tint = GlassPalette.ElectricBlue)
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showMonthPicker = true })
                    }
                    if (generationRuns.isNotEmpty()) {
                        Text(
                            "Recent Runs",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.DarkMuted
                        )
                        generationRuns.take(3).forEach { run ->
                            val m = (run["month"] as? String).orEmpty()
                            val g = (run["generated"] as? Number)?.toInt() ?: 0
                            val s = (run["skipped"] as? Number)?.toInt() ?: 0
                            val f = (run["failed"] as? Number)?.toInt() ?: 0
                            Text(
                                text = "$m · $g generated, $s skipped, $f failed",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlassPalette.ObsidianBlack
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isGenerating = true
                        viewModel.generateMonthlyFees(generateMonthInput) { ok, msg ->
                            isGenerating = false
                            if (ok) showGenerateDialog = false
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    },
                    enabled = !isGenerating,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Generate", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!isGenerating) showGenerateDialog = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    val successState = uiState as? FeeListUiState.Success
    if (showCreateDialog && successState != null) {
        CreateFeeInvoiceDialog(
            students = successState.studentsMap.values.sortedBy { it.name },
            onDismiss = { showCreateDialog = false },
            onCreate = { studentId, amount, dueInDays ->
                viewModel.createFeeInvoice(studentId, amount, dueInDays)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun FeeListContent(
    state: FeeListUiState.Success,
    isRefreshing: Boolean,
    isSendingReminder: Boolean,
    onRefresh: () -> Unit,
    onFilterSelected: (FeeStatus?) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onInvoiceClick: (String) -> Unit,
    onOpenCreateDialog: () -> Unit,
    onOpenGenerateDialog: () -> Unit,
    onSendPendingReminders: () -> Unit,
    onSendSingleReminder: (FeeInvoice, Student?) -> Unit
) {
    val pendingCount = state.allInvoices.count { it.status == FeeStatus.PENDING || it.status == FeeStatus.OVERDUE }

    Column(modifier = Modifier.fillMaxSize()) {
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
                    text = "Fees",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlassPalette.ObsidianBlack
                )
                Text(
                    text = "$pendingCount pending",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassPalette.DarkMuted
                )
            }
            if (state.isOwner) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onOpenGenerateDialog,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Generate",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.ElectricBlue
                        )
                    }
                    if (state.studentsMap.isNotEmpty()) {
                        Button(
                            onClick = onOpenCreateDialog,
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
                                text = "Invoice",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Frosted Glass Summary Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FeeGlassSummaryCard(
                label = "Collected",
                amount = state.totalCollected,
                isHighlight = true,
                modifier = Modifier.weight(1f)
            )
            FeeGlassSummaryCard(
                label = "Pending",
                amount = state.totalPending,
                isHighlight = false,
                modifier = Modifier.weight(1f)
            )
            FeeGlassSummaryCard(
                label = "Overdue",
                amount = state.totalOverdue,
                isHighlight = false,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Modern Segmented Glass Pill Switcher (Pending | Paid | Overdue | All)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(GlassPalette.PureWhite.copy(alpha = 0.80f))
                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabs = listOf<Pair<String, FeeStatus?>>(
                "All" to null,
                "Pending" to FeeStatus.PENDING,
                "Paid" to FeeStatus.PAID,
                "Overdue" to FeeStatus.OVERDUE
            )
            tabs.forEach { (label, status) ->
                val selected = state.selectedFilter == status
                val bg by animateColorAsState(
                    targetValue = if (selected) GlassPalette.ElectricBlue else Color.Transparent,
                    animationSpec = tween(220),
                    label = "fee_tab_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) Color.White else GlassPalette.DarkMuted,
                    animationSpec = tween(220),
                    label = "fee_tab_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .clickable { onFilterSelected(status) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }

        // Frosted Glass Search Bar
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChanged,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            placeholder = { Text("Search students...", color = GlassPalette.MutedSlate) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = GlassPalette.ElectricBlue
                )
            },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChanged("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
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

        if ((state.selectedFilter == FeeStatus.PENDING || state.selectedFilter == FeeStatus.OVERDUE) && state.filteredInvoices.isNotEmpty()) {
            val studentCount = state.filteredInvoices.map { it.studentId }.distinct().size
            val isOverdue = state.selectedFilter == FeeStatus.OVERDUE
            Button(
                onClick = onSendPendingReminders,
                enabled = !isSendingReminder,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isOverdue) Color(0xFFDC2626) else Color(0xFF16A34A),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 10.dp)
            ) {
                if (isSendingReminder) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sending WhatsApp Reminders...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isOverdue) {
                            "Send Overdue Reminder ($studentCount ${if (studentCount == 1) "student" else "students"})"
                        } else {
                            "Send WhatsApp Reminder ($studentCount ${if (studentCount == 1) "student" else "students"})"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        GlassPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            if (state.filteredInvoices.isEmpty()) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        EmptyState(
                            icon = "🧾",
                            title = "No fee invoices",
                            subtitle = if (state.selectedFilter != null || state.searchQuery.isNotBlank()) {
                                "Try clearing your search or status filter."
                            } else {
                                "Fee invoices will appear here once created."
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 2.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.filteredInvoices,
                        key = { it.id }
                    ) { invoice ->
                        val student = state.studentsMap[invoice.studentId]
                        val studentName = student?.name
                            ?: "Student (${invoice.studentId.take(6)})"
                        FeeGlassInvoiceCard(
                            invoice = invoice,
                            studentName = studentName,
                            showRemindButton = state.selectedFilter == FeeStatus.PENDING || state.selectedFilter == FeeStatus.OVERDUE,
                            onRemindClick = { onSendSingleReminder(invoice, student) },
                            onClick = { onInvoiceClick(invoice.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeeGlassSummaryCard(
    label: String,
    amount: Double,
    isHighlight: Boolean,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        alpha = 0.82f
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isHighlight) GlassPalette.ElectricBlue else GlassPalette.DarkMuted,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatInr(amount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = GlassPalette.ObsidianBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeeGlassInvoiceCard(
    invoice: FeeInvoice,
    studentName: String,
    showRemindButton: Boolean = false,
    onRemindClick: () -> Unit = {},
    onClick: () -> Unit
) {
    val initials = studentName
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "S" }

    val statusText = when (invoice.status) {
        FeeStatus.PAID -> "Paid · ${invoice.paidAt?.toFormattedDate() ?: "Settled"}"
        FeeStatus.PENDING -> "Pending · Due ${invoice.dueDate.toFormattedDate()}"
        FeeStatus.OVERDUE -> "Overdue · Due ${invoice.dueDate.toFormattedDate()}"
    }

    val statusBg = when (invoice.status) {
        FeeStatus.PAID -> GlassPalette.IceBlue
        FeeStatus.PENDING -> GlassPalette.SubtleFill
        FeeStatus.OVERDUE -> GlassPalette.DangerTint
    }
    val statusFg = when (invoice.status) {
        FeeStatus.PAID -> GlassPalette.ElectricBlue
        FeeStatus.PENDING -> GlassPalette.ObsidianBlack
        FeeStatus.OVERDUE -> Color(0xFFDC2626)
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        alpha = 0.82f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = studentName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatInr(invoice.amount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ElectricBlue
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = GlassPalette.MutedSlate
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(statusBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (invoice.status == FeeStatus.PAID) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.DateRange
                    },
                    contentDescription = null,
                    tint = statusFg,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = statusFg,
                    modifier = Modifier.weight(1f)
                )
                if (showRemindButton) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF16A34A))
                            .clickable(onClick = onRemindClick)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send WhatsApp reminder",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Remind",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateFeeInvoiceDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onCreate: (studentId: String, amount: Double, dueInDays: Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var amountText by remember { mutableStateOf("2500") }
    var dueDaysText by remember { mutableStateOf("7") }

    val parsedAmount = amountText.toDoubleOrNull()
    val parsedDueDays = dueDaysText.toIntOrNull()
    val isValid = selectedStudent != null && parsedAmount != null && parsedAmount > 0 && parsedDueDays != null && parsedDueDays >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassPalette.PureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                "Create Fee Invoice",
                fontWeight = FontWeight.ExtraBold,
                color = GlassPalette.ObsidianBlack
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedStudent?.name ?: "Select student",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Student") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = GlassPalette.PureWhite
                    ) {
                        students.forEach { student ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = student.name,
                                        color = GlassPalette.ObsidianBlack,
                                        fontWeight = if (selectedStudent?.id == student.id) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedStudent = student
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = dueDaysText,
                    onValueChange = { dueDaysText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Due in (days)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val student = selectedStudent ?: return@Button
                    if (parsedAmount != null && parsedDueDays != null) {
                        onCreate(student.id, parsedAmount, parsedDueDays)
                    }
                },
                enabled = isValid,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White
                )
            ) {
                Text("Create", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

internal fun formatInr(amount: Double): String = formatCurrencyInr(amount)

private fun buildWhatsAppFeeUrl(student: Student?, invoice: FeeInvoice): String? {
    val rawPhone = student?.emergencyContact?.takeIf { it.isNotBlank() }
        ?: student?.phone?.takeIf { it.isNotBlank() }
        ?: return null
    val digits = rawPhone.filter { it.isDigit() }
    if (digits.length < 10) return null
    val normalized = if (digits.length == 10) "91$digits" else digits
    val name = student?.name?.takeIf { it.isNotBlank() } ?: "Student"
    val message = "Hi $name, your academy fee of ${formatInr(invoice.amount)} is pending (due ${invoice.dueDate.toFormattedDate()}). Please pay at your earliest convenience."
    return "https://wa.me/$normalized?text=${encodeUrlComponent(message)}"
}

private fun encodeUrlComponent(value: String): String {
    val hex = "0123456789ABCDEF"
    val out = StringBuilder()
    for (b in value.encodeToByteArray()) {
        val c = b.toInt() and 0xFF
        val isSafe = (c in 'A'.code..'Z'.code) ||
            (c in 'a'.code..'z'.code) ||
            (c in '0'.code..'9'.code) ||
            c == '-'.code || c == '_'.code || c == '.'.code || c == '~'.code
        if (isSafe) {
            out.append(c.toChar())
        } else if (c == ' '.code) {
            out.append("%20")
        } else {
            out.append('%')
            out.append(hex[(c ushr 4) and 0x0F])
            out.append(hex[c and 0x0F])
        }
    }
    return out.toString()
}
