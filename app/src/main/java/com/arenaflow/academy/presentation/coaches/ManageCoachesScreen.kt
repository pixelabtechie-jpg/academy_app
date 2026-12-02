package com.arenaflow.academy.presentation.coaches

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenaflow.academy.core.ui.components.EmptyState
import com.arenaflow.academy.core.ui.components.GlassCard
import com.arenaflow.academy.core.ui.components.GlassPalette
import com.arenaflow.academy.core.ui.components.LightGlassBackdrop
import com.arenaflow.academy.domain.model.Coach
import com.arenaflow.academy.domain.model.Sport
import com.arenaflow.academy.domain.repository.CoachRepository
import com.arenaflow.academy.domain.usecase.GetCurrentUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManageCoachesUiState(
    val coaches: List<Coach> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val statusMessage: String? = null
) {
    val filteredCoaches: List<Coach>
        get() = if (searchQuery.isBlank()) coaches else coaches.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.phone.contains(searchQuery, ignoreCase = true)
        }
}

@HiltViewModel
class CoachManagementViewModel @Inject constructor(
    private val coachRepository: CoachRepository,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageCoachesUiState())
    val uiState: StateFlow<ManageCoachesUiState> = _uiState.asStateFlow()

    private var academyId = "default_academy"

    init {
        loadCoaches()
    }

    private fun loadCoaches() {
        viewModelScope.launch {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            academyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
            coachRepository.getCoaches(academyId)
                .catch { emit(emptyList()) }
                .collect { list ->
                    _uiState.update { it.copy(coaches = list, isLoading = false) }
                }
        }
    }

    fun onSearchQueryChange(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun addCoach(name: String, phone: String) {
        if (name.isBlank() || phone.isBlank()) return
        viewModelScope.launch {
            val newCoach = Coach(
                id = "",
                academyId = academyId,
                name = name.trim(),
                phone = phone.trim(),
                batchIds = emptyList(),
                salary = 0.0
            )
            coachRepository.addCoach(newCoach)
            _uiState.update { it.copy(statusMessage = "$name added as coach") }
        }
    }

    fun removeCoach(coach: Coach) {
        viewModelScope.launch {
            coachRepository.deleteCoach(academyId, coach.id)
            _uiState.update { it.copy(statusMessage = "${coach.name} removed") }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCoachesScreen(
    onBack: () -> Unit,
    openAddDirectly: Boolean = false,
    viewModel: CoachManagementViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showAddSheet by remember { mutableStateOf(openAddDirectly) }
    var dialogInfo by remember { mutableStateOf<Pair<String, String>?>(null) }

    dialogInfo?.let { (title, msg) ->
        AlertDialog(
            onDismissRequest = { dialogInfo = null },
            containerColor = Color.White,
            title = { Text(title, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text(msg, color = GlassPalette.DarkMuted) },
            confirmButton = {
                TextButton(onClick = { dialogInfo = null }) {
                    Text("OK", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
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
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                            .border(1.dp, GlassPalette.Hairline, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = GlassPalette.ObsidianBlack
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Manage Coaches",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlassPalette.ObsidianBlack
                        )
                        Text(
                            text = "${state.coaches.size} coaches in your academy",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            dialogInfo = "Invite Coach" to "Share your academy code so coaches can sign in via the Coach / Owner tab."
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GlassPalette.Hairline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = GlassPalette.ObsidianBlack
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Invite", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { showAddSheet = true },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 3-Column Summary Strip (Active | Inactive | Total)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CoachStatPill("Active", state.coaches.size.toString(), true, Modifier.weight(1f))
                CoachStatPill("Inactive", "0", false, Modifier.weight(1f))
                CoachStatPill("Total", state.coaches.size.toString(), false, Modifier.weight(1f))
            }

            // Frosted Glass Search Bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                placeholder = { Text("Search coaches...", color = GlassPalette.MutedSlate) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = GlassPalette.ElectricBlue)
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = GlassPalette.DarkMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GlassPalette.ElectricBlue,
                    unfocusedBorderColor = GlassPalette.Hairline,
                    focusedContainerColor = Color.White.copy(alpha = 0.92f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.78f),
                    focusedTextColor = GlassPalette.ObsidianBlack,
                    unfocusedTextColor = GlassPalette.ObsidianBlack
                )
            )

            if (state.filteredCoaches.isEmpty()) {
                EmptyState(
                    icon = "🧢",
                    title = "No coaches yet",
                    subtitle = "Tap + Add above to onboard your first coach."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.filteredCoaches, key = { it.id }) { coach ->
                        CoachGlassCard(
                            coach = coach,
                            onEdit = {
                                dialogInfo = "Edit ${coach.name}" to "Coach profile editing is enabled for ${coach.name}."
                            },
                            onPermissions = {
                                dialogInfo = "Permissions" to "${coach.name} has Attendance, Batches, and Student View permissions."
                            },
                            onDeactivate = { viewModel.removeCoach(coach) }
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            AddCoachSheetContent(
                onDismiss = { showAddSheet = false },
                onAddCoach = { name, phone ->
                    viewModel.addCoach(name, phone)
                    showAddSheet = false
                }
            )
        }
    }
}

@Composable
private fun CoachStatPill(
    label: String,
    count: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        alpha = 0.84f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = GlassPalette.DarkMuted,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = count,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) GlassPalette.ElectricBlue else GlassPalette.ObsidianBlack
            )
        }
    }
}

@Composable
private fun CoachGlassCard(
    coach: Coach,
    onEdit: () -> Unit,
    onPermissions: () -> Unit,
    onDeactivate: () -> Unit
) {
    val initials = coach.name
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "C" }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        alpha = 0.84f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = coach.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Coach · ${coach.batchIds.size} batches",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.ElectricBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = coach.phone.ifBlank { "No phone" },
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GlassPalette.IceBlue)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Active",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ElectricBlue
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CoachActionChip(Icons.Default.Edit, "Edit", true, onEdit, Modifier.weight(1f))
                CoachActionChip(Icons.Default.Lock, "Permissions", false, onPermissions, Modifier.weight(1f))
                CoachActionChip(Icons.Default.Close, "Remove", false, onDeactivate, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CoachActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isPrimary) GlassPalette.IceBlue else Color(0xFFF8FAFC))
            .border(
                1.dp,
                if (isPrimary) GlassPalette.ElectricBlue.copy(alpha = 0.25f) else GlassPalette.Hairline,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isPrimary) GlassPalette.ElectricBlue else GlassPalette.DarkMuted,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isPrimary) GlassPalette.ElectricBlue else GlassPalette.ObsidianBlack,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCoachSheetContent(
    onDismiss: () -> Unit,
    onAddCoach: (name: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var selectedSports by remember { mutableStateOf(setOf(Sport.CRICKET.displayName)) }
    var selectedLocation by remember { mutableStateOf("All locations") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Add New Coach",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = GlassPalette.ObsidianBlack
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassPalette.DarkMuted)
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name *") },
            placeholder = { Text("Coach name") },
            leadingIcon = { Icon(Icons.Default.Person, null, tint = GlassPalette.ElectricBlue) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            placeholder = { Text("e.g. Head Coach, Assistant Coach") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email *") },
            placeholder = { Text("coach@email.com") },
            leadingIcon = { Icon(Icons.Default.Email, null, tint = GlassPalette.ElectricBlue) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
            label = { Text("Phone *") },
            placeholder = { Text("10 digit phone number") },
            leadingIcon = { Icon(Icons.Default.Phone, null, tint = GlassPalette.ElectricBlue) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Gender", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Male", "Female").forEach { g ->
                val selected = gender == g
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else Color(0xFFF1F5F9))
                        .clickable { gender = g }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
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

        Text("Sports", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Cricket", "Badminton", "Tennis", "Football", "Swimming").forEach { s ->
                val selected = s in selectedSports
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else Color(0xFFF8FAFC))
                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                        .clickable {
                            selectedSports = if (selected) selectedSports - s else selectedSports + s
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(s, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                }
            }
        }

        Text("Locations Assigned", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All locations", "Main Sports Arena", "City Ground").forEach { loc ->
                val selected = selectedLocation == loc
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else Color(0xFFF8FAFC))
                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                        .clickable { selectedLocation = loc }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(loc, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                }
            }
        }

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password *") },
            placeholder = { Text("Min 6 characters") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { onAddCoach(name, phone) },
            enabled = name.isNotBlank() && phone.length >= 10,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GlassPalette.ElectricBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Add Coach", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}
