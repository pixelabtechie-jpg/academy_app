package com.academymanager.shared.presentation.webmodules

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.academymanager.core.common.randomUuid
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
fun WhatsAppImportScreen(
    onBack: () -> Unit,
    operationsRepository: OperationsRepository = koinInject()
) {
    var mode by remember { mutableStateOf("COMMON") }
    var title by remember { mutableStateOf("") }
    var customMessage by remember { mutableStateOf("") }
    var contactsCsv by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf<String?>(null) }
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
                        Text("WhatsApp Import", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        Text("Send WhatsApp to imported contacts", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.92f) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Contact Sheet Template", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            OutlinedButton(
                                onClick = {
                                    platformNavigator.openUrl("${defaultApiBaseUrl()}/api/v1/whatsapp/import/template")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Download Contact Template", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold) }
                        }
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.92f) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("COMMON" to "Common Message", "PERSONALIZED" to "Personalized").forEach { (code, label) ->
                                    val selected = mode == code
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                            .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(12.dp))
                                            .clickable { mode = code }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Campaign Title") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (mode == "COMMON") {
                                OutlinedTextField(
                                    value = customMessage,
                                    onValueChange = { customMessage = it },
                                    label = { Text("Message *") },
                                    minLines = 3,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text("Contacts CSV (Name, Mobile, Message if personalized)", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            OutlinedTextField(
                                value = contactsCsv,
                                onValueChange = { contactsCsv = it },
                                placeholder = { Text("Parent A, 9876543210, Practice at 5 PM") },
                                minLines = 5,
                                maxLines = 10,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val contacts = contactsCsv.lines()
                                        .map { it.trim() }
                                        .filter { it.isNotBlank() && !it.lowercase().startsWith("name,") }
                                        .mapNotNull { line ->
                                            val p = line.split(",").map { it.trim() }
                                            val mobile = p.getOrNull(1)?.filter { it.isDigit() }?.takeLast(10).orEmpty()
                                            if (p[0].isBlank() || mobile.length != 10) return@mapNotNull null
                                            buildMap<String, Any> {
                                                put("name", p[0])
                                                put("mobile", mobile)
                                                p.getOrNull(2)?.takeIf { it.isNotBlank() }?.let { put("message", it) }
                                            }
                                        }
                                    if (contacts.isEmpty()) {
                                        resultText = "No valid contacts found (need Name, 10-digit Mobile)."
                                        return@Button
                                    }
                                    val payload = buildMap<String, Any> {
                                        put("mode", mode)
                                        if (title.isNotBlank()) put("title", title.trim())
                                        if (customMessage.isNotBlank()) put("customMessage", customMessage.trim())
                                        put("contacts", contacts)
                                        put("requestKey", randomUuid())
                                        put("confirmed", true)
                                    }
                                    scope.launch {
                                        isSending = true
                                        operationsRepository.postPath("/api/v1/whatsapp/messages/contacts", payload)
                                            .onSuccess {
                                                resultText = "Queued WhatsApp message to ${contacts.size} contact(s)."
                                                contactsCsv = ""
                                                snackbar.showSnackbar("WhatsApp batch queued")
                                            }.onFailure {
                                                resultText = it.message ?: "Failed to send"
                                                snackbar.showSnackbar(resultText.orEmpty())
                                            }
                                        isSending = false
                                    }
                                },
                                enabled = !isSending && contactsCsv.isNotBlank() && (mode != "COMMON" || customMessage.isNotBlank()),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (isSending) "Sending..." else "Send WhatsApp Batch", color = Color.White, fontWeight = FontWeight.Bold) }
                            resultText?.let { Text(it, fontSize = 12.sp, color = GlassPalette.ElectricBlue, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }
            }
        }
    }
}
