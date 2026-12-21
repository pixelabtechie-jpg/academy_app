package com.academymanager.shared.presentation.updates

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.randomUuid
import com.academymanager.core.common.toFormattedDate
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.shared.platform.AcademyAvatarImage
import com.academymanager.shared.platform.PickedMediaFile
import com.academymanager.shared.platform.rememberPlatformMediaPicker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private val EmeraldSuccess = Color(0xFF10B981)
private val AmberGold = Color(0xFFD97706)
private val CrimsonError = Color(0xFFDC2626)

enum class UpdatePostStatus(val label: String) {
    PUBLISHED("Published"),
    DRAFT("Draft"),
    ARCHIVED("Archived"),
    EXPIRED("Expired")
}

data class UploadedMediaAttachment(
    val id: String = randomUuid(),
    val url: String = "",
    val previewUri: String = "",
    val fileName: String = "",
    val isVideo: Boolean = false,
    val durationSeconds: Int? = null
)

data class AcademyUpdateItem(
    val id: String = "",
    val type: String = "Announcement",
    val title: String = "",
    val description: String = "",
    val youtubeLink: String = "",
    val imageUrl: String = "",
    val mediaCount: Int = 0,
    val hasVideo: Boolean = false,
    val expiresAt: String = "",
    val scheduledPublishAt: String = "",
    val audience: String = "Entire academy",
    val extraAudiences: List<String> = emptyList(),
    val taggedStudentNames: List<String> = emptyList(),
    val authorName: String = "",
    val status: UpdatePostStatus = UpdatePostStatus.PUBLISHED,
    val isPinned: Boolean = false,
    val isImportant: Boolean = false,
    val allowExternalSharing: Boolean = false,
    val disableComments: Boolean = false,
    val showAsPopup: Boolean = false,
    val dateLabel: String = ""
)

