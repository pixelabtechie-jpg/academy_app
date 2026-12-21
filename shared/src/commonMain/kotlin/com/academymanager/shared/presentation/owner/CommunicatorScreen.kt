package com.academymanager.shared.presentation.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.data.remote.defaultApiBaseUrl
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.platform.rememberPlatformNavigator
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlinx.coroutines.launch

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)

data class AnnouncementTemplate(
    val id: String,
    val title: String,
    val body: String
)

object AnnouncementTemplateStore {
    private val defaultTemplates = listOf(
        AnnouncementTemplate(
            id = "tpl_welcome",
            title = "Welcome & Onboarding",
            body = "Welcome to our academy! We are excited to have you onboard. Please report 15 minutes before your batch timing in academy uniform."
        ),
        AnnouncementTemplate(
            id = "tpl_practice",
            title = "Practice Schedule Update",
            body = "Please note that tomorrow's practice session starts 30 minutes early. Kindly arrive on time in full academy uniform."
        ),
        AnnouncementTemplate(
            id = "tpl_batch_timing",
            title = "Batch Timing Change",
            body = "Your batch schedule has been updated starting this week. Please check the Batches section in the app for your revised timings."
        ),
        AnnouncementTemplate(
            id = "tpl_holiday",
            title = "Holiday Notice",
            body = "Academy sessions will remain closed tomorrow due to a scheduled holiday. Regular batches resume the following day."
        ),
        AnnouncementTemplate(
            id = "tpl_class_cancel",
            title = "Class Cancellation",
            body = "Today's training session has been cancelled due to unavoidable circumstances. A makeup session will be announced shortly."
        ),
        AnnouncementTemplate(
            id = "tpl_absent_alert",
            title = "Attendance / Absence Alert",
            body = "We noticed you missed today's training session. Please inform your coach in advance if you are unable to attend."
        ),
        AnnouncementTemplate(
            id = "tpl_fee",
            title = "Fee Due Reminder",
            body = "This is a gentle reminder to clear your pending academy fee at your earliest convenience. Thank you!"
        ),
        AnnouncementTemplate(
            id = "tpl_fee_overdue",
            title = "Overdue Fee Alert",
            body = "Your academy fee payment is overdue. Kindly clear the pending balance today to avoid interruption in training sessions."
        ),
        AnnouncementTemplate(
            id = "tpl_fee_receipt",
            title = "Fee Payment Confirmation",
            body = "Thank you! Your academy fee payment has been received and recorded. Your digital receipt is available in the Fees section."
        ),
        AnnouncementTemplate(
            id = "tpl_uniform_fee",
            title = "Uniform Fee & Kit Ready",
            body = "Your academy uniform kit is ready for collection. Please clear any pending uniform fee and collect your kit from the desk."
        ),
        AnnouncementTemplate(
            id = "tpl_tournament_fee",
            title = "Tournament Fee Notice",
            body = "Tournament participation fee has been assigned for the upcoming event. Please review and complete payment before the deadline."
        ),
        AnnouncementTemplate(
            id = "tpl_tournament_call",
            title = "Match / Tournament Call",
            body = "Congratulations! You are selected for the upcoming tournament squad. Please report to your coach for briefing and fixtures."
        ),
        AnnouncementTemplate(
            id = "tpl_tournament_fixture",
            title = "Tournament Fixture & Venue",
            body = "Match fixtures and venue details for the upcoming tournament are now live in the Tournaments section. Arrive 45 minutes early."
        ),
        AnnouncementTemplate(
            id = "tpl_assessment",
            title = "Skill Assessment & Progress",
            body = "Your latest skill assessment and coach feedback report has been published. Open the Progress section in the app to review."
        ),
        AnnouncementTemplate(
            id = "tpl_certificate",
            title = "Certificate & Achievement",
            body = "Congratulations on your recent achievement! Your academy certificate is now ready to view and download in your profile."
        ),
        AnnouncementTemplate(
            id = "tpl_parent_meeting",
            title = "Parent-Coach Meeting",
            body = "You are invited to a Parent-Coach progress review meeting this weekend. Please check with your coach for your time slot."
        ),
        AnnouncementTemplate(
            id = "tpl_dropout_followup",
            title = "Re-enrollment Follow-up",
            body = "We miss seeing you on the ground! Our new batch slots are open—reach out to us if you would like to resume training."
        ),
        AnnouncementTemplate(
            id = "tpl_general_update",
            title = "Academy General Announcement",
            body = "Important update from the academy: please check the Academy Updates feed in the app for full details."
        )
    )

