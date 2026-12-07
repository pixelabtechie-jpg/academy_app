package com.academymanager.app.presentation.enquiries

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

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

@HiltViewModel
class EnquiriesListViewModel @Inject constructor(
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _enquiries = MutableStateFlow(
        listOf(
            EnquiryItem(
                id = "enq_1",
                name = "Mohammed",
                phone = "9663302237",
                email = "mohammed@example.com",
                sport = "Cricket",
                batchName = "LR Bande Concept",
                dateLabel = "Aug 11, 2026",
                monthGroup = "August 2026",
                status = EnquiryStatus.NEW,
                followUpNotes = emptyList()
            )
        )
    )
    val enquiries: StateFlow<List<EnquiryItem>> = _enquiries.asStateFlow()

    private var academyId = "default_academy"

    init {
        viewModelScope.launch {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            academyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
            try {
                val snap = firestore.collection("academies")
                    .document(academyId)
                    .collection("enquiries")
                    .get()
                    .await()
                if (!snap.isEmpty) {
                    val dateFmt = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    val monthFmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                    val remote = snap.documents.map { doc ->
                        val millis = doc.getLong("enquiryDateMillis") ?: System.currentTimeMillis()
                        val d = Date(millis)
                        val st = doc.getString("status") ?: "NEW"
                        EnquiryItem(
                            id = doc.id,
                            name = doc.getString("name").orEmpty().ifBlank { "Enquiry" },
                            phone = doc.getString("phone").orEmpty(),
                            email = doc.getString("email").orEmpty(),
                            sport = doc.getString("sport").orEmpty().ifBlank { "Cricket" },
                            batchName = doc.getString("batchName").orEmpty(),
                            dateLabel = dateFmt.format(d),
                            monthGroup = monthFmt.format(d),
                            status = EnquiryStatus.entries.firstOrNull { it.name.equals(st, true) }
                                ?: EnquiryStatus.NEW,
                            followUpNotes = listOfNotNull(doc.getString("notes")?.takeIf { it.isNotBlank() })
                        )
                    }
                    _enquiries.value = remote
                }
            } catch (_: Exception) {
            }
        }
    }

    fun addFollowUpNote(enquiryId: String, note: String) {
        if (note.isBlank()) return
        _enquiries.update { list ->
            list.map {
                if (it.id == enquiryId) it.copy(followUpNotes = it.followUpNotes + note.trim()) else it
            }
        }
    }

    fun updateStatus(enquiryId: String, status: EnquiryStatus) {
        _enquiries.update { list ->
            list.map { if (it.id == enquiryId) it.copy(status = status) else it }
        }
        viewModelScope.launch {
            try {
                firestore.collection("academies")
                    .document(academyId)
                    .collection("enquiries")
                    .document(enquiryId)
                    .update("status", status.name)
                    .await()
            } catch (_: Exception) {
            }
        }
    }

    fun deleteEnquiry(enquiryId: String) {
        _enquiries.update { list -> list.filterNot { it.id == enquiryId } }
        viewModelScope.launch {
            try {
                firestore.collection("academies")
                    .document(academyId)
                    .collection("enquiries")
                    .document(enquiryId)
                    .delete()
                    .await()
            } catch (_: Exception) {
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnquiriesScreen(
    onBack: () -> Unit,
    onAddEnquiry: () -> Unit,
    viewModel: EnquiriesListViewModel = hiltViewModel()
) {
    val enquiries by viewModel.enquiries.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var enquiryToDelete by remember { mutableStateOf<EnquiryItem?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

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
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Enquiries",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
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
                                    .background(EmeraldSuccess)
                                    .clickable {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("WhatsApp broadcast prepared for ${filtered.size} enquiries")
                                        }
                                    }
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
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.phone}")))
                                        }
                                    },
                                    onWhatsApp = {
                                        if (item.phone.isNotBlank()) {
                                            val clean = item.phone.filter { it.isDigit() }
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$clean")))
                                        }
                                    },
                                    onAddNote = { note -> viewModel.addFollowUpNote(item.id, note) },
                                    onUpdateStatus = { st -> viewModel.updateStatus(item.id, st) },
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        Text("Update status:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.DarkMuted)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EnquiryStatus.entries.forEach { st ->
                                val selected = item.status == st
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                        .border(
                                            1.dp,
                                            if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onUpdateStatus(st) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = st.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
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
