package com.academymanager.shared.presentation.webmodules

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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.data.remote.defaultApiBaseUrl
import com.academymanager.domain.model.UserRole
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.shared.platform.rememberPlatformNavigator
import com.academymanager.shared.util.count
import com.academymanager.shared.util.flag
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val WhatsAppGreen = Color(0xFF16A34A)

/** Coach & Admin screen to create and send registration links to students for self-registration. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegistrationLinksScreen(onBack: () -> Unit) {
    val ops: OperationsRepository = koinInject()
    val getCurrentUserProfile: GetCurrentUserProfileUseCase = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val platformNavigator = rememberPlatformNavigator()

    var links by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var batches by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var coaches by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var isCoach by remember { mutableStateOf(false) }
    var showCreate by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableStateOf(0) }

    LaunchedEffect(reloadNonce) {
        val profile = getCurrentUserProfile().firstOrNull()
        isCoach = profile?.role == UserRole.COACH
        ops.getPath("/api/v1/coach-registration-links").onSuccess { res ->
            links = res.rows("items").ifEmpty { res.rows("data") }.ifEmpty { res.rows("content") }
        }
        ops.getCollectionItems("default_academy", "batches").onSuccess { batches = it }
        if (!isCoach) {
            ops.getCollectionItems("default_academy", "coaches").onSuccess { coaches = it }
        }
    }

    if (showCreate) {
        var selectedCoachId by remember { mutableStateOf(coaches.firstOrNull()?.text("id").orEmpty()) }
        var selectedBatchId by remember { mutableStateOf("") }
        var expiresInDays by remember { mutableStateOf("30") }
        var maxRegs by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf<String?>(null) }
        var isSaving by remember { mutableStateOf(false) }

        val filteredBatches = remember(batches, isCoach, selectedCoachId) {
            batches.filter { b ->
                val batchCoachId = b.text("coachId")
                isCoach || selectedCoachId.isBlank() || batchCoachId.isBlank() || batchCoachId == selectedCoachId
            }
        }
        LaunchedEffect(filteredBatches) {
            if (selectedBatchId.isBlank() || filteredBatches.none { it.text("id") == selectedBatchId }) {
                selectedBatchId = filteredBatches.firstOrNull()?.text("id").orEmpty()
            }
        }

        AlertDialog(
            onDismissRequest = { if (!isSaving) showCreate = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("New Student Registration Link", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Academy, coach, batch, and course are filled in automatically and cannot be changed by the student.",
                        fontSize = 12.sp,
                        color = GlassPalette.DarkMuted
                    )
                    if (!isCoach) {
                        Text("Coach *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        if (coaches.isEmpty()) {
                            Text("No coaches available yet.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        } else {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                coaches.forEach { c ->
                                    val id = c.text("id")
                                    val label = c.text("fullName").ifBlank { c.text("name") }.ifBlank { "Coach" }
                                    val selected = id == selectedCoachId
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                            .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(8.dp))
                                            .clickable {
                                                selectedCoachId = id
                                                selectedBatchId = ""
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted)
                                    }
                                }
                            }
                        }
                    }
                    Text("Batch *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                    if (filteredBatches.isEmpty()) {
                        Text("No batches available for this selection.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            filteredBatches.forEach { b ->
                                val id = b.text("id")
                                val selected = id == selectedBatchId
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(8.dp))
                                        .clickable { selectedBatchId = id }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(b.text("name").ifBlank { "Batch" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = expiresInDays,
                            onValueChange = { expiresInDays = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Expires (days)") },
                            placeholder = { Text("30") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxRegs,
                            onValueChange = { maxRegs = it.filter { c -> c.isDigit() } },
                            label = { Text("Max Students") },
                            placeholder = { Text("Unlimited") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    errorMsg?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedBatchId.isBlank() || (!isCoach && selectedCoachId.isBlank())) return@Button
                        isSaving = true
                        errorMsg = null
                        val body = buildMap<String, Any> {
                            put("batchId", selectedBatchId)
                            if (!isCoach && selectedCoachId.isNotBlank()) put("coachId", selectedCoachId)
                            expiresInDays.toIntOrNull()?.takeIf { it in 1..365 }?.let { put("expiresInDays", it) }
                            maxRegs.toIntOrNull()?.takeIf { it > 0 }?.let { put("maxRegistrations", it) }
                        }
                        scope.launch {
                            ops.postPath("/api/v1/coach-registration-links", body)
                                .onSuccess {
                                    showCreate = false
                                    reloadNonce++
                                    snackbarHostState.showSnackbar("Registration link created")
                                }
                                .onFailure {
                                    errorMsg = it.message ?: "Failed to create link"
                                }
                            isSaving = false
                        }
                    },
                    enabled = !isSaving && selectedBatchId.isNotBlank() && (isCoach || selectedCoachId.isNotBlank()),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    if (isSaving) CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Create Link", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel", color = GlassPalette.DarkMuted) } }
        )
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Column(modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(innerPadding)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                            Spacer(Modifier.width(10.dp))
                            Text("Registration Links", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(WhatsAppGreen)
                                .clickable { showCreate = true }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("NEW", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                if (links.isEmpty()) {
                    EmptyState(
                        "🔗",
                        "No Registration Links",
                        "Create a link for a batch and send it to students via WhatsApp so they can register directly.",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(links, key = { it.text("id") }) { link ->
                            val id = link.text("id")
                            val batchName = link.text("batchName").ifBlank { "Batch" }
                            val coachName = link.text("coachName")
                            val rawUrl = link.text("registrationUrl").ifBlank {
                                val path = link.text("registrationPath")
                                if (path.startsWith("/")) defaultApiBaseUrl().trimEnd('/') + path else path
                            }
                            val usable = link.flag("usable")
                            val status = link.text("status").ifBlank { if (usable) "ACTIVE" else "INACTIVE" }
                            val regCount = link.count("registrationCount")
                            val maxReg = link.count("maxRegistrations")

                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(Modifier.weight(1f)) {
                                            Text(batchName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                            Text(
                                                listOfNotNull(
                                                    coachName.takeIf { it.isNotBlank() }?.let { "Coach: $it" },
                                                    "Registered: $regCount" + if (maxReg > 0) " / $maxReg" else ""
                                                ).joinToString(" · "),
                                                fontSize = 12.sp,
                                                color = GlassPalette.DarkMuted
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (usable) WhatsAppGreen.copy(alpha = 0.14f) else GlassPalette.SubtleFill)
                                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                        ) {
                                            Text(status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (usable) WhatsAppGreen else GlassPalette.DarkMuted)
                                        }
                                    }

                                    if (rawUrl.isNotBlank()) {
                                        SelectionContainer {
                                            Text(
                                                rawUrl,
                                                fontSize = 11.sp,
                                                color = GlassPalette.ElectricBlue,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Button(
                                            onClick = {
                                                val msg = "Register for $batchName using this secure link: $rawUrl"
                                                    .replace("%", "%25").replace(" ", "%20")
                                                platformNavigator.openUrl("https://wa.me/?text=$msg")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Send to Student", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        IconButton(onClick = {
                                            scope.launch {
                                                ops.postPath("/api/v1/coach-registration-links/$id/regenerate", emptyMap())
                                                    .onSuccess { reloadNonce++; snackbarHostState.showSnackbar("New link generated") }
                                                    .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
                                            }
                                        }) { Icon(Icons.Default.Refresh, "Regenerate", tint = GlassPalette.ElectricBlue) }

                                        OutlinedButton(
                                            onClick = {
                                                val endpoint = if (status.equals("ACTIVE", true)) "deactivate" else "activate"
                                                scope.launch {
                                                    ops.postPath("/api/v1/coach-registration-links/$id/$endpoint", emptyMap())
                                                        .onSuccess { reloadNonce++; snackbarHostState.showSnackbar("Link updated") }
                                                        .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(if (status.equals("ACTIVE", true)) "Disable" else "Enable", fontSize = 11.sp)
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
