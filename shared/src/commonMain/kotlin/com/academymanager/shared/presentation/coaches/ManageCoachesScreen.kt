package com.academymanager.shared.presentation.coaches

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.AcademySportIcon
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassDatePickerDialog
import com.academymanager.core.ui.components.GlassPullToRefreshBox
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.WalletPaymentIcon
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.Coach
import com.academymanager.domain.model.Sport
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.CoachRepository
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.shared.util.loadPublishedSectionsForUser
import com.academymanager.shared.util.publishSectionsForUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ManageCoachesUiState(
    val coaches: List<Coach> = emptyList(),
    val batches: List<Batch> = emptyList(),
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

class CoachManagementViewModel constructor(
    private val coachRepository: CoachRepository,
    private val batchRepository: BatchRepository,
    private val operationsRepository: OperationsRepository,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageCoachesUiState())
    val uiState: StateFlow<ManageCoachesUiState> = _uiState.asStateFlow()

    private var academyId = "default_academy"

    init {
        loadCoaches()
    }

    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        loadCoaches()
    }

    fun loadCoachPermissions(
        coach: Coach,
        onLoaded: (sections: Set<String>, allLocations: Boolean) -> Unit
    ) {
        val userId = coach.userId.ifBlank { return }
        viewModelScope.launch {
            loadPublishedSectionsForUser(operationsRepository, userId)
                .onSuccess { (sections, allLocs) ->
                    if (sections.isNotEmpty()) {
                        onLoaded(sections, allLocs)
                    }
                }
        }
    }

    fun saveCoachPermissions(
        coach: Coach,
        sections: Set<String>,
        allLocations: Boolean,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = coach.userId
        if (userId.isBlank()) {
            onError("Coach user ID not found")
            return
        }
        viewModelScope.launch {
            publishSectionsForUser(
                operationsRepository = operationsRepository,
                userId = userId,
                sections = sections,
                allLocations = allLocations,
                reason = "Updated coach permissions from mobile app"
            ).onSuccess {
                onSuccess(sections.size)
            }.onFailure { e ->
                onError(e.message ?: "Failed to save coach permissions")
            }
        }
    }

    private fun loadCoaches() {
        viewModelScope.launch {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            academyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
            launch {
                coachRepository.getCoaches(academyId)
                    .catch { e -> _uiState.update { it.copy(isLoading = false, statusMessage = e.message ?: "Couldn't load coaches") } }
                    .collect { list ->
                        _uiState.update { it.copy(coaches = list, isLoading = false) }
                    }
            }
            launch {
                batchRepository.getBatches(academyId)
                    .catch { e ->
                        val msg = e.message.orEmpty()
                        val isPermissionGap = msg.contains("Missing permission", ignoreCase = true) ||
                            msg.contains("FORBIDDEN", ignoreCase = true) ||
                            msg.contains("403")
                        if (!isPermissionGap) {
                            _uiState.update { it.copy(statusMessage = msg.ifBlank { "Couldn't load batches" }) }
                        }
                    }
                    .collect { batchList ->
                        _uiState.update { it.copy(batches = batchList) }
                    }
            }
        }
    }

    fun onSearchQueryChange(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun addCoach(
        name: String,
        phone: String,
        email: String = "",
        password: String = "",
        title: String = "",
        gender: String = "",
        sports: String = "",
        specialization: String = "",
        salary: Double = 0.0,
        dateOfBirth: String = "",
        joiningDate: String = "",
        rfidUid: String = ""
    ) {
        if (name.isBlank() || phone.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val newCoach = Coach(
                id = "",
                academyId = academyId,
                name = name.trim(),
                phone = phone.trim(),
                batchIds = emptyList(),
                salary = salary,
                email = email.trim(),
                password = password.trim(),
                title = title.trim(),
                gender = gender.trim(),
                sports = sports.trim(),
                specialization = specialization.trim(),
                dateOfBirth = dateOfBirth.trim(),
                joiningDate = joiningDate.trim(),
                rfidUid = rfidUid.trim()
            )
            coachRepository.addCoach(newCoach).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, statusMessage = "$name added as coach") }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = e.message ?: "Failed to add coach"
                        )
                    }
                }
            )
        }
    }

    fun updateCoach(coach: Coach) {
        viewModelScope.launch {
            coachRepository.updateCoach(coach).fold(
                onSuccess = {
                    _uiState.update { it.copy(statusMessage = "${coach.name} updated") }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(statusMessage = e.message ?: "Failed to update coach") }
                }
            )
        }
    }

    fun removeCoach(coach: Coach) {
        viewModelScope.launch {
            coachRepository.deleteCoach(academyId, coach.id).fold(
                onSuccess = {
                    _uiState.update { it.copy(statusMessage = "${coach.name} removed") }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(statusMessage = e.message ?: "Failed to remove coach") }
                }
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}

private enum class CoachSubScreen {
    LIST, DETAILS, PERMISSIONS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCoachesScreen(
    onBack: () -> Unit,
    openAddDirectly: Boolean = false,
    viewModel: CoachManagementViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var subScreen by remember { mutableStateOf(CoachSubScreen.LIST) }
    var selectedCoach by remember { mutableStateOf<Coach?>(null) }

    var showAddSheet by remember { mutableStateOf(openAddDirectly) }
    var menuSheetCoach by remember { mutableStateOf<Coach?>(null) }
    var editSheetCoach by remember { mutableStateOf<Coach?>(null) }
    var dialogInfo by remember { mutableStateOf<Pair<String, String>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    dialogInfo?.let { (title, msg) ->
        AlertDialog(
            onDismissRequest = { dialogInfo = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text(title, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text(msg, color = GlassPalette.DarkMuted) },
            confirmButton = {
                TextButton(onClick = { dialogInfo = null }) {
                    Text("OK", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LightGlassBackdrop {
        AnimatedContent(
            targetState = subScreen,
            transitionSpec = {
                fadeIn(tween(240, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(180, easing = FastOutSlowInEasing))
            },
            label = "coach_subscreen"
        ) { screen ->
            when (screen) {
                CoachSubScreen.LIST -> {
                    CoachListContent(
                        state = state,
                        onBack = onBack,
                        onRefresh = viewModel::refresh,
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onInviteClick = {
                            dialogInfo = "Invite Coach" to "Share your academy code so coaches can sign in via the Coach / Owner tab."
                        },
                        onAddClick = { showAddSheet = true },
                        onCardClick = { coach ->
                            selectedCoach = coach
                            subScreen = CoachSubScreen.DETAILS
                        },
                        onMoreClick = { coach -> menuSheetCoach = coach },
                        onEditClick = { coach -> editSheetCoach = coach },
                        onPermissionsClick = { coach ->
                            selectedCoach = coach
                            subScreen = CoachSubScreen.PERMISSIONS
                        },
                        onRemoveClick = { coach -> viewModel.removeCoach(coach) }
                    )
                }
                CoachSubScreen.DETAILS -> {
                    val coach = selectedCoach
                    if (coach != null) {
                        CoachDetailsContent(
                            coach = coach,
                            allBatches = state.batches,
                            onBack = { subScreen = CoachSubScreen.LIST },
                            onEditClick = { editSheetCoach = coach },
                            onPermissionsClick = { subScreen = CoachSubScreen.PERMISSIONS },
                            onAssignBatch = { batchId ->
                                val updated = coach.copy(batchIds = (coach.batchIds + batchId).distinct())
                                viewModel.updateCoach(updated)
                                selectedCoach = updated
                            },
                            onRemoveBatch = { batchId ->
                                val updated = coach.copy(batchIds = coach.batchIds.filterNot { it == batchId })
                                viewModel.updateCoach(updated)
                                selectedCoach = updated
                            },
                            onAssignRfid = { uid ->
                                val updated = coach.copy(rfidUid = uid.trim())
                                viewModel.updateCoach(updated)
                                selectedCoach = updated
                                dialogInfo = "RFID Assigned" to "Card ${uid.trim()} assigned to ${coach.name}."
                            }
                        )
                    }
                }
                CoachSubScreen.PERMISSIONS -> {
                    val coach = selectedCoach
                    if (coach != null) {
                        var initialSections by remember(coach.id) {
                            mutableStateOf(setOf("Students", "Batches", "Assessments"))
                        }
                        var initialAllLocations by remember(coach.id) {
                            mutableStateOf(coach.allLocations)
                        }
                        LaunchedEffect(coach.id) {
                            viewModel.loadCoachPermissions(coach) { sections, allLocs ->
                                initialSections = sections
                                initialAllLocations = allLocs
                            }
                        }
                        CoachPermissionsContent(
                            coach = coach,
                            initialSections = initialSections,
                            initialAllLocations = initialAllLocations,
                            onBack = { subScreen = CoachSubScreen.LIST },
                            onSave = { sections, allLocs ->
                                viewModel.saveCoachPermissions(
                                    coach = coach,
                                    sections = sections,
                                    allLocations = allLocs,
                                    onSuccess = { count ->
                                        dialogInfo = "Permissions Saved" to "Updated $count section permissions for ${coach.name}."
                                        subScreen = CoachSubScreen.LIST
                                    },
                                    onError = { err ->
                                        dialogInfo = "Permission Error" to err
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }

    // Add New Coach Bottom Sheet
    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            AddCoachSheetContent(
                onDismiss = { showAddSheet = false },
                onAddCoach = { name, phone, email, password, title, gender, sports, specialization, salary, dob, joiningDate, rfidUid ->
                    viewModel.addCoach(name, phone, email, password, title, gender, sports, specialization, salary, dob, joiningDate, rfidUid)
                    showAddSheet = false
                }
            )
        }
    }

    // Coach Menu Bottom Sheet (3-dot menu)
    menuSheetCoach?.let { coach ->
        ModalBottomSheet(
            onDismissRequest = { menuSheetCoach = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            CoachMenuBottomSheetContent(
                coach = coach,
                onDismiss = { menuSheetCoach = null },
                onChangePhoto = {
                    menuSheetCoach = null
                    dialogInfo = "Change Photo" to "Photo upload will open gallery for ${coach.name}."
                },
                onEditCoach = {
                    menuSheetCoach = null
                    editSheetCoach = coach
                },
                onEditPermissions = {
                    menuSheetCoach = null
                    selectedCoach = coach
                    subScreen = CoachSubScreen.PERMISSIONS
                },
                onDeactivate = {
                    menuSheetCoach = null
                    dialogInfo = "Coach Deactivated" to "${coach.name}'s access has been paused."
                },
                onPromote = {
                    menuSheetCoach = null
                    dialogInfo = "Promoted to Manager" to "${coach.name} now has full owner privileges."
                },
                onRemove = {
                    menuSheetCoach = null
                    viewModel.removeCoach(coach)
                }
            )
        }
    }

    // Edit Coach Bottom Sheet
    editSheetCoach?.let { coach ->
        ModalBottomSheet(
            onDismissRequest = { editSheetCoach = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            EditCoachSheetContent(
                coach = coach,
                onDismiss = { editSheetCoach = null },
                onSave = { updated ->
                    viewModel.updateCoach(updated)
                    selectedCoach = updated
                    editSheetCoach = null
                }
            )
        }
    }
}

@Composable
private fun CoachListContent(
    state: ManageCoachesUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onInviteClick: () -> Unit,
    onAddClick: () -> Unit,
    onCardClick: (Coach) -> Unit,
    onMoreClick: (Coach) -> Unit,
    onEditClick: (Coach) -> Unit,
    onPermissionsClick: (Coach) -> Unit,
    onRemoveClick: (Coach) -> Unit
) {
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
                        .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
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
                    onClick = onInviteClick,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GlassPalette.Hairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GlassPalette.PureWhite,
                        contentColor = GlassPalette.ObsidianBlack
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Invite", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onAddClick,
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
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            placeholder = { Text("Search coaches...", color = GlassPalette.MutedSlate) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = GlassPalette.ElectricBlue)
            },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = GlassPalette.DarkMuted)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GlassPalette.ElectricBlue,
                unfocusedBorderColor = GlassPalette.Hairline,
                focusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.92f),
                unfocusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.78f),
                focusedTextColor = GlassPalette.ObsidianBlack,
                unfocusedTextColor = GlassPalette.ObsidianBlack
            )
        )

        GlassPullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            if (state.filteredCoaches.isEmpty()) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        EmptyState(
                            icon = "🧢",
                            title = "No coaches yet",
                            subtitle = "Tap + Add above to onboard your first coach."
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.filteredCoaches, key = { it.id }) { coach ->
                        CoachGlassCard(
                            coach = coach,
                            onCardClick = { onCardClick(coach) },
                            onMoreClick = { onMoreClick(coach) },
                            onEdit = { onEditClick(coach) },
                            onPermissions = { onPermissionsClick(coach) },
                            onDeactivate = { onRemoveClick(coach) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun CoachDetailsContent(
    coach: Coach,
    allBatches: List<Batch>,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    onPermissionsClick: () -> Unit,
    onAssignBatch: (String) -> Unit,
    onRemoveBatch: (String) -> Unit,
    onAssignRfid: (String) -> Unit
) {
    val initials = coachInitials(coach.name)
    var rfidUid by remember(coach.id) { mutableStateOf(coach.rfidUid) }
    var showAssignBatchSheet by remember { mutableStateOf(false) }

    val assignedBatches = remember(coach.batchIds, allBatches) {
        allBatches.filter { it.id in coach.batchIds || it.coachId == coach.id }
    }
    val coachSports = remember(assignedBatches) {
        assignedBatches.map { it.sport }.filter { it.isNotBlank() }.distinct()
            .ifEmpty { listOf("Badminton", "Cricket") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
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
                        .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                        .border(1.dp, GlassPalette.Hairline, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GlassPalette.ObsidianBlack
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Coach Details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlassPalette.ObsidianBlack
                )
            }

            Button(
                onClick = onEditClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Avatar Hero Card
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.84f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = coach.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    Text(
                        text = "Coach",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.ElectricBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GlassPalette.IceBlue)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "● Coach · Active",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.ElectricBlue
                        )
                    }
                }
            }

            // Call / WhatsApp / Email Strip
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.84f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ContactQuickButton(Icons.Default.Phone, "Call")
                    ContactQuickButton(Icons.Default.Notifications, "WhatsApp")
                    ContactQuickButton(Icons.Default.Email, "Email")
                }
            }

            // Profile Section
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.84f) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "PROFILE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.8.sp
                    )
                    ProfileDetailRow("Phone", coach.phone.ifBlank { "Not set" })
                    ProfileDetailRow("Role", "Coach")
                    ProfileDetailRow("Batches", "${assignedBatches.size} assigned")
                    ProfileDetailRow("Permissions", "3 sections")
                }
            }

            // Sports Card
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.84f) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SPORTS (${coachSports.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.8.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        coachSports.forEach { sport ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(GlassPalette.IceBlue)
                                    .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.25f), RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = AcademySportIcon(sport), fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = sport,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GlassPalette.ElectricBlue
                                )
                            }
                        }
                    }
                }
            }

            // RFID Card Assignment
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.84f) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "RFID CARD",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = rfidUid,
                            onValueChange = { rfidUid = it },
                            placeholder = { Text("Scan or type card UID", color = GlassPalette.MutedSlate) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { if (rfidUid.isNotBlank()) onAssignRfid(rfidUid) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassPalette.ElectricBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Assign", fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = "Assign an RFID card for coach attendance tracking",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassPalette.DarkMuted
                    )
                }
            }

            // Batches Assigned Card
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.84f) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BATCHES ASSIGNED (${assignedBatches.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.DarkMuted,
                            letterSpacing = 0.8.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(GlassPalette.IceBlue)
                                .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.30f), RoundedCornerShape(50))
                                .clickable { showAssignBatchSheet = true }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "+ Assign Batch",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ElectricBlue
                            )
                        }
                    }

                    if (assignedBatches.isEmpty()) {
                        Text(
                            text = "No batches assigned yet. Tap + Assign Batch above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    } else {
                        assignedBatches.forEach { batch ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.CoolWhite)
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GlassPalette.IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(AcademySportIcon(batch.sport), fontSize = 15.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = batch.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${batch.sport} · ${batch.courtId.ifBlank { "Court 1" }} · ${batch.schedule.startTime}-${batch.schedule.endTime}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GlassPalette.DarkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveBatch(batch.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Unassign",
                                        tint = GlassPalette.MutedSlate,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Manage Section
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.84f) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    ManageRow(
                        icon = Icons.Default.Lock,
                        title = "Manage Permissions",
                        subtitle = "Control section access",
                        onClick = onPermissionsClick
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = GlassPalette.Hairline)
                    ManageRow(
                        icon = Icons.Default.Edit,
                        title = "Edit Coach Details",
                        subtitle = "Update name, email, phone",
                        onClick = onEditClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showAssignBatchSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAssignBatchSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Assign Batch",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    IconButton(onClick = { showAssignBatchSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassPalette.DarkMuted)
                    }
                }
                if (allBatches.isEmpty()) {
                    Text(
                        text = "No batches found in this academy yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlassPalette.DarkMuted
                    )
                } else {
                    allBatches.forEach { batch ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.CoolWhite)
                                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                                .clickable {
                                    onAssignBatch(batch.id)
                                    showAssignBatchSheet = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(batch.name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                Text(
                                    "${batch.sport} · ${batch.schedule.startTime}-${batch.schedule.endTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                            Icon(Icons.Default.Add, contentDescription = "Assign", tint = GlassPalette.ElectricBlue)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachPermissionsContent(
    coach: Coach,
    initialSections: Set<String>,
    initialAllLocations: Boolean,
    onBack: () -> Unit,
    onSave: (sections: Set<String>, allLocations: Boolean) -> Unit
) {
    val allSections = remember {
        listOf(
            Triple("Students", "View, add, edit students", Icons.Default.Face),
            Triple("Batches", "Manage batches & attendance", Icons.Default.DateRange),
            Triple("Fees", "Fee collection & tracking", WalletPaymentIcon),
            Triple("Tournament Fees", "Split tournament costs", Icons.Default.Star),
            Triple("Enquiries", "Manage enquiries", Icons.Default.Person),
            Triple("Accounts", "Income & expense tracking", WalletPaymentIcon),
            Triple("Reports", "View reports & analytics", Icons.Default.Info),
            Triple("Team", "Manage team members", Icons.Default.Person),
            Triple("Settings", "Academy settings", Icons.Default.Settings),
            Triple("Dropout Pool", "Manage dropout students", Icons.Default.Face),
            Triple("Communicator", "Send broadcasts & templates", Icons.Default.Notifications),
            Triple("Tournaments", "Create & manage tournaments", Icons.Default.Star),
            Triple("Assessments", "Skill assessments & progress", Icons.Default.CheckCircle),
            Triple("Holidays", "Manage academy holidays", Icons.Default.DateRange),
            Triple("Staff Attendance", "View & mark staff attendance", Icons.Default.Check),
            Triple("Academy Updates", "Post & manage academy updates", Icons.Default.Notifications)
        )
    }

    var enabledSections by remember(coach.id, initialSections) {
        mutableStateOf(initialSections)
    }
    var allLocationsAccess by remember(coach.id, initialAllLocations) {
        mutableStateOf(initialAllLocations)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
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
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Permissions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlassPalette.ObsidianBlack
                )
                Text(
                    text = coach.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassPalette.DarkMuted
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "APP SECTIONS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = GlassPalette.DarkMuted,
                letterSpacing = 0.8.sp
            )

            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.84f) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    allSections.forEachIndexed { index, (title, subtitle, icon) ->
                        val checked = title in enabledSections
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    enabledSections = if (checked) enabledSections - title else enabledSections + title
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (checked) GlassPalette.IceBlue else GlassPalette.SubtleFill),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (checked) GlassPalette.ElectricBlue else GlassPalette.MutedSlate,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GlassPalette.ObsidianBlack
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                            Switch(
                                checked = checked,
                                onCheckedChange = {
                                    enabledSections = if (checked) enabledSections - title else enabledSections + title
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = GlassPalette.ElectricBlue
                                )
                            )
                        }
                        if (index < allSections.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = GlassPalette.Hairline)
                        }
                    }
                }
            }

            // Select All / Deselect All
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { enabledSections = allSections.map { it.first }.toSet() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GlassPalette.IceBlue,
                        contentColor = GlassPalette.ElectricBlue
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Select All", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { enabledSections = emptySet() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GlassPalette.Hairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GlassPalette.PureWhite,
                        contentColor = GlassPalette.DarkMuted
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Deselect All", fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = "LOCATION ACCESS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = GlassPalette.DarkMuted,
                letterSpacing = 0.8.sp
            )

            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.84f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GlassPalette.IceBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocationOn, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("All Locations", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                        Text("Access all current and future locations", style = MaterialTheme.typography.labelSmall, color = GlassPalette.DarkMuted)
                    }
                    Switch(
                        checked = allLocationsAccess,
                        onCheckedChange = { allLocationsAccess = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = GlassPalette.ElectricBlue
                        )
                    )
                }
            }

            Button(
                onClick = { onSave(enabledSections, allLocationsAccess) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Permissions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CoachMenuBottomSheetContent(
    coach: Coach,
    onDismiss: () -> Unit,
    onChangePhoto: () -> Unit,
    onEditCoach: () -> Unit,
    onEditPermissions: () -> Unit,
    onDeactivate: () -> Unit,
    onPromote: () -> Unit,
    onRemove: () -> Unit
) {
    val initials = coachInitials(coach.name)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.ElectricBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(coach.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                    Text(coach.phone.ifBlank { "Coach" }, style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassPalette.DarkMuted)
            }
        }

        HorizontalDivider(color = GlassPalette.Hairline)

        MenuSheetRow(Icons.Default.Face, "Change Photo", "Upload a new profile picture", false, onChangePhoto)
        MenuSheetRow(Icons.Default.Edit, "Edit Coach", "Update name, email, phone", false, onEditCoach)
        MenuSheetRow(Icons.Default.Lock, "Edit Permissions", "Manage section access", false, onEditPermissions)
        MenuSheetRow(Icons.Default.Close, "Deactivate Coach", "Temporarily disable access", false, onDeactivate)
        MenuSheetRow(Icons.Default.CheckCircle, "Promote to Manager", "Grant full owner privileges", false, onPromote)
        MenuSheetRow(Icons.Default.Delete, "Remove Coach", "Permanently delete coach and data", true, onRemove)
    }
}

