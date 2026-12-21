package com.academymanager.shared.presentation.accounts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.core.common.toFormattedDate
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.data.remote.defaultApiBaseUrl
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.platform.rememberPlatformNavigator
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.lastDayOfMonth
import com.academymanager.shared.util.monthStart
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import com.academymanager.shared.util.toMonthLabel
import com.academymanager.shared.util.today
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.koin.compose.koinInject

private val EmeraldIncome = Color(0xFF059669)
private val CrimsonExpense = Color(0xFFDC2626)
private val TealAccent = Color(0xFF0D9488)
private val NetBlue = Color(0xFF2563EB)

private enum class AccountEntryType(val label: String, val apiValue: String) {
    INCOME("INCOME", "INCOME"),
    EXPENSE("EXPENSE", "EXPENSE")
}

private enum class AccountsDateFilter(val label: String) {
    TODAY("Today"),
    LAST_7_DAYS("Last 7 days"),
    THIS_MONTH("This month"),
    LAST_MONTH("Last month"),
    ALL_TIME("All time")
}

private enum class AttributionTarget(val label: String, val hint: String) {
    ACADEMY("Academy-wide", "Not tied to a center or batch (e.g. software subscription, HQ revenue)"),
    CENTER("Center", "Center-level (rent, utilities, pro-shop sales)"),
    BATCH("Batch", "Batch-specific (equipment, tournament fees, batch add-ons)")
}

private enum class ReportDateRange(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This week"),
    THIS_MONTH("This month"),
    LAST_MONTH("Last month"),
    QUARTER("Quarter"),
    YEAR("Year")
}

private fun shortMoney(value: Double): String {
    fun oneDecimal(v: Double): String = (kotlin.math.round(v * 10) / 10).toString()
    val abs = kotlin.math.abs(value)
    val sign = if (value < 0) "-" else ""
    return when {
        abs >= 100_000 -> "${sign}₹${oneDecimal(abs / 100_000)}L"
        abs >= 1_000 -> "${sign}₹${oneDecimal(abs / 1_000)}k"
        else -> "${sign}₹${abs.toInt()}"
    }
}

private fun resolveAccountsDateBounds(filter: AccountsDateFilter): Pair<LocalDate, LocalDate> {
    val now = today()
    return when (filter) {
        AccountsDateFilter.TODAY -> now to now
        AccountsDateFilter.LAST_7_DAYS -> now.minus(6, DateTimeUnit.DAY) to now
        AccountsDateFilter.THIS_MONTH -> monthStart(0) to monthStart(0).lastDayOfMonth()
        AccountsDateFilter.LAST_MONTH -> monthStart(-1) to monthStart(-1).lastDayOfMonth()
        AccountsDateFilter.ALL_TIME -> LocalDate(2000, 1, 1) to LocalDate(2099, 12, 31)
    }
}

