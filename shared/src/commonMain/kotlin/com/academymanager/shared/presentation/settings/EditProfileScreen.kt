package com.academymanager.shared.presentation.settings

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassDatePickerDialog
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    var userId by remember { mutableStateOf("") }
    var originalEmail by remember { mutableStateOf("") }
    var nameEditable by remember { mutableStateOf(true) }
    var roleLabel by remember { mutableStateOf("Owner") }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var showDobPicker by remember { mutableStateOf(false) }

    var passwordExpanded by remember { mutableStateOf(true) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val operationsRepository: OperationsRepository = koinInject()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getPath("/api/v1/users/me")
            .onSuccess { me ->
                userId = (me["id"] as? String).orEmpty()
                fullName = (me["fullName"] as? String).orEmpty()
                val loadedEmail = (me["email"] as? String).orEmpty()
                email = loadedEmail
                originalEmail = loadedEmail
                phone = (me["phone"] as? String).orEmpty()
                dob = (me["dateOfBirth"] as? String).orEmpty()
                nameEditable = (me["nameEditable"] as? Boolean) ?: true
                (me["role"] as? String)?.takeIf { it.isNotBlank() }?.let { r ->
                    roleLabel = r.lowercase().replaceFirstChar { c -> c.uppercase() }
                }
            }
            .onFailure {
                operationsRepository.getPath("/api/v1/auth/me").onSuccess { me ->
                    userId = (me["id"] as? String).orEmpty()
                    fullName = (me["fullName"] as? String).orEmpty()
                    val loadedEmail = (me["email"] as? String).orEmpty()
                    email = loadedEmail
                    originalEmail = loadedEmail
                    phone = (me["phone"] as? String).orEmpty()
                }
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(
                            Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue))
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
                            Text("Edit Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable {
                                    scope.launch {
                                        if (fullName.isBlank()) {
                                            snackbarHostState.showSnackbar("Full name is required")
                                            return@launch
                                        }
                                        val emailChanged = email.trim().isNotBlank() &&
                                            !email.trim().equals(originalEmail.trim(), ignoreCase = true)
                                        val updateErr = operationsRepository.putPath(
                                            "/api/v1/users/me",
                                            buildMap {
                                                put("fullName", fullName.trim())
                                                if (phone.isNotBlank()) put("phone", phone.trim())
                                                if (dob.trim().matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                                    put("dateOfBirth", dob.trim())
                                                }
                                                if (emailChanged) {
                                                    put("email", email.trim())
                                                    if (currentPassword.isNotBlank()) {
                                                        put("currentPassword", currentPassword)
                                                    }
                                                }
                                            }
                                        ).exceptionOrNull()
                                        if (updateErr == null && emailChanged) {
                                            originalEmail = email.trim()
                                        }

                                        if (currentPassword.isNotBlank() || newPassword.isNotBlank()) {
                                            if (newPassword.length < 8) {
                                                snackbarHostState.showSnackbar("New password must be at least 8 characters")
                                                return@launch
                                            }
                                            if (newPassword != confirmPassword) {
                                                snackbarHostState.showSnackbar("New passwords do not match")
                                                return@launch
                                            }
                                            val pwdErr = operationsRepository.postPath(
                                                "/api/v1/auth/change-password",
                                                mapOf("currentPassword" to currentPassword, "newPassword" to newPassword)
                                            ).exceptionOrNull()
                                            if (pwdErr != null) {
                                                snackbarHostState.showSnackbar(pwdErr.message ?: "Failed to change password")
                                                return@launch
                                            }
                                            currentPassword = ""
                                            newPassword = ""
                                            confirmPassword = ""
                                            if (updateErr != null) {
                                                snackbarHostState.showSnackbar("Password changed, but your details weren't saved: ${updateErr.message ?: "please try again"}")
                                                return@launch
                                            }
                                        }
                                        snackbarHostState.showSnackbar(
                                            if (updateErr == null) "Profile saved" else updateErr.message ?: "Failed to update profile"
                                        )
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text("Save", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                    // Avatar + Role
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .clip(CircleShape)
                                    .background(GlassPalette.ElectricBlue)
                                    .border(3.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString(""),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(GlassPalette.PureWhite)
                                    .border(1.dp, GlassPalette.Hairline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Edit, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(14.dp))
                            }
                        }
                        Text("Tap to change photo", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(GlassPalette.IceBlue)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(roleLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                        }
                    }

                    // BASIC INFORMATION
                    Text("BASIC INFORMATION", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.6.sp)
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name") },
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = GlassPalette.ElectricBlue) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Default.Email, null, tint = GlassPalette.ElectricBlue) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                                label = { Text("Phone Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, null, tint = GlassPalette.ElectricBlue) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = dob,
                                    onValueChange = { dob = it },
                                    label = { Text("Date of Birth") },
                                    placeholder = { Text("YYYY-MM-DD") },
                                    readOnly = true,
                                    leadingIcon = { Icon(Icons.Default.DateRange, null, tint = Color(0xFFDC2626)) },
                                    trailingIcon = {
                                        IconButton(onClick = { showDobPicker = true }) {
                                            Icon(Icons.Default.DateRange, contentDescription = "Pick Date of Birth", tint = GlassPalette.ElectricBlue)
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(modifier = Modifier.matchParentSize().clickable { showDobPicker = true })
                            }
                            if (showDobPicker) {
                                GlassDatePickerDialog(
                                    onDismiss = { showDobPicker = false },
                                    pattern = "yyyy-MM-dd",
                                    onDateSelected = { dob = it }
                                )
                            }
                        }
                    }

                    // Change Password
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { passwordExpanded = !passwordExpanded },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Change Password", fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue, fontSize = 15.sp)
                                }
                                Icon(
                                    imageVector = if (passwordExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = GlassPalette.ElectricBlue
                                )
                            }

                            AnimatedVisibility(visible = passwordExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = currentPassword,
                                        onValueChange = { currentPassword = it },
                                        label = { Text("Current Password") },
                                        placeholder = { Text("Current password") },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = glassTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = newPassword,
                                        onValueChange = { newPassword = it },
                                        label = { Text("New Password") },
                                        placeholder = { Text("Min 6 characters") },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = glassTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = confirmPassword,
                                        onValueChange = { confirmPassword = it },
                                        label = { Text("Confirm New Password") },
                                        placeholder = { Text("Repeat new password") },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = glassTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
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
