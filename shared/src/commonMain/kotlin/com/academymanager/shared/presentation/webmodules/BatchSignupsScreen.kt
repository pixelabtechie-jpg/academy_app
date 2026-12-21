package com.academymanager.shared.presentation.webmodules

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun BatchSignupsScreen(
    onBack: () -> Unit,
    operationsRepository: OperationsRepository = koinInject()
) {
    var signups by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var filterStatus by remember { mutableStateOf("ALL") }
    var isLoading by remember { mutableStateOf(true) }
    var rejectTargetId by remember { mutableStateOf<String?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }

    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newParent by remember { mutableStateOf("") }
    var newNotes by remember { mutableStateOf("") }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            isLoading = true
            val qs = if (filterStatus == "ALL") "?size=100" else "?status=$filterStatus&size=100"
            operationsRepository.getPath("/api/v1/batch-signups$qs").onSuccess { res ->
                signups = extractRows(res)
            }.onFailure {
                snackbar.showSnackbar(it.message ?: "Failed to load batch signups")
            }
            isLoading = false
        }
    }

    LaunchedEffect(filterStatus) { load() }

    if (rejectTargetId != null) {
        AlertDialog(
            onDismissRequest = { rejectTargetId = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Reject Signup", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Reason") },
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = rejectTargetId ?: return@Button
                        scope.launch {
                            operationsRepository.postPath("/api/v1/batch-signups/$id/reject", mapOf("reason" to rejectReason.trim()))
                                .onSuccess {
                                    rejectTargetId = null
                                    rejectReason = ""
                                    snackbar.showSnackbar("Signup rejected")
                                    load()
                                }.onFailure {
                                    snackbar.showSnackbar(it.message ?: "Reject failed")
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) { Text("Reject", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { rejectTargetId = null }) { Text("Cancel") } }
        )
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("New Batch Signup", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Student Name *") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newPhone, onValueChange = { newPhone = it.filter { c -> c.isDigit() }.take(10) }, label = { Text("Phone *") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newParent, onValueChange = { newParent = it }, label = { Text("Parent Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newNotes, onValueChange = { newNotes = it }, label = { Text("Notes") }, maxLines = 2, shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val payload = buildMap<String, Any> {
                            put("studentName", newName.trim())
                            put("phone", newPhone.trim())
                            if (newParent.isNotBlank()) put("parentName", newParent.trim())
                            if (newNotes.isNotBlank()) put("notes", newNotes.trim())
                        }
                        scope.launch {
                            operationsRepository.postPath("/api/v1/batch-signups", payload)
                                .onSuccess {
                                    showCreateDialog = false
                                    newName = ""; newPhone = ""; newParent = ""; newNotes = ""
                                    snackbar.showSnackbar("Batch signup added")
                                    load()
                                }.onFailure {
                                    snackbar.showSnackbar(it.message ?: "Failed to add signup")
                                }
                        }
                    },
                    enabled = newName.isNotBlank() && newPhone.length >= 10,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) { Text("Save", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).navigationBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Batch Signups", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        Text("${signups.size} request(s)", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { showCreateDialog = true }, modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f))) {
                        Icon(Icons.Default.Add, "Add", tint = Color.White)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL", "PENDING", "ENROLLED", "REJECTED").forEach { st ->
                        val selected = filterStatus == st
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite)
                                .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                                .clickable { filterStatus = st }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(st, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                        }
                    }
                }

                if (isLoading) {
                    LoadingScreen(modifier = Modifier.weight(1f))
                } else if (signups.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        EmptyState(icon = "👥", title = "No batch signups", subtitle = "Incoming batch enrollment requests will appear here")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(signups) { item ->
                            val id = (item["id"] as? String).orEmpty()
                            val name = (item["studentName"] as? String).orEmpty()
                            val phone = (item["phone"] as? String).orEmpty()
                            val batch = (item["batchName"] as? String).orEmpty()
                            val status = (item["status"] as? String).orEmpty().ifBlank { "PENDING" }
                            val notes = (item["notes"] as? String).orEmpty()
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.92f) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp)
                                        Box(
                                            modifier = Modifier.clip(RoundedCornerShape(50)).background(GlassPalette.IceBlue).padding(horizontal = 10.dp, vertical = 3.dp)
                                        ) { Text(status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue) }
                                    }
                                    Text(listOfNotNull(phone.takeIf { it.isNotBlank() }, batch.takeIf { it.isNotBlank() }).joinToString(" · "), fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                    if (notes.isNotBlank()) Text(notes, fontSize = 12.sp, color = GlassPalette.ObsidianBlack.copy(alpha = 0.8f))
                                    if (status == "PENDING") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    scope.launch {
                                                        operationsRepository.postPath("/api/v1/batch-signups/$id/approve", emptyMap())
                                                            .onSuccess {
                                                                snackbar.showSnackbar("Signup approved")
                                                                load()
                                                            }.onFailure { snackbar.showSnackbar(it.message ?: "Approve failed") }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Approve", color = Color.White, fontWeight = FontWeight.Bold) }
                                            OutlinedButton(
                                                onClick = { rejectTargetId = id; rejectReason = "" },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Reject", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold) }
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
