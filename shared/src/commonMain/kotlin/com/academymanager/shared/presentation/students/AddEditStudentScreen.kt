package com.academymanager.shared.presentation.students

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import com.academymanager.shared.presentation.uniforms.UniformConfigStore
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassDatePickerDialog
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.core.common.toFormattedDate
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.text.selection.SelectionContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditStudentScreen(
    studentId: String? = null,
    preselectedBatchId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: StudentViewModel = koinViewModel()
) {
    val state by viewModel.formState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    var showJoiningDatePicker by remember { mutableStateOf(false) }
    var showNextDueDatePicker by remember { mutableStateOf(false) }
    var branchMenuExpanded by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(studentId, preselectedBatchId) {
        if (studentId.isNullOrBlank()) {
            viewModel.initAddStudent(preselectedBatchId)
        } else {
            viewModel.loadStudentForEdit(studentId)
        }
    }

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            viewModel.resetSaveState()
            onNavigateBack()
        }
    }

    state.createdLogin?.let { login ->
        AlertDialog(
            onDismissRequest = {},
            containerColor = GlassPalette.PureWhite,
            title = { Text("Sign-in details", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                SelectionContainer {
                    Text(
                        text = buildList {
                            add("Note these down now. The passwords won't be shown again.")
                            if (login.studentPassword.isNotBlank()) {
                                add("Student\nSign in with: ${login.studentLogin}\nPassword: ${login.studentPassword}")
                            }
                            if (login.parentPassword.isNotBlank()) {
                                add("Parent\nSign in with: ${login.parentLogin}\nPassword: ${login.parentPassword}")
                            }
                        }.joinToString("\n\n"),
                        color = GlassPalette.ObsidianBlack
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::dismissCreatedLogin) {
                    Text("I've noted them", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showDatePicker) {
        GlassDatePickerDialog(
            onDismiss = { showDatePicker = false },
            pattern = "dd/MM/yyyy",
            onDateSelected = viewModel::onDobChange
        )
    }
    if (showJoiningDatePicker) {
        GlassDatePickerDialog(
            onDismiss = { showJoiningDatePicker = false },
            pattern = "dd/MM/yyyy",
            onDateSelected = viewModel::onJoiningDateChange
        )
    }
    if (showNextDueDatePicker) {
        GlassDatePickerDialog(
            onDismiss = { showNextDueDatePicker = false },
            pattern = "yyyy-MM-dd",
            onDateSelected = viewModel::onNextFeeDueDateChange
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
            // Modern Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                        .border(1.dp, GlassPalette.Hairline, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GlassPalette.ObsidianBlack
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = if (studentId.isNullOrBlank()) "Add Student" else "Edit Student",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    Text(
                        text = "Enroll athlete & assign training batches",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                }
            }

            if (state.isLoading) {
                LoadingScreen(modifier = Modifier.weight(1f))
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Card 1: Athlete Information
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        alpha = 0.82f
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "ATHLETE PROFILE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.8.sp
                            )

                            OutlinedTextField(
                                value = state.name,
                                onValueChange = viewModel::onNameChange,
                                label = { Text("Full Name *") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = GlassPalette.ElectricBlue
                                    )
                                },
                                isError = state.nameError != null,
                                supportingText = state.nameError?.let { error -> { Text(error) } },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.phone,
                                onValueChange = viewModel::onPhoneChange,
                                label = { Text("Phone Number *") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = GlassPalette.ElectricBlue
                                    )
                                },
                                isError = state.phoneError != null,
                                supportingText = state.phoneError?.let { error -> { Text(error) } },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = state.dob,
                                    onValueChange = viewModel::onDobChange,
                                    label = { Text("Date of Birth (DD/MM/YYYY)") },
                                    readOnly = true,
                                    trailingIcon = {
                                        IconButton(onClick = { showDatePicker = true }) {
                                            Icon(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = "Pick Date of Birth",
                                                tint = GlassPalette.ElectricBlue
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = studentGlassFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { showDatePicker = true }
                                )
                            }

                            if (state.availableBranches.isNotEmpty()) {
                                val selectedBranchName = state.availableBranches
                                    .firstOrNull { it.first == state.selectedSubAcademyId }
                                    ?.second
                                    .orEmpty()
                                ExposedDropdownMenuBox(
                                    expanded = branchMenuExpanded,
                                    onExpandedChange = { branchMenuExpanded = it },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = selectedBranchName,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Branch / Location") },
                                        placeholder = { Text("Select branch") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = GlassPalette.ElectricBlue
                                            )
                                        },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = branchMenuExpanded)
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = studentGlassFieldColors(),
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = branchMenuExpanded,
                                        onDismissRequest = { branchMenuExpanded = false }
                                    ) {
                                        state.availableBranches.forEach { (id, name) ->
                                            DropdownMenuItem(
                                                text = { Text(name, color = GlassPalette.ObsidianBlack) },
                                                onClick = {
                                                    viewModel.onBranchSelected(id)
                                                    branchMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = state.alternatePhone,
                                onValueChange = viewModel::onAlternatePhoneChange,
                                label = { Text("Alternate Phone") },
                                placeholder = { Text("Alternate number") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = GlassPalette.ElectricBlue
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.residentialAddress,
                                onValueChange = viewModel::onResidentialAddressChange,
                                label = { Text("Residential Address *") },
                                isError = state.addressError != null,
                                supportingText = state.addressError?.let { error -> { Text(error) } },
                                placeholder = { Text("Street, area, city") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = GlassPalette.ElectricBlue
                                    )
                                },
                                maxLines = 2,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.email,
                                onValueChange = viewModel::onEmailChange,
                                label = { Text("Email") },
                                isError = state.emailError != null && state.email.isNotBlank(),
                                placeholder = { Text("student@email.com") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        tint = GlassPalette.ElectricBlue
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "GENDER",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.8.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf("Male", "Female").forEach { g ->
                                    val selected = state.gender.equals(g, ignoreCase = true)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (selected) GlassPalette.ElectricBlue
                                                else GlassPalette.PureWhite.copy(alpha = 0.85f)
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                RoundedCornerShape(50)
                                            )
                                            .clickable { viewModel.onGenderChange(if (selected) "" else g.uppercase()) }
                                            .padding(horizontal = 20.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = g,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = state.bloodGroup,
                                onValueChange = viewModel::onBloodGroupChange,
                                label = { Text("Blood Group") },
                                placeholder = { Text("e.g. O+") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.medicalInfo,
                                onValueChange = viewModel::onMedicalInfoChange,
                                label = { Text("Medical Info") },
                                placeholder = { Text("Allergies, conditions, injuries") },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.additionalInfo,
                                onValueChange = viewModel::onAdditionalInfoChange,
                                label = { Text("Additional Info") },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Card 1b: Parent / Guardian & Fees
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        alpha = 0.82f
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "PARENT / GUARDIAN & FEES",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.8.sp
                            )

                            OutlinedTextField(
                                value = state.parentName,
                                onValueChange = viewModel::onParentNameChange,
                                label = { Text("Parent Name *") },
                                isError = state.parentNameError != null,
                                supportingText = state.parentNameError?.let { error -> { Text(error) } },
                                placeholder = { Text("e.g. Mr. Dixit") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.emergencyContact,
                                onValueChange = viewModel::onEmergencyContactChange,
                                label = { Text("Parent / Emergency Phone *") },
                                isError = state.parentPhoneError != null,
                                supportingText = state.parentPhoneError?.let { error -> { Text(error) } },
                                placeholder = { Text("10 digit phone") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.parentEmail,
                                onValueChange = viewModel::onParentEmailChange,
                                label = { Text("Parent Email") },
                                isError = state.emailError != null && state.parentEmail.isNotBlank(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            state.emailError?.let { error ->
                                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = state.monthlyFee,
                                    onValueChange = viewModel::onMonthlyFeeChange,
                                    label = { Text("Monthly Fees (₹)") },
                                    isError = state.monthlyFeeError != null,
                                    supportingText = state.monthlyFeeError?.let { error -> { Text(error) } },
                                    placeholder = { Text("1500") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = studentGlassFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(
                                        value = state.joiningDate,
                                        onValueChange = viewModel::onJoiningDateChange,
                                        label = { Text("Joining Date") },
                                        placeholder = { Text("DD/MM/YYYY") },
                                        readOnly = true,
                                        trailingIcon = {
                                            IconButton(onClick = { showJoiningDatePicker = true }) {
                                                Icon(
                                                    imageVector = Icons.Default.DateRange,
                                                    contentDescription = "Pick Joining Date",
                                                    tint = GlassPalette.ElectricBlue
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = studentGlassFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clickable { showJoiningDatePicker = true }
                                    )
                                }
                            }
                        }
                    }

                    // Card 1c: App Login & RFID
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        alpha = 0.82f
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "APP ACCESS & RFID",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.8.sp
                            )

                            OutlinedTextField(
                                value = state.loginPassword,
                                onValueChange = viewModel::onLoginPasswordChange,
                                label = { Text("Login Password") },
                                placeholder = { Text("Optional · min 8 characters") },
                                isError = state.loginPasswordError != null,
                                supportingText = state.loginPasswordError?.let { error -> { Text(error) } },
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, null, tint = GlassPalette.ElectricBlue)
                                },
                                trailingIcon = {
                                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Text(
                                            text = if (passwordVisible) "Hide" else "Show",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GlassPalette.ElectricBlue
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.rfidUid,
                                onValueChange = viewModel::onRfidUidChange,
                                label = { Text("RFID Card UID (Optional)") },
                                placeholder = { Text("Scan or type card UID") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = state.admissionNumber,
                                    onValueChange = viewModel::onAdmissionNumberChange,
                                    label = { Text("Admission No.") },
                                    placeholder = { Text("Auto or custom") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = studentGlassFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(
                                        value = state.nextFeeDueDate,
                                        onValueChange = viewModel::onNextFeeDueDateChange,
                                        label = { Text("Next Fee Due") },
                                        placeholder = { Text("YYYY-MM-DD") },
                                        readOnly = true,
                                        trailingIcon = {
                                            IconButton(onClick = { showNextDueDatePicker = true }) {
                                                Icon(
                                                    imageVector = Icons.Default.DateRange,
                                                    contentDescription = "Pick Next Fee Due Date",
                                                    tint = GlassPalette.ElectricBlue
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = studentGlassFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clickable { showNextDueDatePicker = true }
                                    )
                                }
                            }

                            Text(
                                text = "Status",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("ACTIVE" to "Active", "INACTIVE" to "Inactive", "DROPOUT" to "Dropout").forEach { (code, label) ->
                                    val selected = state.status.equals(code, ignoreCase = true)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                            .border(
                                                1.dp,
                                                if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                RoundedCornerShape(50)
                                            )
                                            .clickable { viewModel.onStatusChange(code) }
                                            .padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = state.photoUrl,
                                onValueChange = viewModel::onPhotoUrlChange,
                                label = { Text("Photo URL (Optional)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Done
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = studentGlassFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Card 2: Assign Batches
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        alpha = 0.82f
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "ASSIGN BATCHES",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.8.sp
                            )

                            if (state.availableBatches.isEmpty()) {
                                Text(
                                    text = "No batches available yet. You can assign batches later.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlassPalette.DarkMuted
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    state.availableBatches.forEach { batch ->
                                        val isSelected = batch.id in state.selectedBatchIds
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    if (isSelected) GlassPalette.ElectricBlue
                                                    else GlassPalette.PureWhite.copy(alpha = 0.85f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                    RoundedCornerShape(50)
                                                )
                                                .clickable { viewModel.toggleBatchSelection(batch.id) }
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = "${AcademySportIcon(batch.sport)} ${batch.name}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else GlassPalette.ObsidianBlack
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!state.isEditMode) {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Assign Uniform Fee",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = GlassPalette.ObsidianBlack
                                        )
                                        Text(
                                            text = "Automatically assign uniform fee on registration",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                    Switch(
                                        checked = state.assignUniformFee,
                                        onCheckedChange = viewModel::onAssignUniformFeeChange,
                                        colors = SwitchDefaults.colors(checkedTrackColor = GlassPalette.ElectricBlue)
                                    )
                                }

                                if (state.assignUniformFee) {
                                    OutlinedTextField(
                                        value = state.uniformAmount,
                                        onValueChange = viewModel::onUniformAmountChange,
                                        label = { Text("Uniform Fee Amount (₹)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = glassTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Text(
                                        text = "Uniform Size",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.DarkMuted
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        UniformConfigStore.sizes.forEach { sz ->
                                            val selected = state.uniformSize == sz
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                                    .border(
                                                        1.dp,
                                                        if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable { viewModel.onUniformSizeChange(sz) }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = sz,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Paid at registration",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = GlassPalette.ObsidianBlack
                                        )
                                        Switch(
                                            checked = state.uniformPaidNow,
                                            onCheckedChange = viewModel::onUniformPaidNowChange,
                                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF10B981))
                                        )
                                    }

                                    if (state.uniformPaidNow) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            UniformConfigStore.paymentModes.forEach { mode ->
                                                val selected = state.uniformPaymentMode == mode
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (selected) GlassPalette.IceBlue else GlassPalette.SubtleFill)
                                                        .border(
                                                            1.dp,
                                                            if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                            RoundedCornerShape(8.dp)
                                                        )
                                                        .clickable { viewModel.onUniformPaymentModeChange(mode) }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = mode.replace("_", " "),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (state.error != null) {
                        Text(
                            text = state.error!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = { viewModel.saveStudent() },
                        enabled = !state.isSaving,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (state.isEditMode) "Save Changes" else "Add Student",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun studentGlassFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GlassPalette.ElectricBlue,
    unfocusedBorderColor = GlassPalette.Hairline,
    focusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.92f),
    unfocusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.70f),
    focusedTextColor = GlassPalette.ObsidianBlack,
    unfocusedTextColor = GlassPalette.ObsidianBlack
)
