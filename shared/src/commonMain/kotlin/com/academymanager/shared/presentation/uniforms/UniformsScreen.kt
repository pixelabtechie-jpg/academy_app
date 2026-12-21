package com.academymanager.shared.presentation.uniforms

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.toFormattedDate
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.shared.platform.rememberPlatformNavigator
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

private val EmeraldSuccess = Color(0xFF10B981)
private val AmberWarn = Color(0xFFD97706)
private val CrimsonError = Color(0xFFDC2626)
private val IndigoTag = Color(0xFF6D28D9)
private val IndigoTint = Color(0xFFEDE9FE)

object UniformConfigStore {
    var defaultFeeAmount: Long = 1000L
    val sizes = listOf("XS", "S", "M", "L", "XL", "XXL")
    val paymentModes = listOf("UPI", "CASH", "CARD", "BANK_TRANSFER")
}

enum class UniformFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    PAID("Paid")
}

data class UniformStudentOption(
    val id: String,
    val name: String,
    val phone: String,
    val subAcademyId: String,
    val branchName: String
)

data class UniformFeeItem(
    val id: String,
    val studentId: String,
    val studentName: String,
    val studentPhone: String,
    val subAcademyId: String,
    val branchName: String,
    val title: String,
    val amount: Double,
    val remainingAmount: Double,
    val dueDate: String,
    val status: String,
    val paymentMode: String,
    val notes: String,
    val size: String,
    val qty: Int,
    val isKitIssued: Boolean
) {
    val isPaid: Boolean get() = status.equals("PAID", ignoreCase = true)
}