@Composable
private fun MenuSheetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDanger: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isDanger) GlassPalette.DangerTint else GlassPalette.IceBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDanger) Color(0xFFDC2626) else GlassPalette.ElectricBlue,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isDanger) Color(0xFFDC2626) else GlassPalette.ObsidianBlack
            )
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = GlassPalette.DarkMuted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlassPalette.MutedSlate)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditCoachSheetContent(
    coach: Coach,
    onDismiss: () -> Unit,
    onSave: (Coach) -> Unit
) {
    var name by remember { mutableStateOf(coach.name) }
    var title by remember { mutableStateOf("Coach") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(coach.phone) }
    var gender by remember { mutableStateOf("Male") }
    var selectedSports by remember { mutableStateOf(setOf(Sport.CRICKET.displayName)) }
    var selectedLocation by remember { mutableStateOf("All locations") }
    var newPassword by remember { mutableStateOf("") }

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
                text = "Edit ${coach.name}",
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
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            placeholder = { Text("coach@email.com") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
            label = { Text("Phone *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Gender", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Male", "Female", "Other").forEach { g ->
                val selected = gender == g
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                        .clickable { gender = g }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(g, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                }
            }
        }

        Text("Sports", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Cricket", "Badminton", "Tennis", "Football").forEach { s ->
                val selected = s in selectedSports
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.CoolWhite)
                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                        .clickable { selectedSports = if (selected) selectedSports - s else selectedSports + s }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(s, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                }
            }
        }

        Text("Locations Assigned", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All locations").forEach { loc ->
                val selected = selectedLocation == loc
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.CoolWhite)
                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                        .clickable { selectedLocation = loc }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(loc, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                }
            }
        }

        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("New Password (optional)") },
            placeholder = { Text("Leave blank to keep current") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { onSave(coach.copy(name = name.trim(), phone = phone.trim())) },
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
            Text("Save Changes", fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
    onCardClick: () -> Unit,
    onMoreClick: () -> Unit,
    onEdit: () -> Unit,
    onPermissions: () -> Unit,
    onDeactivate: () -> Unit
) {
    val initials = coachInitials(coach.name)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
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

                IconButton(onClick = onMoreClick) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Coach Menu",
                        tint = GlassPalette.DarkMuted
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
    icon: ImageVector,
    label: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isPrimary) GlassPalette.IceBlue else GlassPalette.CoolWhite)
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

