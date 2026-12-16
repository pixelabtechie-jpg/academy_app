package com.academymanager.shared.presentation.settings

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.WalletPaymentIcon
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.flow.firstOrNull
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private val EmeraldSuccess = Color(0xFF10B981)

class AcademySettingsViewModel constructor(
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    /** Current backend settings; null until loaded. */
    private val _settings = MutableStateFlow<Map<String, Any?>?>(null)
    val settings: StateFlow<Map<String, Any?>?> = _settings.asStateFlow()

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError.asStateFlow()

    init {
        viewModelScope.launch {
            operationsRepository.getAcademySettings(academyId())
                .onSuccess { _settings.value = it }
                .onFailure { e -> _loadError.value = e.message ?: "Failed to load academy settings" }
        }
    }

    private suspend fun academyId(): String {
        val profile = getCurrentUserProfileUseCase().firstOrNull()
        return profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
    }

    /** [onResult] gets null on success, or the error message. */
    fun saveSettings(payload: Map<String, Any>, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            operationsRepository.saveAcademySettings(academyId(), payload)
                .onSuccess { onResult(null) }
                .onFailure { e -> onResult(e.message ?: "Failed to save academy settings") }
        }
    }
}

@Composable
fun AcademySettingsScreen(
    onBack: () -> Unit,
    onNavigateToSkillManagement: () -> Unit = {},
    viewModel: AcademySettingsViewModel = koinViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var academyName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var academyEmail by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var billingName by remember { mutableStateOf("") }
    var billingAddress by remember { mutableStateOf("") }
    var showRazorpayDialog by remember { mutableStateOf(false) }
    var rzpEnabled by remember { mutableStateOf(false) }
    var rzpKeyId by remember { mutableStateOf("") }
    var rzpKeySecret by remember { mutableStateOf("") }

    // Fill the form from the backend so saving never overwrites real settings with blanks.
    val loadedSettings by viewModel.settings.collectAsState()
    val loadError by viewModel.loadError.collectAsState()
    LaunchedEffect(loadError) {
        loadError?.let { snackbarHostState.showSnackbar(it) }
    }

    val sportsList = remember {
        mutableStateListOf(
            "Shooting", "Badminton", "Tennis", "Table Tennis", "Squash",
            "Cricket", "Swimming", "Football", "Pickleball", "Gymnastics",
            "Basketball", "Hockey", "Taekwondo", "Weight Loss & Fitness",
            "Strength & Conditioning", "CrossFit", "KABADDI"
        )
    }
    val enabledSports = remember {
        mutableStateMapOf<String, Boolean>().apply {
            put("Cricket", true)
        }
    }
    var customSportInput by remember { mutableStateOf("") }

    var dueDay by remember { mutableIntStateOf(1) }

    LaunchedEffect(loadedSettings) {
        loadedSettings?.let { s ->
            fun str(key: String) = (s[key] as? String).orEmpty()
            academyName = str("academyName")
            phoneNumber = str("contactPhone")
            academyEmail = str("contactEmail")
            address = str("address")
            billingName = str("billingName")
            billingAddress = str("billingAddress")
            rzpEnabled = s["paymentGatewayEnabled"] as? Boolean ?: false
            rzpKeyId = str("razorpayKeyId")
            (s["dueDay"] as? Number)?.toInt()?.takeIf { it in 1..28 }?.let { dueDay = it }
            val serverSports = (s["sports"] as? List<*>)?.mapNotNull { it as? String }?.filter { it.isNotBlank() }
            if (serverSports != null) {
                enabledSports.clear()
                serverSports.forEach { sp ->
                    if (sportsList.none { it.equals(sp, ignoreCase = true) }) sportsList.add(sp)
                    val matchedKey = sportsList.firstOrNull { it.equals(sp, ignoreCase = true) } ?: sp
                    enabledSports[matchedKey] = true
                }
            }
        }
    }
    var lateFee by remember { mutableStateOf("0") }
    var discount3M by remember { mutableStateOf("0") }
    var discount6M by remember { mutableStateOf("0") }
    var discount12M by remember { mutableStateOf("0") }

    val customIncomeCategories = remember { mutableStateListOf<String>() }
    val customExpenseCategories = remember { mutableStateListOf<String>() }
    var incomeCatInput by remember { mutableStateOf("") }
    var expenseCatInput by remember { mutableStateOf("") }

    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (showRazorpayDialog) {
        AlertDialog(
            onDismissRequest = { showRazorpayDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Razorpay Settings", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Enable Online Payments", fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                        Switch(
                            checked = rzpEnabled,
                            onCheckedChange = { rzpEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = GlassPalette.ElectricBlue
                            )
                        )
                    }
                    OutlinedTextField(
                        value = rzpKeyId,
                        onValueChange = { rzpKeyId = it },
                        label = { Text("Razorpay Key ID") },
                        placeholder = { Text("rzp_test_...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rzpKeySecret,
                        onValueChange = { rzpKeySecret = it },
                        label = { Text("Razorpay Key Secret") },
                        placeholder = { Text("Leave blank to keep existing secret") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val payload = buildMap<String, Any> {
                        put("paymentGatewayEnabled", rzpEnabled)
                        if (rzpKeyId.isNotBlank()) put("razorpayKeyId", rzpKeyId.trim())
                        if (rzpKeySecret.isNotBlank()) put("razorpayKeySecret", rzpKeySecret.trim())
                    }
                    showRazorpayDialog = false
                    viewModel.saveSettings(payload) { err ->
                        scope.launch {
                            snackbarHostState.showSnackbar(err ?: "Razorpay settings saved")
                        }
                    }
                }) {
                    Text("Save", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRazorpayDialog = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    infoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text(title, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text(body, color = GlassPalette.DarkMuted) },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) {
                    Text("OK", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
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
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Academy Settings",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable(enabled = loadedSettings != null) {
                                    viewModel.saveSettings(
                                        mapOf(
                                            "name" to academyName,
                                            "phone" to phoneNumber,
                                            "email" to academyEmail,
                                            "address" to address,
                                            "billingName" to billingName,
                                            "billingAddress" to billingAddress,
                                            "dueDay" to dueDay,
                                            "sports" to enabledSports.filterValues { it }.keys.toList()
                                        )
                                    ) { error ->
                                        scope.launch { snackbarHostState.showSnackbar(error ?: "Academy settings saved") }
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("SAVE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // ACADEMY LOGO & SIGNATURE
                    SettingsSectionHeader("ACADEMY LOGO")
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(GlassPalette.ElectricBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("BC", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(GlassPalette.PureWhite)
                                    .border(1.dp, GlassPalette.Hairline, CircleShape)
                                    .clickable {
                                        infoDialog = "Academy Logo" to "Logo upload is synced with your academy profile."
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Edit, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    SettingsSectionHeader("SIGNATURE / ACADEMY SEAL")
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                infoDialog = "Academy Seal" to "Upload a signature or seal to appear on fee receipts."
                            },
                        cornerRadius = 18.dp,
                        alpha = 0.85f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Edit, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Tap to upload signature or seal", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                            Text("Appears on generated fee receipts & certificates", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                    }

                    // ACADEMY INFO
                    SettingsSectionHeader("ACADEMY INFO")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = academyName,
                                onValueChange = { academyName = it },
                                label = { Text("Academy Name") },
                                leadingIcon = { Icon(Icons.Default.Home, null, tint = GlassPalette.ElectricBlue) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { phoneNumber = it.filter { c -> c.isDigit() }.take(10) },
                                label = { Text("Phone Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, null, tint = GlassPalette.ElectricBlue) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = academyEmail,
                                onValueChange = { academyEmail = it },
                                label = { Text("Academy Email") },
                                leadingIcon = { Icon(Icons.Default.Email, null, tint = GlassPalette.ElectricBlue) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("Address") },
                                leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = GlassPalette.ElectricBlue) },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // RECEIPT DETAILS
                    SettingsSectionHeader("RECEIPT DETAILS")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = billingName,
                                onValueChange = { billingName = it },
                                label = { Text("Billing Name") },
                                placeholder = { Text("Registered entity / billing name (optional)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = billingAddress,
                                onValueChange = { billingAddress = it },
                                label = { Text("Billing Address") },
                                placeholder = { Text("Receipt billing address") },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // COMMUNICATION, PAYMENT GATEWAY, WHATSAPP
                    SettingsSectionHeader("COMMUNICATION & INTEGRATIONS")
                    SettingsNavTile(
                        icon = Icons.Default.Notifications,
                        title = "Manage Parameters",
                        subtitle = "Custom message variables & templates",
                        tint = EmeraldSuccess,
                        onClick = { infoDialog = "Communication Parameters" to "Templates and variables are active." }
                    )
                    SettingsNavTile(
                        icon = WalletPaymentIcon,
                        title = "Razorpay Settings",
                        subtitle = if (rzpEnabled && rzpKeyId.isNotBlank()) "Enabled · $rzpKeyId" else "Configure online payment gateway",
                        tint = GlassPalette.ElectricBlue,
                        onClick = { showRazorpayDialog = true }
                    )
                    SettingsNavTile(
                        icon = Icons.Default.Phone,
                        title = "WhatsApp Automation",
                        subtitle = "Automated fee reminders & welcome messages",
                        tint = EmeraldSuccess,
                        onClick = { infoDialog = "WhatsApp Automation" to "Automated fee reminders are ready." }
                    )

                    // SPORTS
                    SettingsSectionHeader("SPORTS")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            sportsList.forEach { sport ->
                                val isOn = enabledSports[sport] == true
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isOn) GlassPalette.DangerTint else GlassPalette.CoolWhite)
                                        .clickable { enabledSports[sport] = !isOn }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(AcademySportIcon(sport), fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = sport,
                                        modifier = Modifier.weight(1f),
                                        fontWeight = if (isOn) FontWeight.Bold else FontWeight.Medium,
                                        color = GlassPalette.ObsidianBlack,
                                        fontSize = 14.sp
                                    )
                                    Switch(
                                        checked = isOn,
                                        onCheckedChange = { enabledSports[sport] = it },
                                        colors = SwitchDefaults.colors(checkedTrackColor = GlassPalette.ElectricBlue)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customSportInput,
                                    onValueChange = { customSportInput = it },
                                    placeholder = { Text("Add custom sport (e.g. Chess)", fontSize = 12.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (customSportInput.isNotBlank()) {
                                            val name = customSportInput.trim()
                                            if (!sportsList.contains(name)) sportsList.add(name)
                                            enabledSports[name] = true
                                            customSportInput = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlassPalette.ElectricBlue)
                                ) {
                                    Icon(Icons.Default.Add, "Add Sport", tint = Color.White)
                                }
                            }
                        }
                    }

                    SettingsNavTile(
                        icon = Icons.Default.Star,
                        title = "Skill Management",
                        subtitle = "Manage assessment skills for each sport",
                        tint = Color(0xFFF59E0B),
                        onClick = onNavigateToSkillManagement
                    )

                    // FEE SETTINGS
                    SettingsSectionHeader("FEE SETTINGS")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Due Day (Day of Month)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 5, 10, 15, 20, 25).forEach { day ->
                                    val selected = dueDay == day
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                            .clickable { dueDay = day }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$day",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = lateFee,
                                onValueChange = { lateFee = it.filter { c -> c.isDigit() } },
                                label = { Text("Late Fee (₹/day)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // PAYMENT DURATION DISCOUNTS
                    SettingsSectionHeader("PAYMENT DURATION DISCOUNTS")
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = discount3M,
                                onValueChange = { discount3M = it.filter { c -> c.isDigit() } },
                                label = { Text("3 Months discount (%)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = discount6M,
                                onValueChange = { discount6M = it.filter { c -> c.isDigit() } },
                                label = { Text("6 Months discount (%)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = discount12M,
                                onValueChange = { discount12M = it.filter { c -> c.isDigit() } },
                                label = { Text("12 Months discount (%)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // CUSTOM INCOME & EXPENSE CATEGORIES
                    SettingsSectionHeader("CUSTOM INCOME CATEGORIES")
                    CategoryAdderCard(
                        input = incomeCatInput,
                        onInputChange = { incomeCatInput = it },
                        placeholder = "e.g. Gear Rental",
                        items = customIncomeCategories,
                        onAdd = {
                            if (incomeCatInput.isNotBlank()) {
                                customIncomeCategories.add(incomeCatInput.trim())
                                incomeCatInput = ""
                            }
                        }
                    )

                    SettingsSectionHeader("CUSTOM EXPENSE CATEGORIES")
                    CategoryAdderCard(
                        input = expenseCatInput,
                        onInputChange = { expenseCatInput = it },
                        placeholder = "e.g. Ground Rent",
                        items = customExpenseCategories,
                        onAdd = {
                            if (expenseCatInput.isNotBlank()) {
                                customExpenseCategories.add(expenseCatInput.trim())
                                expenseCatInput = ""
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = GlassPalette.DarkMuted,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun SettingsNavTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        alpha = 0.88f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
        }
    }
}

@Composable
private fun CategoryAdderCard(
    input: String,
    onInputChange: (String) -> Unit,
    placeholder: String,
    items: List<String>,
    onAdd: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    placeholder = { Text(placeholder, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onAdd,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassPalette.ElectricBlue)
                ) {
                    Icon(Icons.Default.Add, "Add", tint = Color.White)
                }
            }
            if (items.isEmpty()) {
                Text("No custom categories yet", fontSize = 11.sp, color = GlassPalette.DarkMuted)
            } else {
                items.forEach { cat ->
                    Text("• $cat", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                }
            }
        }
    }
}