    private val _templates = MutableStateFlow(defaultTemplates)
    val templates: StateFlow<List<AnnouncementTemplate>> = _templates.asStateFlow()
    private var loadedAcademyId: String? = null

    suspend fun ensureLoaded(operationsRepository: OperationsRepository, academyId: String) {
        if (loadedAcademyId == academyId) return
        loadedAcademyId = academyId
        operationsRepository.getAcademySettings(academyId).onSuccess { settings ->
            @Suppress("UNCHECKED_CAST")
            val raw = settings["announcementTemplates"] as? List<Map<String, Any?>>
            if (!raw.isNullOrEmpty()) {
                val parsed = raw.mapNotNull { m ->
                    val id = (m["id"] as? String).orEmpty().ifBlank { return@mapNotNull null }
                    val title = (m["title"] as? String).orEmpty().trim()
                    val body = (m["body"] as? String).orEmpty().trim()
                    if (title.isBlank() || body.isBlank()) null else AnnouncementTemplate(id, title, body)
                }
                if (parsed.isNotEmpty()) {
                    val existingIds = parsed.map { it.id }.toSet()
                    _templates.value = parsed + defaultTemplates.filterNot { it.id in existingIds }
                }
            }
        }
    }

    suspend fun saveTemplates(
        operationsRepository: OperationsRepository,
        academyId: String,
        updated: List<AnnouncementTemplate>
    ) {
        _templates.value = updated
        val current = operationsRepository.getAcademySettings(academyId).getOrNull().orEmpty()
            .filterValues { it != null }
            .mapValues { it.value!! }
        val serialized = updated.map { mapOf("id" to it.id, "title" to it.title, "body" to it.body) }
        operationsRepository.saveAcademySettings(academyId, current + ("announcementTemplates" to serialized))
    }
}

private data class CommunicatorHistoryItem(
    val id: String,
    val name: String,
    val phone: String,
    val amount: String,
    val date: String
)