@Composable
private fun ContactQuickButton(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GlassPalette.IceBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = GlassPalette.ObsidianBlack, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
    }
}

@Composable
private fun ManageRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(GlassPalette.IceBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = GlassPalette.DarkMuted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlassPalette.MutedSlate)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCoachSheetContent(
    onDismiss: () -> Unit,
    onAddCoach: (
        name: String,
        phone: String,
        email: String,
        password: String,
        title: String,
        gender: String,
        sports: String,
        specialization: String,
        salary: Double,
        dateOfBirth: String,
        joiningDate: String,
        rfidUid: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var selectedSports by remember { mutableStateOf(setOf(Sport.CRICKET.displayName)) }
    var specialization by remember { mutableStateOf("") }
    var salaryInput by remember { mutableStateOf("") }
    var dobInput by remember { mutableStateOf("") }
    var joiningDateInput by remember { mutableStateOf("") }
    var showDobPicker by remember { mutableStateOf(false) }
    var showJoiningPicker by remember { mutableStateOf(false) }
    var rfidInput by remember { mutableStateOf("") }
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
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            placeholder = { Text("e.g. Head Coach, Assistant Coach") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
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
            colors = glassTextFieldColors(),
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
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Gender", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Male", "Female", "Other").forEach { g ->
                val selected = gender == g
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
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
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.CoolWhite)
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
            listOf("All locations").forEach { loc ->
                val selected = selectedLocation == loc
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.CoolWhite)
                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                        .clickable { selectedLocation = loc }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(loc, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                }
            }
        }

        OutlinedTextField(
            value = specialization,
            onValueChange = { specialization = it },
            label = { Text("Specialization (optional)") },
            placeholder = { Text("e.g. Fast bowling, Footwork, Conditioning") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = dobInput,
                    onValueChange = { dobInput = it.take(10) },
                    label = { Text("Date of Birth") },
                    placeholder = { Text("YYYY-MM-DD") },
                    readOnly = true,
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
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = joiningDateInput,
                    onValueChange = { joiningDateInput = it.take(10) },
                    label = { Text("Joining Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showJoiningPicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Pick Joining Date", tint = GlassPalette.ElectricBlue)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Box(modifier = Modifier.matchParentSize().clickable { showJoiningPicker = true })
            }
        }
        if (showDobPicker) {
            GlassDatePickerDialog(
                onDismiss = { showDobPicker = false },
                pattern = "yyyy-MM-dd",
                onDateSelected = { dobInput = it }
            )
        }
        if (showJoiningPicker) {
            GlassDatePickerDialog(
                onDismiss = { showJoiningPicker = false },
                pattern = "yyyy-MM-dd",
                onDateSelected = { joiningDateInput = it }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = salaryInput,
                onValueChange = { salaryInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Salary (₹/mo)") },
                placeholder = { Text("e.g. 25000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = rfidInput,
                onValueChange = { rfidInput = it.take(32) },
                label = { Text("RFID Card UID") },
                placeholder = { Text("Optional") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password *") },
            placeholder = { Text("Min 6 characters") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                onAddCoach(
                    name,
                    phone,
                    email,
                    password,
                    title,
                    gender,
                    selectedSports.joinToString(", "),
                    specialization,
                    salaryInput.toDoubleOrNull() ?: 0.0,
                    dobInput,
                    joiningDateInput,
                    rfidInput
                )
            },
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

private fun coachInitials(name: String): String = name
    .trim()
    .split(" ")
    .filter { it.isNotBlank() }
    .take(2)
    .joinToString("") { it.first().uppercaseChar().toString() }
    .ifBlank { "C" }
