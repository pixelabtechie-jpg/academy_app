package com.academymanager.shared.presentation.owner


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.WalletPaymentIcon
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.shared.presentation.students.StudentViewModel
import kotlinx.coroutines.launch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.domain.repository.OperationsRepository
import org.koin.compose.koinInject
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.child
import com.academymanager.shared.util.monthStart
import com.academymanager.shared.util.text
import com.academymanager.shared.util.toMonthKey
import com.academymanager.shared.util.toMonthLabel

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)

@Composable
fun AttendanceSettingsScreen(onBack: () -> Unit) {
    var qrEnabled by remember { mutableStateOf(true) }
    var qrRotationMinutes by remember { mutableIntStateOf(10) }
    var openBeforeMinutes by remember { mutableIntStateOf(15) }
    var closeAfterMinutes by remember { mutableIntStateOf(30) }
    var lateGraceMinutes by remember { mutableIntStateOf(10) }
    var autoAbsent by remember { mutableStateOf(true) }
    var whatsappJunior by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding)
            ) {
                SubPageBlueHeader(title = "Attendance Settings", onBack = onBack)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SectionLabel("QR ATTENDANCE")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            ToggleSettingRow(
                                title = "Enable QR attendance",
                                subtitle = "When off, only manual + RFID work. Students see a 'disabled' message.",
                                checked = qrEnabled,
                                onCheckedChange = { qrEnabled = it }
                            )
                            StepperSettingRow(
                                title = "QR rotation (minutes)",
                                subtitle = "How often the QR image refreshes on the display. Old QRs stop working after this window.",
                                value = qrRotationMinutes,
                                onDecrement = { if (qrRotationMinutes > 1) qrRotationMinutes-- },
                                onIncrement = { qrRotationMinutes++ }
                            )
                        }
                    }

                    SectionLabel("ATTENDANCE WINDOW (STUDENTS · COACHES)")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            StepperSettingRow(
                                title = "Open N minutes before batch starts",
                                subtitle = "Students can mark attendance and coaches can check in this many minutes before the batch's scheduled start time.",
                                value = openBeforeMinutes,
                                onDecrement = { if (openBeforeMinutes > 0) openBeforeMinutes -= 5 },
                                onIncrement = { openBeforeMinutes += 5 }
                            )
                            StepperSettingRow(
                                title = "Close N minutes after batch starts",
                                subtitle = "After this cutoff, both student QR scans and coach check-ins for that batch are rejected.",
                                value = closeAfterMinutes,
                                onDecrement = { if (closeAfterMinutes > 5) closeAfterMinutes -= 5 },
                                onIncrement = { closeAfterMinutes += 5 }
                            )
                            StepperSettingRow(
                                title = "Grace period before marking as LATE (students)",
                                subtitle = "Student marked Present if within N min of start; Late after that. Does not affect coach check-in.",
                                value = lateGraceMinutes,
                                onDecrement = { if (lateGraceMinutes > 0) lateGraceMinutes -= 5 },
                                onIncrement = { lateGraceMinutes += 5 }
                            )
                        }
                    }

                    SectionLabel("AUTO ABSENT")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            ToggleSettingRow(
                                title = "Auto-mark absentees after window closes",
                                subtitle = "A job runs every 30 min. Enrolled students without an attendance row get marked Absent automatically.",
                                checked = autoAbsent,
                                onCheckedChange = { autoAbsent = it }
                            )
                        }
                    }

                    SectionLabel("PARENT NOTIFICATIONS")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            ToggleSettingRow(
                                title = "WhatsApp parents when junior child is marked",
                                subtitle = "Fires only for students under 18 with parent phone on file. Uses your WhatsApp Pro allowance.",
                                checked = whatsappJunior,
                                onCheckedChange = { whatsappJunior = it }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            scope.launch { snackbarHostState.showSnackbar("These settings can't be saved yet: the server has no place to store them.") }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text("Save Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun BatchSignupsScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Pending, 1 = Enrolled, 2 = Rejected
    var searchQuery by remember { mutableStateOf("") }
    val tabs = listOf("Pending", "Enrolled", "Rejected")
    val operationsRepository: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var signups by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var message by remember { mutableStateOf<String?>("Loading…") }
    var rejecting by remember { mutableStateOf<Map<String, Any?>?>(null) }

    suspend fun load() {
        operationsRepository.getCollectionItems("default_academy", "batch_signups")
            .onSuccess {
                signups = it
                message = null
            }
            .onFailure { message = it.message ?: "Couldn't load signups." }
    }
    LaunchedEffect(Unit) { load() }

    fun decide(path: String, body: Map<String, Any>) {
        scope.launch {
            operationsRepository.postPath(path, body)
                .onSuccess { load() }
                .onFailure { snackbarHostState.showSnackbar(it.message ?: "That didn't work. Please try again.") }
        }
    }

    val visible = signups.filter {
        it.text("status").equals(tabs[selectedTab], ignoreCase = true) &&
            (searchQuery.isBlank() || it.text("studentName").contains(searchQuery, true) || it.text("phone").contains(searchQuery))
    }

    rejecting?.let { signup ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { rejecting = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Reject ${signup.text("studentName")}?", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = reason.isNotBlank(),
                    onClick = {
                        decide("/api/v1/batch-signups/${signup.text("id")}/reject", mapOf("reason" to reason.trim()))
                        rejecting = null
                    }
                ) { Text("Reject", color = CrimsonError, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { rejecting = null }) { Text("Cancel", color = GlassPalette.DarkMuted) }
            }
        )
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding)
            ) {
                SubPageBlueHeader(
                    title = "Batch Signups",
                    showRefresh = true,
                    onRefresh = { scope.launch { load() } },
                    onBack = onBack
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(16.dp))
                            .padding(4.dp)
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            val selected = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) GlassPalette.IceBlue else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by name or phone") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (visible.isEmpty()) {
                        item {
                            Text(
                                text = message ?: "No ${tabs[selectedTab].lowercase()} signups.",
                                fontWeight = FontWeight.SemiBold,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }
                    items(visible) { signup ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, alpha = 0.88f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(signup.text("studentName"), fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                Text(
                                    text = listOf(signup.text("batchName"), signup.text("phone")).filter { it.isNotBlank() }.joinToString(" · "),
                                    fontSize = 12.sp,
                                    color = GlassPalette.DarkMuted
                                )
                                signup.text("rejectionReason").takeIf { it.isNotBlank() }?.let {
                                    Text("Reason: $it", fontSize = 12.sp, color = CrimsonError)
                                }
                                if (signup.text("status").equals("PENDING", ignoreCase = true)) {
                                    Row {
                                        TextButton(onClick = { decide("/api/v1/batch-signups/${signup.text("id")}/approve", emptyMap()) }) {
                                            Text("Approve", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                        }
                                        TextButton(onClick = { rejecting = signup }) {
                                            Text("Reject", color = CrimsonError, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class FeePaymentRecord(
    val id: String,
    val studentName: String,
    val date: String,
    val mode: String,
    val amount: Int,
    val note: String = "",
    val reference: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeePaymentsScreen(
    onBack: () -> Unit,
    studentViewModel: StudentViewModel = koinViewModel()
) {
    val studentListState by studentViewModel.listState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val operationsRepository: OperationsRepository = koinInject()
    var payments by remember { mutableStateOf<List<FeePaymentRecord>>(emptyList()) }
    var message by remember { mutableStateOf<String?>("Loading…") }

    suspend fun loadPayments() {
        operationsRepository.getCollectionItems("default_academy", "fee_transactions")
            .onSuccess { items ->
                payments = items.filter { it.text("status").uppercase() in setOf("PAID", "SUCCESS", "CAPTURED", "COMPLETED") }.map {
                    FeePaymentRecord(
                        id = it.text("id"),
                        studentName = it.text("studentName"),
                        date = isoToLocalLabel(it.text("transactionDate"), "yyyy-MM-dd"),
                        mode = it.text("paymentMethod").uppercase(),
                        amount = it.amount("amount").toInt(),
                        note = it.text("description").ifBlank { it.text("feeTitle") },
                        reference = it.text("referenceNumber").ifBlank { it.text("receiptNumber") }
                    )
                }
                message = if (payments.isEmpty()) "No payments recorded yet." else null
            }
            .onFailure { message = it.message ?: "Couldn't load payments." }
    }
    LaunchedEffect(Unit) { loadPayments() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedMonth by remember { mutableStateOf("All time") }
    var selectedMode by remember { mutableStateOf("All") }

    var showSelectStudentSheet by remember { mutableStateOf(false) }
    var selectedStudentForPayment by remember { mutableStateOf<PaymentStudent?>(null) }

    val filtered = remember(payments, searchQuery, selectedMonth, selectedMode) {
        payments.filter { p ->
            val matchesSearch = searchQuery.isBlank() ||
                p.studentName.contains(searchQuery, true) ||
                p.note.contains(searchQuery, true) ||
                p.reference.contains(searchQuery, true)
            val matchesMonth = selectedMonth == "All time" || isoToLocalLabel(p.date, "MMM yyyy") == selectedMonth
            val matchesMode = selectedMode == "All" || p.mode.equals(selectedMode, true)
            matchesSearch && matchesMonth && matchesMode
        }
    }

    val thisMonthTotal = payments.filter { it.date.startsWith(monthStart().toMonthKey()) }.sumOf { it.amount }
    val allTimeTotal = payments.sumOf { it.amount }
    val filteredTotal = filtered.sumOf { it.amount }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding)
            ) {
                SubPageBlueHeader(
                    title = "Fee Payments",
                    showRefresh = true,
                    onRefresh = { scope.launch { loadPayments() } },
                    trailingButtonLabel = "+ New",
                    onTrailingButton = { showSelectStudentSheet = true },
                    onBack = onBack
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            FeeSummaryCol("THIS MONTH", "₹$thisMonthTotal", null, GlassPalette.ObsidianBlack)
                            FeeSummaryCol("ALL TIME", "₹$allTimeTotal", null, GlassPalette.ObsidianBlack)
                            FeeSummaryCol("FILTERED", "₹$filteredTotal", "${filtered.size} row(s)", Color(0xFFD97706))
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search student, notes, txn ref") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("MONTH", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All time", monthStart().toMonthLabel(), monthStart(-1).toMonthLabel(), monthStart(-2).toMonthLabel()).forEach { m ->
                            FilterChipPill(m, selectedMonth == m) { selectedMonth = m }
                        }
                    }

                    Text("PAYMENT MODE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Cash", "UPI", "Bank", "Card", "Cheque").forEach { mode ->
                            FilterChipPill(mode, selectedMode == mode) { selectedMode = mode }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item { Text(message ?: "No payments match.", fontSize = 13.sp, color = GlassPalette.DarkMuted) }
                    }
                    items(filtered, key = { it.id }) { item ->
                        val isCash = item.mode.equals("CASH", true)
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, alpha = 0.88f) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isCash) GlassPalette.SuccessTint else GlassPalette.IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = WalletPaymentIcon,
                                        contentDescription = null,
                                        tint = if (isCash) EmeraldSuccess else GlassPalette.ElectricBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.studentName, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                    Text("${item.date} · ${item.mode}", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                                Text(
                                    text = "₹${item.amount}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSelectStudentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSelectStudentSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            SelectStudentSheetContent(
                students = studentListState.students.map { PaymentStudent(it.id, it.name, it.phone, it.monthlyFee?.toInt()) },
                onDismiss = { showSelectStudentSheet = false },
                onSelect = {
                    showSelectStudentSheet = false
                    selectedStudentForPayment = it
                }
            )
        }
    }

    var repeatPayment by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun recordPayment(student: PaymentStudent, amount: Int, mode: String, note: String, confirmDuplicate: Boolean) {
        scope.launch {
            operationsRepository.postPath(
                "/api/v1/fees/students/${student.id}/payments",
                buildMap {
                    put("amount", amount)
                    put("paymentMethod", mode.uppercase())
                    if (note.isNotBlank()) put("notes", note.trim())
                    if (confirmDuplicate) put("confirmDuplicate", true)
                }
            ).onSuccess {
                loadPayments()
                snackbarHostState.showSnackbar("Recorded ₹$amount for ${student.name}")
            }.onFailure {
                // POSSIBLE_DUPLICATE_PAYMENT: the server wants a confirmation first.
                if (!confirmDuplicate && it.message.orEmpty().contains("identical payment", ignoreCase = true)) {
                    repeatPayment = { recordPayment(student, amount, mode, note, true) }
                } else {
                    snackbarHostState.showSnackbar(it.message ?: "Payment not recorded")
                }
            }
        }
    }

    selectedStudentForPayment?.let { student ->
        // What is owed decides the amount, so ask the ledger rather than guess from the monthly fee.
        var due by remember(student.id) { mutableStateOf<Int?>(null) }
        LaunchedEffect(student.id) {
            operationsRepository.getPath("/api/v1/fees/students/${student.id}/ledger")
                .onSuccess { due = it.child("summary").amount("remainingDue").toInt() }
                .onFailure {
                    selectedStudentForPayment = null
                    snackbarHostState.showSnackbar(it.message ?: "Couldn't load what ${student.name} owes.")
                }
        }
        val owed = due ?: return@let
        ModalBottomSheet(
            onDismissRequest = { selectedStudentForPayment = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            MarkPaidSheetContent(
                studentName = student.name,
                due = owed,
                monthlyFee = student.monthlyFee,
                onDismiss = { selectedStudentForPayment = null },
                onRecord = { amount, mode, note ->
                    selectedStudentForPayment = null
                    recordPayment(student, amount, mode, note, false)
                }
            )
        }
    }

    repeatPayment?.let { confirmAgain ->
        AlertDialog(
            onDismissRequest = { repeatPayment = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Record it again?", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text("The same payment was recorded for this student a moment ago.", color = GlassPalette.DarkMuted) },
            confirmButton = {
                TextButton(onClick = {
                    repeatPayment = null
                    confirmAgain()
                }) { Text("Record again", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { repeatPayment = null }) { Text("Cancel", color = GlassPalette.DarkMuted) }
            }
        )
    }
}

private data class PaymentStudent(val id: String, val name: String, val phone: String, val monthlyFee: Int?)

@Composable
private fun SelectStudentSheetContent(
    students: List<PaymentStudent>,
    onDismiss: () -> Unit,
    onSelect: (PaymentStudent) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(students, search) {
        if (search.isBlank()) students
        else students.filter { it.name.contains(search, true) || it.phone.contains(search, true) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Select Student", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted)
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search by name or phone") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier.height(380.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { student ->
                val name = student.name
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPalette.CoolWhite)
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                        .clickable { onSelect(student) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(GlassPalette.DangerTintStrong),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(name.take(1).uppercase(), color = CrimsonError, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                        Text(listOfNotNull(student.monthlyFee?.let { "₹$it/mo" }, student.phone.ifBlank { null }).joinToString(" · "), fontSize = 11.sp, color = GlassPalette.DarkMuted)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarkPaidSheetContent(
    studentName: String,
    due: Int,
    monthlyFee: Int?,
    onDismiss: () -> Unit,
    onRecord: (amount: Int, mode: String, note: String) -> Unit
) {
    var amountText by remember { mutableStateOf("$due") }
    var selectedMode by remember { mutableStateOf("Cash") }
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Mark Paid", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                Text(studentName, fontSize = 12.sp, color = GlassPalette.DarkMuted)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPalette.IceBlue)
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("DUE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                Text("₹$due", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
            }
            Column {
                Text("MONTHLY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                Text(monthlyFee?.let { "₹$it" } ?: "—", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { c -> c.isDigit() } },
            label = { Text("Amount (₹) *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Filled with what is due. Lower it for a partial payment; anything above the due is kept as an advance.",
            fontSize = 11.sp,
            color = GlassPalette.DarkMuted
        )

        Text("Payment Mode *", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Cash", "UPI", "Bank", "Card", "Cheque").forEach { mode ->
                val selected = selectedMode == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.CoolWhite)
                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(12.dp))
                        .clickable { selectedMode = mode }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = mode,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (selected) Color.White else GlassPalette.ObsidianBlack
                    )
                }
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes (optional)") },
            placeholder = { Text("e.g. Q3 fees, cheque #1234") },
            minLines = 2,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.SubtleFill),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Cancel", color = GlassPalette.ObsidianBlack, fontWeight = FontWeight.Bold)
            }
            val parsedAmount = amountText.toIntOrNull() ?: 0
            Button(
                onClick = { onRecord(parsedAmount, selectedMode, notes) },
                enabled = parsedAmount > 0,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
            ) {
                Text("Record ₹$parsedAmount", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SubPageBlueHeader(
    title: String,
    showRefresh: Boolean = false,
    onRefresh: () -> Unit = {},
    trailingButtonLabel: String? = null,
    onTrailingButton: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (showRefresh) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                if (trailingButtonLabel != null && onTrailingButton != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .clickable(onClick = onTrailingButton)
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(trailingButtonLabel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = GlassPalette.DarkMuted,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = GlassPalette.ElectricBlue)
        )
    }
}

@Composable
private fun StepperSettingRow(
    title: String,
    subtitle: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(GlassPalette.SubtleFill)
                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "−",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = GlassPalette.ObsidianBlack,
                modifier = Modifier
                    .clickable(onClick = onDecrement)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
            Text(
                text = "$value",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = GlassPalette.ObsidianBlack,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(28.dp)
            )
            Text(
                text = "+",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = GlassPalette.ElectricBlue,
                modifier = Modifier
                    .clickable(onClick = onIncrement)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun FeeSummaryCol(label: String, amount: String, sub: String?, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        Text(amount, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = color)
        if (sub != null) {
            Text(sub, fontSize = 10.sp, color = color)
        }
    }
}

@Composable
private fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.88f))
            .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else GlassPalette.ObsidianBlack
        )
    }
}