@Composable
fun AccountsManagerScreen(
    onBack: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val platformNavigator = rememberPlatformNavigator()

    var showAddEntryFor by remember { mutableStateOf<AccountEntryType?>(null) }
    var showFinancialReport by remember { mutableStateOf(false) }
    var showInvoiceSettings by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableStateOf(AccountEntryType.INCOME) }
    var dateFilter by remember { mutableStateOf(AccountsDateFilter.LAST_7_DAYS) }
    var dateFilterExpanded by remember { mutableStateOf(false) }
    var entries by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var reloadNonce by remember { mutableStateOf(0) }

    var centers by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var batches by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }

    LaunchedEffect(Unit) {
        centers = operationsRepository.getCollectionItems("default_academy", "locations").getOrNull().orEmpty()
        batches = operationsRepository.getCollectionItems("default_academy", "batches").getOrNull().orEmpty()
    }

    LaunchedEffect(selectedTab, dateFilter, reloadNonce) {
        isLoading = true
        val (fromBound, toBound) = resolveAccountsDateBounds(dateFilter)
        val dateParams = if (dateFilter != AccountsDateFilter.ALL_TIME) {
            "&fromDate=$fromBound&toDate=$toBound"
        } else ""
        val query = "/api/v1/accounts?entryType=${selectedTab.apiValue}&size=200$dateParams"
        operationsRepository.getPath(query)
            .onSuccess { res -> entries = res.rows("items").ifEmpty { res.rows("content") } }
            .onFailure { e ->
                snackbarHostState.showSnackbar(e.message ?: "Failed to load accounts")
            }
        isLoading = false
    }

    if (showInvoiceSettings) {
        var businessName by remember { mutableStateOf("") }
        var gstin by remember { mutableStateOf("") }
        var invoicePrefix by remember { mutableStateOf("INV") }
        var voucherPrefix by remember { mutableStateOf("VCH") }
        var terms by remember { mutableStateOf("") }
        var isSavingSettings by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            operationsRepository.getPath("/api/v1/accounts/invoice-settings").onSuccess { s ->
                businessName = s.text("businessName")
                gstin = s.text("gstin")
                s.text("invoicePrefix").takeIf { it.isNotBlank() }?.let { invoicePrefix = it }
                s.text("voucherPrefix").takeIf { it.isNotBlank() }?.let { voucherPrefix = it }
                terms = s.text("termsAndConditions")
            }
        }
        AlertDialog(
            onDismissRequest = { if (!isSavingSettings) showInvoiceSettings = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Invoice Settings", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = businessName, onValueChange = { businessName = it }, label = { Text("Business / Academy Name") }, singleLine = true, colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gstin, onValueChange = { gstin = it }, label = { Text("GSTIN (optional)") }, singleLine = true, colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = invoicePrefix, onValueChange = { invoicePrefix = it }, label = { Text("Invoice Prefix") }, singleLine = true, colors = glassTextFieldColors(), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = voucherPrefix, onValueChange = { voucherPrefix = it }, label = { Text("Voucher Prefix") }, singleLine = true, colors = glassTextFieldColors(), modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = terms, onValueChange = { terms = it }, label = { Text("Terms & Conditions") }, minLines = 2, maxLines = 3, colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            isSavingSettings = true
                            val body = buildMap<String, Any> {
                                if (businessName.isNotBlank()) put("businessName", businessName.trim())
                                if (gstin.isNotBlank()) put("gstin", gstin.trim())
                                if (invoicePrefix.isNotBlank()) put("invoicePrefix", invoicePrefix.trim())
                                if (voucherPrefix.isNotBlank()) put("voucherPrefix", voucherPrefix.trim())
                                if (terms.isNotBlank()) put("termsAndConditions", terms.trim())
                            }
                            operationsRepository.putPath("/api/v1/accounts/invoice-settings", body)
                                .onSuccess {
                                    showInvoiceSettings = false
                                    snackbarHostState.showSnackbar("Invoice settings saved")
                                }
                                .onFailure { e -> snackbarHostState.showSnackbar(e.message ?: "Save failed") }
                            isSavingSettings = false
                        }
                    },
                    enabled = !isSavingSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showInvoiceSettings = false }) { Text("Cancel", color = GlassPalette.DarkMuted) }
            }
        )
    }

    if (showFinancialReport) {
        FinancialReportScreen(
            centers = centers,
            batches = batches,
            onBack = { showFinancialReport = false }
        )
        return
    }

    showAddEntryFor?.let { entryType ->
        AddAccountEntryScreen(
            entryType = entryType,
            centers = centers,
            batches = batches,
            onBack = { showAddEntryFor = null },
            onSaved = {
                showAddEntryFor = null
                selectedTab = entryType
                reloadNonce++
                scope.launch { snackbarHostState.showSnackbar("${entryType.label.lowercase().replaceFirstChar { it.uppercase() }} saved") }
            }
        )
        return
    }

    val (fromBound, toBound) = remember(dateFilter) { resolveAccountsDateBounds(dateFilter) }
    val filteredEntries = remember(entries, dateFilter, fromBound, toBound) {
        if (dateFilter == AccountsDateFilter.ALL_TIME) entries
        else {
            val fromStr = fromBound.toString()
            val toStr = toBound.toString()
            entries.filter { entry ->
                val d = entry.text("entryDate").take(10)
                d.isBlank() || (d >= fromStr && d <= toStr)
            }
        }
    }
    val dateRangeSubtitle = remember(dateFilter, fromBound, toBound) {
        if (dateFilter != AccountsDateFilter.ALL_TIME) "${isoToLocalLabel(fromBound.toString())} – ${isoToLocalLabel(toBound.toString())}"
        else "All recorded entries"
    }
    val totalAmount = remember(filteredEntries) { filteredEntries.sumOf { it.amount("amount") } }
    val centerNames = remember(centers) { centers.associate { it.text("id") to it.text("name") } }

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
                // Header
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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Accounts",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = { showInvoiceSettings = true },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.18f))
                                ) {
                                    Icon(Icons.Default.Edit, "Invoice settings", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                                        .clickable { showFinancialReport = true }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Default.Info, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("REPORT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.24f))
                                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                        .clickable { showAddEntryFor = selectedTab }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    Text("ADD", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }

                        // INCOME | EXPENSE Tab Switcher
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AccountEntryType.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) Color.White else Color.Transparent)
                                        .clickable { selectedTab = tab }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) GlassPalette.ElectricBlue else Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Strip
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GlassPalette.PureWhite.copy(alpha = 0.90f))
                            .clickable { dateFilterExpanded = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.DateRange, null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${if (selectedTab == AccountEntryType.INCOME) "Income" else "Expense"} for ",
                                fontSize = 13.sp,
                                color = GlassPalette.DarkMuted
                            )
                            Text(
                                text = dateFilter.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = shortMoney(totalAmount),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selectedTab == AccountEntryType.INCOME) EmeraldIncome else CrimsonExpense
                            )
                            Icon(Icons.Default.ArrowDropDown, null, tint = GlassPalette.DarkMuted)
                        }
                    }
                    DropdownMenu(
                        expanded = dateFilterExpanded,
                        onDismissRequest = { dateFilterExpanded = false },
                        modifier = Modifier.background(GlassPalette.PureWhite)
                    ) {
                        AccountsDateFilter.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label, color = GlassPalette.ObsidianBlack) },
                                onClick = {
                                    dateFilter = opt
                                    dateFilterExpanded = false
                                }
                            )
                        }
                    }
                }

                if (isLoading) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GlassPalette.ElectricBlue)
                    }
                } else if (filteredEntries.isEmpty()) {
                    EmptyState(
                        icon = if (selectedTab == AccountEntryType.INCOME) "📈" else "📉",
                        title = if (selectedTab == AccountEntryType.INCOME) "No income recorded" else "No expense recorded",
                        subtitle = dateRangeSubtitle,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredEntries) { entry ->
                            val id = entry.text("id")
                            val category = entry.text("category")
                            val amount = entry.amount("amount")
                            val date = isoToLocalLabel(entry.text("entryDate"))
                            val mode = entry.text("paymentMode")
                            val desc = entry.text("description")
                            val subId = entry.text("subAcademyId")
                            val centerLabel = centerNames[subId] ?: "Academy-wide"
                            val color = if (selectedTab == AccountEntryType.INCOME) EmeraldIncome else CrimsonExpense
                            val sign = if (selectedTab == AccountEntryType.INCOME) "+" else "-"

                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        val entryTitle = entry.text("title")
                                        val partyName = entry.text("partyName")
                                        val docNo = entry.text("documentNo")
                                        val payStatus = entry.text("paymentStatus")
                                        Text(
                                            text = entryTitle.ifBlank { category },
                                            fontWeight = FontWeight.Bold,
                                            color = GlassPalette.ObsidianBlack,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                date,
                                                centerLabel,
                                                mode.takeIf { it.isNotBlank() && it != "NONE" },
                                                docNo.takeIf { it.isNotBlank() },
                                                payStatus.takeIf { it.isNotBlank() }
                                            ).joinToString(" · "),
                                            fontSize = 11.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                        if (partyName.isNotBlank()) {
                                            Text("Party: $partyName", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ElectricBlue)
                                        }
                                        if (desc.isNotBlank()) {
                                            Text(desc, fontSize = 12.sp, color = GlassPalette.DarkMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("$sign${shortMoney(amount)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = color)
                                        if (id.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "PDF",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GlassPalette.ElectricBlue,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(GlassPalette.IceBlue)
                                                        .clickable {
                                                            platformNavigator.openUrl("${defaultApiBaseUrl().trimEnd('/')}/api/v1/accounts/$id/pdf")
                                                        }
                                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                IconButton(
                                                    onClick = {
                                                        scope.launch {
                                                            operationsRepository.deletePath("/api/v1/accounts/$id")
                                                                .onSuccess {
                                                                    reloadNonce++
                                                                    snackbarHostState.showSnackbar("Entry deleted")
                                                                }
                                                                .onFailure { e ->
                                                                    snackbarHostState.showSnackbar(e.message ?: "Delete failed")
                                                                }
                                                        }
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, "Delete", tint = CrimsonExpense, modifier = Modifier.size(16.dp))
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAccountEntryScreen(
    entryType: AccountEntryType,
    centers: List<Map<*, *>>,
    batches: List<Map<*, *>>,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val platformNavigator = rememberPlatformNavigator()

    val isIncome = entryType == AccountEntryType.INCOME
    val defaultCategories = remember(isIncome) {
        if (isIncome) {
            listOf("Grips", "Online transactions", "Pay and Play", "Racket Sale", "Shuttles", "Shoes", "Socks", "Stringing", "T-shirt/Shorts", "Miscellaneous", "Others")
        } else {
            listOf("Rent", "Salaries", "Utilities", "Equipment", "Shuttles", "Court Maintenance", "Marketing", "Miscellaneous", "Others")
        }
    }
    val customCategories = remember { mutableStateListOf<String>() }
    val allCategories = defaultCategories + customCategories

    var selectedCategory by remember(isIncome) { mutableStateOf(defaultCategories.first()) }
    var showCategorySheet by remember { mutableStateOf(false) }
    var showCustomCategoryDialog by remember { mutableStateOf(false) }
    var customCategoryInput by remember { mutableStateOf("") }

    var attribution by remember { mutableStateOf(AttributionTarget.ACADEMY) }
    var selectedCenterId by remember { mutableStateOf("") }
    var selectedCenterName by remember { mutableStateOf("") }
    var showCenterPicker by remember { mutableStateOf(false) }

    var selectedBatchId by remember { mutableStateOf("") }
    var selectedBatchName by remember { mutableStateOf("") }
    var selectedBatchCenterId by remember { mutableStateOf("") }
    var showBatchPicker by remember { mutableStateOf(false) }

    var amountText by remember { mutableStateOf("") }
    var entryDateIso by remember { mutableStateOf(today().toString()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val paymentModes = remember {
        listOf(
            "None" to "NONE",
            "Cash" to "CASH",
            "UPI" to "UPI",
            "Credit Card" to "CREDIT_CARD",
            "Debit Card" to "DEBIT_CARD",
            "Cheque" to "CHEQUE",
            "Online" to "ONLINE"
        )
    }
    var selectedPaymentMode by remember { mutableStateOf("NONE") }
    var entryTitle by remember { mutableStateOf("") }
    var partyName by remember { mutableStateOf("") }
    var partyContact by remember { mutableStateOf("") }
    var taxAmountText by remember { mutableStateOf("") }
    var discountAmountText by remember { mutableStateOf("") }
    var paymentStatus by remember { mutableStateOf("PAID") }
    var notes by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(entryType) {
        operationsRepository.getPath("/api/v1/accounts/categories?entryType=${entryType.apiValue}").onSuccess { res ->
            val rows = res.rows("items").ifEmpty { res.rows("content") }
            rows.mapNotNull { r -> r.text("name").takeIf { it.isNotBlank() } }
                .filter { it !in defaultCategories && it !in customCategories }
                .forEach { customCategories.add(it) }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        entryDateIso = it.toFormattedDate("yyyy-MM-dd")
                    }
                    showDatePicker = false
                }) { Text("OK", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showCustomCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCustomCategoryDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Add Custom Category", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                OutlinedTextField(
                    value = customCategoryInput,
                    onValueChange = { customCategoryInput = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = customCategoryInput.trim()
                    if (trimmed.isNotBlank()) {
                        if (trimmed !in allCategories) customCategories.add(trimmed)
                        selectedCategory = trimmed
                    }
                    customCategoryInput = ""
                    showCustomCategoryDialog = false
                }) { Text("Add", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCustomCategoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCategorySheet) {
        AlertDialog(
            onDismissRequest = { showCategorySheet = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Select Category", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showCategorySheet = false
                                showCustomCategoryDialog = true
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Add, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                        Text("Add custom category", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    HorizontalDivider(color = GlassPalette.Hairline)
                    allCategories.forEach { cat ->
                        Text(
                            text = cat,
                            fontWeight = if (cat == selectedCategory) FontWeight.Bold else FontWeight.Medium,
                            color = if (cat == selectedCategory) TealAccent else GlassPalette.ObsidianBlack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCategory = cat
                                    showCategorySheet = false
                                }
                                .padding(vertical = 12.dp)
                        )
                        HorizontalDivider(color = GlassPalette.Hairline.copy(alpha = 0.5f))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategorySheet = false }) { Text("Close") }
            }
        )
    }

    if (showCenterPicker) {
        AlertDialog(
            onDismissRequest = { showCenterPicker = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Pick a center", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                    if (centers.isEmpty()) Text("No centers available.", color = GlassPalette.DarkMuted)
                    centers.forEach { c ->
                        Text(
                            text = c.text("name"),
                            fontWeight = FontWeight.SemiBold,
                            color = GlassPalette.ObsidianBlack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCenterId = c.text("id")
                                    selectedCenterName = c.text("name")
                                    showCenterPicker = false
                                }
                                .padding(vertical = 12.dp)
                        )
                        HorizontalDivider(color = GlassPalette.Hairline.copy(alpha = 0.5f))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCenterPicker = false }) { Text("Close") } }
        )
    }

    if (showBatchPicker) {
        AlertDialog(
            onDismissRequest = { showBatchPicker = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Pick a batch", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                    if (batches.isEmpty()) Text("No batches available.", color = GlassPalette.DarkMuted)
                    batches.forEach { b ->
                        val cId = b.text("subAcademyId")
                        val cName = centers.firstOrNull { it.text("id") == cId }?.text("name").orEmpty()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedBatchId = b.text("id")
                                    selectedBatchName = b.text("name")
                                    selectedBatchCenterId = cId
                                    showBatchPicker = false
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(b.text("name"), fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            if (cName.isNotBlank()) Text(cName, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                        HorizontalDivider(color = GlassPalette.Hairline.copy(alpha = 0.5f))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBatchPicker = false }) { Text("Close") } }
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
                        Text(
                            text = if (isIncome) "Add Income" else "Add Expense",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Category", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.PureWhite)
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                    .clickable { showCategorySheet = true }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedCategory, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                Icon(Icons.Default.ArrowDropDown, null, tint = GlassPalette.DarkMuted)
                            }
                            Text(
                                text = "Customize categories with your own values",
                                fontSize = 11.sp,
                                color = GlassPalette.ElectricBlue,
                                modifier = Modifier.clickable { showCustomCategoryDialog = true }
                            )

                            Text(
                                text = if (isIncome) "Attribute this income to" else "Attribute this expense to",
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack,
                                fontSize = 13.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AttributionTarget.entries.forEach { target ->
                                    val selected = attribution == target
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) TealAccent else GlassPalette.SubtleFill)
                                            .clickable { attribution = target }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = target.label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }
                            Text(attribution.hint, fontSize = 11.sp, color = GlassPalette.DarkMuted)

                            if (attribution == AttributionTarget.CENTER) {
                                Text("Center", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.PureWhite)
                                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                        .clickable { showCenterPicker = true }
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedCenterName.ifBlank { "Pick a center" },
                                        color = if (selectedCenterName.isBlank()) GlassPalette.DarkMuted else GlassPalette.ObsidianBlack
                                    )
                                    Icon(Icons.Default.ArrowDropDown, null, tint = GlassPalette.DarkMuted)
                                }
                            } else if (attribution == AttributionTarget.BATCH) {
                                Text("Batch", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.PureWhite)
                                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                        .clickable { showBatchPicker = true }
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedBatchName.ifBlank { "Pick a batch" },
                                        color = if (selectedBatchName.isBlank()) GlassPalette.DarkMuted else GlassPalette.ObsidianBlack
                                    )
                                    Icon(Icons.Default.ArrowDropDown, null, tint = GlassPalette.DarkMuted)
                                }
                            }

                            OutlinedTextField(
                                value = amountText,
                                onValueChange = { raw -> amountText = raw.filter { it.isDigit() || it == '.' } },
                                label = { Text("Amount") },
                                placeholder = { Text("0.00") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Added On", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.PureWhite)
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                    .clickable { showDatePicker = true }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(isoToLocalLabel(entryDateIso), fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                            }

                            Text("Payment Mode", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                paymentModes.forEach { (label, code) ->
                                    val selected = selectedPaymentMode == code
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) TealAccent else GlassPalette.SubtleFill)
                                            .clickable { selectedPaymentMode = code }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = entryTitle,
                                onValueChange = { entryTitle = it },
                                label = { Text("Title / Particulars (optional)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = partyName,
                                    onValueChange = { partyName = it },
                                    label = { Text("Party Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = partyContact,
                                    onValueChange = { partyContact = it },
                                    label = { Text("Contact") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = taxAmountText,
                                    onValueChange = { taxAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Tax (₹)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = discountAmountText,
                                    onValueChange = { discountAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Discount (₹)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("PAID", "PENDING").forEach { st ->
                                    val selected = paymentStatus == st
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) TealAccent else GlassPalette.SubtleFill)
                                            .clickable { paymentStatus = st }
                                            .padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = st,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Notes") },
                                placeholder = { Text("Optional notes...") },
                                minLines = 3,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val amount = amountText.toDoubleOrNull()
                            if (amount == null || amount <= 0.0) {
                                scope.launch { snackbarHostState.showSnackbar("Enter a valid amount") }
                                return@Button
                            }
                            if (attribution == AttributionTarget.CENTER && selectedCenterId.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Pick a center") }
                                return@Button
                            }
                            if (attribution == AttributionTarget.BATCH && selectedBatchId.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Pick a batch") }
                                return@Button
                            }
                            scope.launch {
                                isSaving = true
                                val subId = when (attribution) {
                                    AttributionTarget.ACADEMY -> null
                                    AttributionTarget.CENTER -> selectedCenterId
                                    AttributionTarget.BATCH -> selectedBatchCenterId.takeIf { it.isNotBlank() }
                                }
                                val notePrefix = if (attribution == AttributionTarget.BATCH && selectedBatchName.isNotBlank()) {
                                    "[Batch: $selectedBatchName] "
                                } else ""
                                val payload = buildMap<String, Any> {
                                    if (subId != null) put("subAcademyId", subId)
                                    put("entryDate", entryDateIso)
                                    put("entryType", entryType.apiValue)
                                    put("category", selectedCategory)
                                    put("amount", amount)
                                    put("paymentMode", selectedPaymentMode)
                                    put("paymentStatus", paymentStatus)
                                    if (entryTitle.isNotBlank()) put("title", entryTitle.trim())
                                    if (partyName.isNotBlank()) put("partyName", partyName.trim())
                                    if (partyContact.isNotBlank()) put("partyContact", partyContact.trim())
                                    taxAmountText.toDoubleOrNull()?.takeIf { it >= 0.0 }?.let { put("taxAmount", it) }
                                    discountAmountText.toDoubleOrNull()?.takeIf { it >= 0.0 }?.let { put("discountAmount", it) }
                                    val fullDesc = (notePrefix + notes.trim()).trim()
                                    if (fullDesc.isNotBlank()) put("description", fullDesc)
                                }
                                operationsRepository.postPath("/api/v1/accounts", payload)
                                    .onSuccess { onSaved() }
                                    .onFailure { e ->
                                        snackbarHostState.showSnackbar(e.message ?: "Failed to save entry")
                                    }
                                isSaving = false
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (isIncome) "Save Income" else "Save Expense",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialReportScreen(
    centers: List<Map<*, *>>,
    batches: List<Map<*, *>>,
    onBack: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val platformNavigator = rememberPlatformNavigator()

    var selectedRange by remember { mutableStateOf(ReportDateRange.THIS_MONTH) }
    var selectedCenterId by remember { mutableStateOf("") }
    var selectedCenterName by remember { mutableStateOf("All centers") }
    var centerMenuExpanded by remember { mutableStateOf(false) }

    var selectedBatchName by remember { mutableStateOf("All batches") }
    var batchMenuExpanded by remember { mutableStateOf(false) }

    var report by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var centerRows by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var expandedCenterId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val now = today()
    val (fromDate, toDate, rangeLabel) = remember(selectedRange) {
        when (selectedRange) {
            ReportDateRange.TODAY -> Triple(now, now, isoToLocalLabel(now.toString()))
            ReportDateRange.THIS_WEEK -> Triple(now.minus(now.dayOfWeek.ordinal, DateTimeUnit.DAY), now, "This week")
            ReportDateRange.THIS_MONTH -> Triple(monthStart(0), monthStart(0).lastDayOfMonth(), monthStart(0).toMonthLabel())
            ReportDateRange.LAST_MONTH -> Triple(monthStart(-1), monthStart(-1).lastDayOfMonth(), monthStart(-1).toMonthLabel())
            ReportDateRange.QUARTER -> Triple(monthStart(-2), monthStart(0).lastDayOfMonth(), "Last 3 months")
            ReportDateRange.YEAR -> Triple(LocalDate(now.year, 1, 1), now, "${now.year}")
        }
    }

    LaunchedEffect(selectedRange, selectedCenterId) {
        isLoading = true
        val centerParam = if (selectedCenterId.isNotBlank()) "&centerId=$selectedCenterId" else ""
        report = operationsRepository.getPath("/api/v1/reports/profit-loss?from=$fromDate&to=$toDate$centerParam").getOrNull()
        centerRows = operationsRepository.getPath("/api/v1/reports/centers?from=$fromDate&to=$toDate$centerParam")
            .getOrNull()?.rows("rows").orEmpty()
        isLoading = false
    }

    val totalIncome = (report?.amount("totalIncome") ?: 0.0) + (report?.amount("otherIncome") ?: 0.0)
    val totalExpense = report?.amount("totalExpenses") ?: 0.0
    val netProfit = report?.amount("netProfit") ?: (totalIncome - totalExpense)
    val months = report.rows("months")
    val otherIncomeByCategory = report.rows("otherIncomeByCategory")
    val studentFeePaymentsCount = (report?.get("paymentsCount") as? Number)?.toInt() ?: 0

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
                // Header + KPI Banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Financial Report", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(rangeLabel, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("INCOME", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.78f))
                            Text(shortMoney(totalIncome), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF4ADE80))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("EXPENSE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.78f))
                            Text(shortMoney(totalExpense), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFCA5A5))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("NET", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.78f))
                            Text(shortMoney(netProfit), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF93C5FD))
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // DATE RANGE
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("DATE RANGE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReportDateRange.entries.forEach { range ->
                                    val selected = selectedRange == range
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) TealAccent else GlassPalette.SubtleFill)
                                            .clickable { selectedRange = range }
                                            .padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = range.label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // FILTER
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("FILTER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(GlassPalette.IceBlue)
                                            .clickable { centerMenuExpanded = true }
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Default.LocationOn, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(14.dp))
                                        Text(selectedCenterName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ElectricBlue)
                                    }
                                    DropdownMenu(expanded = centerMenuExpanded, onDismissRequest = { centerMenuExpanded = false }) {
                                        DropdownMenuItem(text = { Text("All centers") }, onClick = {
                                            selectedCenterId = ""
                                            selectedCenterName = "All centers"
                                            centerMenuExpanded = false
                                        })
                                        centers.forEach { c ->
                                            DropdownMenuItem(text = { Text(c.text("name")) }, onClick = {
                                                selectedCenterId = c.text("id")
                                                selectedCenterName = c.text("name")
                                                centerMenuExpanded = false
                                            })
                                        }
                                    }
                                }

                                Box {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(GlassPalette.IceBlue)
                                            .clickable { batchMenuExpanded = true }
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(14.dp))
                                        Text(selectedBatchName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ElectricBlue)
                                    }
                                    DropdownMenu(expanded = batchMenuExpanded, onDismissRequest = { batchMenuExpanded = false }) {
                                        DropdownMenuItem(text = { Text("All batches") }, onClick = {
                                            selectedBatchName = "All batches"
                                            batchMenuExpanded = false
                                        })
                                        batches.forEach { b ->
                                            DropdownMenuItem(text = { Text(b.text("name")) }, onClick = {
                                                selectedBatchName = b.text("name")
                                                batchMenuExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // INCOME VS EXPENSE
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("INCOME VS EXPENSE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(EmeraldIncome))
                                        Text("Income", fontSize = 10.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(CrimsonExpense))
                                        Text("Expense", fontSize = 10.sp, color = GlassPalette.DarkMuted)
                                    }
                                }
                            }

                            if (isLoading) {
                                Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = GlassPalette.ElectricBlue)
                                }
                            } else {
                                val chartRows = if (months.isNotEmpty()) months else listOf(
                                    mapOf("label" to rangeLabel, "totalIncome" to totalIncome, "totalExpenses" to totalExpense)
                                )
                                val maxVal = maxOf(
                                    chartRows.maxOfOrNull { it.amount("totalIncome") + it.amount("otherIncome") } ?: 1.0,
                                    chartRows.maxOfOrNull { it.amount("totalExpenses") } ?: 1.0,
                                    1.0
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(130.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    chartRows.take(6).forEach { m ->
                                        val inc = m.amount("totalIncome") + m.amount("otherIncome")
                                        val exp = m.amount("totalExpenses")
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Bottom,
                                            modifier = Modifier.fillMaxHeight()
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                verticalAlignment = Alignment.Bottom,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(16.dp)
                                                        .fillMaxHeight((inc / maxVal).toFloat().coerceIn(0.05f, 1f))
                                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                        .background(EmeraldIncome)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .width(16.dp)
                                                        .fillMaxHeight((exp / maxVal).toFloat().coerceIn(0.05f, 1f))
                                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                        .background(CrimsonExpense)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(m.text("label").ifBlank { m.text("month") }, fontSize = 10.sp, color = GlassPalette.DarkMuted, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // CENTER PERFORMANCE
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("CENTER PERFORMANCE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("CENTER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, modifier = Modifier.weight(1.8f))
                                Text("INCOME", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, modifier = Modifier.weight(1f))
                                Text("EXPENSE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, modifier = Modifier.weight(1f))
                                Text("NET", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, modifier = Modifier.weight(1f))
                            }
                            HorizontalDivider(color = GlassPalette.Hairline)
                            if (centerRows.isEmpty()) {
                                Text("No center figures for this range.", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            } else {
                                centerRows.forEach { row ->
                                    val cId = row.text("centerId")
                                    val cName = row.text("centerName")
                                    val inc = row.amount("collectedFees")
                                    val exp = 0.0
                                    val net = inc - exp
                                    val isExpanded = expandedCenterId == cId
                                    val centerBatches = batches.filter { it.text("subAcademyId") == cId }

                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { expandedCenterId = if (isExpanded) null else cId }
                                                .padding(vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1.8f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = GlassPalette.DarkMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(cName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Text(shortMoney(inc), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldIncome, modifier = Modifier.weight(1f))
                                            Text(shortMoney(exp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CrimsonExpense, modifier = Modifier.weight(1f))
                                            Text(shortMoney(net), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NetBlue, modifier = Modifier.weight(1f))
                                        }
                                        if (isExpanded && centerBatches.isNotEmpty()) {
                                            centerBatches.forEach { b ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(GlassPalette.CoolWhite)
                                                        .padding(start = 24.dp, top = 6.dp, bottom = 6.dp)
                                                ) {
                                                    Text("• ${b.text("name")}", fontSize = 11.sp, color = GlassPalette.DarkMuted, modifier = Modifier.weight(1.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(shortMoney(b.amount("monthlyFee")), fontSize = 11.sp, color = EmeraldIncome, modifier = Modifier.weight(1f))
                                                    Text("₹0", fontSize = 11.sp, color = CrimsonExpense, modifier = Modifier.weight(1f))
                                                    Text(shortMoney(b.amount("monthlyFee")), fontSize = 11.sp, color = NetBlue, modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = GlassPalette.Hairline.copy(alpha = 0.5f))
                                }
                            }
                            Text("Tap a center to see its batch-level breakdown.", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                    }

                    // INCOME SOURCES
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("INCOME SOURCES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Student fees", fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                Text(
                                    text = "$studentFeePaymentsCount · ${shortMoney(report?.amount("totalIncome") ?: 0.0)}",
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldIncome
                                )
                            }
                            otherIncomeByCategory.forEach { cat ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(cat.text("category"), fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                    Text(
                                        text = "${(cat["entries"] as? Number)?.toInt() ?: 0} · ${shortMoney(cat.amount("amount"))}",
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldIncome
                                    )
                                }
                            }
                        }
                    }

                    // Export CSV / Excel / PDF
                    val fileExporter = com.academymanager.shared.platform.rememberPlatformFileExporter()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val csv = buildString {
                                    appendLine("Period,Income,Expenses,Net Profit")
                                    if (months.isNotEmpty()) {
                                        months.forEach { m ->
                                            val inc = m.amount("totalIncome") + m.amount("otherIncome")
                                            val exp = m.amount("totalExpenses")
                                            appendLine("\"${m.text("label")}\",$inc,$exp,${inc - exp}")
                                        }
                                    } else {
                                        appendLine("\"$rangeLabel\",$totalIncome,$totalExpense,${totalIncome - totalExpense}")
                                    }
                                }
                                fileExporter.exportAndShare("accounts_report.csv", "text/csv", csv) { _, msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("CSV", color = Color.White, fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = {
                                val csv = buildString {
                                    appendLine("Period,Income,Expenses,Net Profit")
                                    if (months.isNotEmpty()) {
                                        months.forEach { m ->
                                            val inc = m.amount("totalIncome") + m.amount("otherIncome")
                                            val exp = m.amount("totalExpenses")
                                            appendLine("\"${m.text("label")}\",$inc,$exp,${inc - exp}")
                                        }
                                    } else {
                                        appendLine("\"$rangeLabel\",$totalIncome,$totalExpense,${totalIncome - totalExpense}")
                                    }
                                }
                                fileExporter.exportAndShare("profit_loss_report.csv", "text/csv", csv) { _, msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldIncome),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("Excel", color = Color.White, fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = {
                                val text = buildString {
                                    appendLine("Accounts Profit & Loss Report ($rangeLabel)")
                                    appendLine("----------------------------------------")
                                    appendLine("Total Income: INR ${totalIncome.toLong()}")
                                    appendLine("Total Expenses: INR ${totalExpense.toLong()}")
                                    appendLine("Net Profit: INR ${(totalIncome - totalExpense).toLong()}")
                                    if (months.isNotEmpty()) {
                                        appendLine()
                                        appendLine("Breakdown:")
                                        months.forEach { m ->
                                            val inc = m.amount("totalIncome") + m.amount("otherIncome")
                                            val exp = m.amount("totalExpenses")
                                            appendLine("- ${m.text("label")}: Income INR ${inc.toLong()} | Expense INR ${exp.toLong()} | Net INR ${(inc - exp).toLong()}")
                                        }
                                    }
                                }
                                fileExporter.exportAndShare("accounts_report.pdf", "application/pdf", text) { _, msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonExpense),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("PDF", color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                    Text(
                        text = "All three respect the filters above.",
                        fontSize = 11.sp,
                        color = GlassPalette.DarkMuted,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}