@Composable
fun CommunicatorScreen(
    onBack: () -> Unit,
    onOpenWhatsAppImport: (() -> Unit)? = null
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Templates, 1 = Custom, 2 = History
    var usedMessages by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val operationsRepository: OperationsRepository = koinInject()
    val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase = koinInject()
    var academyId by remember { mutableStateOf("default_academy") }
    val customTemplates by AnnouncementTemplateStore.templates.collectAsState()
    var editingTemplate by remember { mutableStateOf<AnnouncementTemplate?>(null) }
    var showCreateTemplateDialog by remember { mutableStateOf(false) }
    var showContactSendDialog by remember { mutableStateOf(false) }
    val platformNavigator = rememberPlatformNavigator()

    val history = remember { mutableStateListOf<CommunicatorHistoryItem>() }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        academyId = getCurrentUserProfileUseCase().firstOrNull()?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
        AnnouncementTemplateStore.ensureLoaded(operationsRepository, academyId)
        operationsRepository.getPath("/api/v1/outreach/summary").onSuccess { s ->
            (s["usedThisMonth"] as? Number)?.toInt()?.let { usedMessages = it }
        }
        operationsRepository.getCollectionItems(academyId, "outreach_messages").onSuccess { items ->
            history.clear()
            items.forEach { m ->
                history.add(
                    CommunicatorHistoryItem(
                        id = (m["id"] as? String).orEmpty().ifBlank { "${history.size}" },
                        name = (m["recipientName"] as? String).orEmpty(),
                        phone = (m["recipientPhone"] as? String).orEmpty(),
                        amount = (m["status"] as? String).orEmpty().ifBlank { "SENT" },
                        date = (m["createdAt"] as? String)?.take(10).orEmpty()
                    )
                )
            }
        }
    }

    val templates = remember {
        listOf(
            Triple("Fee Reminder", "Send fee reminder to students with pending dues", true),
            Triple("Fee Acknowledgement", "Auto-send when fee payment is received", true),
            Triple("Declare Holiday", "Notify students + parents about a holiday closure", false),
            Triple("Class Cancellation", "Notify students + parents about a cancelled class", false),
            Triple("Parent-Coach Meeting", "Invite parents to a parent-coach meeting", false),
            Triple("Staff Meeting", "Invite coaches to a staff meeting or briefing", false)
        )
    }

    if (showContactSendDialog) {
        var contactsInput by remember { mutableStateOf("") }
        var msgInput by remember { mutableStateOf("") }
        var isSending by remember { mutableStateOf(false) }
        Dialog(onDismissRequest = { if (!isSending) showContactSendDialog = false }) {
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
                        Text("Send to Contacts", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = GlassPalette.ObsidianBlack)
                        IconButton(onClick = { if (!isSending) showContactSendDialog = false }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                    OutlinedTextField(
                        value = contactsInput,
                        onValueChange = { contactsInput = it },
                        label = { Text("Contacts (one per line)") },
                        placeholder = { Text("Rahul, 9876543210\nPriya, 9123456789") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = msgInput,
                        onValueChange = { if (it.length <= 1500) msgInput = it },
                        label = { Text("Message") },
                        placeholder = { Text("Type WhatsApp message to send...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (onOpenWhatsAppImport != null) {
                                    showContactSendDialog = false
                                    onOpenWhatsAppImport()
                                } else {
                                    platformNavigator.openUrl("${defaultApiBaseUrl().trimEnd('/')}/api/v1/whatsapp/import/template")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                if (onOpenWhatsAppImport != null) "Bulk Import" else "Sample XLS",
                                color = GlassPalette.ElectricBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Button(
                            onClick = {
                                val parsedContacts = contactsInput.lines().mapNotNull { line ->
                                    val clean = line.trim()
                                    if (clean.isBlank()) return@mapNotNull null
                                    val parts = clean.split(",")
                                    val name = if (parts.size >= 2) parts[0].trim() else "Contact"
                                    val mobile = (if (parts.size >= 2) parts[1] else parts[0]).filter { it.isDigit() }
                                    if (mobile.length < 10) null else mapOf("name" to name, "mobile" to mobile)
                                }
                                if (parsedContacts.isEmpty() || msgInput.isBlank()) {
                                    scope.launch { snackbarHostState.showSnackbar("Add at least one valid contact and message") }
                                    return@Button
                                }
                                scope.launch {
                                    isSending = true
                                    operationsRepository.postPath(
                                        "/api/v1/whatsapp/messages/contacts",
                                        mapOf(
                                            "mode" to "COMMON",
                                            "customMessage" to msgInput.trim(),
                                            "contacts" to parsedContacts,
                                            "confirmed" to true
                                        )
                                    ).onSuccess {
                                        showContactSendDialog = false
                                        snackbarHostState.showSnackbar("Queued WhatsApp message to ${parsedContacts.size} contact(s)")
                                    }.onFailure { e ->
                                        snackbarHostState.showSnackbar(e.message ?: "Failed to send messages")
                                    }
                                    isSending = false
                                }
                            },
                            enabled = !isSending && contactsInput.isNotBlank() && msgInput.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            modifier = Modifier.weight(1.1f)
                        ) { Text("Send", color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    if (showCreateTemplateDialog || editingTemplate != null) {
        var titleInput by remember(editingTemplate) { mutableStateOf(editingTemplate?.title.orEmpty()) }
        var bodyInput by remember(editingTemplate) { mutableStateOf(editingTemplate?.body.orEmpty()) }
        Dialog(onDismissRequest = {
            showCreateTemplateDialog = false
            editingTemplate = null
        }) {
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
                        Text(
                            text = if (editingTemplate != null) "Edit Template" else "New Announcement Template",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = GlassPalette.ObsidianBlack
                        )
                        IconButton(
                            onClick = {
                                showCreateTemplateDialog = false
                                editingTemplate = null
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                        }
                    }

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Template Title") },
                        placeholder = { Text("e.g. Match Day Reporting") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bodyInput,
                        onValueChange = { if (it.length <= 900) bodyInput = it },
                        label = { Text("Template Message") },
                        placeholder = { Text("Type message used in student announcements...") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${bodyInput.length} / 900",
                        fontSize = 11.sp,
                        color = GlassPalette.DarkMuted,
                        modifier = Modifier.align(Alignment.End)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                showCreateTemplateDialog = false
                                editingTemplate = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = GlassPalette.DarkMuted, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val t = titleInput.trim()
                                val b = bodyInput.trim()
                                if (t.isNotBlank() && b.isNotBlank()) {
                                    val target = editingTemplate
                                    val updated = if (target != null) {
                                        customTemplates.map { if (it.id == target.id) it.copy(title = t, body = b) else it }
                                    } else {
                                        customTemplates + AnnouncementTemplate(
                                            id = "tpl_${currentTimeMillis()}",
                                            title = t,
                                            body = b
                                        )
                                    }
                                    showCreateTemplateDialog = false
                                    editingTemplate = null
                                    scope.launch {
                                        AnnouncementTemplateStore.saveTemplates(operationsRepository, academyId, updated)
                                        snackbarHostState.showSnackbar("Template saved")
                                    }
                                }
                            },
                            enabled = titleInput.isNotBlank() && bodyInput.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text("Save Template", color = Color.White, fontWeight = FontWeight.Bold)
                        }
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(
                            Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue))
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
                        Text("Communicator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }

                // Segmented Switcher: Templates | Custom | History
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    listOf("Templates", "Custom (${customTemplates.size})", "History").forEachIndexed { idx, label ->
                        val selected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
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

                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(GlassPalette.SuccessTint),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Phone, null, tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text("WhatsApp messages", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                            Text("Send to imported contacts or see History", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                        }
                                    }
                                    Button(
                                        onClick = { showContactSendDialog = true },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Contacts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("WHATSAPP USAGE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                        Text("$usedMessages / 500 included", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    }
                                    LinearProgressIndicator(
                                        progress = { (usedMessages / 500f).coerceIn(0f, 1f) },
                                        color = EmeraldSuccess,
                                        trackColor = GlassPalette.Hairline,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                        }

                        items(templates) { (title, sub, isAuto) ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassPalette.IceBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Notifications, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(title, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                            if (isAuto) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(GlassPalette.SuccessTint)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("AUTO", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                                }
                                            }
                                        }
                                        Text(sub, fontSize = 11.sp, color = GlassPalette.DarkMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = {
                                            scope.launch { snackbarHostState.showSnackbar("Sending \"$title\" isn't available in the app yet. Nothing was sent.") }
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GlassPalette.IceBlue)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                } else if (selectedTab == 1) {
                    Column(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { showCreateTemplateDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Announcement Template", fontWeight = FontWeight.Bold)
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(customTemplates, key = { it.id }) { tpl ->
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = tpl.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = GlassPalette.ObsidianBlack,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { editingTemplate = tpl }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.Default.Edit, "Edit", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                                            }
                                            IconButton(
                                                onClick = {
                                                    val updated = customTemplates.filterNot { it.id == tpl.id }
                                                    scope.launch {
                                                        AnnouncementTemplateStore.saveTemplates(operationsRepository, academyId, updated)
                                                        snackbarHostState.showSnackbar("Template deleted")
                                                    }
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, "Delete", tint = CrimsonError, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text(
                                            text = tpl.body,
                                            fontSize = 12.sp,
                                            color = GlassPalette.DarkMuted,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(history, key = { it.id }) { item ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(GlassPalette.SuccessTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                        Text(item.phone, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(item.amount, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                                        Text(item.date, fontSize = 10.sp, color = GlassPalette.DarkMuted)
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(GlassPalette.SuccessTint)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("SENT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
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
