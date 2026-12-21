package com.academymanager.shared.presentation.managers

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.util.APP_SECTION_TO_RESOURCES
import com.academymanager.shared.util.loadPublishedSectionsForUser
import com.academymanager.shared.util.publishSectionsForUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)

data class OperationsManager(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val title: String = "Operations Manager",
    val isActive: Boolean = true,
    val allLocations: Boolean = true,
    val assignedLocations: List<String> = emptyList(),
    val permissions: Set<String> = setOf(
        "Students", "Batches", "Fees", "Tournament Fees", "Enquiries",
        "Team", "Communicator", "Holidays", "Staff Attendance", "Academy Updates"
    )
)

private val ALL_PERMISSION_SECTIONS = listOf(
    "Students" to "View, add, edit students",
    "Batches" to "Manage batches & attendance",
    "Fees" to "Fee collection & tracking",
    "Tournament Fees" to "Split a tournament cost across selected players",
    "Enquiries" to "Manage enquiries",
    "Accounts" to "Income & expense tracking",
    "Reports" to "View reports & analytics",
    "Team" to "Manage team members",
    "Settings" to "Academy settings",
    "Dropout Pool" to "Manage dropout students",
    "Communicator" to "Send WhatsApp broadcasts & templates",
    "Tournaments" to "Create & manage tournaments",
    "Assessments" to "Skill assessments & progress reports",
    "Holidays" to "Manage academy holidays",
    "Staff Attendance" to "View & mark staff attendance",
    "Academy Updates" to "Post & manage academy updates"
)

/**
 * Managers come from /api/v1/managers. The backend has no fields for permissions or assigned
 * locations, so those stay on this device. Creating a manager needs email + password (POST);
 * editing (PUT) can't change the password or email.
 */
