package com.academymanager.shared.presentation.webmodules

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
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
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun StudentAccountsScreen(onBack: () -> Unit) {
    val ops: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var accounts by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var resetResult by remember { mutableStateOf<Pair<String, String>?>(null) }
    var parentsFor by remember { mutableStateOf<Map<*, *>?>(null) }
    var parentsList by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }

    LaunchedEffect(Unit) {
        ops.getPath("/api/v1/student-accounts?size=200")
            .onSuccess { res -> accounts = res.rows("items").ifEmpty { res.rows("content") }.ifEmpty { res.rows("data") } }
            .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed to load student accounts") }
    }

    resetResult?.let { (label, pwd) ->
        AlertDialog(
            onDismissRequest = { resetResult = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Temporary Password", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(label, fontSize = 13.sp, color = GlassPalette.DarkMuted)
                    SelectionContainer {
                        Text(pwd, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ElectricBlue)
                    }
                    Text("Shown only once. Share securely.", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                }
            },
            confirmButton = {
                Button(onClick = { resetResult = null }, colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)) {
                    Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    parentsFor?.let { student ->
        val sid = student.text("studentId").ifBlank { student.text("id") }
        AlertDialog(
            onDismissRequest = { parentsFor = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Linked Parents", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (parentsList.isEmpty()) {
                        Text("No parent accounts linked yet.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                    } else {
                        parentsList.forEach { p ->
                            val pid = p.text("parentUserId").ifBlank { p.text("id") }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(p.text("name").ifBlank { p.text("fullName") }, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    Text(p.text("phone").ifBlank { p.text("email") }, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        ops.deletePath("/api/v1/students/$sid/parents/$pid")
                                            .onSuccess {
                                                parentsList = parentsList.filterNot { it.text("parentUserId").ifBlank { it.text("id") } == pid }
                                                snackbarHostState.showSnackbar("Parent unlinked")
                                            }
                                            .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
                                    }
                                }) { Icon(Icons.Default.Delete, "Unlink", tint = Color(0xFFDC2626)) }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { parentsFor = null }) { Text("Close") } }
        )
    }

    val filtered = remember(accounts, search) {
        if (search.isBlank()) accounts
        else accounts.filter {
            it.text("studentName").contains(search, true) ||
                it.text("fullName").contains(search, true) ||
                it.text("studentUsername").contains(search, true) ||
                it.text("parentUsername").contains(search, true)
        }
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                        Spacer(Modifier.width(10.dp))
                        Text("Student Accounts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search student or username...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                    singleLine = true,
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                )

                if (filtered.isEmpty()) {
                    EmptyState("🔑", "No Accounts Found", "Student and parent login accounts appear here.", modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.text("studentId").ifBlank { it.text("id") } }) { acc ->
                            val sid = acc.text("studentId").ifBlank { acc.text("id") }
                            val name = acc.text("studentName").ifBlank { acc.text("fullName") }
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                    Text(
                                        "Student: ${acc.text("studentUsername").ifBlank { "—" }} · Parent: ${acc.text("parentUsername").ifBlank { "—" }}",
                                        fontSize = 12.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            scope.launch {
                                                ops.postPath("/api/v1/students/$sid/reset-student-password", mapOf("generateTemporary" to true))
                                                    .onSuccess { res ->
                                                        val pwd = res.text("temporaryPassword").ifBlank { res.text("password") }
                                                        resetResult = "$name (Student login)" to pwd.ifBlank { "Reset completed" }
                                                    }
                                                    .onFailure { snackbarHostState.showSnackbar(it.message ?: "Reset failed") }
                                            }
                                        }, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Default.Lock, null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Student Pwd", fontSize = 11.sp)
                                        }
                                        OutlinedButton(onClick = {
                                            scope.launch {
                                                ops.postPath("/api/v1/students/$sid/reset-parent-password", mapOf("generateTemporary" to true))
                                                    .onSuccess { res ->
                                                        val pwd = res.text("temporaryPassword").ifBlank { res.text("password") }
                                                        resetResult = "$name (Parent login)" to pwd.ifBlank { "Reset completed" }
                                                    }
                                                    .onFailure { snackbarHostState.showSnackbar(it.message ?: "Reset failed") }
                                            }
                                        }, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Default.Lock, null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Parent Pwd", fontSize = 11.sp)
                                        }
                                    }
                                    Text(
                                        text = "Manage Linked Parents →",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ElectricBlue,
                                        modifier = Modifier.clickable {
                                            scope.launch {
                                                ops.getPath("/api/v1/students/$sid/parents")
                                                    .onSuccess { res ->
                                                        parentsList = res.rows("items").ifEmpty { res.rows("data") }.ifEmpty { res.rows("content") }
                                                        parentsFor = acc
                                                    }
                                                    .onFailure { snackbarHostState.showSnackbar(it.message ?: "Unable to load parents") }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