class AcademyUpdatesViewModel constructor(
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _updates = MutableStateFlow<List<AcademyUpdateItem>>(emptyList())
    val updates: StateFlow<List<AcademyUpdateItem>> = _updates.asStateFlow()

    private val _students = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val students: StateFlow<List<Pair<String, String>>> = _students.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isUploadingMedia = MutableStateFlow(false)
    val isUploadingMedia: StateFlow<Boolean> = _isUploadingMedia.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var academyId = "default_academy"
    private val uuidRegex = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    init {
        viewModelScope.launch {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            academyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
            loadUpdates()
            loadStudents()
        }
    }

    fun refresh() {
        viewModelScope.launch { loadUpdates() }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun showMessage(msg: String) {
        _message.value = msg
    }

    private suspend fun loadStudents() {
        operationsRepository.getCollectionItems(academyId, "students")
            .onSuccess { list ->
                _students.value = list.mapNotNull { row ->
                    val id = (row["id"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val name = (row["fullName"] as? String ?: row["name"] as? String).orEmpty().trim()
                    if (name.isBlank()) null else id to name
                }.sortedBy { it.second.lowercase() }
            }
    }

    private suspend fun loadUpdates() {
        _isLoading.value = true
        operationsRepository.getCollectionItems(academyId, "updates?view=ALL")
            .onSuccess { items ->
                val remote = items.mapNotNull { it.toUpdateItem() }
                val localOnly = _updates.value.filter { it.status != UpdatePostStatus.PUBLISHED && it.id !in remote.map { r -> r.id } }
                _updates.value = localOnly + remote
            }
            .onFailure { e -> _message.value = e.message ?: "Failed to load updates" }
        _isLoading.value = false
    }

    fun uploadMedia(
        picked: PickedMediaFile,
        onUploaded: (UploadedMediaAttachment) -> Unit
    ) {
        viewModelScope.launch {
            _isUploadingMedia.value = true
            operationsRepository.uploadFile(
                path = "/api/v1/updates/images",
                bytes = picked.bytes,
                fileName = picked.fileName,
                mimeType = picked.mimeType,
                fieldName = "file"
            ).onSuccess { res ->
                val url = (res["url"] as? String).orEmpty()
                if (url.isNotBlank()) {
                    onUploaded(
                        UploadedMediaAttachment(
                            url = url,
                            previewUri = picked.previewUri,
                            fileName = picked.fileName,
                            isVideo = picked.isVideo,
                            durationSeconds = picked.durationSeconds
                        )
                    )
                } else {
                    _message.value = "Upload succeeded but no URL returned"
                }
            }.onFailure { e ->
                _message.value = e.message ?: "Failed to upload media"
            }
            _isUploadingMedia.value = false
        }
    }

    private fun Map<String, Any?>.toUpdateItem(): AcademyUpdateItem? {
        val id = (this["id"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        val rawCategory = (this["category"] as? String ?: this["updateType"] as? String).orEmpty()
        val rawStatus = (this["status"] as? String).orEmpty().uppercase()
        val rawAudience = (this["audience"] as? String).orEmpty().uppercase()
        val audienceLabel = when (rawAudience) {
            "COACHES" -> "Coaches"
            "STUDENTS" -> "Students"
            "PARENTS" -> "Parents"
            "MANAGERS" -> "Managers"
            else -> "Entire academy"
        }
        val mappedStatus = when {
            this["expired"] as? Boolean == true -> UpdatePostStatus.EXPIRED
            rawStatus == "DRAFT" -> UpdatePostStatus.DRAFT
            rawStatus == "ARCHIVED" -> UpdatePostStatus.ARCHIVED
            else -> UpdatePostStatus.PUBLISHED
        }
        val img = (this["imageUrl"] as? String).orEmpty()
        return AcademyUpdateItem(
            id = id,
            type = rawCategory.lowercase().split('_', ' ').filter { it.isNotBlank() }
                .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
                .ifBlank { "Announcement" },
            title = (this["title"] as? String).orEmpty(),
            description = (this["body"] as? String ?: this["message"] as? String).orEmpty(),
            youtubeLink = (this["youtubeUrl"] as? String).orEmpty(),
            imageUrl = img,
            mediaCount = if (img.isNotBlank()) 1 else 0,
            hasVideo = img.endsWith(".mp4", true) || img.endsWith(".mov", true),
            expiresAt = (this["expiresAt"] as? String).orEmpty(),
            audience = audienceLabel,
            authorName = (this["authorName"] as? String).orEmpty(),
            status = mappedStatus,
            isPinned = this["pinned"] as? Boolean ?: false,
            isImportant = this["important"] as? Boolean ?: false,
            allowExternalSharing = this["allowExternalSharing"] as? Boolean ?: false,
            disableComments = this["disableComments"] as? Boolean ?: false,
            showAsPopup = this["showAsPopup"] as? Boolean ?: false,
            dateLabel = isoToDisplayDate(this["createdAt"] as? String)
        )
    }

    private fun isoToDisplayDate(raw: String?): String {
        val iso = raw?.takeIf { Regex("^\\d{4}-\\d{2}-\\d{2}").containsMatchIn(it) }?.take(10)
            ?: return currentTimeMillis().toFormattedDate("dd/MM/yyyy")
        val (y, m, d) = iso.split("-")
        return "$d/$m/$y"
    }

    private fun normalizeUpdateCategory(raw: String): String {
        val upper = raw.trim().uppercase()
        return when {
            "NEWS" in upper -> "NEWS"
            "ACHIEV" in upper -> "ACHIEVEMENT"
            "EVENT" in upper || "TOURNAMENT" in upper -> "EVENT"
            else -> "ANNOUNCEMENT"
        }
    }

    private fun normalizeAudience(raw: String): String = when (raw.trim().uppercase()) {
        "COACHES", "COACHES ONLY" -> "COACHES"
        "STUDENTS" -> "STUDENTS"
        "PARENTS", "PARENTS & STUDENTS" -> "PARENTS"
        "MANAGERS" -> "MANAGERS"
        else -> "ALL"
    }

    private fun formatInstantIfDate(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        if (trimmed.endsWith("Z") && trimmed.contains("T")) return trimmed
        val dateOnly = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        if (dateOnly.matches(trimmed)) return "${trimmed}T23:59:59Z"
        val dateTime = Regex("^(\\d{4}-\\d{2}-\\d{2})\\s+(\\d{2}:\\d{2})$").find(trimmed)
        if (dateTime != null) return "${dateTime.groupValues[1]}T${dateTime.groupValues[2]}:00Z"
        return trimmed
    }

    private fun AcademyUpdateItem.toPayload(): Map<String, Any> = buildMap {
        put("category", normalizeUpdateCategory(type))
        put("title", title)
        val bodySuffix = if (taggedStudentNames.isNotEmpty()) {
            "\n\nTagged: ${taggedStudentNames.joinToString(", ")}"
        } else ""
        put("body", (description.ifBlank { title }) + bodySuffix)
        val effectiveStatus = if (scheduledPublishAt.isNotBlank()) UpdatePostStatus.DRAFT else status
        put("status", when (effectiveStatus) {
            UpdatePostStatus.DRAFT -> "DRAFT"
            UpdatePostStatus.ARCHIVED -> "ARCHIVED"
            else -> "PUBLISHED"
        })
        put("pinned", isPinned)
        put("important", isImportant)
        val resolvedAudience = normalizeAudience(audience)
        put("audience", resolvedAudience)
        if (resolvedAudience == "ALL") {
            put("allowExternalSharing", allowExternalSharing)
        }
        put("disableComments", disableComments)
        put("showAsPopup", showAsPopup)
        if (youtubeLink.isNotBlank()) put("youtubeUrl", youtubeLink.trim())
        if (imageUrl.isNotBlank()) put("imageUrl", imageUrl.trim())
        formatInstantIfDate(expiresAt)?.let { put("expiresAt", it) }
    }

    fun getUpdateById(id: String?): AcademyUpdateItem? =
        if (id.isNullOrBlank()) null else _updates.value.firstOrNull { it.id == id }

    fun saveUpdate(item: AcademyUpdateItem, isEdit: Boolean) {
        val previous = if (isEdit) _updates.value.firstOrNull { it.id == item.id } else null
        val wasOnServer = previous != null && uuidRegex.matches(previous.id)
        val tempId = if (isEdit) item.id else randomUuid()
        val effectiveStatus = if (item.scheduledPublishAt.isNotBlank()) UpdatePostStatus.DRAFT else item.status
        val saved = item.copy(
            id = tempId,
            status = effectiveStatus,
            dateLabel = item.dateLabel.ifBlank { currentTimeMillis().toFormattedDate("dd/MM/yyyy") }
        )
        _updates.update { list ->
            if (isEdit) list.map { if (it.id == saved.id) saved else it } else listOf(saved) + list
        }

        viewModelScope.launch {
            if (wasOnServer) {
                operationsRepository.updateCollectionItem(academyId, "updates", tempId, saved.toPayload())
                    .onSuccess { loadUpdates() }
                    .onFailure { e ->
                        _message.value = e.message ?: "Failed to update post"
                        _updates.update { list -> list.map { if (it.id == tempId) previous!! else it } }
                    }
            } else {
                operationsRepository.addCollectionItem(academyId, "updates", saved.toPayload())
                    .onSuccess { newId ->
                        if (newId.isNotBlank()) {
                            _updates.update { list -> list.map { if (it.id == tempId) it.copy(id = newId) else it } }
                        }
                        loadUpdates()
                    }
                    .onFailure { e ->
                        _message.value = e.message ?: "Failed to publish update"
                        _updates.update { list ->
                            if (previous != null) list.map { if (it.id == tempId) previous else it }
                            else list.filterNot { it.id == tempId }
                        }
                    }
            }
        }
    }

    fun togglePin(id: String) {
        val current = _updates.value.firstOrNull { it.id == id } ?: return
        val toggled = current.copy(isPinned = !current.isPinned)
        _updates.update { list -> list.map { if (it.id == id) toggled else it } }
        if (current.status == UpdatePostStatus.DRAFT || !uuidRegex.matches(id)) return
        viewModelScope.launch {
            operationsRepository.updateCollectionItem(academyId, "updates", id, toggled.toPayload()).onFailure { e ->
                _message.value = e.message ?: "Failed to pin update"
                _updates.update { list -> list.map { if (it.id == id) current else it } }
            }
        }
    }

    fun archiveUpdate(id: String) {
        val current = _updates.value.firstOrNull { it.id == id } ?: return
        saveUpdate(current.copy(status = UpdatePostStatus.ARCHIVED), isEdit = true)
    }

    fun deleteUpdate(id: String) {
        val current = _updates.value.firstOrNull { it.id == id } ?: return
        _updates.update { list -> list.filterNot { it.id == id } }
        if (current.status == UpdatePostStatus.DRAFT || !uuidRegex.matches(id)) {
            _message.value = "Update deleted"
            return
        }
        viewModelScope.launch {
            operationsRepository.deleteCollectionItem(academyId, "updates", id).onSuccess {
                _message.value = "Update deleted"
            }.onFailure { e ->
                _message.value = e.message ?: "Failed to delete update"
                _updates.update { list -> listOf(current) + list }
            }
        }
    }
}

@Composable
fun AcademyUpdatesScreen(
    onBack: () -> Unit,
    onPublishUpdate: () -> Unit,
    onEditUpdate: (String) -> Unit,
    viewModel: AcademyUpdatesViewModel = koinViewModel()
) {
    val updates by viewModel.updates.collectAsState()
    val message by viewModel.message.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<UpdatePostStatus?>(null) }
    var deleteTarget by remember { mutableStateOf<AcademyUpdateItem?>(null) }
    var commentsTarget by remember { mutableStateOf<AcademyUpdateItem?>(null) }
    var commentsList by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var newCommentText by remember { mutableStateOf("") }
    var activePopup by remember { mutableStateOf<Map<String, Any?>?>(null) }
    val operationsRepository: OperationsRepository = koinInject()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.refresh()
        operationsRepository.getPath("/api/v1/updates/popups").onSuccess { res ->
            activePopup = com.academymanager.shared.presentation.webmodules.extractRows(res).firstOrNull()
        }
    }

    LaunchedEffect(commentsTarget?.id) {
        val id = commentsTarget?.id ?: return@LaunchedEffect
        commentsList = emptyList()
        operationsRepository.getPath("/api/v1/updates/$id/comments?page=0&size=50").onSuccess { res ->
            commentsList = com.academymanager.shared.presentation.webmodules.extractRows(res)
        }
    }
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val filtered = remember(updates, searchQuery, selectedFilter) {
        updates.filter { item ->
            val matchesFilter = selectedFilter == null || item.status == selectedFilter
            val matchesQuery = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true) ||
                item.taggedStudentNames.any { it.contains(searchQuery, ignoreCase = true) }
            matchesFilter && matchesQuery
        }.sortedByDescending { it.isPinned }
    }

    activePopup?.let { popup ->
        val pid = (popup["id"] as? String).orEmpty()
        AlertDialog(
            onDismissRequest = { activePopup = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text((popup["title"] as? String).orEmpty().ifBlank { "Announcement" }, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text((popup["body"] as? String ?: popup["description"] as? String).orEmpty(), color = GlassPalette.DarkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        activePopup = null
                        if (pid.isNotBlank()) {
                            scope.launch { operationsRepository.postPath("/api/v1/updates/$pid/popup/dismiss", emptyMap()) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) { Text("Dismiss", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        )
    }

    commentsTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { commentsTarget = null; newCommentText = "" },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Comments", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.title, fontSize = 12.sp, color = GlassPalette.DarkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Column(
                        modifier = Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (commentsList.isEmpty()) {
                            Text("No comments yet.", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                        } else {
                            commentsList.forEach { c ->
                                val cid = (c["id"] as? String).orEmpty()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GlassPalette.SubtleFill)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text((c["authorName"] as? String).orEmpty().ifBlank { "Member" }, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                        Text((c["body"] as? String).orEmpty(), fontSize = 12.sp, color = GlassPalette.ObsidianBlack)
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                operationsRepository.deletePath("/api/v1/updates/${target.id}/comments/$cid").onSuccess {
                                                    commentsList = commentsList.filterNot { it["id"] == cid }
                                                }
                                            }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) { Icon(Icons.Default.Delete, "Delete", tint = CrimsonError, modifier = Modifier.size(16.dp)) }
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = newCommentText,
                            onValueChange = { newCommentText = it },
                            placeholder = { Text("Add comment...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                val text = newCommentText.trim()
                                if (text.isBlank()) return@IconButton
                                scope.launch {
                                    operationsRepository.postPath("/api/v1/updates/${target.id}/comments", mapOf("body" to text)).onSuccess {
                                        newCommentText = ""
                                        operationsRepository.getPath("/api/v1/updates/${target.id}/comments?page=0&size=50").onSuccess { res ->
                                            commentsList = com.academymanager.shared.presentation.webmodules.extractRows(res)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(GlassPalette.ElectricBlue)
                        ) { Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.White, modifier = Modifier.size(16.dp)) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { commentsTarget = null; newCommentText = "" }) {
                    Text("Close", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Delete Update", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text("Delete \"${target.title}\"?", color = GlassPalette.DarkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUpdate(target.id)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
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
                            text = "Academy Updates",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPublishUpdate,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish Update", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search title, description, students...") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UpdateFilterChip("All", selectedFilter == null) { selectedFilter = null }
                        UpdatePostStatus.entries.forEach { st ->
                            UpdateFilterChip(st.label, selectedFilter == st) { selectedFilter = st }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    EmptyState(
                        icon = "📢",
                        title = "No Updates Found",
                        subtitle = "Tap + Publish Update to share academy news.",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            MiniBadge(item.type, GlassPalette.ElectricBlue, GlassPalette.IceBlue)
                                            if (item.isImportant) {
                                                MiniBadge("Important", AmberGold, GlassPalette.WarningTint)
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (item.isPinned) {
                                                MiniBadge("PINNED", GlassPalette.WarningText, GlassPalette.WarningBorder)
                                            }
                                            MiniBadge(item.status.label, EmeraldSuccess, GlassPalette.SuccessTint)
                                        }
                                    }

                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    if (item.description.isNotBlank()) {
                                        Text(
                                            text = item.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GlassPalette.DarkMuted,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (item.imageUrl.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(176.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(GlassPalette.SubtleFill)
                                        ) {
                                            if (item.hasVideo) {
                                                Row(
                                                    modifier = Modifier.align(Alignment.Center),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Default.PlayArrow, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(28.dp))
                                                    Text("Video Attached", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                                }
                                            } else {
                                                AcademyAvatarImage(
                                                    url = item.imageUrl,
                                                    contentDescription = item.title,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }

                                    val authorPart = if (item.authorName.isNotBlank()) "by ${item.authorName} · " else ""
                                    val mediaPart = if (item.mediaCount > 0) {
                                        if (item.hasVideo) " · 🎬 ${item.mediaCount}" else " · 📷 ${item.mediaCount}"
                                    } else ""
                                    Text(
                                        text = "$authorPart${item.dateLabel}$mediaPart",
                                        fontSize = 11.sp,
                                        color = GlassPalette.DarkMuted
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        UpdateActionChip(
                                            icon = Icons.Default.Edit,
                                            label = "Edit",
                                            tint = GlassPalette.ElectricBlue,
                                            bg = GlassPalette.IceBlue,
                                            onClick = { onEditUpdate(item.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        UpdateActionChip(
                                            icon = Icons.Default.Star,
                                            label = if (item.isPinned) "Unpin" else "Pin",
                                            tint = AmberGold,
                                            bg = GlassPalette.WarningTint,
                                            onClick = { viewModel.togglePin(item.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        UpdateActionChip(
                                            icon = Icons.Default.DateRange,
                                            label = "Archive",
                                            tint = GlassPalette.DarkMuted,
                                            bg = GlassPalette.SubtleFill,
                                            onClick = { viewModel.archiveUpdate(item.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!item.disableComments) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(GlassPalette.IceBlue)
                                                    .clickable { commentsTarget = item }
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.Send, "Comments", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(GlassPalette.DangerTint)
                                                .clickable { deleteTarget = item }
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Delete, "Delete", tint = CrimsonError, modifier = Modifier.size(16.dp))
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateUpdateScreen(
    updateId: String? = null,
    onBack: () -> Unit,
    viewModel: AcademyUpdatesViewModel = koinViewModel()
) {
    val allUpdates by viewModel.updates.collectAsState()
    val allStudents by viewModel.students.collectAsState()
    val isUploadingMedia by viewModel.isUploadingMedia.collectAsState()
    val vmMessage by viewModel.message.collectAsState()
    val existing = remember(updateId, allUpdates) { allUpdates.firstOrNull { it.id == updateId } }
    val isEdit = !updateId.isNullOrBlank()
    val formKey = existing?.id

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(vmMessage) {
        vmMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val types = remember {
        listOf(
            "🏆 Achievement" to "Achievement",
            "📢 Announcement" to "Announcement",
            "📅 Event" to "Event",
            "🎾 Tournament" to "Tournament",
            "🎉 Academy News" to "Academy News",
            "📣 Notice" to "Notice",
            "⭐ Recognition" to "Recognition",
            "📷 Gallery" to "Gallery"
        )
    }

    var selectedType by remember(formKey) { mutableStateOf(existing?.type ?: "Announcement") }
    var title by remember(formKey) { mutableStateOf(existing?.title ?: "") }
    var description by remember(formKey) { mutableStateOf(existing?.description ?: "") }
    var youtubeLink by remember(formKey) { mutableStateOf(existing?.youtubeLink ?: "") }
    var mediaAttachments by remember(formKey) {
        mutableStateOf(
            existing?.imageUrl?.takeIf { it.isNotBlank() }?.let {
                listOf(UploadedMediaAttachment(url = it, previewUri = it, fileName = "Media"))
            } ?: emptyList()
        )
    }

    val audienceOptions = remember { listOf("Entire academy", "Coaches", "Students", "Parents", "Managers") }
    var audience by remember(formKey) { mutableStateOf(existing?.audience ?: "Entire academy") }
    var extraAudiences by remember(formKey) { mutableStateOf(existing?.extraAudiences ?: emptyList()) }
    var audienceExpanded by remember { mutableStateOf(false) }
    var extraAudienceExpanded by remember { mutableStateOf(false) }

    var taggedStudents by remember(formKey) { mutableStateOf(existing?.taggedStudentNames ?: emptyList()) }
    var showStudentPicker by remember { mutableStateOf(false) }
    var studentSearch by remember { mutableStateOf("") }

    var status by remember(formKey) { mutableStateOf(existing?.status ?: UpdatePostStatus.PUBLISHED) }
    var pinToTop by remember(formKey) { mutableStateOf(existing?.isPinned ?: false) }
    var markImportant by remember(formKey) { mutableStateOf(existing?.isImportant ?: false) }
    var allowSharing by remember(formKey) { mutableStateOf(existing?.allowExternalSharing ?: false) }
    var disableComments by remember(formKey) { mutableStateOf(existing?.disableComments ?: false) }
    var showAsPopup by remember(formKey) { mutableStateOf(existing?.showAsPopup ?: false) }

    var scheduledPublishAt by remember(formKey) { mutableStateOf(existing?.scheduledPublishAt ?: "") }
    var expiresAt by remember(formKey) { mutableStateOf(existing?.expiresAt ?: "") }
    var activeDatePickerTarget by remember { mutableStateOf<String?>(null) }

    val mediaPicker = rememberPlatformMediaPicker(
        onPicked = { pickedList ->
            val remainingSlots = (10 - mediaAttachments.size).coerceAtLeast(0)
            if (remainingSlots == 0) {
                viewModel.showMessage("Maximum 10 media items allowed")
                return@rememberPlatformMediaPicker
            }
            pickedList.take(remainingSlots).forEach { picked ->
                viewModel.uploadMedia(picked) { uploaded ->
                    mediaAttachments = (mediaAttachments + uploaded).take(10)
                }
            }
        },
        onError = { err ->
            scope.launch { snackbarHostState.showSnackbar(err) }
        }
    )

    activeDatePickerTarget?.let { target ->
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { activeDatePickerTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val formatted = millis.toFormattedDate("yyyy-MM-dd")
                            if (target == "schedule") scheduledPublishAt = formatted else expiresAt = formatted
                        }
                        activeDatePickerTarget = null
                    }
                ) { Text("OK", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { activeDatePickerTarget = null }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showStudentPicker) {
        val visibleStudents = remember(allStudents, studentSearch) {
            if (studentSearch.isBlank()) allStudents
            else allStudents.filter { it.second.contains(studentSearch, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { showStudentPicker = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Tag Students", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = studentSearch,
                        onValueChange = { studentSearch = it },
                        placeholder = { Text("Search students...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (visibleStudents.isEmpty()) {
                            Text("No students found.", fontSize = 12.sp, color = GlassPalette.DarkMuted, modifier = Modifier.padding(8.dp))
                        } else {
                            visibleStudents.forEach { (_, name) ->
                                val checked = name in taggedStudents
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            taggedStudents = if (checked) taggedStudents - name else taggedStudents + name
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { isChecked ->
                                            taggedStudents = if (isChecked) taggedStudents + name else taggedStudents - name
                                        }
                                    )
                                    Text(name, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showStudentPicker = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    Text("Done (${taggedStudents.size})", color = Color.White, fontWeight = FontWeight.Bold)
                }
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
                            text = if (isEdit) "Edit Update" else "Create Update",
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
                            Text("Type", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                types.forEach { (display, value) ->
                                    val selected = selectedType == value
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                            .clickable { selectedType = value }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = display,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Title *") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = youtubeLink,
                                onValueChange = { youtubeLink = it },
                                label = { Text("YouTube link (optional)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Photos / Posters / Short Video (< 1 min)
                            Text("Photos / Posters / Video (< 1 min)", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.CoolWhite)
                                        .border(1.5.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !isUploadingMedia && mediaAttachments.size < 10) {
                                            mediaPicker.pickImageOrVideo()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isUploadingMedia) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = GlassPalette.ElectricBlue)
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.Add, contentDescription = "Add Media", tint = GlassPalette.DarkMuted, modifier = Modifier.size(24.dp))
                                            Text("Add", fontSize = 11.sp, color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                mediaAttachments.forEach { media ->
                                    Box(
                                        modifier = Modifier
                                            .size(86.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(GlassPalette.SubtleFill)
                                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                    ) {
                                        if (media.isVideo) {
                                            Column(
                                                modifier = Modifier.align(Alignment.Center),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(Icons.Default.PlayArrow, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(26.dp))
                                                Text(
                                                    text = media.durationSeconds?.let { "0:${it.toString().padStart(2, '0')}" } ?: "Video",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GlassPalette.ObsidianBlack
                                                )
                                            }
                                        } else {
                                            AcademyAvatarImage(
                                                url = media.previewUri.ifBlank { media.url },
                                                contentDescription = media.fileName,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.65f))
                                                .clickable {
                                                    mediaAttachments = mediaAttachments.filterNot { it.id == media.id }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Up to 10 images or video (< 1 min), 8 MB each. JPG / PNG / WebP / MP4.",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )

                            // Send to + Add another audience
                            Text("Send to", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Box {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                        .clickable { audienceExpanded = true }
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(audience, color = GlassPalette.ObsidianBlack, fontWeight = FontWeight.Medium)
                                    Icon(Icons.Default.ArrowDropDown, null, tint = GlassPalette.DarkMuted)
                                }
                                DropdownMenu(
                                    expanded = audienceExpanded,
                                    onDismissRequest = { audienceExpanded = false },
                                    modifier = Modifier.background(GlassPalette.PureWhite)
                                ) {
                                    audienceOptions.forEach { opt ->
                                        DropdownMenuItem(
                                            text = { Text(opt, color = GlassPalette.ObsidianBlack) },
                                            onClick = {
                                                audience = opt
                                                audienceExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (extraAudiences.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    extraAudiences.forEach { extra ->
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(GlassPalette.IceBlue)
                                                .clickable { extraAudiences = extraAudiences - extra }
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(extra, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ElectricBlue)
                                            Icon(Icons.Default.Close, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }

                            Box {
                                Row(
                                    modifier = Modifier
                                        .clickable { extraAudienceExpanded = true }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Add, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(15.dp))
                                    Text("Add another audience", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                }
                                DropdownMenu(
                                    expanded = extraAudienceExpanded,
                                    onDismissRequest = { extraAudienceExpanded = false },
                                    modifier = Modifier.background(GlassPalette.PureWhite)
                                ) {
                                    audienceOptions.filter { it != audience && it !in extraAudiences }.forEach { opt ->
                                        DropdownMenuItem(
                                            text = { Text(opt, color = GlassPalette.ObsidianBlack) },
                                            onClick = {
                                                extraAudiences = extraAudiences + opt
                                                extraAudienceExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Tag students (optional)
                            Text("Tag students (optional)", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                    .clickable { showStudentPicker = true }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (taggedStudents.isEmpty()) "Pick students the post is about"
                                    else "${taggedStudents.size} student(s): ${taggedStudents.joinToString(", ")}",
                                    color = if (taggedStudents.isEmpty()) GlassPalette.DarkMuted else GlassPalette.ObsidianBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.DarkMuted)
                            }

                            Text("Publishing", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    UpdatePostStatus.DRAFT to "Draft",
                                    UpdatePostStatus.PUBLISHED to "Publish now",
                                    UpdatePostStatus.ARCHIVED to "Archived"
                                ).forEach { (st, lbl) ->
                                    val selected = status == st
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                            .clickable { status = st }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = lbl,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }
                        }
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            UpdateToggleRow("📌 Pin to top", null, pinToTop) { pinToTop = it }
                            UpdateToggleRow("⚠️ Mark as important", null, markImportant) { markImportant = it }
                            UpdateToggleRow(
                                "🔗 Allow external sharing",
                                "Off by default — protects student privacy. Enable only with consent.",
                                allowSharing
                            ) { allowSharing = it }
                            UpdateToggleRow(
                                "💬 Disable comments on this post",
                                "Existing comments stay visible. No new comments will be accepted. Moderators can still reply.",
                                disableComments
                            ) { disableComments = it }
                            UpdateToggleRow(
                                "🔔 Show as popup to eligible users",
                                "Interruptive: eligible users see a modal on their next home-screen visit until they view or dismiss. Reserve for important announcements.",
                                showAsPopup
                            ) { showAsPopup = it }
                        }
                    }

                    // Schedule publish & Expires on
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("📅 Schedule publish (optional)", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                    .clickable { activeDatePickerTarget = "schedule" }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.DateRange, null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = scheduledPublishAt.ifBlank { "Pick a future date & time" },
                                        color = if (scheduledPublishAt.isBlank()) GlassPalette.DarkMuted else GlassPalette.ObsidianBlack,
                                        fontSize = 13.sp
                                    )
                                }
                                if (scheduledPublishAt.isNotBlank()) {
                                    Icon(
                                        Icons.Default.Close,
                                        "Clear",
                                        tint = GlassPalette.DarkMuted,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { scheduledPublishAt = "" }
                                    )
                                }
                            }
                            Text(
                                text = "Setting a future time saves the post as a draft; the system auto-publishes it within 5 minutes of the chosen time.",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )

                            Spacer(modifier = Modifier.height(2.dp))
                            Text("⏳ Expires on (optional)", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                    .clickable { activeDatePickerTarget = "expiry" }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.DateRange, null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = expiresAt.ifBlank { "Pick an expiry date & time" },
                                        color = if (expiresAt.isBlank()) GlassPalette.DarkMuted else GlassPalette.ObsidianBlack,
                                        fontSize = 13.sp
                                    )
                                }
                                if (expiresAt.isNotBlank()) {
                                    Icon(
                                        Icons.Default.Close,
                                        "Clear",
                                        tint = GlassPalette.DarkMuted,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { expiresAt = "" }
                                    )
                                }
                            }
                            Text(
                                text = "After this time, the post is hidden from all viewer feeds. Leave blank for no expiry.",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val primaryMedia = mediaAttachments.firstOrNull()
                            viewModel.saveUpdate(
                                AcademyUpdateItem(
                                    id = existing?.id ?: updateId.orEmpty(),
                                    type = selectedType,
                                    title = title.trim(),
                                    description = description.trim(),
                                    youtubeLink = youtubeLink.trim(),
                                    imageUrl = primaryMedia?.url.orEmpty(),
                                    mediaCount = mediaAttachments.size,
                                    hasVideo = primaryMedia?.isVideo == true,
                                    expiresAt = expiresAt.trim(),
                                    scheduledPublishAt = scheduledPublishAt.trim(),
                                    audience = audience,
                                    extraAudiences = extraAudiences,
                                    taggedStudentNames = taggedStudents,
                                    status = status,
                                    isPinned = pinToTop,
                                    isImportant = markImportant,
                                    allowExternalSharing = allowSharing,
                                    disableComments = disableComments,
                                    showAsPopup = showAsPopup,
                                    dateLabel = existing?.dateLabel ?: ""
                                ),
                                isEdit = isEdit
                            )
                            onBack()
                        },
                        enabled = title.isNotBlank() && !isUploadingMedia,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = if (isEdit) "Save Changes"
                            else if (status == UpdatePostStatus.DRAFT || scheduledPublishAt.isNotBlank()) "Save Draft"
                            else "Publish now",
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

@Composable
private fun UpdateFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.85f))
            .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else GlassPalette.ObsidianBlack
        )
    }
}

@Composable
private fun MiniBadge(text: String, color: Color, bg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun UpdateActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = tint)
    }
}

@Composable
private fun UpdateToggleRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassPalette.CoolWhite)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
            if (subtitle != null) {
                Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = GlassPalette.ElectricBlue)
        )
    }
}
