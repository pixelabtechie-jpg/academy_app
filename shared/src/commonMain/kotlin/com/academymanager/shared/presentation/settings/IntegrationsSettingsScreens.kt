package com.academymanager.shared.presentation.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.WalletPaymentIcon
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import com.academymanager.shared.util.toMonthKey
import com.academymanager.shared.util.today
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val GatewayTeal = Color(0xFF0D9488)
private val WhatsAppGreen = Color(0xFF10B981)
private val InfoBlue = Color(0xFF2563EB)
private val PurpleTint = Color(0xFF7C3AED)
private val PinkTint = Color(0xFFDB2777)
private val AmberTint = Color(0xFFD97706)
private val CyanTint = Color(0xFF0891B2)
private val CrimsonTint = Color(0xFFDC2626)

@Composable
fun PaymentGatewayScreen(
    onBack: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }

    var enabled by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf("TEST") }
    var keyId by remember { mutableStateOf("") }
    var keySecret by remember { mutableStateOf("") }
    var webhookSecret by remember { mutableStateOf("") }
    var showSecret by remember { mutableStateOf(false) }
    var keySecretSet by remember { mutableStateOf(false) }
    var lastTestStatus by remember { mutableStateOf("") }
    var lastTestMessage by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        isLoading = true
        operationsRepository.getPath("/api/v1/academy/payment-gateway")
            .onSuccess { cfg ->
                enabled = cfg["active"] as? Boolean ?: false
                val loadedMode = (cfg["mode"] as? String)?.uppercase().orEmpty()
                if (loadedMode in setOf("TEST", "LIVE")) mode = loadedMode
                keyId = (cfg["keyId"] as? String).orEmpty()
                keySecretSet = cfg["keySecretSet"] as? Boolean ?: false
                lastTestStatus = (cfg["lastTestStatus"] as? String).orEmpty()
                lastTestMessage = (cfg["lastTestMessage"] as? String).orEmpty()
            }
            .onFailure { e ->
                snackbarHostState.showSnackbar(e.message ?: "Failed to load payment gateway settings")
            }
        isLoading = false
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
                IntegrationsHeader(title = "Payment Gateway", onBack = onBack)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Info Banner
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.92f) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GlassPalette.IceBlue.copy(alpha = 0.5f))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(InfoBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("R", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                }
                                Column {
                                    Text("Razorpay Integration", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp)
                                    Text("Accept online fee payments from students", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                }
                            }
                            Text(
                                text = "Students will see a \"Pay Now\" button in their app. Payments go directly to your Razorpay account.",
                                fontSize = 12.sp,
                                color = GlassPalette.ObsidianBlack.copy(alpha = 0.8f)
                            )
                        }
                    }

                    // Enable Online Payments Toggle
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { enabled = !enabled }
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enable Online Payments", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp)
                                Text("Students can pay fees through the app", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { enabled = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = GatewayTeal)
                            )
                        }
                    }

                    // API Credentials Card
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GlassPalette.IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Lock, null, tint = InfoBlue, modifier = Modifier.size(18.dp))
                                }
                                Column {
                                    Text("API Credentials", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp)
                                    Text("From your Razorpay dashboard → Account & Settings → API Keys", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                            }

                            HorizontalDivider(color = GlassPalette.Hairline)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("TEST", "LIVE").forEach { m ->
                                    val selected = mode == m
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                            .clickable { mode = m }
                                            .padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Text(m, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = keyId,
                                onValueChange = {
                                    keyId = it
                                    if (it.startsWith("rzp_live_")) mode = "LIVE"
                                    else if (it.startsWith("rzp_test_")) mode = "TEST"
                                },
                                label = { Text("Key ID") },
                                placeholder = { Text("rzp_live_xxxxxxxxxx") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = keySecret,
                                onValueChange = { keySecret = it },
                                label = { Text("Key Secret") },
                                placeholder = { Text(if (keySecretSet) "Saved (enter to replace)" else "Enter key secret") },
                                singleLine = true,
                                visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    Text(
                                        text = if (showSecret) "Hide" else "Show",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ElectricBlue,
                                        modifier = Modifier
                                            .clickable { showSecret = !showSecret }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = webhookSecret,
                                onValueChange = { webhookSecret = it },
                                label = { Text("Webhook Secret (optional)") },
                                placeholder = { Text("For webhook signature verification") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (lastTestStatus.isNotBlank()) {
                                val ok = lastTestStatus.equals("SUCCESS", ignoreCase = true) || lastTestStatus.equals("PASSED", ignoreCase = true)
                                Text(
                                    text = "Last test: $lastTestStatus" + if (lastTestMessage.isNotBlank()) " · $lastTestMessage" else "",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (ok) WhatsAppGreen else CrimsonTint
                                )
                            }
                        }
                    }

                    // Save Settings Button
                    Button(
                        onClick = {
                            if (keyId.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Enter your Razorpay Key ID") }
                                return@Button
                            }
                            scope.launch {
                                isSaving = true
                                val payload = buildMap<String, Any> {
                                    put("mode", mode)
                                    put("keyId", keyId.trim())
                                    if (keySecret.isNotBlank()) put("keySecret", keySecret.trim())
                                    if (webhookSecret.isNotBlank()) put("webhookSecret", webhookSecret.trim())
                                    put("active", enabled)
                                }
                                operationsRepository.putPath("/api/v1/academy/payment-gateway", payload)
                                    .onSuccess { res ->
                                        keySecretSet = res["keySecretSet"] as? Boolean ?: keySecretSet
                                        val err = (res["activationError"] as? String).orEmpty()
                                        snackbarHostState.showSnackbar(err.ifBlank { "Payment gateway settings saved" })
                                    }
                                    .onFailure { e ->
                                        snackbarHostState.showSnackbar(e.message ?: "Failed to save gateway settings")
                                    }
                                isSaving = false
                            }
                        },
                        enabled = !isLoading && !isSaving,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GatewayTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    // Test Connection Button
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isTesting = true
                                val payload = buildMap<String, Any> {
                                    put("mode", mode)
                                    if (keyId.isNotBlank()) put("keyId", keyId.trim())
                                    if (keySecret.isNotBlank()) put("keySecret", keySecret.trim())
                                }
                                operationsRepository.postPath("/api/v1/academy/payment-gateway/test", payload)
                                    .onSuccess { res ->
                                        val ok = res["success"] as? Boolean ?: false
                                        val msg = (res["message"] as? String).orEmpty()
                                        lastTestStatus = (res["status"] as? String).orEmpty()
                                        lastTestMessage = msg
                                        snackbarHostState.showSnackbar(
                                            msg.ifBlank { if (ok) "Razorpay connection verified" else "Connection test failed" }
                                        )
                                    }
                                    .onFailure { e ->
                                        snackbarHostState.showSnackbar(e.message ?: "Connection test failed")
                                    }
                                isTesting = false
                            }
                        },
                        enabled = !isLoading && !isTesting,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, GatewayTeal),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = GlassPalette.PureWhite,
                            contentColor = GatewayTeal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = GatewayTeal, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Build, null, tint = GatewayTeal, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Connection", color = GatewayTeal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

private enum class WhatsAppTab(val label: String, val icon: ImageVector) {
    SETTINGS("Settings", Icons.Default.Settings),
    SUMMARY("Summary", Icons.Default.Info),
    HISTORY("History", Icons.Default.DateRange)
}

private data class AutomatedMessageOption(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun WhatsAppIntegrationScreen(
    onBack: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(WhatsAppTab.SETTINGS) }
    var isConfigured by remember { mutableStateOf(true) }
    var masterEnabled by remember { mutableStateOf(true) }
    var useOwnMeta by remember { mutableStateOf(false) }
    var metaPhoneNumberId by remember { mutableStateOf("") }
    var metaAccessToken by remember { mutableStateOf("") }

    var recipients by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var messages by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var isLoadingData by remember { mutableStateOf(true) }

    val automationOptions = remember {
        listOf(
            AutomatedMessageOption("feeReminders", "Fee Reminders", "Auto-sent 3 days before fees are due", WalletPaymentIcon, WhatsAppGreen),
            AutomatedMessageOption("paymentConfirmations", "Payment Confirmations", "Sent to students when their fee is marked paid", Icons.Default.CheckCircle, InfoBlue),
            AutomatedMessageOption("rfidCheckinAlerts", "RFID Check-in Alerts", "Notifies parents when students tap in/out via RFID", Icons.Default.Home, PurpleTint),
            AutomatedMessageOption("birthdayWishes", "Birthday Wishes", "Auto-sent to students, parents, and coaches on their birthday", Icons.Default.Star, PinkTint),
            AutomatedMessageOption("coachPaymentReceipts", "Coach Payment Receipts", "Sent to coaches when their payslip is marked paid", Icons.Default.Person, AmberTint),
            AutomatedMessageOption("welcomeMessages", "Welcome Messages", "Sent to new students, parents, and coaches when added", Icons.Default.Face, CyanTint)
        )
    }
    val automatedToggles = remember {
        mutableStateMapOf(
            "feeReminders" to true,
            "paymentConfirmations" to true,
            "rfidCheckinAlerts" to true,
            "birthdayWishes" to true,
            "coachPaymentReceipts" to true,
            "welcomeMessages" to true
        )
    }

    LaunchedEffect(Unit) {
        isLoadingData = true
        operationsRepository.getPath("/api/v1/whatsapp/status")
            .onSuccess { st ->
                isConfigured = st["configured"] as? Boolean ?: true
            }
        operationsRepository.getAcademySettings("default_academy")
            .onSuccess { s ->
                masterEnabled = s["whatsappEnabled"] as? Boolean ?: true
                useOwnMeta = s["whatsappOwnAccount"] as? Boolean ?: false
                metaPhoneNumberId = (s["whatsappPhoneNumberId"] as? String).orEmpty()
                automationOptions.forEach { opt ->
                    (s["wa_${opt.key}"] as? Boolean)?.let { automatedToggles[opt.key] = it }
                }
            }
        recipients = operationsRepository.getPath("/api/v1/whatsapp/recipients?size=100")
            .getOrNull()?.let { it.rows("items").ifEmpty { it.rows("content") } }.orEmpty()
        messages = operationsRepository.getPath("/api/v1/whatsapp/messages?size=100")
            .getOrNull()?.let { it.rows("items").ifEmpty { it.rows("content") } }.orEmpty()
        isLoadingData = false
    }

    fun persistWhatsAppSettings(toast: String) {
        scope.launch {
            val payload = buildMap<String, Any> {
                put("whatsappEnabled", masterEnabled)
                put("whatsappOwnAccount", useOwnMeta)
                if (metaPhoneNumberId.isNotBlank()) put("whatsappPhoneNumberId", metaPhoneNumberId.trim())
                if (metaAccessToken.isNotBlank()) put("whatsappAccessToken", metaAccessToken.trim())
                automationOptions.forEach { opt ->
                    put("wa_${opt.key}", automatedToggles[opt.key] == true)
                }
            }
            operationsRepository.saveAcademySettings("default_academy", payload)
                .onSuccess { snackbarHostState.showSnackbar(toast) }
                .onFailure { e -> snackbarHostState.showSnackbar(e.message ?: "Failed to save WhatsApp settings") }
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
                IntegrationsHeader(title = "WhatsApp Integration", onBack = onBack)

                // 3-Tab Switcher: Settings | Summary | History
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WhatsAppTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) WhatsAppGreen.copy(alpha = 0.16f) else GlassPalette.PureWhite.copy(alpha = 0.85f))
                                .border(
                                    1.dp,
                                    if (selected) WhatsAppGreen.copy(alpha = 0.45f) else GlassPalette.Hairline,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedTab = tab }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) WhatsAppGreen else GlassPalette.DarkMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) WhatsAppGreen else GlassPalette.DarkMuted
                            )
                        }
                    }
                }

                when (selectedTab) {
                    WhatsAppTab.SETTINGS -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Live Status Banner
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.92f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(WhatsAppGreen.copy(alpha = 0.10f))
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isConfigured) WhatsAppGreen else AmberTint)
                                    )
                                    Column {
                                        Text(
                                            text = if (isConfigured) "WhatsApp service is live" else "WhatsApp service ready",
                                            fontWeight = FontWeight.Bold,
                                            color = GlassPalette.ObsidianBlack,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Configured and managed on your behalf",
                                            fontSize = 11.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                }
                            }

                            Text("YOUR ACADEMY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            masterEnabled = !masterEnabled
                                            persistWhatsAppSettings(if (masterEnabled) "WhatsApp messages enabled" else "WhatsApp messages paused")
                                        }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(WhatsAppGreen.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Phone, null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Send WhatsApp messages", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                        Text("Master switch for this academy. Turn off to silence all WhatsApp messages.", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Switch(
                                        checked = masterEnabled,
                                        onCheckedChange = {
                                            masterEnabled = it
                                            persistWhatsAppSettings(if (it) "WhatsApp messages enabled" else "WhatsApp messages paused")
                                        },
                                        colors = SwitchDefaults.colors(checkedTrackColor = WhatsAppGreen)
                                    )
                                }
                            }

                            Text("WHATSAPP ACCOUNT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "Choose whose WhatsApp Business account sends messages. Use our shared account (default), or connect your own Meta Business credentials.",
                                        fontSize = 12.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                    WhatsAppAccountRadioCard(
                                        selected = !useOwnMeta,
                                        title = "Use shared account",
                                        subtitle = "Messages route through our centralized number. No setup needed.",
                                        onClick = { useOwnMeta = false }
                                    )
                                    WhatsAppAccountRadioCard(
                                        selected = useOwnMeta,
                                        title = "Use my own Meta Business account",
                                        subtitle = "You provide your phone_number_id + access_token. Messages send from your number, no platform per-msg charge.",
                                        onClick = { useOwnMeta = true }
                                    )

                                    AnimatedVisibility(visible = useOwnMeta) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedTextField(
                                                value = metaPhoneNumberId,
                                                onValueChange = { metaPhoneNumberId = it },
                                                label = { Text("Phone Number ID") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = glassTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            OutlinedTextField(
                                                value = metaAccessToken,
                                                onValueChange = { metaAccessToken = it },
                                                label = { Text("Meta Access Token") },
                                                singleLine = true,
                                                visualTransformation = PasswordVisualTransformation(),
                                                shape = RoundedCornerShape(14.dp),
                                                colors = glassTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            persistWhatsAppSettings(
                                                if (!useOwnMeta) "Switched to shared WhatsApp account" else "Meta Business account saved"
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                    ) {
                                        Text(
                                            text = if (!useOwnMeta) "Switch to Shared Account" else "Save Meta Credentials",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Text("AUTOMATED MESSAGES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Turn off any message type you don't want sent automatically. Helpful for controlling WhatsApp message costs.",
                                        fontSize = 12.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                    automationOptions.forEachIndexed { idx, opt ->
                                        if (idx > 0) HorizontalDivider(color = GlassPalette.Hairline)
                                        val isOn = automatedToggles[opt.key] == true
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    automatedToggles[opt.key] = !isOn
                                                    persistWhatsAppSettings("${opt.title} ${if (!isOn) "enabled" else "disabled"}")
                                                }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(opt.tint.copy(alpha = 0.12f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(opt.icon, null, tint = opt.tint, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(opt.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                                Text(opt.subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                            }
                                            Switch(
                                                checked = isOn,
                                                onCheckedChange = {
                                                    automatedToggles[opt.key] = it
                                                    persistWhatsAppSettings("${opt.title} ${if (it) "enabled" else "disabled"}")
                                                },
                                                colors = SwitchDefaults.colors(checkedTrackColor = WhatsAppGreen)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    WhatsAppTab.SUMMARY -> {
                        val todayKey = today().toString()
                        val monthKey = today().toMonthKey()
                        val deliveredRecipients = remember(recipients) {
                            recipients.filter { it.text("status").uppercase() in setOf("SENT", "DELIVERED", "READ") }
                        }
                        val todayCount = remember(deliveredRecipients, todayKey) {
                            deliveredRecipients.count {
                                val ts = it.text("sentAt").ifBlank { it.text("createdAt") }
                                ts.startsWith(todayKey)
                            }
                        }
                        val monthCount = remember(deliveredRecipients, monthKey) {
                            deliveredRecipients.count {
                                val ts = it.text("sentAt").ifBlank { it.text("createdAt") }
                                ts.startsWith(monthKey)
                            }
                        }
                        val allTimeCount = deliveredRecipients.size

                        fun statsForAction(matchTokens: List<String>): Triple<Int, Int, Int> {
                            val matchingMsgs = messages.filter { m ->
                                val code = m.text("actionCode").ifBlank { m.text("messageType") }.uppercase()
                                matchTokens.any { token -> token in code }
                            }
                            val all = matchingMsgs.sumOf { (it["sentCount"] as? Number)?.toInt() ?: (it["deliveredCount"] as? Number)?.toInt() ?: 0 }
                            val mCount = matchingMsgs.filter { it.text("createdAt").startsWith(monthKey) }
                                .sumOf { (it["sentCount"] as? Number)?.toInt() ?: (it["deliveredCount"] as? Number)?.toInt() ?: 0 }
                            val tCount = matchingMsgs.filter { it.text("createdAt").startsWith(todayKey) }
                                .sumOf { (it["sentCount"] as? Number)?.toInt() ?: (it["deliveredCount"] as? Number)?.toInt() ?: 0 }
                            return Triple(tCount, mCount, all)
                        }

                        val breakdownRows = remember(messages, todayKey, monthKey) {
                            listOf(
                                Triple("Fee Reminders", Icons.Default.Notifications to WhatsAppGreen, statsForAction(listOf("FEE_PENDING", "REMINDER"))),
                                Triple("Payment Confirmations", Icons.Default.CheckCircle to InfoBlue, statsForAction(listOf("PAYMENT_CONFIRMATION"))),
                                Triple("RFID Check-in Alerts", Icons.Default.Home to PurpleTint, statsForAction(listOf("ATTENDANCE", "RFID"))),
                                Triple("Birthday Wishes", Icons.Default.Star to PinkTint, statsForAction(listOf("BIRTHDAY"))),
                                Triple("Coach Payment Receipts", Icons.Default.Person to AmberTint, statsForAction(listOf("COACH_PAY"))),
                                Triple("Welcome Messages", Icons.Default.Face to CyanTint, statsForAction(listOf("WELCOME"))),
                                Triple("Other (broadcasts, custom)", Icons.Default.Info to GlassPalette.DarkMuted, statsForAction(listOf("GENERAL", "CUSTOM", "TOURNAMENT", "LEAVE")))
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SummaryKpiBox("$todayCount", "TODAY", WhatsAppGreen, Modifier.weight(1f))
                                SummaryKpiBox("$monthCount", "THIS MONTH", InfoBlue, Modifier.weight(1f))
                                SummaryKpiBox("$allTimeCount", "ALL TIME", PurpleTint, Modifier.weight(1f))
                            }
                            Text(
                                text = "Counts include only delivered/sent messages.",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Text("BY MESSAGE TYPE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.8.sp)
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    breakdownRows.forEachIndexed { idx, (label, iconPair, counts) ->
                                        if (idx > 0) HorizontalDivider(color = GlassPalette.Hairline)
                                        val (icon, tint) = iconPair
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(tint.copy(alpha = 0.12f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                                Text("${counts.first} today · ${counts.second} this month", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                            }
                                            Text("${counts.third}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = tint)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    WhatsAppTab.HISTORY -> {
                        if (isLoadingData) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = WhatsAppGreen)
                            }
                        } else if (recipients.isEmpty()) {
                            EmptyState(
                                icon = "💬",
                                title = "No WhatsApp History",
                                subtitle = "Sent WhatsApp messages will appear here.",
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(recipients) { rec ->
                                    val name = rec.text("studentName").ifBlank { rec.text("recipientName").ifBlank { "Unknown" } }
                                    val phone = rec.text("phone")
                                    val status = rec.text("status").uppercase().ifBlank { "SENT" }
                                    val rawDate = rec.text("sentAt").ifBlank { rec.text("createdAt") }.take(10)
                                    val dateDisplay = if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(rawDate)) {
                                        val parts = rawDate.split("-")
                                        "${parts[2]}/${parts[1]}/${parts[0]}"
                                    } else rawDate
                                    val statusColor = when (status) {
                                        "FAILED" -> CrimsonTint
                                        "QUEUED", "PENDING" -> AmberTint
                                        else -> WhatsAppGreen
                                    }

                                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(statusColor.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (status == "FAILED") Icons.Default.Warning else Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = statusColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = name,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GlassPalette.ObsidianBlack,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (phone.isNotBlank()) {
                                                    Text(phone, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                                }
                                            }
                                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                if (dateDisplay.isNotBlank()) {
                                                    Text(dateDisplay, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(statusColor.copy(alpha = 0.14f))
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = statusColor)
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
    }
}

@Composable
private fun IntegrationsHeader(title: String, onBack: () -> Unit) {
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun WhatsAppAccountRadioCard(
    selected: Boolean,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) WhatsAppGreen.copy(alpha = 0.08f) else GlassPalette.CoolWhite)
            .border(
                1.dp,
                if (selected) WhatsAppGreen.copy(alpha = 0.5f) else GlassPalette.Hairline,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = WhatsAppGreen),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
        }
    }
}

@Composable
private fun SummaryKpiBox(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, cornerRadius = 18.dp, alpha = 0.90f) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color.copy(alpha = 0.08f))
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.5.sp)
        }
    }
}
