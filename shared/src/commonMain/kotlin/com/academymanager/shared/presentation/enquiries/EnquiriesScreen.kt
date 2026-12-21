package com.academymanager.shared.presentation.enquiries

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.toFormattedDate
import kotlinx.datetime.Instant
import com.academymanager.domain.repository.OperationsRepository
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)

enum class EnquiryStatus(val label: String) {
    NEW("New"),
    CONTACTED("Contacted"),
    ENROLLED("Enrolled"),
    LOST("Lost")
}

data class EnquiryItem(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val sport: String = "Cricket",
    val batchName: String = "",
    val dateLabel: String = "",
    val monthGroup: String = "",
    val status: EnquiryStatus = EnquiryStatus.NEW,
    val followUpNotes: List<String> = emptyList()
)

class EnquiriesListViewModel constructor(
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _enquiries = MutableStateFlow<List<EnquiryItem>>(emptyList())
    val enquiries: StateFlow<List<EnquiryItem>> = _enquiries.asStateFlow()

    private val _batches = MutableStateFlow<List<Map<String, Any?>>>(emptyList())
    val batches: StateFlow<List<Map<String, Any?>>> = _batches.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var academyId = "default_academy"

    /** Server copies, so a PUT can send the full record (PUT requires fullName and phone). */
    private val records = mutableMapOf<String, Map<String, Any?>>()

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
        operationsRepository.getCollectionItems(academyId, "enquiries")
            .onSuccess { docs ->
                records.clear()
                _enquiries.value = docs.mapNotNull { doc ->
                    val id = (doc["id"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    records[id] = doc
                    doc.toEnquiryItem(id)
                }
            }
            .onFailure { e -> _message.value = e.message ?: "Failed to load enquiries" }

        val locNames = operationsRepository.getCollectionItems(academyId, "locations").getOrNull()
            ?.associate { (it["id"] as? String).orEmpty() to (it["name"] as? String).orEmpty() }
            .orEmpty()
        val coachNames = operationsRepository.getCollectionItems(academyId, "coaches").getOrNull()
            ?.associate {
                val id = (it["id"] as? String).orEmpty()
                val name = (it["name"] as? String)?.ifBlank { null }
                    ?: (it["fullName"] as? String)?.ifBlank { null }
                    ?: (it["email"] as? String).orEmpty()
                id to name
            }
            .orEmpty()

        operationsRepository.getCollectionItems(academyId, "batches")
            .onSuccess { docs ->
                _batches.value = docs.map { doc ->
                    val subId = (doc["subAcademyId"] as? String).orEmpty()
                    val coachId = (doc["coachId"] as? String).orEmpty()
                    val centerName = (doc["subAcademyName"] as? String)?.ifBlank { null }
                        ?: locNames[subId].orEmpty()
                    val coachName = (doc["coachName"] as? String)?.ifBlank { null }
                        ?: coachNames[coachId].orEmpty()
                    doc + mapOf(
                        "resolvedCenterName" to centerName,
                        "resolvedCoachName" to coachName
                    )
                }
            }
    }

    private fun Map<String, Any?>.toEnquiryItem(id: String): EnquiryItem {
        val millis = parseIsoMillis(this["createdAt"] as? String) ?: currentTimeMillis()
        val notes = (this["notes"] as? String).orEmpty()
        val noteLines = notes.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val batchName = noteLines.firstOrNull { it.startsWith("Batch: ") }?.removePrefix("Batch: ").orEmpty()
        val st = this["status"] as? String ?: "NEW"
        return EnquiryItem(
            id = id,
            name = (this["fullName"] as? String).orEmpty().ifBlank { "Enquiry" },
            phone = (this["phone"] as? String).orEmpty(),
            email = (this["email"] as? String).orEmpty(),
            sport = (this["sport"] as? String).orEmpty().ifBlank { "Cricket" },
            batchName = batchName,
            dateLabel = millis.toFormattedDate("MMM dd, yyyy"),
            monthGroup = millis.toFormattedDate("MMMM yyyy"),
            status = EnquiryStatus.entries.firstOrNull { it.name.equals(st, true) } ?: EnquiryStatus.NEW,
            followUpNotes = noteLines.filterNot { it.startsWith("Batch: ") || it.startsWith("Enquiry date: ") }
        )
    }

    private fun parseIsoMillis(raw: String?): Long? =
        raw?.let { runCatching { Instant.parse(it).toEpochMilliseconds() }.getOrNull() }

    /** Full EnquiryRequest built from the server copy with [changes] applied. */
    private fun fullPayload(id: String, changes: Map<String, Any>): Map<String, Any>? {
        val doc = records[id] ?: return null
        return buildMap {
            listOf("subAcademyId", "fullName", "phone", "email", "sport", "status", "source", "notes").forEach { key ->
                (doc[key] as? String)?.takeIf { it.isNotBlank() }?.let { put(key, it) }
            }
            putAll(changes)
        }
    }

    private fun save(id: String, changes: Map<String, Any>, rollback: List<EnquiryItem>, failText: String) {
        val payload = fullPayload(id, changes) ?: return
        viewModelScope.launch {
            operationsRepository.updateCollectionItem(academyId, "enquiries", id, payload)
                .onSuccess { records[id] = records[id].orEmpty() + changes }
                .onFailure { e ->
                    _enquiries.value = rollback
                    _message.value = e.message ?: failText
                }
        }
    }

    fun addFollowUpNote(enquiryId: String, note: String) {
        if (note.isBlank()) return
        val before = _enquiries.value
        _enquiries.update { list ->
            list.map {
                if (it.id == enquiryId) it.copy(followUpNotes = it.followUpNotes + note.trim()) else it
            }
        }
        val existingNotes = (records[enquiryId]?.get("notes") as? String).orEmpty()
        val notes = listOf(existingNotes, note.trim()).filter { it.isNotBlank() }.joinToString("\n")
        save(enquiryId, mapOf("notes" to notes), before, "Failed to save note")
    }

    fun updateStatus(enquiryId: String, status: EnquiryStatus) {
        val before = _enquiries.value
        if (before.firstOrNull { it.id == enquiryId }?.status == EnquiryStatus.ENROLLED) return
        _enquiries.update { list ->
            list.map { if (it.id == enquiryId) it.copy(status = status) else it }
        }
        save(enquiryId, mapOf("status" to status.name), before, "Failed to update status")
    }

    fun enrollEnquiryInBatch(
        enquiry: EnquiryItem,
        batchId: String,
        batchName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val convertRes = if ((records[enquiry.id]?.get("convertedStudentId") as? String).isNullOrBlank()) {
                operationsRepository.postPath("/api/v1/enquiries/${enquiry.id}/convert", emptyMap())
            } else {
                Result.success(records[enquiry.id].orEmpty())
            }
            convertRes.onSuccess { resp ->
                val studentId = (resp["convertedStudentId"] as? String)
                    ?: (records[enquiry.id]?.get("convertedStudentId") as? String)
                if (!studentId.isNullOrBlank()) {
                    operationsRepository.postPath(
                        "/api/v1/batches/$batchId/students",
                        mapOf("studentIds" to listOf(studentId))
                    ).onFailure { e ->
                        _isBusy.value = false
                        _message.value = e.message ?: "Converted student but failed to assign batch"
                        return@launch
                    }
                }
                val existingLines = (records[enquiry.id]?.get("notes") as? String).orEmpty()
                    .lines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && !it.startsWith("Batch: ") }
                val updatedNotes = (listOf("Batch: $batchName") + existingLines).joinToString("\n")
                val changes = mapOf("status" to EnquiryStatus.ENROLLED.name, "notes" to updatedNotes)
                val payload = fullPayload(enquiry.id, changes)
                if (payload != null) {
                    operationsRepository.updateCollectionItem(academyId, "enquiries", enquiry.id, payload)
                }
                records[enquiry.id] = records[enquiry.id].orEmpty() + changes +
                    listOfNotNull(studentId?.let { "convertedStudentId" to it }).toMap()
                _enquiries.update { list ->
                    list.map {
                        if (it.id == enquiry.id) it.copy(status = EnquiryStatus.ENROLLED, batchName = batchName)
                        else it
                    }
                }
                _isBusy.value = false
                onSuccess()
            }.onFailure { e ->
                _isBusy.value = false
                _message.value = e.message ?: "Failed to enroll enquiry"
            }
        }
    }

    fun sendWhatsAppAll(
        targets: List<EnquiryItem>,
        messageText: String,
        onFinished: (sentCount: Int, fallbackPhone: String?) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val convertedStudentIds = targets.mapNotNull { item ->
                (records[item.id]?.get("convertedStudentId") as? String)?.takeIf { it.isNotBlank() }
            }.distinct()
            if (convertedStudentIds.isNotEmpty()) {
                operationsRepository.postPath(
                    "/api/v1/whatsapp/messages/bulk",
                    mapOf(
                        "studentIds" to convertedStudentIds,
                        "messageType" to "CUSTOM",
                        "customMessage" to messageText.trim()
                    )
                )
            }
            _isBusy.value = false
            val uniquePhones = targets.mapNotNull { it.phone.trim().takeIf { p -> p.isNotBlank() } }.distinct()
            onFinished(convertedStudentIds.size, uniquePhones.firstOrNull())
        }
    }

    fun deleteEnquiry(enquiryId: String) {
        val before = _enquiries.value
        _enquiries.update { list -> list.filterNot { it.id == enquiryId } }
        viewModelScope.launch {
            operationsRepository.deleteCollectionItem(academyId, "enquiries", enquiryId)
                .onSuccess { records.remove(enquiryId) }
                .onFailure { e ->
                    _enquiries.value = before
                    _message.value = e.message ?: "Failed to delete enquiry"
                }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnquiriesScreen(
    onBack: () -> Unit,
    onAddEnquiry: () -> Unit,
    viewModel: EnquiriesListViewModel = koinViewModel()
) {
    val enquiries by viewModel.enquiries.collectAsState()
    val batches by viewModel.batches.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()
    val message by viewModel.message.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var enquiryToDelete by remember { mutableStateOf<EnquiryItem?>(null) }
    var showWaAllDialog by remember { mutableStateOf(false) }
    var waAllMessage by remember { mutableStateOf("") }
    var enquiryToEnroll by remember { mutableStateOf<EnquiryItem?>(null) }
    var enrolledSuccess by remember { mutableStateOf<Pair<String, String>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val platformNavigator = rememberPlatformNavigator()

    LaunchedEffect(Unit) { viewModel.refresh() }
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val filtered = remember(enquiries, searchQuery) {
        if (searchQuery.isBlank()) enquiries
        else enquiries.filter { item ->
            item.name.contains(searchQuery, ignoreCase = true) ||
                item.phone.contains(searchQuery, ignoreCase = true) ||
                item.followUpNotes.any { it.contains(searchQuery, ignoreCase = true) }
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { it.monthGroup.ifBlank { "Recent" } }
    }

    enquiryToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { enquiryToDelete = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Delete Enquiry", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text("Delete enquiry from ${target.name}?", color = GlassPalette.DarkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteEnquiry(target.id)
                        enquiryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { enquiryToDelete = null }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    if (showWaAllDialog) {
        val uniquePhones = remember(filtered) {
            filtered.mapNotNull { it.phone.trim().takeIf { p -> p.isNotBlank() } }.distinct()
        }
        Dialog(onDismissRequest = { if (!isBusy) showWaAllDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GlassPalette.PureWhite,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldSuccess.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Phone, null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text(
                                    text = "WhatsApp All Enquiries",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp,
                                    color = GlassPalette.ObsidianBlack
                                )
                                Text(
                                    text = "Sends the approved template to every eligible enquiry.",
                                    fontSize = 12.sp,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                        }
                        IconButton(
                            onClick = { if (!isBusy) showWaAllDialog = false },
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total enquiries", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                            Text("${filtered.size}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Unique phones", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                            Text("${uniquePhones.size}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        }
                        HorizontalDivider(color = GlassPalette.Hairline)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Will receive", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text("${uniquePhones.size}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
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
                        value = waAllMessage,
                        onValueChange = { if (it.length <= 900) waAllMessage = it },
                        placeholder = {
                            Text("e.g. Please bring a pen or pencil to class tomorrow at 4 PM.", fontSize = 13.sp)
                        },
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
                        text = "${waAllMessage.length} / 900",
                        fontSize = 11.sp,
                        color = GlassPalette.DarkMuted,
                        modifier = Modifier.align(Alignment.End)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showWaAllDialog = false },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Text("Cancel", color = GlassPalette.DarkMuted, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val textToSend = waAllMessage.trim()
                                viewModel.sendWhatsAppAll(filtered, textToSend) { sentCount, fallbackPhone ->
                                    showWaAllDialog = false
                                    waAllMessage = ""
                                    if (sentCount > 0) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Queued WhatsApp update for $sentCount enrolled enquiries.")
                                        }
                                    } else if (fallbackPhone != null && uniquePhones.size == 1) {
                                        val firstName = filtered.firstOrNull { it.phone.trim() == fallbackPhone }?.name ?: "there"
                                        val clean = fallbackPhone.filter { it.isDigit() }
                                        val body = "Hello $firstName, this is an important update from your academy: $textToSend"
                                            .replace("%", "%25")
                                            .replace(" ", "%20")
                                            .replace("\n", "%0A")
                                        platformNavigator.openUrl("https://wa.me/$clean?text=$body")
                                    } else {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("WhatsApp broadcast prepared for ${uniquePhones.size} enquiries.")
                                        }
                                    }
                                }
                            },
                            enabled = !isBusy && waAllMessage.isNotBlank() && uniquePhones.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSuccess,
                                disabledContainerColor = EmeraldSuccess.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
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

    enquiryToEnroll?.let { target ->
        Dialog(onDismissRequest = { if (!isBusy) enquiryToEnroll = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GlassPalette.PureWhite,
                tonalElevation = 0.dp,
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
                                text = "Pick a batch to enroll",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = GlassPalette.ObsidianBlack
                            )
                            Text(
                                text = "${target.name} · ${target.batchName.ifBlank { "no batch assigned yet" }}",
                                fontSize = 12.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                        IconButton(
                            onClick = { if (!isBusy) enquiryToEnroll = null },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                        }
                    }

                    if (batches.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.SubtleFill)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No batches available in this academy yet.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(batches, key = { (it["id"] as? String).orEmpty() }) { batch ->
                                val batchId = (batch["id"] as? String).orEmpty()
                                val batchName = (batch["name"] as? String).orEmpty().ifBlank { "Batch" }
                                val sport = (batch["sport"] as? String).orEmpty().ifBlank { target.sport }
                                val centerName = (batch["resolvedCenterName"] as? String).orEmpty()
                                val coachName = (batch["resolvedCoachName"] as? String).orEmpty()
                                val fee = (batch["monthlyFee"] as? Number)?.toLong() ?: 0L
                                val subtitleParts = listOf(coachName, sport, centerName).filter { it.isNotBlank() }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.SubtleFill)
                                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !isBusy && batchId.isNotBlank()) {
                                            viewModel.enrollEnquiryInBatch(target, batchId, batchName) {
                                                enquiryToEnroll = null
                                                enrolledSuccess = target.name to batchName
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = batchName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = GlassPalette.ObsidianBlack,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (subtitleParts.isNotEmpty()) {
                                            Text(
                                                text = subtitleParts.joinToString(" · "),
                                                fontSize = 12.sp,
                                                color = GlassPalette.DarkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (fee > 0L) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(GlassPalette.IceBlue)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "₹$fee/mo",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GlassPalette.ElectricBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isBusy) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = GlassPalette.ElectricBlue,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enrolling student...", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                        }
                    }
                }
            }
        }
    }

    enrolledSuccess?.let { (studentName, batchName) ->
        Dialog(onDismissRequest = { enrolledSuccess = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GlassPalette.PureWhite,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(EmeraldSuccess.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccess),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(17.dp))
                        }
                    }
                    Text(
                        text = "Success",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = GlassPalette.ObsidianBlack
                    )
                    Text(
                        text = "$studentName has been enrolled in $batchName.",
                        fontSize = 14.sp,
                        color = GlassPalette.DarkMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { enrolledSuccess = null },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("OK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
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
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                                text = "Enquiries",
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

                        Spacer(modifier = Modifier.width(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(EmeraldSuccess)
                                    .clickable { showWaAllDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Phone, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WA ALL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                    .clickable(onClick = onAddEnquiry)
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

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name, phone, or notes...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )

                if (filtered.isEmpty()) {
                    EmptyState(
                        icon = "💬",
                        title = "No Enquiries Yet",
                        subtitle = "Tap + NEW above to record a prospective student enquiry.",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        grouped.forEach { (monthLabel, itemsInMonth) ->
                            item(key = "header_$monthLabel") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.DateRange, null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(monthLabel, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(GlassPalette.Hairline)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("${itemsInMonth.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    }
                                }
                            }

                            items(itemsInMonth, key = { it.id }) { item ->
                                val isExpanded = expandedId == item.id
                                EnquiryGlassCard(
                                    item = item,
                                    isExpanded = isExpanded,
                                    onToggleExpand = { expandedId = if (isExpanded) null else item.id },
                                    onCall = {
                                        if (item.phone.isNotBlank()) {
                                            platformNavigator.openDialer(item.phone)
                                        }
                                    },
                                    onWhatsApp = {
                                        if (item.phone.isNotBlank()) {
                                            val clean = item.phone.filter { it.isDigit() }
                                            platformNavigator.openUrl("https://wa.me/$clean")
                                        }
                                    },
                                    onAddNote = { note -> viewModel.addFollowUpNote(item.id, note) },
                                    onUpdateStatus = { st ->
                                        if (item.status != EnquiryStatus.ENROLLED) {
                                            if (st == EnquiryStatus.ENROLLED) {
                                                enquiryToEnroll = item
                                            } else {
                                                viewModel.updateStatus(item.id, st)
                                            }
                                        }
                                    },
                                    onDelete = { enquiryToDelete = item }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EnquiryGlassCard(
    item: EnquiryItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onAddNote: (String) -> Unit,
    onUpdateStatus: (EnquiryStatus) -> Unit,
    onDelete: () -> Unit
) {
    var followUpInput by remember(item.id) { mutableStateOf("") }
    val statusColors = when (item.status) {
        EnquiryStatus.NEW -> GlassPalette.ElectricBlue to GlassPalette.IceBlue
        EnquiryStatus.CONTACTED -> Color(0xFFD97706) to GlassPalette.WarningTint
        EnquiryStatus.ENROLLED -> EmeraldSuccess to GlassPalette.SuccessTint
        EnquiryStatus.LOST -> CrimsonError to GlassPalette.DangerTint
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        cornerRadius = 20.dp,
        alpha = 0.88f
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left accent stripe
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(if (isExpanded) 280.dp else 82.dp)
                    .background(statusColors.first)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF97316)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.name.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.ObsidianBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GlassPalette.DangerTintStrong)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${AcademySportIcon(item.sport)} ${item.sport}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CrimsonError
                                )
                            }
                            if (item.batchName.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFEDE9FE))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "# ${item.batchName}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF6D28D9),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = item.dateLabel,
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(statusColors.second)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = item.status.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColors.first
                        )
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.ElectricBlue)
                                    .clickable(onClick = onCall)
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Call, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(item.phone.ifBlank { "Call" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldSuccess)
                                    .clickable(onClick = onWhatsApp)
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Phone, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Text(
                            text = "FOLLOW-UP NOTES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.DarkMuted,
                            letterSpacing = 0.6.sp
                        )

                        if (item.followUpNotes.isEmpty()) {
                            Text(
                                text = "No follow-ups yet — add the first one below.",
                                fontSize = 12.sp,
                                color = GlassPalette.DarkMuted
                            )
                        } else {
                            item.followUpNotes.forEach { note ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GlassPalette.IceBlue)
                                        .padding(10.dp)
                                ) {
                                    Text(note, fontSize = 12.sp, color = GlassPalette.ObsidianBlack)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = followUpInput,
                                onValueChange = { followUpInput = it },
                                placeholder = { Text("Add a follow-up (e.g. Called, will decide by Fri)", fontSize = 12.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    if (followUpInput.isNotBlank()) {
                                        onAddNote(followUpInput)
                                        followUpInput = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.ElectricBlue)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }

                        val isEnrolledLocked = item.status == EnquiryStatus.ENROLLED
                        Text(
                            text = if (isEnrolledLocked) "Status: Enrolled (locked)" else "Update status:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GlassPalette.DarkMuted
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EnquiryStatus.entries.forEach { st ->
                                val selected = item.status == st
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                selected -> GlassPalette.IceBlue
                                                isEnrolledLocked -> GlassPalette.SubtleFill.copy(alpha = 0.5f)
                                                else -> GlassPalette.SubtleFill
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable(enabled = !isEnrolledLocked) { onUpdateStatus(st) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = st.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            selected -> GlassPalette.ElectricBlue
                                            isEnrolledLocked -> GlassPalette.DarkMuted.copy(alpha = 0.45f)
                                            else -> GlassPalette.DarkMuted
                                        }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.End)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onDelete)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Delete, null, tint = CrimsonError, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete Enquiry", color = CrimsonError, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
