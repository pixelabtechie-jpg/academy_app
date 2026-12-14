package com.academymanager.shared.presentation.locations

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.shared.platform.rememberPlatformLocationFetcher
import kotlin.math.round
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPullToRefreshBox
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.randomUuid
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AcademyLocation(
    val id: String = "",
    val name: String = "",
    val city: String = "",
    val address: String = "",
    val phone: String = "",
    val latitude: String = "",
    val longitude: String = "",
    val geofenceRadiusMeters: Int = 200,
    val batchCount: Int = 1,
    val isActive: Boolean = true
)

class LocationViewModel constructor(
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _locations = MutableStateFlow<List<AcademyLocation>>(emptyList())
    val locations: StateFlow<List<AcademyLocation>> = _locations.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        loadLocations()
    }

    fun clearMessage() {
        _errorMessage.value = null
    }

    private fun loadLocations() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            operationsRepository.getCollectionItems("default_academy", "locations").fold(
                onSuccess = { items ->
                    val mapped = items.mapNotNull { m ->
                        val name = (m["name"] as? String)?.trim().orEmpty()
                        if (name.isBlank()) return@mapNotNull null
                        AcademyLocation(
                            id = (m["id"] as? String).orEmpty().ifBlank { randomUuid() },
                            name = name,
                            city = (m["city"] as? String).orEmpty(),
                            address = (m["address"] as? String).orEmpty(),
                            phone = (m["phone"] as? String).orEmpty(),
                            latitude = m["latitude"]?.toString().orEmpty(),
                            longitude = m["longitude"]?.toString().orEmpty(),
                            geofenceRadiusMeters = (m["geofenceRadiusMeters"] as? Number)?.toInt() ?: 200,
                            isActive = ((m["status"] as? String)?.uppercase() != "INACTIVE")
                        )
                    }
                    _locations.value = mapped
                    _isLoading.value = false
                },
                onFailure = { e ->
                    _errorMessage.value = e.message ?: "Failed to load locations"
                    _isLoading.value = false
                }
            )
        }
    }

    fun addLocation(
        name: String,
        city: String,
        address: String,
        phone: String,
        latitude: String,
        longitude: String,
        radius: Int
    ) {
        if (name.isBlank()) return
        val trimmedName = name.trim()
        val codePrefix = trimmedName.uppercase().replace(Regex("[^A-Z0-9]"), "").take(6).ifBlank { "BR" }
        val code = "$codePrefix-${currentTimeMillis() % 1000}"
        val payload = buildMap<String, Any> {
            put("name", trimmedName)
            put("code", code)
            if (city.isNotBlank()) put("city", city.trim())
            if (address.isNotBlank()) put("address", address.trim())
            if (phone.isNotBlank()) put("phone", phone.trim())
            latitude.trim().toDoubleOrNull()?.let { put("latitude", it) }
            longitude.trim().toDoubleOrNull()?.let { put("longitude", it) }
            put("geofenceRadiusMeters", radius)
        }
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            operationsRepository.addCollectionItem("default_academy", "locations", payload).fold(
                onSuccess = { loadLocations() },
                onFailure = { e ->
                    _errorMessage.value = e.message ?: "Failed to add location"
                    _isLoading.value = false
                }
            )
        }
    }

    fun toggleActive(id: String) {
        val current = _locations.value.firstOrNull { it.id == id } ?: return
        val nextActive = !current.isActive
        _locations.update { list ->
            list.map { if (it.id == id) it.copy(isActive = nextActive) else it }
        }
        viewModelScope.launch {
            operationsRepository.updateCollectionItem(
                "default_academy",
                "locations",
                id,
                current.copy(isActive = nextActive).toPayload()
            ).onFailure { e ->
                _errorMessage.value = e.message ?: "Failed to update location"
                _locations.update { list -> list.map { if (it.id == id) current else it } }
            }
        }
    }

    // PUT /sub-academies/{id} replaces the branch, so always send every field.
    private fun AcademyLocation.toPayload(): Map<String, Any> = buildMap {
        put("name", name)
        if (city.isNotBlank()) put("city", city)
        if (address.isNotBlank()) put("address", address)
        if (phone.isNotBlank()) put("phone", phone)
        latitude.toDoubleOrNull()?.let { put("latitude", it) }
        longitude.toDoubleOrNull()?.let { put("longitude", it) }
        put("geofenceRadiusMeters", geofenceRadiusMeters)
        put("status", if (isActive) "ACTIVE" else "INACTIVE")
    }

    fun updateLocation(
        id: String,
        name: String,
        city: String,
        address: String,
        phone: String,
        latitude: String,
        longitude: String,
        radius: Int
    ) {
        if (name.isBlank()) return
        var updatedLoc: AcademyLocation? = null
        _locations.update { list ->
            list.map { loc ->
                if (loc.id == id) {
                    loc.copy(
                        name = name.trim(),
                        city = city.trim().ifBlank { loc.city },
                        address = address.trim(),
                        phone = phone.trim(),
                        latitude = latitude.trim(),
                        longitude = longitude.trim(),
                        geofenceRadiusMeters = radius
                    ).also { updatedLoc = it }
                } else {
                    loc
                }
            }
        }
        updatedLoc?.let { loc ->
            val payload = loc.toPayload()
            viewModelScope.launch {
                operationsRepository.updateCollectionItem(
                    "default_academy",
                    "locations",
                    loc.id,
                    payload
                ).onFailure { e ->
                    _errorMessage.value = e.message ?: "Failed to update location"
                }
            }
        }
    }

    /**
     * The backend has no DELETE for branches (sub-academies), so "delete" deactivates the branch.
     * It stays in the list marked inactive and can be re-activated.
     */
    fun deleteLocation(id: String) {
        val current = _locations.value.firstOrNull { it.id == id } ?: return
        if (!current.isActive) {
            _errorMessage.value = "Branches can't be deleted on the server; this one is already inactive"
            return
        }
        toggleActive(id)
        _errorMessage.value = "Branches can't be deleted on the server, so this one was deactivated"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationsScreen(
    onBack: () -> Unit,
    openAddDirectly: Boolean = false,
    viewModel: LocationViewModel = koinViewModel()
) {
    val locations by viewModel.locations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    var showAddSheet by remember { mutableStateOf(openAddDirectly) }
    var editingLocation by remember { mutableStateOf<AcademyLocation?>(null) }

    LightGlassBackdrop {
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
                    Column {
                        Text(
                            text = "Locations",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlassPalette.ObsidianBlack
                        )
                        Text(
                            text = "${locations.size} training venues",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                    }
                }

                Button(
                    onClick = { showAddSheet = true },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            GlassPullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                if (isLoading && locations.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Loading training venues...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GlassPalette.DarkMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else if (errorMessage != null && locations.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = errorMessage ?: "Unable to load locations",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else if (locations.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = GlassPalette.ElectricBlue,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "No locations added yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ObsidianBlack
                                )
                                Text(
                                    text = "Tap + Add above to add your first training venue or center.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                        }
                    }
                } else {
                    errorMessage?.let { message ->
                        item(key = "location_message") {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GlassPalette.ObsidianBlack,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { viewModel.clearMessage() }) {
                                        Text("OK", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    items(locations, key = { it.id }) { loc ->
                        LocationGlassCard(
                            location = loc,
                            onEdit = { editingLocation = loc },
                            onToggleActive = { viewModel.toggleActive(loc.id) },
                            onDelete = { viewModel.deleteLocation(loc.id) }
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
            LocationFormSheetContent(
                title = "Add Location",
                submitLabel = "Add Location",
                initialLocation = null,
                onDismiss = { showAddSheet = false },
                onSubmit = { name, city, address, phone, lat, lng, radius ->
                    viewModel.addLocation(name, city, address, phone, lat, lng, radius)
                    showAddSheet = false
                }
            )
        }
    }

    editingLocation?.let { loc ->
        ModalBottomSheet(
            onDismissRequest = { editingLocation = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            LocationFormSheetContent(
                title = "Edit Location",
                submitLabel = "Save Changes",
                initialLocation = loc,
                onDismiss = { editingLocation = null },
                onSubmit = { name, city, address, phone, lat, lng, radius ->
                    viewModel.updateLocation(loc.id, name, city, address, phone, lat, lng, radius)
                    editingLocation = null
                }
            )
        }
    }
}

@Composable
private fun LocationGlassCard(
    location: AcademyLocation,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        alpha = 0.84f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassPalette.IceBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = GlassPalette.ElectricBlue
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = location.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack
                    )
                    if (location.city.isNotBlank()) {
                        Text(
                            text = location.city,
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.ElectricBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (location.address.isNotBlank()) {
                        Text(
                            text = location.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (location.phone.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(location.phone, style = MaterialTheme.typography.labelSmall, color = GlassPalette.ObsidianBlack)
                        }
                    }
                }
            }

            // Status Badges Row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LocationMetaPill("${location.batchCount} batches", false)
                LocationMetaPill(if (location.isActive) "Active" else "Inactive", location.isActive)
                LocationMetaPill("${location.geofenceRadiusMeters}m fence", true)
            }

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LocationActionButton(Icons.Default.Edit, "Edit", true, onEdit, Modifier.weight(1f))
                LocationActionButton(
                    Icons.Default.Close,
                    if (location.isActive) "Deactivate" else "Activate",
                    false,
                    onToggleActive,
                    Modifier.weight(1f)
                )
                LocationActionButton(Icons.Default.Delete, "Delete", false, onDelete, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LocationMetaPill(text: String, highlight: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (highlight) GlassPalette.IceBlue else GlassPalette.SubtleFill)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
        )
    }
}

@Composable
private fun LocationActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
private fun LocationFormSheetContent(
    title: String,
    submitLabel: String,
    initialLocation: AcademyLocation?,
    onDismiss: () -> Unit,
    onSubmit: (name: String, city: String, address: String, phone: String, lat: String, lng: String, radius: Int) -> Unit
) {
    var name by remember(initialLocation?.id) { mutableStateOf(initialLocation?.name ?: "") }
    var city by remember(initialLocation?.id) { mutableStateOf(initialLocation?.city ?: "") }
    var address by remember(initialLocation?.id) { mutableStateOf(initialLocation?.address ?: "") }
    var phone by remember(initialLocation?.id) { mutableStateOf(initialLocation?.phone ?: "") }
    var latitude by remember(initialLocation?.id) { mutableStateOf(initialLocation?.latitude ?: "") }
    var longitude by remember(initialLocation?.id) { mutableStateOf(initialLocation?.longitude ?: "") }
    var radiusText by remember(initialLocation?.id) { mutableStateOf((initialLocation?.geofenceRadiusMeters ?: 200).toString()) }
    var isFetchingLocation by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }
    val locationFetcher = rememberPlatformLocationFetcher()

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
                text = title,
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
            placeholder = { Text("e.g. Main Branch") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("City") },
            placeholder = { Text("City name") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Address") },
            placeholder = { Text("Full address") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
            label = { Text("Phone") },
            placeholder = { Text("Contact phone") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Geofence Setup", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
        Text("Set GPS coordinates for check-in/out geofencing", style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPalette.IceBlue)
                .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                .clickable(enabled = !isFetchingLocation) {
                    isFetchingLocation = true
                    locationError = null
                    locationFetcher.fetchCurrentLocation(
                        onSuccess = { lat, lng ->
                            latitude = (round(lat * 1_000_000.0) / 1_000_000.0).toString()
                            longitude = (round(lng * 1_000_000.0) / 1_000_000.0).toString()
                            isFetchingLocation = false
                            locationError = null
                        },
                        onError = { message ->
                            isFetchingLocation = false
                            locationError = message
                        }
                    )
                }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isFetchingLocation) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = GlassPalette.ElectricBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Getting Current Location...", fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                } else {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Use Current Location", fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                }
            }
        }

        if (!locationError.isNullOrBlank()) {
            Text(
                text = locationError!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = latitude,
                onValueChange = { latitude = it },
                label = { Text("Latitude") },
                placeholder = { Text("12.9716") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = longitude,
                onValueChange = { longitude = it },
                label = { Text("Longitude") },
                placeholder = { Text("77.5946") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = radiusText,
            onValueChange = { radiusText = it.filter { c -> c.isDigit() } },
            label = { Text("Geofence Radius (metres)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                onSubmit(
                    name,
                    city,
                    address,
                    phone,
                    latitude,
                    longitude,
                    radiusText.toIntOrNull() ?: 200
                )
            },
            enabled = name.isNotBlank(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GlassPalette.ElectricBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(submitLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}
