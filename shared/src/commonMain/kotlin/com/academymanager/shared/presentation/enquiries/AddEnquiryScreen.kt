package com.academymanager.shared.presentation.enquiries

import com.academymanager.core.common.toFormattedDate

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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.Sport
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.core.common.currentTimeMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class EnquiryViewModel constructor(
    private val batchRepository: BatchRepository,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _batches = MutableStateFlow<List<Batch>>(emptyList())
    val batches: StateFlow<List<Batch>> = _batches.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    private var academyId: String = "default_academy"

    init {
        viewModelScope.launch {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            academyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
            batchRepository.getBatches(academyId)
                .catch { _saveError.value = it.message ?: "Couldn't load batches" }
                .collect { _batches.value = it }
        }
    }

    fun submitEnquiry(
        sport: String,
        batchId: String,
        batchName: String,
        name: String,
        phone: String,
        email: String,
        dateMillis: Long,
        notes: String
    ) {
        // Backend (POST /api/v1/enquiries) requires fullName and phone. It has no batch or
        // enquiry-date fields, so those are kept in the notes.
        if (name.isBlank() || phone.isBlank()) {
            _saveError.value = "Name and phone are required"
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            _saveError.value = null
            val noteLines = listOfNotNull(
                batchName.trim().takeIf { it.isNotEmpty() }?.let { "Batch: $it" },
                "Enquiry date: ${dateMillis.toFormattedDate("dd MMM yyyy")}",
                notes.trim().takeIf { it.isNotEmpty() }
            )
            val payload = buildMap<String, Any> {
                put("fullName", name.trim())
                put("phone", phone.trim())
                if (email.isNotBlank()) put("email", email.trim())
                if (sport.isNotBlank()) put("sport", sport)
                put("status", "NEW")
                put("source", "App")
                put("notes", noteLines.joinToString("\n"))
            }
            operationsRepository.addCollectionItem(academyId, "enquiries", payload)
                .onSuccess { _saveSuccess.value = true }
                .onFailure { e -> _saveError.value = e.message ?: "Failed to save enquiry" }
            _isSaving.value = false
        }
    }

    fun clearSaveError() {
        _saveError.value = null
    }

    fun resetSaveSuccess() {
        _saveSuccess.value = false
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEnquiryScreen(
    batchId: String? = null,
    onBack: () -> Unit,
    viewModel: EnquiryViewModel = koinViewModel()
) {
    val batches by viewModel.batches.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val saveError by viewModel.saveError.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val availableSports = remember {
        listOf(Sport.CRICKET, Sport.FOOTBALL, Sport.BADMINTON, Sport.TENNIS, Sport.SWIMMING)
    }

    var selectedSport by remember { mutableStateOf(Sport.CRICKET) }
    var selectedBatch by remember { mutableStateOf<Batch?>(null) }
    var batchMenuExpanded by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var enquiryDateMillis by remember { mutableLongStateOf(currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(batches, batchId) {
        if (selectedBatch == null && batches.isNotEmpty()) {
            val matched = batches.firstOrNull { it.id == batchId } ?: batches.first()
            selectedBatch = matched
            selectedSport = Sport.entries.firstOrNull {
                it.name.equals(matched.sport, ignoreCase = true)
            } ?: Sport.CRICKET
        }
    }

    LaunchedEffect(saveError) {
        saveError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSaveError()
        }
    }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            snackbarHostState.showSnackbar("Enquiry added successfully")
            viewModel.resetSaveSuccess()
            onBack()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = enquiryDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { enquiryDateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Select", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val formattedDate = remember(enquiryDateMillis) {
        (enquiryDateMillis).toFormattedDate("MMM dd, yyyy")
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Add new enquiry",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        alpha = 0.88f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Sport *
                            Text(
                                text = "Sport *",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                availableSports.forEach { sport ->
                                    val isSelected = selectedSport == sport
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill
                                            )
                                            .clickable { selectedSport = sport }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(AcademySportIcon(sport.name), fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = sport.name.lowercase().replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else GlassPalette.ObsidianBlack
                                        )
                                    }
                                }
                            }

                            // Batch dropdown
                            Text(
                                text = "Batch",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack
                            )
                            Box {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.PureWhite.copy(alpha = 0.88f))
                                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                        .clickable { batchMenuExpanded = true }
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedBatch?.name ?: "Select Batch",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select Batch",
                                        tint = GlassPalette.DarkMuted
                                    )
                                }
                                DropdownMenu(
                                    expanded = batchMenuExpanded,
                                    onDismissRequest = { batchMenuExpanded = false },
                                    modifier = Modifier.background(GlassPalette.PureWhite)
                                ) {
                                    batches.forEach { b ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = b.name,
                                                    color = GlassPalette.ObsidianBlack,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            },
                                            onClick = {
                                                selectedBatch = b
                                                selectedSport = Sport.entries.firstOrNull {
                                                    it.name.equals(b.sport, ignoreCase = true)
                                                } ?: Sport.CRICKET
                                                batchMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Name
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Name") },
                                placeholder = { Text("Student / parent name") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Phone Number
                            Column {
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                                    label = { Text("Phone Number") },
                                    placeholder = { Text("10-digit mobile number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "${phone.length}/10",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassPalette.DarkMuted,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 4.dp, end = 4.dp)
                                )
                            }

                            // Email *
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email *") },
                                placeholder = { Text("Email address") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Date of Enquiry
                            Column {
                                Text(
                                    text = "Date of Enquiry",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ObsidianBlack
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlassPalette.IceBlue)
                                        .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                        .clickable { showDatePicker = true }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formattedDate,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Pick date",
                                        tint = GlassPalette.ElectricBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Notes
                            Column {
                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { if (it.length <= 150) notes = it },
                                    label = { Text("Notes") },
                                    placeholder = { Text("Trial preference, timing, or follow-up details...") },
                                    minLines = 3,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "${notes.length}/150",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassPalette.DarkMuted,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 4.dp, end = 4.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.submitEnquiry(
                                sport = selectedSport.name,
                                batchId = selectedBatch?.id ?: batchId.orEmpty(),
                                batchName = selectedBatch?.name.orEmpty(),
                                name = name,
                                phone = phone,
                                email = email,
                                dateMillis = enquiryDateMillis,
                                notes = notes
                            )
                        },
                        enabled = !isSaving && (email.isNotBlank() || phone.isNotBlank() || name.isNotBlank()),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Add Enquiry", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
