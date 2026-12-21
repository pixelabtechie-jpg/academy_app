package com.academymanager.shared.presentation.webmodules

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.Composable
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
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.data.remote.defaultApiBaseUrl
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.platform.rememberPlatformNavigator
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun StudentBulkImportScreen(
    onBack: () -> Unit,
    operationsRepository: OperationsRepository = koinInject()
) {
    var csvInput by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val platformNavigator = rememberPlatformNavigator()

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
                    Column {
                        Text("Student Bulk Import", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        Text("Download template or import CSV rows", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.92f) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("1. Download Excel Template", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text("Use the official column format before uploading or pasting.", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            OutlinedButton(
                                onClick = {
                                    platformNavigator.openUrl("${defaultApiBaseUrl()}/api/v1/students/import/template?format=xlsx")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Download Template (.xlsx)", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold) }
                        }
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.92f) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("2. Paste Student Rows (CSV)", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text("Format per line: Name, Phone, ParentName, ParentPhone, MonthlyFee", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            OutlinedTextField(
                                value = csvInput,
                                onValueChange = { csvInput = it },
                                placeholder = { Text("Aarav Sharma, 9876543210, Raj Sharma, 9876543211, 2500") },
                                minLines = 6,
                                maxLines = 12,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val students = csvInput.lines()
                                        .map { it.trim() }
                                        .filter { it.isNotBlank() && !it.lowercase().startsWith("name,") }
                                        .mapNotNull { line ->
                                            val parts = line.split(",").map { it.trim() }
                                            if (parts.size < 2 || parts[0].isBlank()) return@mapNotNull null
                                            buildMap<String, Any> {
                                                put("name", parts[0])
                                                put("phone", parts[1].filter { it.isDigit() }.takeLast(10))
                                                parts.getOrNull(2)?.takeIf { it.isNotBlank() }?.let { put("parentName", it) }
                                                parts.getOrNull(3)?.filter { it.isDigit() }?.takeLast(10)?.takeIf { it.length == 10 }?.let { put("parentPhone", it) }
                                                parts.getOrNull(4)?.toDoubleOrNull()?.let { put("monthlyFee", it) }
                                            }
                                        }
                                    if (students.isEmpty()) {
                                        statusText = "No valid student rows found."
                                        return@Button
                                    }
                                    scope.launch {
                                        isImporting = true
                                        operationsRepository.postPath("/api/v1/students/import", mapOf("students" to students))
                                            .onSuccess {
                                                statusText = "Imported ${students.size} student row(s) successfully."
                                                csvInput = ""
                                                snackbar.showSnackbar("Bulk import completed")
                                            }
                                            .onFailure {
                                                statusText = it.message ?: "Import failed"
                                                snackbar.showSnackbar(statusText.orEmpty())
                                            }
                                        isImporting = false
                                    }
                                },
                                enabled = !isImporting && csvInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (isImporting) "Importing..." else "Import Students", color = Color.White, fontWeight = FontWeight.Bold) }
                            statusText?.let {
                                Text(it, fontSize = 12.sp, color = GlassPalette.ElectricBlue, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
