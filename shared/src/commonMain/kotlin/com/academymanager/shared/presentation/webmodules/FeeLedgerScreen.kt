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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val EmeraldOk = Color(0xFF10B981)
private val CrimsonBad = Color(0xFFDC2626)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeeLedgerScreen(onBack: () -> Unit) {
    val ops: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var students by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var pendingAdjustments by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var selectedStudent by remember { mutableStateOf<Map<*, *>?>(null) }
    var ledger by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var studentQuery by remember { mutableStateOf("") }
    var showAdjustDialog by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableStateOf(0) }

    LaunchedEffect(reloadNonce) {
        ops.getCollectionItems("default_academy", "students").onSuccess { students = it }
        ops.getPath("/api/v1/fees/adjustments/pending").onSuccess { res ->
            pendingAdjustments = res.rows("items").ifEmpty { res.rows("data") }.ifEmpty { res.rows("content") }
        }
    }

    LaunchedEffect(selectedStudent, reloadNonce) {
        val sid = selectedStudent?.text("id").orEmpty()
        if (sid.isNotBlank()) {
            ops.getPath("/api/v1/fees/students/$sid/ledger")
                .onSuccess { ledger = it }
                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed to load ledger") }
        } else {
            ledger = null
        }
    }

    if (showAdjustDialog && selectedStudent != null) {
        var type by remember { mutableStateOf("DISCOUNT") }
        var amountText by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        var isSaving by remember { mutableStateOf(false) }
        val types = listOf("DISCOUNT", "CONCESSION", "WAIVER", "DUE_REDUCTION", "DUE_INCREASE")
        AlertDialog(
            onDismissRequest = { if (!isSaving) showAdjustDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("New Fee Adjustment", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        types.forEach { t ->
                            val selected = type == t
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                    .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(8.dp))
                                    .clickable { type = t }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(t.replace("_", " "), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason") },
                        singleLine = false,
                        minLines = 2,
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sid = selectedStudent!!.text("id")
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt <= 0.0) {
                            scope.launch { snackbarHostState.showSnackbar("Enter a valid amount") }
                            return@Button
                        }
                        isSaving = true
                        scope.launch {
                            ops.postPath(
                                "/api/v1/fees/students/$sid/adjustments",
                                buildMap<String, Any> {
                                    put("adjustmentType", type)
                                    put("amount", amt)
                                    if (reason.isNotBlank()) put("reason", reason.trim())
                                }
                            ).onSuccess {
                                showAdjustDialog = false
                                reloadNonce++
                                snackbarHostState.showSnackbar("Adjustment submitted")
                            }.onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
                            isSaving = false
                        }
                    },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    if (isSaving) CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdjustDialog = false }) { Text("Cancel", color = GlassPalette.DarkMuted) }
            }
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
                            Text("Fee Ledger", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1)
                        }
                        if (selectedStudent != null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(EmeraldOk)
                                    .clickable { showAdjustDialog = true }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Adjust", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (pendingAdjustments.isNotEmpty()) {
                        item {
                            Text("Pending Approvals (${pendingAdjustments.size})", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        }
                        items(pendingAdjustments, key = { it.text("id") }) { adj ->
                            val adjId = adj.text("id")
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, alpha = 0.90f) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${adj.text("adjustmentType").replace("_", " ")} · ₹${adj.amount("amount").toLong()}", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                        Text(adj.text("studentName").ifBlank { adj.text("reason") }, fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                    }
                                    IconButton(onClick = {
                                        scope.launch {
                                            ops.postPath("/api/v1/fees/adjustments/$adjId/approve", emptyMap())
                                                .onSuccess { reloadNonce++; snackbarHostState.showSnackbar("Approved") }
                                                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
                                        }
                                    }) { Icon(Icons.Default.Check, "Approve", tint = EmeraldOk) }
                                    IconButton(onClick = {
                                        scope.launch {
                                            ops.postPath("/api/v1/fees/adjustments/$adjId/reject", emptyMap())
                                                .onSuccess { reloadNonce++; snackbarHostState.showSnackbar("Rejected") }
                                                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
                                        }
                                    }) { Icon(Icons.Default.Close, "Reject", tint = CrimsonBad) }
                                }
                            }
                        }
                    }

                    if (selectedStudent == null) {
                        item {
                            OutlinedTextField(
                                value = studentQuery,
                                onValueChange = { studentQuery = it },
                                placeholder = { Text("Search student to open ledger...") },
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                                singleLine = true,
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        val matches = students.filter {
                            studentQuery.isBlank() || it.text("fullName").contains(studentQuery, true) || it.text("name").contains(studentQuery, true)
                        }
                        if (matches.isEmpty()) {
                            item { EmptyState("🧾", "No Students", "No matching students found.") }
                        } else {
                            items(matches, key = { it.text("id") }) { st ->
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth().clickable { selectedStudent = st },
                                    cornerRadius = 16.dp,
                                    alpha = 0.90f
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(st.text("fullName").ifBlank { st.text("name") }, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                            Text(st.text("phone"), fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                        }
                                        Text("Open →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.92f) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(selectedStudent!!.text("fullName").ifBlank { selectedStudent!!.text("name") }, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
                                        val sum = ledger?.get("summary") as? Map<*, *>
                                        if (sum != null) {
                                            Text(
                                                "Paid: ₹${sum.amount("totalPaid").toLong()} · Due: ₹${sum.amount("totalPending").toLong()}",
                                                fontSize = 12.sp,
                                                color = GlassPalette.ElectricBlue,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    OutlinedButton(onClick = { selectedStudent = null }) { Text("Change") }
                                }
                            }
                        }
                        val txns = ledger?.rows("transactions").orEmpty()
                        if (txns.isEmpty()) {
                            item { EmptyState("📒", "No Ledger Entries", "Tap + Adjust to add a discount, concession, or waiver.") }
                        } else {
                            items(txns) { t ->
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, alpha = 0.88f) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(t.text("type").replace("_", " ").ifBlank { t.text("description") }, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(t.text("notes").ifBlank { t.text("createdAt").take(10) }, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                        }
                                        Text("₹${t.amount("amount").toLong()}", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ElectricBlue)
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
