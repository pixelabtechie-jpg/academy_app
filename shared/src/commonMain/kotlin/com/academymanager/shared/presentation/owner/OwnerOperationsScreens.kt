package com.academymanager.shared.presentation.owner

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.randomUuid
import com.academymanager.core.common.toFormattedDate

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextOverflow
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
                            scope.launch { snackbarHostState.showSnackbar("Attendance settings saved") }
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

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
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
                    onRefresh = {},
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

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Email, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(46.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No ${tabs[selectedTab].lowercase()} signups.",
                            fontWeight = FontWeight.SemiBold,
                            color = GlassPalette.DarkMuted
                        )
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
    val note: String = ""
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

    val payments = remember {
        mutableStateListOf(
            FeePaymentRecord("p1", "Trivikram", "2026-12-01", "CASH", 3000),
            FeePaymentRecord("p2", "Aqueel khan", "2026-12-01", "CASH", 3000),
            FeePaymentRecord("p3", "Harshan", "2026-11-28", "UPI", 3500),
            FeePaymentRecord("p4", "Shreyas", "2026-11-28", "UPI", 3000),
            FeePaymentRecord("p5", "Gowtham kumar", "2026-11-13", "UPI", 2500),
            FeePaymentRecord("p6", "Mohammed Tahir", "2026-11-11", "UPI", 3000),
            FeePaymentRecord("p7", "Charan A & Dharnesh", "2026-11-11", "UPI", 5500),
            FeePaymentRecord("p8", "Ronav . S", "2026-11-10", "UPI", 3000),
            FeePaymentRecord("p9", "Abdul Sufian", "2026-11-07", "CASH", 2500)
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedMonth by remember { mutableStateOf("All time") }
    var selectedMode by remember { mutableStateOf("All") }

    var showSelectStudentSheet by remember { mutableStateOf(false) }
    var selectedStudentForPayment by remember { mutableStateOf<Pair<String, Int>?>(null) }

    val filtered = remember(payments.toList(), searchQuery, selectedMonth, selectedMode) {
        payments.filter { p ->
            val matchesSearch = searchQuery.isBlank() ||
                p.studentName.contains(searchQuery, true) ||
                p.note.contains(searchQuery, true)
            val matchesMonth = when (selectedMonth) {
                "Dec 2026" -> p.date.startsWith("2026-12")
                "Nov 2026" -> p.date.startsWith("2026-11")
                "Oct 2026" -> p.date.startsWith("2026-10")
                else -> true
            }
            val matchesMode = selectedMode == "All" || p.mode.equals(selectedMode, true)
            matchesSearch && matchesMonth && matchesMode
        }
    }

    val thisMonthTotal = payments.filter { it.date.startsWith("2026-12") }.sumOf { it.amount }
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
                    onRefresh = {},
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
                        listOf("All time", "Dec 2026", "Nov 2026", "Oct 2026").forEach { m ->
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
                students = studentListState.students.map {
                    Triple(it.name, it.phone.ifBlank { "9845000000" }, 2500)
                }.ifEmpty {
                    listOf(
                        Triple("Abdul Sufian", "9980210356", 2500),
                        Triple("AbdulGani", "8095926434", 3000),
                        Triple("Charan A & Dharnesh", "9620904301", 5500),
                        Triple("Gowtham kumar", "8867926637", 2500),
                        Triple("Harshan", "9444146119", 3500)
                    )
                },
                onDismiss = { showSelectStudentSheet = false },
                onSelect = { name, monthly ->
                    showSelectStudentSheet = false
                    selectedStudentForPayment = name to monthly
                }
            )
        }
    }

    selectedStudentForPayment?.let { (studentName, monthlyFee) ->
        ModalBottomSheet(
            onDismissRequest = { selectedStudentForPayment = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            MarkPaidSheetContent(
                studentName = studentName,
                monthlyFee = monthlyFee,
                onDismiss = { selectedStudentForPayment = null },
                onRecord = { amount, mode, date, note ->
                    payments.add(
                        0,
                        FeePaymentRecord(
                            id = randomUuid(),
                            studentName = studentName,
                            date = date,
                            mode = mode.uppercase(),
                            amount = amount,
                            note = note
                        )
                    )
                    selectedStudentForPayment = null
                    scope.launch { snackbarHostState.showSnackbar("Recorded ₹$amount for $studentName") }
                }
            )
        }
    }
}

@Composable
private fun SelectStudentSheetContent(
    students: List<Triple<String, String, Int>>,
    onDismiss: () -> Unit,
    onSelect: (name: String, monthly: Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(students, search) {
        if (search.isBlank()) students
        else students.filter { it.first.contains(search, true) || it.second.contains(search, true) }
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
            items(filtered) { (name, phone, monthly) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPalette.CoolWhite)
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                        .clickable { onSelect(name, monthly) }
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
                        Text("₹$monthly/mo · $phone", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GlassPalette.DangerTintStrong)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("₹$monthly due", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrimsonError)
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
    monthlyFee: Int,
    onDismiss: () -> Unit,
    onRecord: (amount: Int, mode: String, date: String, note: String) -> Unit
) {
    val durations = listOf(1, 2, 3, 6, 12)
    var selectedDuration by remember { mutableIntStateOf(1) }
    var amountText by remember { mutableStateOf("$monthlyFee") }
    var selectedMode by remember { mutableStateOf("Cash") }
    var receivedOn by remember {
        mutableStateOf(currentTimeMillis().toFormattedDate("yyyy-MM-dd"))
    }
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
                Text("₹$monthlyFee", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
            }
            Column {
                Text("MONTHLY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                Text("₹$monthlyFee", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
            }
        }

        Text("Payment Duration *", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            durations.forEach { m ->
                val selected = selectedDuration == m
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.CoolWhite)
                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(12.dp))
                        .clickable {
                            selectedDuration = m
                            amountText = "${monthlyFee * m}"
                        }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("$m", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                    Text(if (m == 1) "MONTH" else "MONTHS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White.copy(alpha = 0.85f) else GlassPalette.DarkMuted)
                    Text("₹${monthlyFee * m}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else GlassPalette.ElectricBlue)
                }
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
            text = "Auto-filled from the selected duration. Edit to record a partial payment.",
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
            value = receivedOn,
            onValueChange = { receivedOn = it },
            label = { Text("Received On *") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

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
            val parsedAmount = amountText.toIntOrNull() ?: monthlyFee
            Button(
                onClick = { onRecord(parsedAmount, selectedMode, receivedOn, notes) },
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
