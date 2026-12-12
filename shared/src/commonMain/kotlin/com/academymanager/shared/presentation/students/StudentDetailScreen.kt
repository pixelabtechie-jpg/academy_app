package com.academymanager.shared.presentation.students

import com.academymanager.shared.platform.rememberPlatformNavigator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.academymanager.core.common.randomUuid
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.core.common.formatCurrencyInr
import com.academymanager.core.common.toFormattedDate
import com.academymanager.domain.model.Batch
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.model.Student

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)
private val AmberWarning = Color(0xFFF59E0B)

@Composable
fun StudentDetailScreen(
    studentId: String,
    onNavigateBack: () -> Unit,
    onEditStudentClick: (String) -> Unit,
    onFeeClick: ((String) -> Unit)? = null,
    viewModel: StudentViewModel = koinViewModel()
) {
    val state by viewModel.detailState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(studentId) {
        viewModel.loadStudentDetail(studentId)
    }

    LaunchedEffect(state.deleteSuccess) {
        if (state.deleteSuccess) {
            viewModel.resetDeleteState()
            onNavigateBack()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!state.isDeleting) showDeleteDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = {
                Text(
                    "Delete Student Permanently",
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack
                )
            },
            text = {
                Text(
                    "Are you sure you want to remove ${state.student?.name ?: "this student"} and all records? This action cannot be undone.",
                    color = GlassPalette.DarkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteStudent(studentId) },
                    enabled = !state.isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    if (state.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    enabled = !state.isDeleting
                ) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    LightGlassBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            when {
                state.isLoading -> {
                    LoadingScreen(modifier = Modifier.fillMaxSize())
                }
                state.error != null && state.student == null -> {
                    ErrorScreen(
                        message = state.error ?: "Unable to load student",
                        onRetry = { viewModel.loadStudentDetail(studentId) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                state.student != null -> {
                    StudentDetailContent(
                        student = state.student!!,
                        enrolledBatches = state.enrolledBatches,
                        feeInvoices = state.feeInvoices,
                        errorMessage = state.error,
                        onNavigateBack = onNavigateBack,
                        onEditStudentClick = { onEditStudentClick(studentId) },
                        onFeeClick = onFeeClick,
                        onDeleteClick = { showDeleteDialog = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentDetailContent(
    student: Student,
    enrolledBatches: List<Batch>,
    feeInvoices: List<FeeInvoice>,
    errorMessage: String?,
    onNavigateBack: () -> Unit,
    onEditStudentClick: () -> Unit,
    onFeeClick: ((String) -> Unit)?,
    onDeleteClick: () -> Unit
) {
    val platformNavigator = rememberPlatformNavigator()
    var isActive by remember(student.id) { mutableStateOf(true) }
    var rfidUid by remember(student.id) { mutableStateOf("") }
    var showRfidDialog by remember { mutableStateOf(false) }
    var waiverNote by remember(student.id) { mutableStateOf("") }
    var showWaiverDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    val coachNotes = remember(student.id) { mutableStateListOf<String>() }
    var infoDialogMessage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showAdjustDuesSheet by remember { mutableStateOf(false) }
    var showPausedMonthsSheet by remember { mutableStateOf(false) }
    val feeAdjustments = remember(student.id) { mutableStateListOf<FeeAdjustmentItem>() }
    val pausedRanges = remember(student.id) { mutableStateListOf<PausedMonthsItem>() }
    val operationsRepository: OperationsRepository = koinInject()
    val detailScope = androidx.compose.runtime.rememberCoroutineScope()

    LaunchedEffect(student.id) {
        if (student.id.isNotBlank()) {
            operationsRepository.getPath("/api/v1/students/${student.id}/billing-pauses").onSuccess { res ->
                val pauses = res["pauses"] as? List<*> ?: return@onSuccess
                pausedRanges.clear()
                pauses.filterIsInstance<Map<*, *>>().forEach { p ->
                    val start = (p["startMonth"] as? String).orEmpty()
                    val resume = (p["resumeMonth"] as? String).orEmpty()
                    pausedRanges.add(
                        PausedMonthsItem(
                            id = (p["id"] as? String).orEmpty().ifBlank { randomUuid() },
                            fromMonth = start,
                            resumeMonth = resume,
                            pausedMonths = listOf(start),
                            reason = (p["reason"] as? String).orEmpty()
                        )
                    )
                }
            }
        }
    }

    val pausedMonthsSet = remember(pausedRanges.toList()) {
        pausedRanges.flatMap { it.pausedMonths }.toSet()
    }

    val months = remember { listOf("Oct 2026", "Nov 2026", "Dec 2026") }
    var selectedMonthIndex by remember { mutableIntStateOf(2) }

    val rawTotalCharged = remember(feeInvoices, pausedMonthsSet) {
        feeInvoices.sumOf { invoice ->
            val monthKey = invoice.dueDate.toFormattedDate("MMM yyyy")
            if (monthKey in pausedMonthsSet) 0.0 else invoice.amount
        }
    }
    val adjustmentDelta = remember(feeAdjustments.toList()) {
        feeAdjustments.sumOf { if (it.isWaive) -it.amount else it.amount }.toDouble()
    }
    val totalPaid = remember(feeInvoices) {
        feeInvoices.filter { it.status == FeeStatus.PAID }.sumOf { it.amount }
    }
    val totalCharged = (rawTotalCharged + adjustmentDelta).coerceAtLeast(0.0)
    val amountDue = (totalCharged - totalPaid).coerceAtLeast(0.0)
    val nextDueDate = remember(feeInvoices) {
        feeInvoices.firstOrNull { it.status != FeeStatus.PAID }?.dueDate?.toFormattedDate() ?: "No dues"
    }

    if (showRfidDialog) {
        var uidInput by remember { mutableStateOf(rfidUid) }
        AlertDialog(
            onDismissRequest = { showRfidDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Assign RFID Card", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                OutlinedTextField(
                    value = uidInput,
                    onValueChange = { uidInput = it },
                    label = { Text("Card UID") },
                    placeholder = { Text("Scan or enter card UID") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        rfidUid = uidInput.trim()
                        showRfidDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRfidDialog = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    if (showWaiverDialog) {
        var noteInput by remember { mutableStateOf(waiverNote) }
        AlertDialog(
            onDismissRequest = { showWaiverDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Signed Waiver Note", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Parent / Guardian Note") },
                    placeholder = { Text("e.g. Signed policy waiver received") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        waiverNote = noteInput.trim()
                        showWaiverDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWaiverDialog = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    if (showNoteDialog) {
        var noteInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Add Coach Note", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Observation / Note") },
                    placeholder = { Text("e.g. Good footwork in net session") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteInput.isNotBlank()) {
                            coachNotes.add(0, noteInput.trim())
                        }
                        showNoteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    Text("Add Note", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    infoDialogMessage?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialogMessage = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text(title, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text(body, color = GlassPalette.DarkMuted) },
            confirmButton = {
                TextButton(onClick = { infoDialogMessage = null }) {
                    Text("OK", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Curved Blue Glass Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onEditStudentClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Student",
                            tint = Color.White
                        )
                    }
                }

                Box(contentAlignment = Alignment.BottomEnd) {
                    StudentAvatar(
                        name = student.name,
                        photoUrl = student.photoUrl,
                        modifier = Modifier
                            .size(76.dp)
                            .border(2.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(GlassPalette.PureWhite)
                            .clickable(onClick = onEditStudentClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Photo",
                            tint = GlassPalette.ElectricBlue,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = student.name.ifBlank { "Unnamed Student" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isActive) EmeraldSuccess.copy(alpha = 0.25f)
                            else AmberWarning.copy(alpha = 0.25f)
                        )
                        .border(
                            1.dp,
                            if (isActive) Color(0xFF6EE7B7) else Color(0xFFFCD34D),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isActive) "ACTIVE" else "INACTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = CrimsonError,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // 2. Financial Summary Strip
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SummaryStatCol(
                        value = "₹${amountDue.toInt()}",
                        label = "Amount Due",
                        sub = if (amountDue > 0) "This month" else "Cleared",
                        color = if (amountDue > 0) Color(0xFFEA580C) else EmeraldSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCol(
                        value = "₹${totalPaid.toInt()}",
                        label = "Total Paid",
                        sub = "${feeInvoices.count { it.status == FeeStatus.PAID }} payments",
                        color = EmeraldSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCol(
                        value = nextDueDate,
                        label = "Next Due",
                        sub = "Billing cycle",
                        color = GlassPalette.ObsidianBlack,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Call / WhatsApp / Email Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ContactActionPill(
                    icon = Icons.Default.Call,
                    label = "Call",
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White,
                    onClick = {
                        if (student.phone.isNotBlank()) {
                            platformNavigator.openDialer(student.phone)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                ContactActionPill(
                    icon = Icons.Default.Phone,
                    label = "WhatsApp",
                    containerColor = EmeraldSuccess,
                    contentColor = Color.White,
                    onClick = {
                        if (student.phone.isNotBlank()) {
                            val clean = student.phone.filter { it.isDigit() }
                            platformNavigator.openUrl("https://wa.me/$clean")
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                ContactActionPill(
                    icon = Icons.Default.Email,
                    label = "Email",
                    containerColor = Color(0xFF1D4ED8),
                    contentColor = Color.White,
                    onClick = {
                        val email = student.email.ifBlank { student.parentEmail }
                        if (email.isNotBlank()) platformNavigator.openEmail(email)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // 4. Progress / Assess / Certificate Quick Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickFeatureTile(
                    icon = Icons.Default.Star,
                    title = "Progress",
                    subtitle = "View skill & fitness",
                    tint = GlassPalette.ElectricBlue,
                    bg = GlassPalette.IceBlue,
                    onClick = {
                        infoDialogMessage = "Skill & Fitness Progress" to "${student.name} is actively progressing across ${enrolledBatches.size} enrolled batch(es)."
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickFeatureTile(
                    icon = Icons.Default.Star,
                    title = "Assess",
                    subtitle = "Add/edit skills",
                    tint = Color(0xFFD97706),
                    bg = GlassPalette.WarningTint,
                    onClick = {
                        infoDialogMessage = "Skill Assessment" to "Assessment rubric ready for ${student.name}."
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickFeatureTile(
                    icon = Icons.Default.CheckCircle,
                    title = "Certificate",
                    subtitle = "Print/export",
                    tint = GlassPalette.PurpleAccent,
                    bg = GlassPalette.PurpleTint,
                    onClick = {
                        infoDialogMessage = "Participation Certificate" to "Certificate prepared for ${student.name}."
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // 5. CONTACT INFO
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(icon = Icons.Default.Phone, title = "CONTACT INFO", tint = GlassPalette.ElectricBlue)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(
                            label = "PHONE",
                            value = student.phone.ifBlank { "Not provided" },
                            tint = GlassPalette.IceBlue,
                            iconTint = GlassPalette.ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                        InfoTile(
                            label = "ALT PHONE",
                            value = student.emergencyContact.ifBlank { "Not provided" },
                            tint = GlassPalette.OrangeTint,
                            iconTint = Color(0xFFEA580C),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    InfoTile(
                        label = "EMAIL",
                        value = student.email.ifBlank { "Not provided" },
                        tint = GlassPalette.CoolWhite,
                        iconTint = GlassPalette.ElectricBlue,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "PARENT / GUARDIAN · PARENT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.6.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(
                            label = "NAME",
                            value = student.parentName.ifBlank { "Not provided" },
                            tint = GlassPalette.PurpleTint,
                            iconTint = GlassPalette.PurpleAccent,
                            modifier = Modifier.weight(1f)
                        )
                        InfoTile(
                            label = "PHONE",
                            value = student.emergencyContact.ifBlank { student.phone.ifBlank { "Not provided" } },
                            tint = GlassPalette.SuccessTint,
                            iconTint = EmeraldSuccess,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 6. ACADEMY INFO
            val primaryBatch = enrolledBatches.firstOrNull()
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(icon = Icons.Default.Info, title = "ACADEMY INFO", tint = GlassPalette.PurpleAccent)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(
                            label = "SPORT",
                            value = primaryBatch?.sport?.takeIf { it.isNotBlank() } ?: "Cricket",
                            tint = GlassPalette.DangerTint,
                            iconTint = CrimsonError,
                            modifier = Modifier.weight(1f)
                        )
                        InfoTile(
                            label = "COACH",
                            value = "Academy Coach",
                            tint = GlassPalette.PurpleTint,
                            iconTint = GlassPalette.PurpleAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(
                            label = "BATCH",
                            value = enrolledBatches.joinToString { it.name }.ifBlank { "Unassigned" },
                            tint = GlassPalette.SuccessTint,
                            iconTint = EmeraldSuccess,
                            modifier = Modifier.weight(1f)
                        )
                        InfoTile(
                            label = "LOCATION",
                            value = student.branchName.ifBlank { "-" },
                            tint = GlassPalette.OrangeTint,
                            iconTint = Color(0xFFEA580C),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(
                            label = "GENDER",
                            value = student.gender.lowercase().replaceFirstChar { it.uppercase() }.ifBlank { "—" },
                            tint = GlassPalette.IceBlue,
                            iconTint = GlassPalette.ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                        InfoTile(
                            label = "JOINED",
                            value = student.joinDate.toFormattedDate(),
                            tint = GlassPalette.IceBlue,
                            iconTint = GlassPalette.ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(
                            label = "BIRTHDAY",
                            value = student.dob.ifBlank { "Not provided" },
                            tint = GlassPalette.DangerTint,
                            iconTint = Color(0xFFE11D48),
                            modifier = Modifier.weight(1f)
                        )
                        InfoTile(
                            label = "BLOOD GROUP",
                            value = student.bloodGroup.ifBlank { "—" },
                            tint = GlassPalette.DangerTint,
                            iconTint = Color(0xFFE11D48),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile(
                            label = "ADMISSION NO",
                            value = student.admissionNumber.ifBlank { "—" },
                            tint = GlassPalette.IceBlue,
                            iconTint = GlassPalette.ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                        InfoTile(
                            label = "MONTHLY FEE",
                            value = student.monthlyFee?.let { formatCurrencyInr(it) } ?: "—",
                            tint = GlassPalette.SuccessTint,
                            iconTint = EmeraldSuccess,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (student.medicalInfo.isNotBlank()) {
                        InfoTile(
                            label = "MEDICAL INFO",
                            value = student.medicalInfo,
                            tint = GlassPalette.WarningTint,
                            iconTint = Color(0xFFEA580C),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 7. ATTENDANCE HISTORY
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(icon = Icons.Default.DateRange, title = "ATTENDANCE HISTORY", tint = EmeraldSuccess)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (selectedMonthIndex > 0) selectedMonthIndex-- },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(GlassPalette.IceBlue)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = GlassPalette.ElectricBlue)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = months[selectedMonthIndex],
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.ObsidianBlack
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        IconButton(
                            onClick = { if (selectedMonthIndex < months.lastIndex) selectedMonthIndex++ },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(GlassPalette.IceBlue)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.ElectricBlue)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AttendanceStatPill("1", "Present", EmeraldSuccess, GlassPalette.SuccessTint, Modifier.weight(1f))
                        AttendanceStatPill("0", "Absent", CrimsonError, GlassPalette.DangerTint, Modifier.weight(1f))
                        AttendanceStatPill("100%", "Rate", GlassPalette.ElectricBlue, GlassPalette.IceBlue, Modifier.weight(1f))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.CoolWhite)
                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = GlassPalette.Hairline,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = Color(0xFF10B981),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("100%", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                Text("Rate", fontSize = 10.sp, color = GlassPalette.DarkMuted)
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LegendDotRow("Present", "1", EmeraldSuccess)
                            LegendDotRow("Absent", "0", CrimsonError)
                            LegendDotRow("Total Days", "1", GlassPalette.DarkMuted)
                        }
                    }

                    // Day chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(GlassPalette.SuccessTint)
                            .border(1.dp, EmeraldSuccess.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("01", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmeraldSuccess)
                            Text("Tue ✓", fontSize = 10.sp, color = EmeraldSuccess)
                        }
                    }
                }
            }

            // 8. RFID CARD
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(icon = Icons.Default.Info, title = "RFID CARD", tint = GlassPalette.ElectricBlue)
                        SmallActionPill(
                            label = if (rfidUid.isBlank()) "+ Assign" else "Change",
                            onClick = { showRfidDialog = true }
                        )
                    }
                    Text(
                        text = if (rfidUid.isBlank()) "No RFID card assigned" else "Assigned UID: $rfidUid",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (rfidUid.isBlank()) GlassPalette.DarkMuted else GlassPalette.ObsidianBlack,
                        fontWeight = if (rfidUid.isBlank()) FontWeight.Normal else FontWeight.SemiBold
                    )
                }
            }

            // 9. FEE BREAKDOWN
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(icon = Icons.Default.DateRange, title = "FEE BREAKDOWN", tint = GlassPalette.ElectricBlue)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showAdjustDuesSheet = true }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = GlassPalette.ElectricBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Adjust Dues",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ElectricBlue
                            )
                        }
                    }

                    if (feeInvoices.isEmpty() && feeAdjustments.isEmpty()) {
                        Text(
                            text = "No fee invoices generated yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    } else {
                        feeInvoices.forEach { invoice ->
                            val monthKey = invoice.dueDate.toFormattedDate("MMM yyyy")
                            val isPaused = monthKey in pausedMonthsSet
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = monthKey,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    if (isPaused) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(GlassPalette.IceBlue)
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Paused",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GlassPalette.ElectricBlue
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isPaused) "₹0" else "₹${invoice.amount.toInt()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isPaused) GlassPalette.MutedSlate else GlassPalette.ObsidianBlack
                                )
                            }
                        }

                        feeAdjustments.forEach { adj ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = adj.reason.ifBlank { if (adj.isWaive) "Fee waiver" else "Additional charge" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlassPalette.DarkMuted,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (adj.isWaive) "- ₹${adj.amount}" else "+ ₹${adj.amount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (adj.isWaive) EmeraldSuccess else Color(0xFFEA580C)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = GlassPalette.Hairline)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Charged", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        Text("₹${totalCharged.toInt()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Paid", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
                        Text("- ₹${totalPaid.toInt()}", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Balance Due", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFEA580C), fontWeight = FontWeight.ExtraBold)
                        Text("₹${amountDue.toInt()}", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFEA580C), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            // 9b. BILLING PAUSES
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(icon = Icons.Default.DateRange, title = "BILLING PAUSES", tint = GlassPalette.DarkMuted)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showPausedMonthsSheet = true }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = GlassPalette.ElectricBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Add paused months",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ElectricBlue
                            )
                        }
                    }

                    if (pausedRanges.isEmpty()) {
                        Text(
                            text = "No paused months. Deactivating a student pauses fees automatically; reactivating resumes them.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    } else {
                        pausedRanges.forEach { pause ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.IceBlue)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${pause.fromMonth} → ${pause.resumeMonth} (${pause.pausedMonths.size} mo)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    if (pause.reason.isNotBlank()) {
                                        Text(
                                            text = pause.reason,
                                            fontSize = 11.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { pausedRanges.remove(pause) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove paused months",
                                        tint = GlassPalette.MutedSlate,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 10. SIGNED WAIVER
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(icon = Icons.Default.Person, title = "SIGNED WAIVER", tint = GlassPalette.DarkMuted)
                        SmallActionPill(
                            label = if (waiverNote.isBlank()) "+ Add parent note" else "Edit note",
                            onClick = { showWaiverDialog = true }
                        )
                    }
                    Text(
                        text = waiverNote.ifBlank {
                            "No signed waiver. Recording a parent signature adds accountability for academy policies."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (waiverNote.isBlank()) GlassPalette.DarkMuted else GlassPalette.ObsidianBlack
                    )
                }
            }

            // 11. PAYMENT HISTORY
            val paidInvoices = feeInvoices.filter { it.status == FeeStatus.PAID }
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(icon = Icons.Default.DateRange, title = "PAYMENT HISTORY", tint = EmeraldSuccess)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(GlassPalette.ElectricBlue)
                                .clickable {
                                    infoDialogMessage = "Receive Fee" to "Open the Fees tab to record a new payment for ${student.name}."
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("+ Receive Fee", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    if (paidInvoices.isEmpty()) {
                        Text(
                            text = "No payments recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    } else {
                        paidInvoices.forEach { invoice ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = onFeeClick != null) { onFeeClick?.invoke(invoice.id) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = (invoice.paidAt ?: invoice.dueDate).toFormattedDate(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Text(
                                        text = "Paid via Cash / UPI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GlassPalette.DarkMuted
                                    )
                                }
                                Text(
                                    text = "₹${invoice.amount.toInt()}  ›",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                }
            }

            // 12. COACH NOTES
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Coach Notes",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.ObsidianBlack
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(GlassPalette.ElectricBlue)
                                .clickable { showNoteDialog = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("+ Add Note", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    if (coachNotes.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No notes yet", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GlassPalette.DarkMuted)
                            Text("Add a coach observation about this student", fontSize = 11.sp, color = GlassPalette.MutedSlate)
                        }
                    } else {
                        coachNotes.forEach { note ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.IceBlue)
                                    .padding(10.dp)
                            ) {
                                Text(note, style = MaterialTheme.typography.bodySmall, color = GlassPalette.ObsidianBlack)
                            }
                        }
                    }
                }
            }

            // 13. MANAGE STUDENT
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                alpha = 0.88f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "MANAGE STUDENT",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "Change status or permanently remove student data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.WarningTint)
                            .border(1.dp, GlassPalette.WarningBorder, RoundedCornerShape(14.dp))
                            .clickable { isActive = !isActive }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = Color(0xFFD97706)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isActive) "Deactivate" else "Activate",
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.WarningText
                            )
                            Text(
                                text = if (isActive) "Pause access. All data is preserved." else "Restore active student status.",
                                style = MaterialTheme.typography.labelSmall,
                                color = GlassPalette.WarningText
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color(0xFFD97706))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.DangerTintStrong)
                            .border(1.dp, GlassPalette.DangerBorder, RoundedCornerShape(14.dp))
                            .clickable(onClick = onDeleteClick)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = CrimsonError
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Delete Permanently",
                                fontWeight = FontWeight.Bold,
                                color = CrimsonError
                            )
                            Text(
                                text = "Remove student and all records. Cannot be undone.",
                                style = MaterialTheme.typography.labelSmall,
                                color = GlassPalette.DangerText
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = CrimsonError)
                    }
                }
            }
        }
    }

    if (showAdjustDuesSheet) {
        AdjustDuesBottomSheet(
            currentDues = amountDue.toInt(),
            onDismiss = { showAdjustDuesSheet = false },
            onSave = { isWaive, amount, reason ->
                val signedAmount = if (isWaive) -amount.toDouble() else amount.toDouble()
                val title = if (isWaive) "Due Waiver" else "Additional Charge"
                feeAdjustments.add(
                    FeeAdjustmentItem(
                        id = randomUuid(),
                        isWaive = isWaive,
                        amount = amount,
                        reason = reason
                    )
                )
                showAdjustDuesSheet = false
                if (student.id.isNotBlank()) {
                    detailScope.launch {
                        operationsRepository.postPath(
                            "/api/v1/students/${student.id}/adjust-dues",
                            buildMap {
                                put("title", title)
                                put("amount", signedAmount)
                                if (reason.isNotBlank()) put("notes", reason)
                            }
                        )
                    }
                }
            }
        )
    }

    if (showPausedMonthsSheet) {
        AddPausedMonthsBottomSheet(
            onDismiss = { showPausedMonthsSheet = false },
            onSave = { fromMonth, resumeMonth, pausedMonths, reason ->
                fun toYearMonth(label: String): String {
                    if (Regex("^\\d{4}-(0[1-9]|1[0-2])$").matches(label.trim())) return label.trim()
                    val parts = label.trim().split(" ")
                    val monthMap = mapOf(
                        "JAN" to "01", "FEB" to "02", "MAR" to "03", "APR" to "04",
                        "MAY" to "05", "JUN" to "06", "JUL" to "07", "AUG" to "08",
                        "SEP" to "09", "OCT" to "10", "NOV" to "11", "DEC" to "12"
                    )
                    val mm = monthMap[parts.getOrNull(0)?.uppercase()?.take(3)] ?: "01"
                    val yyyy = parts.getOrNull(1)?.take(4) ?: "2026"
                    return "$yyyy-$mm"
                }
                pausedRanges.add(
                    PausedMonthsItem(
                        id = randomUuid(),
                        fromMonth = fromMonth,
                        resumeMonth = resumeMonth,
                        pausedMonths = pausedMonths,
                        reason = reason
                    )
                )
                showPausedMonthsSheet = false
                if (student.id.isNotBlank()) {
                    detailScope.launch {
                        operationsRepository.postPath(
                            "/api/v1/students/${student.id}/billing-pauses",
                            buildMap {
                                put("startMonth", toYearMonth(fromMonth))
                                put("resumeMonth", toYearMonth(resumeMonth))
                                if (reason.isNotBlank()) put("reason", reason)
                            }
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun SummaryStatCol(
    value: String,
    label: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = GlassPalette.ObsidianBlack
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = GlassPalette.DarkMuted
        )
    }
}

@Composable
private fun ContactActionPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, color = contentColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun QuickFeatureTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 16.dp,
        alpha = 0.88f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GlassPalette.ObsidianBlack)
            Text(subtitle, fontSize = 10.sp, color = GlassPalette.DarkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = GlassPalette.ObsidianBlack,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun InfoTile(
    label: String,
    value: String,
    tint: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tint)
            .border(1.dp, iconTint.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = iconTint
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = GlassPalette.ObsidianBlack,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AttendanceStatPill(
    value: String,
    label: String,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = color)
        Text(label, fontSize = 11.sp, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun LegendDotRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, fontSize = 12.sp, color = GlassPalette.DarkMuted)
        }
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
    }
}

@Composable
private fun SmallActionPill(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(GlassPalette.IceBlue)
            .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.25f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
    }
}

private data class FeeAdjustmentItem(
    val id: String,
    val isWaive: Boolean,
    val amount: Int,
    val reason: String
)

private data class PausedMonthsItem(
    val id: String,
    val fromMonth: String,
    val resumeMonth: String,
    val pausedMonths: List<String>,
    val reason: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdjustDuesBottomSheet(
    currentDues: Int,
    onDismiss: () -> Unit,
    onSave: (isWaive: Boolean, amount: Int, reason: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isWaive by remember { mutableStateOf(true) }
    var amountText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    val parsedAmount = amountText.filter { it.isDigit() }.toIntOrNull() ?: 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassPalette.PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Adjust Dues",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlassPalette.ObsidianBlack
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassPalette.DarkMuted)
                }
            }

            Text(
                text = "Current dues: ₹$currentDues. Each adjustment is saved with its reason and shown in the fee breakdown.",
                style = MaterialTheme.typography.bodySmall,
                color = GlassPalette.DarkMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(true to "Waive (reduce)", false to "Add charge").forEach { (waiveOption, label) ->
                    val selected = isWaive == waiveOption
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) GlassPalette.IceBlue else Color.Transparent)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { isWaive = waiveOption }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { input -> amountText = input.filter { it.isDigit() } },
                placeholder = { Text("Amount (₹)", color = GlassPalette.MutedSlate) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                placeholder = { Text("Reason, e.g. Inactive in September", color = GlassPalette.MutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSave(isWaive, parsedAmount, reason.trim()) },
                enabled = parsedAmount > 0,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White,
                    disabledContainerColor = GlassPalette.ElectricBlue.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (isWaive) "Waive ₹$parsedAmount" else "Add charge ₹$parsedAmount",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPausedMonthsBottomSheet(
    onDismiss: () -> Unit,
    onSave: (fromMonth: String, resumeMonth: String, pausedMonths: List<String>, reason: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val orderedMonths = remember {
        listOf("Aug 2026", "Sep 2026", "Oct 2026", "Nov 2026", "Dec 2026", "Jan 2027", "Feb 2027")
    }
    val firstMonthOptions = remember {
        listOf("Dec 2026", "Nov 2026", "Oct 2026", "Sep 2026", "Aug 2026")
    }
    val resumeMonthOptions = remember {
        listOf("Jan 2027", "Dec 2026", "Nov 2026", "Oct 2026", "Sep 2026")
    }

    var selectedFirstMonth by remember { mutableStateOf<String?>(null) }
    var selectedResumeMonth by remember { mutableStateOf<String?>(null) }
    var reason by remember { mutableStateOf("") }

    val firstIndex = selectedFirstMonth?.let { orderedMonths.indexOf(it) } ?: -1
    val resumeIndex = selectedResumeMonth?.let { orderedMonths.indexOf(it) } ?: -1
    val canSave = firstIndex >= 0 && resumeIndex > firstIndex

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassPalette.PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Add paused months",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlassPalette.ObsidianBlack
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassPalette.DarkMuted)
                }
            }

            Text(
                text = "For a break that wasn't recorded at the time. The paused months are charged ₹0; earlier payments stay with the months they paid for.",
                style = MaterialTheme.typography.bodySmall,
                color = GlassPalette.DarkMuted
            )

            Text(
                text = "First month NOT billed",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = GlassPalette.ObsidianBlack
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(firstMonthOptions) { month ->
                    val selected = selectedFirstMonth == month
                    MonthChip(
                        label = month,
                        selected = selected,
                        onClick = { selectedFirstMonth = month }
                    )
                }
            }

            Text(
                text = "Billing resumed from",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = GlassPalette.ObsidianBlack
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(resumeMonthOptions) { month ->
                    val selected = selectedResumeMonth == month
                    MonthChip(
                        label = month,
                        selected = selected,
                        onClick = { selectedResumeMonth = month }
                    )
                }
            }

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                placeholder = { Text("Reason (optional), e.g. Family trip", color = GlassPalette.MutedSlate) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val pausedSlice = orderedMonths.subList(firstIndex, resumeIndex)
                    onSave(
                        selectedFirstMonth!!,
                        selectedResumeMonth!!,
                        pausedSlice,
                        reason.trim()
                    )
                },
                enabled = canSave,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White,
                    disabledContainerColor = GlassPalette.ElectricBlue.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Save paused months",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun MonthChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GlassPalette.IceBlue else Color.Transparent)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) GlassPalette.ElectricBlue else GlassPalette.ObsidianBlack
        )
    }
}
