package com.academymanager.shared.presentation.auth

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.Surface
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.platform.PickedMediaFile
import com.academymanager.shared.platform.rememberPlatformMediaPicker
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private val AcademyTypes = listOf(
    "Cricket",
    "Football",
    "Badminton",
    "Tennis",
    "Basketball",
    "Swimming",
    "Table Tennis",
    "Skating",
    "Taekwondo",
    "Martial Arts",
    "Fitness",
    "Multi-Sport",
    "Other"
)

private val EmeraldSuccess = Color(0xFF10B981)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GetStartedScreen(
    onBack: () -> Unit,
    @Suppress("UNUSED_PARAMETER") viewModel: AuthViewModel = koinViewModel()
) {
    val operationsRepository: OperationsRepository = koinInject()
    val scope = rememberCoroutineScope()

    // Academy details
    var academyName by remember { mutableStateOf("") }
    var academyType by remember { mutableStateOf("") }
    var showTypeMenu by remember { mutableStateOf(false) }
    var address by remember { mutableStateOf("") }
    var stateName by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var officialEmail by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var pickedLogo by remember { mutableStateOf<PickedMediaFile?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val logoPicker = rememberPlatformMediaPicker(
        onPicked = { files ->
            val img = files.firstOrNull() ?: return@rememberPlatformMediaPicker
            when {
                img.isVideo -> errorMessage = "Academy logo must be an image (PNG, JPG or WEBP)."
                img.bytes.size > 2 * 1024 * 1024 -> errorMessage = "Academy logo must be 2 MB or smaller."
                else -> {
                    errorMessage = null
                    pickedLogo = img
                }
            }
        },
        onError = { msg -> errorMessage = msg }
    )

    // Owner details
    var ownerName by remember { mutableStateOf("") }
    var ownerMobile by remember { mutableStateOf("") }
    var ownerEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Additional details
    var studentCount by remember { mutableStateOf("") }
    var coachCount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // Receipt shown after submission
    var receiptRef by remember { mutableStateOf<String?>(null) }
    var receiptStatus by remember { mutableStateOf("PENDING") }
    var receiptMessage by remember { mutableStateOf("") }

    // Track status dialog
    var showStatusDialog by remember { mutableStateOf(false) }
    var statusPrefillRef by remember { mutableStateOf("") }
    var statusPrefillEmail by remember { mutableStateOf("") }

    if (receiptRef != null) {
        val refId = receiptRef!!
        Dialog(onDismissRequest = {}) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GlassPalette.PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(EmeraldSuccess.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccess),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Text(
                        text = "Registration Submitted!",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = GlassPalette.ObsidianBlack
                    )
                    Text(
                        text = receiptMessage.ifBlank {
                            "The platform team will review your request before activating your academy."
                        },
                        fontSize = 13.sp,
                        color = GlassPalette.DarkMuted,
                        textAlign = TextAlign.Center
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.IceBlue)
                            .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "REFERENCE NUMBER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.DarkMuted,
                            letterSpacing = 0.8.sp
                        )
                        SelectionContainer {
                            Text(
                                text = refId,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlassPalette.ElectricBlue
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFFEF3C7))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Status: $receiptStatus",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }

                    Text(
                        text = "Please save this reference number to track your approval status using $ownerEmail.",
                        fontSize = 11.sp,
                        color = GlassPalette.DarkMuted,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                statusPrefillRef = refId
                                statusPrefillEmail = ownerEmail
                                receiptRef = null
                                showStatusDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Track Status", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                receiptRef = null
                                onBack()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Back to Sign In", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showStatusDialog) {
        var refInput by remember(statusPrefillRef) { mutableStateOf(statusPrefillRef) }
        var emailInput by remember(statusPrefillEmail, ownerEmail) { mutableStateOf(statusPrefillEmail.ifBlank { ownerEmail }) }
        var isChecking by remember { mutableStateOf(false) }
        var statusResult by remember { mutableStateOf<String?>(null) }
        var statusError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { if (!isChecking) showStatusDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Track Registration Status", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Enter the Reference Number and Owner Email from your registration receipt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                    OutlinedTextField(
                        value = refInput,
                        onValueChange = { refInput = it },
                        label = { Text("Reference Number") },
                        placeholder = { Text("e.g. REG-2026-0001") },
                        singleLine = true,
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Owner Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (statusError != null) {
                        Text(statusError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    if (statusResult != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassPalette.IceBlue)
                                .padding(12.dp)
                        ) {
                            Text(statusResult!!, color = GlassPalette.ObsidianBlack, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ref = refInput.trim()
                        val em = emailInput.trim()
                        if (ref.isBlank() || em.isBlank()) {
                            statusError = "Enter both Reference Number and Owner Email."
                            return@Button
                        }
                        isChecking = true
                        statusError = null
                        statusResult = null
                        scope.launch {
                            operationsRepository.getPath(
                                "/api/v1/public/academy-registrations/status?referenceId=$ref&email=$em"
                            ).onSuccess { res ->
                                val st = (res["status"] as? String).orEmpty()
                                val name = (res["academyName"] as? String).orEmpty()
                                val reason = (res["rejectionReason"] as? String).orEmpty()
                                val login = (res["loginEmail"] as? String).orEmpty()
                                statusResult = buildString {
                                    if (name.isNotBlank()) append("Academy: $name\n")
                                    append("Status: $st")
                                    if (login.isNotBlank()) append("\nLogin: $login")
                                    if (reason.isNotBlank()) append("\nReason: $reason")
                                }
                            }.onFailure { err ->
                                statusError = err.message ?: "Unable to fetch registration status"
                            }
                            isChecking = false
                        }
                    },
                    enabled = !isChecking,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    if (isChecking) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Check", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStatusDialog = false }) {
                    Text("Close", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    LightGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GlassPalette.PureWhite.copy(alpha = 0.88f))
                            .border(1.dp, GlassPalette.Hairline, CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to sign in", tint = GlassPalette.ObsidianBlack)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Back to sign in",
                        style = MaterialTheme.typography.labelLarge,
                        color = GlassPalette.DarkMuted,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onBack() }
                    )
                }
                Text(
                    text = "Track Status",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ElectricBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GlassPalette.IceBlue)
                        .clickable {
                            statusPrefillRef = ""
                            statusPrefillEmail = ownerEmail
                            showStatusDialog = true
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Register a new academy",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    Text(
                        text = "Tell us about your academy. The platform team reviews every request before the academy is activated.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                }

                // 1. Academy Details
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle(Icons.Default.Place, "Academy details")

                        OutlinedTextField(
                            value = academyName,
                            onValueChange = { academyName = it },
                            label = { Text("Academy name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = academyType.ifBlank { "" },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Academy type *") },
                                placeholder = { Text("Choose a type") },
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showTypeMenu = true }
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showTypeMenu = true }
                            )
                            DropdownMenu(
                                expanded = showTypeMenu,
                                onDismissRequest = { showTypeMenu = false },
                                containerColor = GlassPalette.PureWhite
                            ) {
                                AcademyTypes.forEach { t ->
                                    DropdownMenuItem(
                                        text = { Text(t, color = GlassPalette.ObsidianBlack) },
                                        onClick = {
                                            academyType = t
                                            showTypeMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Address *") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = stateName,
                                onValueChange = { stateName = it },
                                label = { Text("State *") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = district,
                                onValueChange = { district = it },
                                label = { Text("District *") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City *") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = pincode,
                                onValueChange = { pincode = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("Pincode *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = contactNumber,
                            onValueChange = { contactNumber = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                            label = { Text("Contact number *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = officialEmail,
                            onValueChange = { officialEmail = it },
                            label = { Text("Official email *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = website,
                            onValueChange = { website = it },
                            label = { Text("Website (optional)") },
                            placeholder = { Text("www.example.com") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Academy logo (optional)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = GlassPalette.ObsidianBlack
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.SubtleFill)
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                    .clickable { logoPicker.pickImageOrVideo() }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = pickedLogo?.fileName ?: "Choose an image",
                                    fontSize = 13.sp,
                                    fontWeight = if (pickedLogo != null) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (pickedLogo != null) GlassPalette.ObsidianBlack else GlassPalette.DarkMuted,
                                    modifier = Modifier.weight(1f)
                                )
                                if (pickedLogo != null) {
                                    Text(
                                        text = "Remove",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.clickable { pickedLogo = null }
                                    )
                                } else {
                                    Text(
                                        text = "Browse",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ElectricBlue
                                    )
                                }
                            }
                            Text(
                                text = "PNG, JPG or WEBP, up to 2 MB",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }
                }

                // 2. Owner Details
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle(Icons.Default.Person, "Owner details")
                        Text(
                            text = "The owner signs in with this email once the academy is approved.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )

                        OutlinedTextField(
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            label = { Text("Full name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = ownerMobile,
                            onValueChange = { ownerMobile = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                            label = { Text("Mobile number *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = ownerEmail,
                            onValueChange = { ownerEmail = it },
                            label = { Text("Email *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password *") },
                            supportingText = { Text("At least 8 characters with letters and numbers", fontSize = 11.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm password *") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 3. Additional Details
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle(Icons.Default.Info, "Additional details")

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = studentCount,
                                onValueChange = { studentCount = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Number of students") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = coachCount,
                                onValueChange = { coachCount = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Number of coaches") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { if (it.length <= 2000) description = it },
                            label = { Text("About the academy") },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Footer Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            statusPrefillRef = ""
                            statusPrefillEmail = ownerEmail
                            showStatusDialog = true
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Track status",
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.ObsidianBlack,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            val err = when {
                                academyName.isBlank() -> "Academy name is required."
                                academyType.isBlank() -> "Choose an academy type."
                                address.isBlank() -> "Address is required."
                                stateName.isBlank() -> "State is required."
                                district.isBlank() -> "District is required."
                                city.isBlank() -> "City is required."
                                !Regex("^[1-9][0-9]{5}$").matches(pincode.trim()) -> "Pincode must be 6 digits."
                                contactNumber.filter { it.isDigit() }.length < 10 -> "Enter a valid contact number."
                                !officialEmail.contains("@") -> "Enter a valid official email."
                                ownerName.isBlank() -> "Owner full name is required."
                                ownerMobile.filter { it.isDigit() }.length < 10 -> "Enter a valid owner mobile number."
                                !ownerEmail.contains("@") -> "Enter a valid owner email."
                                password.length < 8 -> "Password must be at least 8 characters."
                                password != confirmPassword -> "Passwords do not match."
                                else -> null
                            }
                            if (err != null) {
                                errorMessage = err
                                return@Button
                            }
                            errorMessage = null
                            isSubmitting = true
                            val payload = buildMap<String, Any> {
                                put("academyName", academyName.trim())
                                put("academyType", academyType.trim())
                                put("address", address.trim())
                                put("state", stateName.trim())
                                put("district", district.trim())
                                put("city", city.trim())
                                put("pincode", pincode.trim())
                                put("contactNumber", contactNumber.trim())
                                put("officialEmail", officialEmail.trim())
                                if (website.isNotBlank()) put("website", website.trim())
                                put("ownerName", ownerName.trim())
                                put("ownerMobile", ownerMobile.trim())
                                put("ownerEmail", ownerEmail.trim())
                                put("password", password)
                                put("confirmPassword", confirmPassword)
                                studentCount.toIntOrNull()?.let { put("studentCount", it) }
                                coachCount.toIntOrNull()?.let { put("coachCount", it) }
                                if (description.isNotBlank()) put("description", description.trim())
                            }
                            scope.launch {
                                val logo = pickedLogo
                                val callResult = if (logo != null) {
                                    operationsRepository.submitMultipartJson(
                                        path = "/api/v1/public/academy-registrations",
                                        data = payload,
                                        fileFieldName = "logo",
                                        bytes = logo.bytes,
                                        fileName = logo.fileName,
                                        mimeType = logo.mimeType
                                    )
                                } else {
                                    operationsRepository.postPath("/api/v1/public/academy-registrations", payload)
                                }
                                callResult
                                    .onSuccess { res ->
                                        val ref = (res["referenceId"] as? String).orEmpty().ifBlank { "PENDING" }
                                        receiptRef = ref
                                        receiptStatus = (res["status"] as? String).orEmpty().ifBlank { "PENDING" }
                                        receiptMessage = (res["message"] as? String).orEmpty()
                                    }
                                    .onFailure { e ->
                                        errorMessage = e.message ?: "Failed to submit academy registration"
                                    }
                                isSubmitting = false
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1.25f)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Submit for approval",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(GlassPalette.IceBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = GlassPalette.ObsidianBlack
        )
    }
}
