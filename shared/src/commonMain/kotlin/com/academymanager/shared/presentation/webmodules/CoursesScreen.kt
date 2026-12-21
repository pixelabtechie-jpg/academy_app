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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.util.count
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun CoursesScreen(onBack: () -> Unit) {
    val ops: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var courses by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var editing by remember { mutableStateOf<Map<*, *>?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableStateOf(0) }

    LaunchedEffect(reloadNonce) {
        ops.getPath("/api/v1/courses?size=100").onSuccess { res ->
            courses = res.rows("items").ifEmpty { res.rows("content") }.ifEmpty { res.rows("data") }
        }
    }

    if (showCreate || editing != null) {
        val target = editing
        var name by remember(target) { mutableStateOf(target?.text("name").orEmpty()) }
        var code by remember(target) { mutableStateOf(target?.text("code").orEmpty()) }
        var weeks by remember(target) { mutableStateOf((target?.count("durationWeeks") ?: 12).takeIf { it > 0 }?.toString() ?: "12") }
        var desc by remember(target) { mutableStateOf(target?.text("description").orEmpty()) }
        AlertDialog(
            onDismissRequest = { showCreate = false; editing = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text(if (target != null) "Edit Course" else "New Course", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Course Name *") }, singleLine = true, colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code *") }, singleLine = true, colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = weeks, onValueChange = { weeks = it.filter { c -> c.isDigit() } }, label = { Text("Duration (weeks)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val payload = buildMap<String, Any> {
                            put("name", name.trim())
                            put("code", code.trim().uppercase())
                            put("durationWeeks", weeks.toIntOrNull() ?: 12)
                            put("status", target?.text("status")?.ifBlank { "ACTIVE" } ?: "ACTIVE")
                            if (desc.isNotBlank()) put("description", desc.trim())
                        }
                        scope.launch {
                            val res = if (target != null) ops.putPath("/api/v1/courses/${target.text("id")}", payload)
                            else ops.postPath("/api/v1/courses", payload)
                            res.onSuccess {
                                showCreate = false
                                editing = null
                                reloadNonce++
                                snackbarHostState.showSnackbar("Course saved")
                            }.onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
                        }
                    },
                    enabled = name.isNotBlank() && code.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false; editing = null }) { Text("Cancel") } }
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
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                            Spacer(Modifier.width(10.dp))
                            Text("Courses", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF10B981))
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

                if (courses.isEmpty()) {
                    EmptyState("📚", "No Courses", "Create training courses and sports tracks for your academy.", modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(courses, key = { it.text("id") }) { c ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${c.text("name")} (${c.text("code")})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text("${c.count("durationWeeks")} weeks · ${c.text("status")}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                        c.text("description").takeIf { it.isNotBlank() }?.let {
                                            Text(it, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                        }
                                    }
                                    IconButton(onClick = { editing = c }) { Icon(Icons.Default.Edit, "Edit", tint = GlassPalette.ElectricBlue) }
                                    IconButton(onClick = {
                                        scope.launch {
                                            ops.deletePath("/api/v1/courses/${c.text("id")}")
                                                .onSuccess { reloadNonce++; snackbarHostState.showSnackbar("Course deleted") }
                                                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
                                        }
                                    }) { Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFDC2626)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