class OperationsManagersViewModel constructor(
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _managers = MutableStateFlow<List<OperationsManager>>(emptyList())
    val managers: StateFlow<List<OperationsManager>> = _managers.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val availableLocations: List<String> = emptyList()

    /** Server copies, so a PUT can send the full record. */
    private val records = mutableMapOf<String, Map<String, Any?>>()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch { load() }
    }

    fun clearMessage() {
        _message.value = null
    }

    private suspend fun load() {
        operationsRepository.getCollectionItems(ACADEMY, COLLECTION)
            .onSuccess { docs ->
                val local = _managers.value.associateBy { it.id }
                records.clear()
                _managers.value = docs.mapNotNull { doc ->
                    val id = (doc["id"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    records[id] = doc
                    val previous = local[id]
                    OperationsManager(
                        id = id,
                        userId = (doc["userId"] as? String).orEmpty(),
                        name = (doc["fullName"] as? String).orEmpty(),
                        email = (doc["email"] as? String).orEmpty(),
                        phone = (doc["phone"] as? String).orEmpty(),
                        title = (doc["title"] as? String)?.takeIf { it.isNotBlank() } ?: "Operations Manager",
                        isActive = (doc["status"] as? String)?.uppercase() !in setOf("DISABLED", "INACTIVE"),
                        allLocations = (doc["allLocations"] as? Boolean) ?: previous?.allLocations ?: true,
                        assignedLocations = (doc["assignedLocationIds"] as? List<*>)?.mapNotNull { it as? String }
                            ?: previous?.assignedLocations.orEmpty(),
                        permissions = previous?.permissions ?: OperationsManager().permissions
                    )
                }
            }
            .onFailure { e -> _message.value = e.message ?: "Failed to load managers" }
    }

    fun saveManager(
        editingId: String?,
        name: String,
        email: String,
        phone: String,
        title: String,
        isActive: Boolean,
        allLocations: Boolean,
        assignedLocations: List<String>,
        password: String = ""
    ) {
        if (name.isBlank()) return
        val cleanTitle = title.trim().ifBlank { "Operations Manager" }
        val locations = if (allLocations) emptyList() else assignedLocations
        viewModelScope.launch {
            if (editingId == null) {
                if (email.isBlank() || password.length < 6) {
                    _message.value = "Email and a password of at least 6 characters are required"
                    return@launch
                }
                val payload = buildMap<String, Any> {
                    put("fullName", name.trim())
                    put("email", email.trim())
                    put("password", password)
                    if (phone.isNotBlank()) put("phone", phone.trim())
                    put("title", cleanTitle)
                    put("allLocations", allLocations)
                    if (!allLocations && locations.isNotEmpty()) put("assignedLocationIds", locations)
                }
                operationsRepository.addCollectionItem(ACADEMY, COLLECTION, payload)
                    .onSuccess { newId ->
                        _managers.update { list ->
                            listOf(
                                OperationsManager(
                                    id = newId,
                                    name = name.trim(),
                                    email = email.trim(),
                                    phone = phone.trim(),
                                    title = cleanTitle,
                                    isActive = true,
                                    allLocations = allLocations,
                                    assignedLocations = locations
                                )
                            ) + list
                        }
                        _message.value = "${name.trim()} added"
                        load()
                    }
                    .onFailure { e -> _message.value = e.message ?: "Failed to add manager" }
            } else {
                val before = _managers.value
                _managers.update { list ->
                    list.map {
                        if (it.id == editingId) it.copy(
                            name = name.trim(), phone = phone.trim(), title = cleanTitle,
                            isActive = isActive, allLocations = allLocations, assignedLocations = locations
                        ) else it
                    }
                }
                val emailChanged = email.trim().isNotBlank() &&
                    email.trim() != before.firstOrNull { it.id == editingId }?.email
                val payload = fullPayload(editingId) + buildMap {
                    put("fullName", name.trim())
                    put("phone", phone.trim())
                    put("title", cleanTitle)
                    // The backend has no INACTIVE status for staff accounts.
                    put("status", if (isActive) "ACTIVE" else "DISABLED")
                    put("allLocations", allLocations)
                    if (!allLocations && locations.isNotEmpty()) put("assignedLocationIds", locations)
                    if (emailChanged) put("email", email.trim())
                    if (password.length >= 6) put("password", password)
                }
                operationsRepository.updateCollectionItem(ACADEMY, COLLECTION, editingId, payload)
                    .onSuccess {
                        _message.value = "${name.trim()} updated"
                        load()
                    }
                    .onFailure { e ->
                        _managers.value = before
                        _message.value = e.message ?: "Failed to update manager"
                    }
            }
        }
    }

    /** Fields of the PUT request the form doesn't edit, taken from the server copy. */
    private fun fullPayload(id: String): Map<String, Any> = buildMap {
        val doc = records[id].orEmpty()
        listOf("fullName", "phone", "department", "subAcademyId", "status", "title", "gender", "dateOfBirth", "joiningDate", "managerType")
            .forEach { key -> (doc[key] as? String)?.takeIf { it.isNotBlank() }?.let { put(key, it) } }
    }

    fun inviteExisting(phone: String, allLocations: Boolean, assignedLocations: List<String>) {
        _message.value = "Inviting by phone isn't supported by the server. Use Create New with email and password."
    }

    fun loadPermissionsForManager(manager: OperationsManager, onLoaded: (OperationsManager) -> Unit) {
        val userId = manager.userId.ifBlank { return }
        viewModelScope.launch {
            loadPublishedSectionsForUser(operationsRepository, userId)
                .onSuccess { (resolvedSections, hasAllLocations) ->
                    if (resolvedSections.isNotEmpty()) {
                        val updated = manager.copy(
                            permissions = resolvedSections,
                            allLocations = hasAllLocations
                        )
                        _managers.update { list -> list.map { m -> if (m.id == updated.id) updated else m } }
                        onLoaded(updated)
                    }
                }
        }
    }

    fun updatePermissions(id: String, permissions: Set<String>, allLocations: Boolean) {
        val before = _managers.value
        val target = before.firstOrNull { it.id == id } ?: return
        _managers.update { list ->
            list.map { m -> if (m.id == id) m.copy(permissions = permissions, allLocations = allLocations) else m }
        }
        val userId = target.userId
        if (userId.isBlank()) {
            _message.value = "Manager user ID not found"
            return
        }
        viewModelScope.launch {
            publishSectionsForUser(
                operationsRepository = operationsRepository,
                userId = userId,
                sections = permissions,
                allLocations = allLocations,
                reason = "Updated manager permissions from mobile app"
            ).onSuccess {
                _message.value = "Permissions saved for ${target.name}"
            }.onFailure { e ->
                _managers.value = before
                _message.value = e.message ?: "Failed to save permissions"
            }
        }
    }

    fun removeManager(id: String) {
        val before = _managers.value
        _managers.update { list -> list.filterNot { it.id == id } }
        viewModelScope.launch {
            operationsRepository.deleteCollectionItem(ACADEMY, COLLECTION, id)
                .onSuccess { _message.value = "${before.firstOrNull { it.id == id }?.name ?: "Manager"} removed" }
                .onFailure { e ->
                    _managers.value = before
                    _message.value = e.message ?: "Failed to remove manager"
                }
        }
    }

    private companion object {
        const val ACADEMY = "default_academy"
        const val COLLECTION = "operations_managers"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationsManagersScreen(
    onBack: () -> Unit,
    viewModel: OperationsManagersViewModel = koinViewModel()
) {
    val managers by viewModel.managers.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    var showAddSheet by remember { mutableStateOf(false) }
    var editingManager by remember { mutableStateOf<OperationsManager?>(null) }
    var permissionsManager by remember { mutableStateOf<OperationsManager?>(null) }
    var managerToRemove by remember { mutableStateOf<OperationsManager?>(null) }

    managerToRemove?.let { target ->
        AlertDialog(
            onDismissRequest = { managerToRemove = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Remove Operations Manager", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text("Remove ${target.name} from your academy?", color = GlassPalette.DarkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeManager(target.id)
                        managerToRemove = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text("Remove", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { managerToRemove = null }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }

    if (permissionsManager != null) {
        LaunchedEffect(permissionsManager?.id) {
            permissionsManager?.let { current ->
                viewModel.loadPermissionsForManager(current) { updated ->
                    if (permissionsManager?.id == updated.id) {
                        permissionsManager = updated
                    }
                }
            }
        }
        ManagerPermissionsScreen(
            manager = permissionsManager!!,
            onBack = { permissionsManager = null },
            onSave = { perms, allLocs ->
                viewModel.updatePermissions(permissionsManager!!.id, perms, allLocs)
                permissionsManager = null
            }
        )
        return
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
                            Column {
                                Text(
                                    text = "Operations Managers",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Academy-wide operational access",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }

                        IconButton(
                            onClick = { showAddSheet = true },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                        ) {
                            Icon(Icons.Default.Add, "Add Operations Manager", tint = Color.White)
                        }
                    }
                }

                if (managers.isEmpty()) {
                    EmptyState(
                        icon = "💼",
                        title = "No Operations Managers",
                        subtitle = "Tap + above to add or invite an Operations Manager.",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(managers, key = { it.id }) { manager ->
                            OperationsManagerCard(
                                manager = manager,
                                onPermissions = { permissionsManager = manager },
                                onEdit = { editingManager = manager },
                                onRemove = { managerToRemove = manager }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            AddEditOperationsManagerSheet(
                initialManager = null,
                availableLocations = viewModel.availableLocations,
                onDismiss = { showAddSheet = false },
                onSaveCreateOrEdit = { name, email, phone, title, active, allLocs, locs, password ->
                    viewModel.saveManager(null, name, email, phone, title, active, allLocs, locs, password)
                    showAddSheet = false
                },
                onInviteExisting = { phone, allLocs, locs ->
                    viewModel.inviteExisting(phone, allLocs, locs)
                    showAddSheet = false
                }
            )
        }
    }

    editingManager?.let { mgr ->
        ModalBottomSheet(
            onDismissRequest = { editingManager = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            AddEditOperationsManagerSheet(
                initialManager = mgr,
                availableLocations = viewModel.availableLocations,
                onDismiss = { editingManager = null },
                onSaveCreateOrEdit = { name, email, phone, title, active, allLocs, locs, password ->
                    viewModel.saveManager(mgr.id, name, email, phone, title, active, allLocs, locs, password)
                    editingManager = null
                },
                onInviteExisting = { _, _, _ -> }
            )
        }
    }
}

@Composable
private fun OperationsManagerCard(
    manager: OperationsManager,
    onPermissions: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.IceBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = manager.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack
                    )
                    if (manager.email.isNotBlank()) {
                        Text(
                            text = manager.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (manager.phone.isNotBlank()) {
                        Text(
                            text = "+91 ${manager.phone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GlassPalette.SuccessTint)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (manager.allLocations) "ALL LOCATIONS" else "${manager.assignedLocations.size} LOCATIONS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = GlassPalette.Hairline)

            Row(modifier = Modifier.fillMaxWidth()) {
                ManagerCardAction(
                    icon = Icons.Default.Lock,
                    label = "Permissions",
                    tint = GlassPalette.ElectricBlue,
                    bg = GlassPalette.IceBlue,
                    onClick = onPermissions,
                    modifier = Modifier.weight(1f)
                )
                ManagerCardAction(
                    icon = Icons.Default.Edit,
                    label = "Edit",
                    tint = Color(0xFFD97706),
                    bg = GlassPalette.WarningTintSoft,
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                )
                ManagerCardAction(
                    icon = Icons.Default.Delete,
                    label = "Remove",
                    tint = CrimsonError,
                    bg = GlassPalette.DangerTint,
                    onClick = onRemove,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ManagerCardAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, color = tint, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditOperationsManagerSheet(
    initialManager: OperationsManager?,
    availableLocations: List<String>,
    onDismiss: () -> Unit,
    onSaveCreateOrEdit: (name: String, email: String, phone: String, title: String, active: Boolean, allLocations: Boolean, locations: List<String>, password: String) -> Unit,
    onInviteExisting: (phone: String, allLocations: Boolean, locations: List<String>) -> Unit
) {
    val isEdit = initialManager != null
    var selectedMode by remember { mutableStateOf(0) } // 0 = Create New, 1 = Invite Existing

    var name by remember(initialManager?.id) { mutableStateOf(initialManager?.name ?: "") }
    var email by remember(initialManager?.id) { mutableStateOf(initialManager?.email ?: "") }
    var phone by remember(initialManager?.id) { mutableStateOf(initialManager?.phone ?: "") }
    var password by remember { mutableStateOf("") }
    var title by remember(initialManager?.id) { mutableStateOf(initialManager?.title ?: "") }
    var isActive by remember(initialManager?.id) { mutableStateOf(initialManager?.isActive ?: true) }
    var allLocations by remember(initialManager?.id) { mutableStateOf(initialManager?.allLocations ?: true) }
    val selectedLocations = remember(initialManager?.id) {
        mutableStateListOf<String>().apply {
            initialManager?.assignedLocations?.let { addAll(it) }
        }
    }

    var invitePhone by remember { mutableStateOf("") }
    var lookupStatus by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted)
            }
            Text(
                text = if (isEdit) "Edit Operations Manager" else "Add Operations Manager",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = GlassPalette.ObsidianBlack
            )
            Spacer(modifier = Modifier.width(40.dp))
        }

        if (!isEdit) {
            // Segmented Switcher: Create New | Invite Existing
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPalette.SubtleFill)
                    .padding(4.dp)
            ) {
                listOf("Create New", "Invite Existing").forEachIndexed { idx, label ->
                    val selected = selectedMode == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color.White else Color.Transparent)
                            .clickable { selectedMode = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                        )
                    }
                }
            }
        }

        if (isEdit || selectedMode == 0) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name *") },
                placeholder = { Text("Full name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email *") },
                placeholder = { Text("email@example.com") },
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
                placeholder = { Text("10-digit mobile number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(if (isEdit) "New Password (leave blank to keep)" else "Password *") },
                placeholder = { Text("Min 6 characters") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                placeholder = { Text("e.g. Ops Head, Regional Coordinator (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPalette.CoolWhite)
                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Active", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                Switch(
                    checked = isActive,
                    onCheckedChange = { isActive = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSuccess)
                )
            }
        } else {
            Text(
                text = "Phone number of existing Operations Manager",
                fontWeight = FontWeight.Bold,
                color = GlassPalette.ObsidianBlack,
                fontSize = 14.sp
            )
            Text(
                text = "Enter the registered mobile of an Operations Manager already in the system. They can serve multiple academies under one login.",
                style = MaterialTheme.typography.bodySmall,
                color = GlassPalette.DarkMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = invitePhone,
                    onValueChange = { invitePhone = it.filter { c -> c.isDigit() }.take(10) },
                    placeholder = { Text("10-digit mobile number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        lookupStatus = if (invitePhone.length == 10) {
                            "Account verified for +91 $invitePhone"
                        } else {
                            "Enter a valid 10-digit mobile number"
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                    modifier = Modifier.height(54.dp)
                ) {
                    Text("Look up", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            lookupStatus?.let { status ->
                Text(
                    text = status,
                    fontSize = 12.sp,
                    color = if (invitePhone.length == 10) EmeraldSuccess else CrimsonError,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Location Access Section
        Text("Location Access", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
        Text(
            text = "Restrict this manager to specific locations, or leave \"All Locations\" on for academy-wide access.",
            style = MaterialTheme.typography.bodySmall,
            color = GlassPalette.DarkMuted
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPalette.CoolWhite)
                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("All Locations", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                Text("Includes future locations automatically", fontSize = 11.sp, color = GlassPalette.DarkMuted)
            }
            Switch(
                checked = allLocations,
                onCheckedChange = { allLocations = it },
                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSuccess)
            )
        }

        if (!allLocations) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableLocations.forEach { loc ->
                    val checked = loc in selectedLocations
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (checked) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                            .clickable {
                                if (checked) selectedLocations.remove(loc) else selectedLocations.add(loc)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = loc,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (checked) Color.White else GlassPalette.ObsidianBlack
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                if (isEdit || selectedMode == 0) {
                    onSaveCreateOrEdit(name, email, phone, title, isActive, allLocations, selectedLocations.toList(), password)
                } else {
                    onInviteExisting(invitePhone, allLocations, selectedLocations.toList())
                }
            },
            enabled = if (isEdit || selectedMode == 0) name.isNotBlank() else invitePhone.length >= 10,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GlassPalette.ElectricBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (!isEdit && selectedMode == 1) "Invite to my academy" else "Save",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun ManagerPermissionsScreen(
    manager: OperationsManager,
    onBack: () -> Unit,
    onSave: (Set<String>, Boolean) -> Unit
) {
    val selected = remember(manager.id, manager.permissions) {
        mutableStateListOf<String>().apply { addAll(manager.permissions) }
    }
    var allLocations by remember(manager.id, manager.allLocations) { mutableStateOf(manager.allLocations) }

    LightGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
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
                    Column {
                        Text(
                            text = "Permissions",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = manager.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "APP SECTIONS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.DarkMuted,
                    letterSpacing = 0.8.sp
                )

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ALL_PERMISSION_SECTIONS.forEachIndexed { index, (section, subtitle) ->
                            val enabled = section in selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (enabled) selected.remove(section) else selected.add(section)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (enabled) GlassPalette.SuccessTint else GlassPalette.SubtleFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (enabled) EmeraldSuccess else GlassPalette.MutedSlate,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(section, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                    Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                                Switch(
                                    checked = enabled,
                                    onCheckedChange = {
                                        if (it) {
                                            if (!selected.contains(section)) selected.add(section)
                                        } else {
                                            selected.remove(section)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSuccess)
                                )
                            }
                            if (index < ALL_PERMISSION_SECTIONS.lastIndex) {
                                HorizontalDivider(color = GlassPalette.Hairline)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPalette.SuccessTint)
                            .clickable {
                                selected.clear()
                                selected.addAll(ALL_PERMISSION_SECTIONS.map { it.first })
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Select All", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPalette.DangerTint)
                            .clickable { selected.clear() }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Deselect All", color = CrimsonError, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Text(
                    text = "LOCATION ACCESS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.DarkMuted,
                    letterSpacing = 0.8.sp
                )

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("All Locations", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text("Access all current and future locations", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                        Switch(
                            checked = allLocations,
                            onCheckedChange = { allLocations = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSuccess)
                        )
                    }
                }

                Button(
                    onClick = { onSave(selected.toSet(), allLocations) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Permissions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}