class UniformsViewModel(
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _items = MutableStateFlow<List<UniformFeeItem>>(emptyList())
    val items: StateFlow<List<UniformFeeItem>> = _items.asStateFlow()

    private val _students = MutableStateFlow<List<UniformStudentOption>>(emptyList())
    val students: StateFlow<List<UniformStudentOption>> = _students.asStateFlow()

    private val _defaultFee = MutableStateFlow(UniformConfigStore.defaultFeeAmount)
    val defaultFee: StateFlow<Long> = _defaultFee.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var academyId = "default_academy"
    private var defaultSubAcademyId = ""

    init {
        viewModelScope.launch {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            academyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
            load()
        }
    }

    fun refresh() {
        viewModelScope.launch { load() }
    }

    fun clearMessage() {
        _message.value = null
    }

    private suspend fun load() {
        operationsRepository.getAcademySettings(academyId).onSuccess { settings ->
            val saved = (settings["defaultUniformFee"] as? Number)?.toLong()
            if (saved != null && saved > 0L) {
                UniformConfigStore.defaultFeeAmount = saved
                _defaultFee.value = saved
            }
        }

        val locNames = operationsRepository.getCollectionItems(academyId, "locations").getOrNull()
            ?.associate { (it["id"] as? String).orEmpty() to (it["name"] as? String).orEmpty() }
            .orEmpty()
        if (defaultSubAcademyId.isBlank()) {
            defaultSubAcademyId = locNames.keys.firstOrNull { it.isNotBlank() }.orEmpty()
        }

        val studentDocs = operationsRepository.getCollectionItems(academyId, "students").getOrNull().orEmpty()
        val phoneByStudent = mutableMapOf<String, String>()
        _students.value = studentDocs.mapNotNull { doc ->
            val id = (doc["id"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val name = (doc["fullName"] as? String)?.ifBlank { null }
                ?: (doc["name"] as? String).orEmpty().ifBlank { "Student" }
            val phone = (doc["phone"] as? String).orEmpty()
            val subId = (doc["subAcademyId"] as? String).orEmpty().ifBlank { defaultSubAcademyId }
            phoneByStudent[id] = phone
            UniformStudentOption(
                id = id,
                name = name,
                phone = phone,
                subAcademyId = subId,
                branchName = locNames[subId].orEmpty()
            )
        }.sortedBy { it.name.lowercase() }

        operationsRepository.getPath("/api/v1/fees?size=200&sortBy=createdAt&sortDir=desc")
            .onSuccess { page ->
                @Suppress("UNCHECKED_CAST")
                val content = (page["content"] as? List<Map<String, Any?>>).orEmpty()
                _items.value = content
                    .filter { ((it["feeType"] as? String) ?: "").equals("UNIFORM", ignoreCase = true) }
                    .mapNotNull { doc -> doc.toUniformFeeItem(phoneByStudent) }
            }
            .onFailure { e ->
                _message.value = e.message ?: "Failed to load uniform fees"
            }
    }

    private fun Map<String, Any?>.toUniformFeeItem(phoneByStudent: Map<String, String>): UniformFeeItem? {
        val id = (this["id"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        val studentId = (this["studentId"] as? String).orEmpty()
        val amount = (this["amount"] as? Number)?.toDouble() ?: 0.0
        val remaining = (this["remainingAmount"] as? Number)?.toDouble() ?: amount
        val rawStatus = (this["paymentStatus"] as? String)?.ifBlank { null }
            ?: (this["status"] as? String).orEmpty().ifBlank { "PENDING" }
        val normalizedStatus = if (rawStatus.equals("PAID", ignoreCase = true)) "PAID" else "PENDING"
        val notes = (this["notes"] as? String).orEmpty()
        val size = Regex("Size:\\s*([^|\\n]+)", RegexOption.IGNORE_CASE)
            .find(notes)?.groupValues?.getOrNull(1)?.trim().orEmpty().ifBlank { "M" }
        val qty = Regex("Qty:\\s*(\\d+)", RegexOption.IGNORE_CASE)
            .find(notes)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
        val issued = notes.contains("Issued", ignoreCase = true) && !notes.contains("Pending issue", ignoreCase = true)

        return UniformFeeItem(
            id = id,
            studentId = studentId,
            studentName = (this["studentName"] as? String).orEmpty().ifBlank { "Student" },
            studentPhone = phoneByStudent[studentId].orEmpty(),
            subAcademyId = (this["subAcademyId"] as? String).orEmpty(),
            branchName = (this["branchName"] as? String).orEmpty(),
            title = (this["title"] as? String).orEmpty().ifBlank { "Academy Uniform" },
            amount = amount,
            remainingAmount = if (normalizedStatus == "PAID") 0.0 else remaining,
            dueDate = (this["dueDate"] as? String).orEmpty(),
            status = normalizedStatus,
            paymentMode = (this["paymentMode"] as? String).orEmpty(),
            notes = notes,
            size = size,
            qty = qty,
            isKitIssued = issued
        )
    }

    fun issueNewUniform(
        student: UniformStudentOption,
        title: String,
        size: String,
        qty: Int,
        amount: Double,
        collectNow: Boolean,
        paymentMode: String,
        kitIssued: Boolean,
        onSuccess: () -> Unit
    ) {
        val subId = student.subAcademyId.ifBlank { defaultSubAcademyId }
        if (subId.isBlank()) {
            _message.value = "Student branch is required to assign uniform fee"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val todayIso = currentTimeMillis().toFormattedDate("yyyy-MM-dd")
            val issueTag = if (kitIssued) "Issued" else "Pending issue"
            val notes = "Size: $size | Qty: $qty | $issueTag"
            val body = buildMap<String, Any> {
                put("subAcademyId", subId)
                put("studentId", student.id)
                put("title", title.trim().ifBlank { "Academy Uniform" })
                put("amount", amount)
                put("dueDate", todayIso)
                put("feeType", "UNIFORM")
                put("billingFrequency", "ONE_TIME")
                put("notes", notes)
                put("markPaidNow", collectNow)
                if (collectNow) put("paymentMode", paymentMode)
            }
            operationsRepository.postPath("/api/v1/fees", body)
                .onSuccess {
                    load()
                    _isBusy.value = false
                    _message.value = if (collectNow) {
                        "Uniform fee collected for ${student.name}"
                    } else {
                        "Uniform fee assigned to ${student.name}"
                    }
                    onSuccess()
                }
                .onFailure { e ->
                    _isBusy.value = false
                    _message.value = e.message ?: "Failed to assign uniform fee"
                }
        }
    }

    fun collectPayment(
        item: UniformFeeItem,
        paymentMethod: String,
        markKitIssued: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val payAmount = if (item.remainingAmount > 0.0) item.remainingAmount else item.amount
            operationsRepository.postPath(
                "/api/v1/fees/${item.id}/payments",
                mapOf(
                    "amountPaid" to payAmount,
                    "paymentMethod" to paymentMethod,
                    "notes" to "Uniform fee payment"
                )
            ).onSuccess {
                if (markKitIssued && !item.isKitIssued) {
                    updateIssuedNote(item, true)
                }
                load()
                _isBusy.value = false
                _message.value = "Uniform payment recorded for ${item.studentName}"
                onSuccess()
            }.onFailure { e ->
                _isBusy.value = false
                _message.value = e.message ?: "Failed to record payment"
            }
        }
    }

    fun toggleKitIssued(item: UniformFeeItem) {
        viewModelScope.launch {
            _isBusy.value = true
            updateIssuedNote(item, !item.isKitIssued)
                .onSuccess {
                    _items.update { list ->
                        list.map {
                            if (it.id == item.id) it.copy(isKitIssued = !item.isKitIssued) else it
                        }
                    }
                    _isBusy.value = false
                }
                .onFailure { e ->
                    _isBusy.value = false
                    _message.value = e.message ?: "Failed to update kit status"
                }
        }
    }

    private suspend fun updateIssuedNote(item: UniformFeeItem, issued: Boolean): Result<Map<String, Any?>> {
        val statusText = if (issued) "Issued" else "Pending issue"
        val updatedNotes = "Size: ${item.size} | Qty: ${item.qty} | $statusText"
        val due = item.dueDate.ifBlank { currentTimeMillis().toFormattedDate("yyyy-MM-dd") }
        return operationsRepository.putPath(
            "/api/v1/fees/${item.id}",
            mapOf(
                "title" to item.title,
                "amount" to item.amount,
                "dueDate" to due,
                "notes" to updatedNotes
            )
        )
    }

    fun deleteUniformFee(item: UniformFeeItem) {
        viewModelScope.launch {
            _isBusy.value = true
            operationsRepository.deletePath("/api/v1/fees/${item.id}")
                .onSuccess {
                    _items.update { list -> list.filterNot { it.id == item.id } }
                    _isBusy.value = false
                    _message.value = "Uniform fee deleted"
                }
                .onFailure { e ->
                    _isBusy.value = false
                    _message.value = e.message ?: "Failed to delete uniform fee"
                }
        }
    }

    fun saveDefaultFee(amount: Long) {
        if (amount <= 0L) return
        UniformConfigStore.defaultFeeAmount = amount
        _defaultFee.value = amount
        viewModelScope.launch {
            val current = operationsRepository.getAcademySettings(academyId).getOrNull().orEmpty()
                .filterValues { it != null }
                .mapValues { it.value!! }
            operationsRepository.saveAcademySettings(academyId, current + ("defaultUniformFee" to amount))
            _message.value = "Default uniform fee set to ₹$amount"
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UniformsScreen(
    onBack: () -> Unit,
    viewModel: UniformsViewModel = koinViewModel()
) {
    val items by viewModel.items.collectAsState()
    val students by viewModel.students.collectAsState()
    val defaultFee by viewModel.defaultFee.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()
    val message by viewModel.message.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(UniformFilter.ALL) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    var showIssueDialog by remember { mutableStateOf(false) }
    var showConfigDialog by remember { mutableStateOf(false) }
    var feeToCollect by remember { mutableStateOf<UniformFeeItem?>(null) }
    var feeToDelete by remember { mutableStateOf<UniformFeeItem?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val platformNavigator = rememberPlatformNavigator()

    LaunchedEffect(Unit) { viewModel.refresh() }
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val filtered = remember(items, searchQuery, activeFilter) {
        items.filter { item ->
            val matchesFilter = when (activeFilter) {
                UniformFilter.ALL -> true
                UniformFilter.PENDING -> !item.isPaid
                UniformFilter.PAID -> item.isPaid
            }
            val matchesQuery = searchQuery.isBlank() ||
                item.studentName.contains(searchQuery, ignoreCase = true) ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.size.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    val totalCollected = remember(items) { items.filter { it.isPaid }.sumOf { it.amount }.toLong() }
    val totalPending = remember(items) { items.filter { !it.isPaid }.sumOf { it.remainingAmount }.toLong() }
    val issuedCount = remember(items) { items.count { it.isKitIssued } }

    if (showConfigDialog) {
        var amountInput by remember(defaultFee) { mutableStateOf(defaultFee.toString()) }
        AlertDialog(
            onDismissRequest = { showConfigDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Default Uniform Fee", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Automatically pre-filled when registering a new student or issuing a new uniform.",
                        fontSize = 12.sp,
                        color = GlassPalette.DarkMuted
                    )
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Amount (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountInput.toLongOrNull() ?: 0L
                        if (amt > 0L) viewModel.saveDefaultFee(amt)
                        showConfigDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfigDialog = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    feeToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { feeToDelete = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Delete Uniform Fee", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text("Remove ${target.title} (₹${target.amount.toLong()}) for ${target.studentName}?", color = GlassPalette.DarkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUniformFee(target)
                        feeToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { feeToDelete = null }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    feeToCollect?.let { target ->
        var selectedMode by remember { mutableStateOf("UPI") }
        var markIssued by remember { mutableStateOf(true) }
        Dialog(onDismissRequest = { if (!isBusy) feeToCollect = null }) {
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Collect Uniform Fee", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GlassPalette.ObsidianBlack)
                            Text("${target.studentName} · Size ${target.size}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                        }
                        IconButton(onClick = { if (!isBusy) feeToCollect = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.IceBlue)
                            .padding(14.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Amount Payable", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                            Text(
                                "₹${(if (target.remainingAmount > 0.0) target.remainingAmount else target.amount).toLong()}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlassPalette.ElectricBlue
                            )
                        }
                    }

                    Text("PAYMENT MODE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        UniformConfigStore.paymentModes.forEach { mode ->
                            val selected = selectedMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                    .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(10.dp))
                                    .clickable { selectedMode = mode }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = mode.replace("_", " "),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mark uniform kit as Issued", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                        Switch(
                            checked = markIssued,
                            onCheckedChange = { markIssued = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSuccess)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { feeToCollect = null },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = GlassPalette.DarkMuted, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                viewModel.collectPayment(target, selectedMode, markIssued) {
                                    feeToCollect = null
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Text("Confirm Paid", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showIssueDialog) {
        IssueNewUniformDialog(
            students = students,
            defaultFee = defaultFee,
            isBusy = isBusy,
            onDismiss = { if (!isBusy) showIssueDialog = false },
            onSubmit = { student, title, size, qty, amount, collectNow, mode, issued ->
                viewModel.issueNewUniform(
                    student = student,
                    title = title,
                    size = size,
                    qty = qty,
                    amount = amount,
                    collectNow = collectNow,
                    paymentMode = mode,
                    kitIssued = issued,
                    onSuccess = { showIssueDialog = false }
                )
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
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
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
                                text = "Uniforms",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("${filtered.size}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .clickable { showConfigDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Settings, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("₹$defaultFee", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(EmeraldSuccess)
                                    .clickable { showIssueDialog = true }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("NEW", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // KPI Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UniformKpiPill("Collected", "₹$totalCollected", EmeraldSuccess, Modifier.weight(1f))
                    UniformKpiPill("Pending", "₹$totalPending", AmberWarn, Modifier.weight(1f))
                    UniformKpiPill("Kits Issued", "$issuedCount / ${items.size}", GlassPalette.ElectricBlue, Modifier.weight(1f))
                }

                // Search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search student, kit, or size...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )

                // Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UniformFilter.entries.forEach { filter ->
                        val selected = activeFilter == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.85f))
                                .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                                .clickable { activeFilter = filter }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = filter.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else GlassPalette.DarkMuted
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    EmptyState(
                        icon = "👕",
                        title = "No Uniform Fees",
                        subtitle = "New student registrations automatically receive a uniform fee, or tap + NEW to issue a uniform to any existing student.",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            UniformFeeCard(
                                item = item,
                                isExpanded = expandedId == item.id,
                                onToggleExpand = { expandedId = if (expandedId == item.id) null else item.id },
                                onCollect = { feeToCollect = item },
                                onToggleIssued = { viewModel.toggleKitIssued(item) },
                                onWhatsApp = {
                                    val clean = item.studentPhone.filter { it.isDigit() }
                                    if (clean.isNotBlank()) {
                                        val msg = "Hello, gentle reminder for ${item.studentName}'s ${item.title} (Size ${item.size}) fee of ₹${item.remainingAmount.toLong().coerceAtLeast(item.amount.toLong())}."
                                            .replace("%", "%25").replace(" ", "%20")
                                        platformNavigator.openUrl("https://wa.me/$clean?text=$msg")
                                    }
                                },
                                onDelete = { feeToDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UniformKpiPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, cornerRadius = 16.dp, alpha = 0.88f) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.DarkMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UniformFeeCard(
    item: UniformFeeItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onCollect: () -> Unit,
    onToggleIssued: () -> Unit,
    onWhatsApp: () -> Unit,
    onDelete: () -> Unit
) {
    val accentColor = if (item.isPaid) EmeraldSuccess else AmberWarn
    val badgeBg = if (item.isPaid) EmeraldSuccess.copy(alpha = 0.14f) else AmberWarn.copy(alpha = 0.14f)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        cornerRadius = 18.dp,
        alpha = 0.92f
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.ElectricBlue.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.studentName.take(1).uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = GlassPalette.ElectricBlue
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.studentName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = GlassPalette.ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(IndigoTint)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text("${item.title} · ${item.size} ×${item.qty}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = IndigoTag)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (item.isKitIssued) EmeraldSuccess.copy(alpha = 0.14f) else GlassPalette.SubtleFill)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (item.isKitIssued) "Kit Issued" else "Pending Issue",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (item.isKitIssued) EmeraldSuccess else GlassPalette.DarkMuted
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("₹${item.amount.toLong()}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeBg)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(if (item.isPaid) "Paid" else "Pending", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (item.branchName.isNotBlank()) "Branch: ${item.branchName}" else "Due: ${item.dueDate}",
                            fontSize = 12.sp,
                            color = GlassPalette.DarkMuted
                        )
                        Text("Due: ${item.dueDate}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (!item.isPaid) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldSuccess)
                                    .clickable(onClick = onCollect)
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Collect Fee", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassPalette.IceBlue)
                                .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable(onClick = onToggleIssued)
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (item.isKitIssued) "Mark Pending Issue" else "Mark Kit Issued",
                                color = GlassPalette.ElectricBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!item.isPaid && item.studentPhone.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onWhatsApp)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Phone, null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Remind on WhatsApp", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onDelete)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Delete, null, tint = CrimsonError, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete", color = CrimsonError, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IssueNewUniformDialog(
    students: List<UniformStudentOption>,
    defaultFee: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        student: UniformStudentOption,
        title: String,
        size: String,
        qty: Int,
        amount: Double,
        collectNow: Boolean,
        mode: String,
        issued: Boolean
    ) -> Unit
) {
    var studentQuery by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<UniformStudentOption?>(null) }
    var kitTitle by remember { mutableStateOf("Academy Uniform") }
    var selectedSize by remember { mutableStateOf("M") }
    var qty by remember { mutableStateOf(1) }
    var amountInput by remember(defaultFee) { mutableStateOf(defaultFee.toString()) }
    var collectNow by remember { mutableStateOf(true) }
    var selectedMode by remember { mutableStateOf("UPI") }
    var kitIssued by remember { mutableStateOf(true) }

    val matchingStudents = remember(students, studentQuery) {
        if (studentQuery.isBlank()) students
        else students.filter {
            it.name.contains(studentQuery, ignoreCase = true) ||
                it.phone.contains(studentQuery, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = GlassPalette.PureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Issue New Uniform", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GlassPalette.ObsidianBlack)
                        Text("Assign & collect uniform fee for any student", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                    }
                }

                if (selectedStudent == null) {
                    OutlinedTextField(
                        value = studentQuery,
                        onValueChange = { studentQuery = it },
                        placeholder = { Text("Search student by name or phone...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                        singleLine = true,
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(matchingStudents, key = { it.id }) { st ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.SubtleFill)
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(12.dp))
                                    .clickable { selectedStudent = st }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                    if (st.phone.isNotBlank() || st.branchName.isNotBlank()) {
                                        Text(
                                            listOf(st.phone, st.branchName).filter { it.isNotBlank() }.joinToString(" · "),
                                            fontSize = 11.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                }
                                Text("Select", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPalette.IceBlue)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(selectedStudent!!.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                            Text(selectedStudent!!.branchName.ifBlank { selectedStudent!!.phone }, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                        TextButton(onClick = { selectedStudent = null }) {
                            Text("Change", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                        }
                    }

                    OutlinedTextField(
                        value = kitTitle,
                        onValueChange = { kitTitle = it },
                        label = { Text("Uniform / Kit Name") },
                        singleLine = true,
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("SIZE & QUANTITY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        UniformConfigStore.sizes.forEach { sz ->
                            val selected = selectedSize == sz
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                    .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(8.dp))
                                    .clickable { selectedSize = sz }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(sz, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (qty > 1) {
                                        qty -= 1
                                        amountInput = (defaultFee * qty).toString()
                                    }
                                },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(34.dp)
                            ) { Text("-") }
                            Text("Qty: $qty", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                            OutlinedButton(
                                onClick = {
                                    qty += 1
                                    amountInput = (defaultFee * qty).toString()
                                },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(34.dp)
                            ) { Text("+") }
                        }

                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Amount (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Collect payment now", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                        Switch(
                            checked = collectNow,
                            onCheckedChange = { collectNow = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSuccess)
                        )
                    }

                    if (collectNow) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            UniformConfigStore.paymentModes.forEach { mode ->
                                val selected = selectedMode == mode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(8.dp))
                                        .clickable { selectedMode = mode }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(mode.replace("_", " "), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mark uniform kit as Issued", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                        Switch(
                            checked = kitIssued,
                            onCheckedChange = { kitIssued = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = GlassPalette.ElectricBlue)
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, enabled = !isBusy, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = GlassPalette.DarkMuted, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val st = selectedStudent ?: return@Button
                            val amt = amountInput.toDoubleOrNull() ?: 0.0
                            if (amt > 0.0) {
                                onSubmit(st, kitTitle, selectedSize, qty, amt, collectNow, selectedMode, kitIssued)
                            }
                        },
                        enabled = !isBusy && selectedStudent != null && (amountInput.toDoubleOrNull() ?: 0.0) > 0.0,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Text(if (collectNow) "Collect & Issue" else "Assign Fee", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
