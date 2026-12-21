package com.academymanager.shared.presentation.webmodules

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.theme.ThemeController
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val THEME_PRESETS = listOf(
    "ELECTRIC_BLUE" to ("Electric Blue" to "#2563EB"),
    "EMERALD" to ("Emerald Arena" to "#059669"),
    "ROYAL_INDIGO" to ("Royal Indigo" to "#4F46E5"),
    "SUNSET_ORANGE" to ("Sunset Orange" to "#EA580C"),
    "CRIMSON" to ("Crimson Sport" to "#DC2626"),
    "TEAL" to ("Ocean Teal" to "#0D9488")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceSettingsScreen(
    onBack: () -> Unit,
    operationsRepository: OperationsRepository = koinInject()
) {
    var mode by remember { mutableStateOf("light") }
    var presetName by remember { mutableStateOf("ELECTRIC_BLUE") }
    var isSaving by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        operationsRepository.getPath("/api/v1/themes/effective").onSuccess { res ->
            val data = (res["data"] as? Map<*, *>) ?: res
            mode = (data["mode"] as? String)?.lowercase().orEmpty().ifBlank { "light" }
            presetName = (data["presetName"] as? String).orEmpty().ifBlank { "ELECTRIC_BLUE" }
        }
    }

    fun saveTheme(path: String, label: String) {
        val hex = THEME_PRESETS.firstOrNull { it.first == presetName }?.second?.second ?: "#2563EB"
        scope.launch {
            isSaving = true
            val payload = mapOf(
                "presetName" to presetName,
                "mode" to mode,
                "config" to mapOf("primaryColor" to hex, "mode" to mode)
            )
            operationsRepository.putPath(path, payload).onSuccess {
                ThemeController.setDarkMode(mode == "dark")
                snackbar.showSnackbar("$label theme saved")
            }.onFailure {
                snackbar.showSnackbar(it.message ?: "Failed to save theme")
            }
            isSaving = false
        }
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
                    Column {
                        Text("Appearance & Theme", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        Text("Sync theme preferences with web", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.92f) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("DISPLAY MODE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf("light" to "Light Mode", "dark" to "Dark Mode").forEach { (value, label) ->
                                    val selected = mode == value
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                            .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                            .clickable {
                                                mode = value
                                                ThemeController.setDarkMode(value == "dark")
                                            }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(label, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                                    }
                                }
                            }
                        }
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.92f) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("COLOR PRESET", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                THEME_PRESETS.forEach { (code, meta) ->
                                    val selected = presetName == code
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                            .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                                            .clickable { presetName = code }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(meta.first, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { saveTheme("/api/v1/themes/user", "Personal") },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save for My Account", color = Color.White, fontWeight = FontWeight.Bold) }

                    OutlinedButton(
                        onClick = { saveTheme("/api/v1/themes/academy", "Academy") },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Apply as Academy Default", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold) }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                operationsRepository.postPath("/api/v1/themes/reset?scope=USER", emptyMap())
                                    .onSuccess {
                                        mode = "light"
                                        presetName = "ELECTRIC_BLUE"
                                        ThemeController.setDarkMode(false)
                                        snackbar.showSnackbar("Reset to default theme")
                                    }.onFailure { snackbar.showSnackbar(it.message ?: "Reset failed") }
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Reset Theme", color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}
