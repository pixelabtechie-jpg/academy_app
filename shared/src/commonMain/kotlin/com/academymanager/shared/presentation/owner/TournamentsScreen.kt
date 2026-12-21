package com.academymanager.shared.presentation.owner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.core.common.toFormattedDate
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.model.UserRole
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.shared.platform.RazorpayCheckoutRequest
import com.academymanager.shared.platform.rememberPlatformLocationFetcher
import com.academymanager.shared.platform.rememberPlatformNavigator
import com.academymanager.shared.platform.rememberPlatformRazorpayLauncher
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.child
import com.academymanager.shared.util.count
import com.academymanager.shared.util.number
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import com.academymanager.shared.util.today
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val EmeraldSuccess = Color(0xFF10B981)
private val AmberWarn = Color(0xFFD97706)
private val CrimsonError = Color(0xFFDC2626)

enum class TournamentRegMode { CLOSED, INDIVIDUAL_OPEN, TEAM_OPEN }

data class TournamentEventItem(
    val id: String,
    val title: String,
    val description: String = "",
    val tournamentType: String = "KNOCKOUT",
    val visibility: String = "PUBLIC",
    val scope: String = "ACADEMY",
    val sport: String = "Sports",
    val courseId: String = "",
    val courseName: String = "",
    val category: String = "",
    val ageGroup: String = "",
    val minAge: Int? = null,
    val maxAge: Int? = null,
    val eligibilityCriteria: String = "",
    val venue: String = "",
    val venueAddress: String = "",
    val city: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val host: String = "",
    val registrationStartDate: String = "",
    val registrationCloseDate: String = "",
    val tournamentDate: String = "",
    val tournamentEndDate: String = "",
    val registrationFee: Double = 0.0,
    val maxParticipants: Int = 32,
    val confirmedParticipants: Int = 0,
    val availableSeats: Int = 32,
    val allowExternal: Boolean = false,
    val status: String = "OPEN",
    val registrationOpen: Boolean = true,
    val participationMode: String = "INDIVIDUAL",
    val participationType: String = "ACADEMY_ONLY",
    val publicUrl: String = "",
    val publicCode: String = "",
    val emoji: String = "🏆"
)

private fun Map<*, *>.toTournamentItem(): TournamentEventItem {
    val sport = text("sport").ifBlank { text("courseName").ifBlank { "Sports" } }
    val start = text("tournamentDate")
    val end = text("tournamentEndDate").ifBlank { start }
    val regOpen = this["registrationOpen"] as? Boolean ?: false
    val mode = text("participationMode").uppercase().ifBlank { "INDIVIDUAL" }
    val emoji = when {
        sport.contains("badminton", true) -> "🏸"
        sport.contains("football", true) -> "⚽"
        sport.contains("cricket", true) -> "🏏"
        sport.contains("tennis", true) -> "🎾"
        else -> "🏆"
    }
    return TournamentEventItem(
        id = text("id"),
        title = text("name"),
        description = text("description"),
        tournamentType = text("tournamentType").ifBlank { "KNOCKOUT" },
        visibility = text("visibility").ifBlank { "PUBLIC" },
        scope = text("scope").ifBlank { "ACADEMY" },
        sport = sport,
        courseId = text("courseId"),
        courseName = text("courseName"),
        category = text("category"),
        ageGroup = text("ageGroup"),
        minAge = number("minAge")?.toInt(),
        maxAge = number("maxAge")?.toInt(),
        eligibilityCriteria = text("eligibilityCriteria"),
        venue = text("venue").ifBlank { text("city") },
        venueAddress = text("formattedAddress").ifBlank { text("venueAddress") },
        city = text("city"),
        latitude = number("latitude"),
        longitude = number("longitude"),
        host = text("academyName"),
        registrationStartDate = text("registrationStartDate"),
        registrationCloseDate = text("registrationCloseDate"),
        tournamentDate = start,
        tournamentEndDate = end,
        registrationFee = amount("registrationFee"),
        maxParticipants = count("maxParticipants").coerceAtLeast(1),
        confirmedParticipants = count("confirmedParticipants"),
        availableSeats = count("availableSeats"),
        allowExternal = this["allowExternal"] as? Boolean ?: false,
        status = text("status").uppercase().ifBlank { "OPEN" },
        registrationOpen = regOpen,
        participationMode = mode,
        participationType = text("participationType").ifBlank { "ACADEMY_ONLY" },
        publicUrl = text("publicUrl"),
        publicCode = text("publicCode"),
        emoji = emoji
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TournamentsScreen(onBack: () -> Unit) {
    val operationsRepository: OperationsRepository = koinInject()
    val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase = koinInject()
    val clipboard = LocalClipboardManager.current
    val navigator = rememberPlatformNavigator()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val tournaments = remember { mutableStateListOf<TournamentEventItem>() }
    var isLoading by remember { mutableStateOf(true) }
    var reloadNonce by remember { mutableStateOf(0) }
    var isStaff by remember { mutableStateOf(true) }
    var userRole by remember { mutableStateOf(UserRole.OWNER) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var selectedTournament by remember { mutableStateOf<TournamentEventItem?>(null) }
    var editingTournament by remember { mutableStateOf<TournamentEventItem?>(null) }
    var showCreateForm by remember { mutableStateOf(false) }
    var registrationsTarget by remember { mutableStateOf<TournamentEventItem?>(null) }
    var statusMenuForId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        getCurrentUserProfileUseCase().firstOrNull()?.let { profile ->
            userRole = profile.role
            isStaff = profile.role == UserRole.OWNER || profile.role == UserRole.COACH
        }
    }

    LaunchedEffect(reloadNonce) {
        isLoading = true
        operationsRepository.getCollectionItems("default_academy", "tournaments")
            .onSuccess { items ->
                tournaments.clear()
                items.forEach { tournaments.add(it.toTournamentItem()) }
            }
            .onFailure { e ->
                snackbarHostState.showSnackbar(e.message ?: "Failed to load tournaments")
            }
        isLoading = false
    }

    if (showCreateForm || editingTournament != null) {
        CreateEditTournamentScreen(
            existing = editingTournament,
            onBack = {
                showCreateForm = false
                editingTournament = null
            },
            onSaved = {
                showCreateForm = false
                editingTournament = null
                reloadNonce++
            }
        )
        return
    }

    registrationsTarget?.let { target ->
        TournamentRegistrationsScreen(
            tournament = target,
            onBack = {
                registrationsTarget = null
                reloadNonce++
            }
        )
        return
    }

    selectedTournament?.let { event ->
        TournamentDetailView(
            event = event,
            userRole = userRole,
            onBack = {
                selectedTournament = null
                reloadNonce++
            }
        )
        return
    }

    val filtered = remember(tournaments.toList(), searchQuery, selectedStatusFilter) {
        tournaments.filter { t ->
            val matchesStatus = selectedStatusFilter == "All" || t.status.equals(selectedStatusFilter, true)
            val matchesSearch = searchQuery.isBlank() ||
                t.title.contains(searchQuery, true) ||
                t.venue.contains(searchQuery, true) ||
                t.sport.contains(searchQuery, true) ||
                t.category.contains(searchQuery, true)
            matchesStatus && matchesSearch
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
                // Header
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
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Tournaments", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text("Academy & global tournaments", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                        if (isStaff) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.24f))
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                    .clickable { showCreateForm = true }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Text("New", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search tournaments, sport, venue...") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "OPEN", "DRAFT", "CLOSED").forEach { st ->
                            TournChip(st, selectedStatusFilter == st) { selectedStatusFilter = st }
                        }
                    }
                }

                if (isLoading) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GlassPalette.ElectricBlue)
                    }
                } else if (filtered.isEmpty()) {
                    EmptyState(
                        icon = "🏆",
                        title = "No Tournaments Found",
                        subtitle = if (isStaff) "Tap + New to create a tournament." else "Check back soon for upcoming events.",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { event ->
                            val statusColor = when (event.status) {
                                "OPEN" -> EmeraldSuccess
                                "DRAFT" -> AmberWarn
                                else -> CrimsonError
                            }
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedTournament = event },
                                cornerRadius = 20.dp,
                                alpha = 0.90f
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${event.emoji} ${event.title}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = GlassPalette.ObsidianBlack,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = listOfNotNull(
                                                    event.tournamentType,
                                                    event.category.takeIf { it.isNotBlank() },
                                                    event.sport.takeIf { it.isNotBlank() }
                                                ).joinToString(" · "),
                                                fontSize = 11.sp,
                                                color = GlassPalette.DarkMuted
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(statusColor.copy(alpha = 0.14f))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(event.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = statusColor)
                                        }
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MiniInfoPill(
                                            text = if (event.scope.equals("GLOBAL", true)) "Global" else event.visibility.lowercase().replaceFirstChar { it.uppercase() },
                                            color = GlassPalette.ElectricBlue
                                        )
                                        if (event.ageGroup.isNotBlank()) {
                                            MiniInfoPill(event.ageGroup, GlassPalette.DarkMuted)
                                        }
                                        if (event.registrationOpen) {
                                            MiniInfoPill("Open registration", EmeraldSuccess)
                                        }
                                    }

                                    if (event.description.isNotBlank()) {
                                        Text(
                                            text = event.description,
                                            fontSize = 12.sp,
                                            color = GlassPalette.DarkMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(14.dp))
                                        val regWin = if (event.registrationStartDate.isNotBlank() && event.registrationCloseDate.isNotBlank()) {
                                            " · reg ${isoToLocalLabel(event.registrationStartDate)} – ${isoToLocalLabel(event.registrationCloseDate)}"
                                        } else ""
                                        Text(
                                            text = "${isoToLocalLabel(event.tournamentDate)}$regWin",
                                            fontSize = 11.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }

                                    if (event.venue.isNotBlank()) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.LocationOn, null, tint = CrimsonError, modifier = Modifier.size(14.dp))
                                            Text(event.venue, fontSize = 11.sp, color = GlassPalette.DarkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${event.confirmedParticipants}/${event.maxParticipants} registered · ${event.availableSeats} seats left",
                                            fontSize = 11.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                        Text(
                                            text = if (event.registrationFee <= 0.0) "Free" else "₹${event.registrationFee.toInt()}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (event.registrationFee <= 0.0) EmeraldSuccess else GlassPalette.ObsidianBlack
                                        )
                                    }

                                    if (isStaff) {
                                        HorizontalDivider(color = GlassPalette.Hairline)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(
                                                onClick = { registrationsTarget = event },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(Icons.Default.Person, null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Registrations", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    val url = event.publicUrl.ifBlank { "/tournaments/${event.publicCode}" }
                                                    clipboard.setText(AnnotatedString(url))
                                                    scope.launch { snackbarHostState.showSnackbar("Link copied: $url") }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(Icons.Default.Share, null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Share", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            IconButton(
                                                onClick = { editingTournament = event },
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(GlassPalette.IceBlue)
                                            ) {
                                                Icon(Icons.Default.Edit, "Edit", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                                            }

                                            Box {
                                                Row(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(GlassPalette.SubtleFill)
                                                        .clickable { statusMenuForId = event.id }
                                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(event.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                                    Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(14.dp), tint = GlassPalette.DarkMuted)
                                                }
                                                DropdownMenu(
                                                    expanded = statusMenuForId == event.id,
                                                    onDismissRequest = { statusMenuForId = null }
                                                ) {
                                                    listOf("OPEN", "DRAFT", "CLOSED").forEach { nextStatus ->
                                                        DropdownMenuItem(
                                                            text = { Text(nextStatus) },
                                                            onClick = {
                                                                statusMenuForId = null
                                                                scope.launch {
                                                                    operationsRepository.postPath(
                                                                        "/api/v1/tournaments/${event.id}/status",
                                                                        mapOf("status" to nextStatus)
                                                                    ).onSuccess {
                                                                        reloadNonce++
                                                                        snackbarHostState.showSnackbar("Status set to $nextStatus")
                                                                    }.onFailure { e ->
                                                                        snackbarHostState.showSnackbar(e.message ?: "Status update failed")
                                                                    }
                                                                }
                                                            }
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
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateEditTournamentScreen(
    existing: TournamentEventItem?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    val locationFetcher = rememberPlatformLocationFetcher()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isEdit = existing != null

    var courses by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    LaunchedEffect(Unit) {
        courses = operationsRepository.getCollectionItems("default_academy", "courses").getOrNull().orEmpty()
        if (!isEdit) {
            operationsRepository.getPath("/api/v1/tournaments/form-context").onSuccess { ctx ->
                // Prefill default venue if blank
            }
        }
    }

    var name by remember { mutableStateOf(existing?.title ?: "") }
    var tournamentType by remember { mutableStateOf(existing?.tournamentType ?: "KNOCKOUT") }
    var typeExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var visibility by remember { mutableStateOf(existing?.visibility ?: "PUBLIC") }
    var visibilityExpanded by remember { mutableStateOf(false) }
    var selectedCourseId by remember { mutableStateOf(existing?.courseId ?: "") }
    var selectedCourseName by remember { mutableStateOf(existing?.courseName ?: "") }
    var courseExpanded by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var sport by remember { mutableStateOf(existing?.sport?.takeIf { it != "Sports" } ?: "") }
    var ageGroup by remember { mutableStateOf(existing?.ageGroup ?: "") }
    var minAge by remember { mutableStateOf(existing?.minAge?.toString() ?: "") }
    var maxAge by remember { mutableStateOf(existing?.maxAge?.toString() ?: "") }
    var eligibilityCriteria by remember { mutableStateOf(existing?.eligibilityCriteria ?: "") }
    var venue by remember { mutableStateOf(existing?.venue ?: "") }
    var latitude by remember { mutableStateOf(existing?.latitude) }
    var longitude by remember { mutableStateOf(existing?.longitude) }

    val defaultToday = today().toString()
    var regOpenDate by remember { mutableStateOf(existing?.registrationStartDate?.ifBlank { defaultToday } ?: defaultToday) }
    var regCloseDate by remember { mutableStateOf(existing?.registrationCloseDate?.ifBlank { defaultToday } ?: defaultToday) }
    var tournamentDate by remember { mutableStateOf(existing?.tournamentDate?.ifBlank { defaultToday } ?: defaultToday) }
    var activeDateTarget by remember { mutableStateOf<String?>(null) }

    var registrationFee by remember { mutableStateOf(if ((existing?.registrationFee ?: 0.0) > 0) existing!!.registrationFee.toInt().toString() else "0") }
    var maxParticipants by remember { mutableStateOf((existing?.maxParticipants ?: 32).toString()) }
    var status by remember { mutableStateOf(existing?.status ?: "OPEN") }
    var statusExpanded by remember { mutableStateOf(false) }
    var allowExternal by remember { mutableStateOf(existing?.allowExternal ?: false) }
    var isSaving by remember { mutableStateOf(false) }

    activeDateTarget?.let { target ->
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { activeDateTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val iso = millis.toFormattedDate("yyyy-MM-dd")
                        when (target) {
                            "open" -> regOpenDate = iso
                            "close" -> regCloseDate = iso
                            else -> tournamentDate = iso
                        }
                    }
                    activeDateTarget = null
                }) { Text("OK", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { activeDateTarget = null }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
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
                        .background(Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)))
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
                        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isEdit) "Edit Tournament" else "New Tournament",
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Name *") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Box {
                                PickerRow("Type *", tournamentType) { typeExpanded = true }
                                DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                                    listOf("KNOCKOUT", "LEAGUE", "ROUND_ROBIN", "SWISS").forEach { t ->
                                        DropdownMenuItem(text = { Text(t) }, onClick = { tournamentType = t; typeExpanded = false })
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    PickerRow(
                                        label = "Visibility",
                                        value = if (visibility == "PRIVATE") "Academy students" else "Public"
                                    ) { visibilityExpanded = true }
                                    DropdownMenu(expanded = visibilityExpanded, onDismissRequest = { visibilityExpanded = false }) {
                                        DropdownMenuItem(text = { Text("Academy students (Private)") }, onClick = { visibility = "PRIVATE"; visibilityExpanded = false })
                                        DropdownMenuItem(text = { Text("Public") }, onClick = { visibility = "PUBLIC"; visibilityExpanded = false })
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    PickerRow("Course", selectedCourseName.ifBlank { "—" }) { courseExpanded = true }
                                    DropdownMenu(expanded = courseExpanded, onDismissRequest = { courseExpanded = false }) {
                                        DropdownMenuItem(text = { Text("None") }, onClick = { selectedCourseId = ""; selectedCourseName = ""; courseExpanded = false })
                                        courses.forEach { c ->
                                            DropdownMenuItem(
                                                text = { Text(c.text("name")) },
                                                onClick = {
                                                    selectedCourseId = c.text("id")
                                                    selectedCourseName = c.text("name")
                                                    if (sport.isBlank()) sport = c.text("name")
                                                    courseExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = category,
                                    onValueChange = { category = it },
                                    label = { Text("Category") },
                                    placeholder = { Text("e.g. Cricket U-14") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = sport,
                                    onValueChange = { sport = it },
                                    label = { Text("Sport") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = ageGroup,
                                    onValueChange = { ageGroup = it },
                                    label = { Text("Age group") },
                                    placeholder = { Text("U-14") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = minAge,
                                    onValueChange = { minAge = it.filter { c -> c.isDigit() } },
                                    label = { Text("Min age") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(0.8f)
                                )
                                OutlinedTextField(
                                    value = maxAge,
                                    onValueChange = { maxAge = it.filter { c -> c.isDigit() } },
                                    label = { Text("Max age") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            OutlinedTextField(
                                value = eligibilityCriteria,
                                onValueChange = { eligibilityCriteria = it },
                                label = { Text("Eligibility criteria") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = venue,
                                onValueChange = { venue = it },
                                label = { Text("Venue") },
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
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Tournament location", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GlassPalette.ObsidianBlack)
                                    Text(
                                        text = if (latitude != null && longitude != null) "${latitude}, ${longitude}" else "GPS not set",
                                        fontSize = 11.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        locationFetcher.fetchCurrentLocation(
                                            onSuccess = { lat, lng ->
                                                latitude = lat
                                                longitude = lng
                                                scope.launch { snackbarHostState.showSnackbar("Location updated") }
                                            },
                                            onError = { err ->
                                                scope.launch { snackbarHostState.showSnackbar(err) }
                                            }
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Use Current Location", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DatePickerTile("Reg opens *", regOpenDate, Modifier.weight(1f)) { activeDateTarget = "open" }
                                DatePickerTile("Reg closes *", regCloseDate, Modifier.weight(1f)) { activeDateTarget = "close" }
                                DatePickerTile("Event date *", tournamentDate, Modifier.weight(1f)) { activeDateTarget = "event" }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = registrationFee,
                                    onValueChange = { registrationFee = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text("Fee (₹, 0 = free)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = maxParticipants,
                                    onValueChange = { maxParticipants = it.filter { c -> c.isDigit() } },
                                    label = { Text("Max participants *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Box {
                                PickerRow("Status", status) { statusExpanded = true }
                                DropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                                    listOf("OPEN", "DRAFT", "CLOSED").forEach { s ->
                                        DropdownMenuItem(text = { Text(s) }, onClick = { status = s; statusExpanded = false })
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { allowExternal = !allowExternal },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = allowExternal,
                                    onCheckedChange = { allowExternal = it },
                                    colors = CheckboxDefaults.colors(checkedColor = GlassPalette.ElectricBlue)
                                )
                                Text(
                                    text = "Allow external / public participants to register through the public form",
                                    fontSize = 12.sp,
                                    color = GlassPalette.ObsidianBlack
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Tournament name is required") }
                                return@Button
                            }
                            scope.launch {
                                isSaving = true
                                val payload = buildMap<String, Any> {
                                    put("name", name.trim())
                                    put("tournamentType", tournamentType)
                                    if (description.isNotBlank()) put("description", description.trim())
                                    put("visibility", visibility)
                                    if (selectedCourseId.isNotBlank()) put("courseId", selectedCourseId)
                                    if (category.isNotBlank()) put("category", category.trim())
                                    if (sport.isNotBlank()) put("sport", sport.trim())
                                    if (ageGroup.isNotBlank()) put("ageGroup", ageGroup.trim())
                                    minAge.toIntOrNull()?.let { put("minAge", it) }
                                    maxAge.toIntOrNull()?.let { put("maxAge", it) }
                                    if (eligibilityCriteria.isNotBlank()) put("eligibilityCriteria", eligibilityCriteria.trim())
                                    if (venue.isNotBlank()) put("venue", venue.trim())
                                    latitude?.let { put("latitude", it) }
                                    longitude?.let { put("longitude", it) }
                                    put("registrationStartDate", regOpenDate)
                                    put("registrationCloseDate", regCloseDate)
                                    put("tournamentDate", tournamentDate)
                                    put("registrationFee", registrationFee.toDoubleOrNull() ?: 0.0)
                                    put("maxParticipants", (maxParticipants.toIntOrNull() ?: 32).coerceAtLeast(1))
                                    put("allowExternal", allowExternal)
                                    put("status", status)
                                }
                                val result = if (isEdit) {
                                    operationsRepository.putPath("/api/v1/tournaments/${existing!!.id}", payload)
                                } else {
                                    operationsRepository.postPath("/api/v1/tournaments", payload)
                                }
                                result.onSuccess { onSaved() }
                                    .onFailure { e -> snackbarHostState.showSnackbar(e.message ?: "Failed to save tournament") }
                                isSaving = false
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        if (isSaving) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text("Save tournament", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentRegistrationsScreen(
    tournament: TournamentEventItem,
    onBack: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var registrations by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var students by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var reloadNonce by remember { mutableStateOf(0) }
    var showRegisterStudentsDialog by remember { mutableStateOf(false) }
    var selectedStudentIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var markPaidOffline by remember { mutableStateOf(true) }

    LaunchedEffect(tournament.id, reloadNonce) {
        isLoading = true
        operationsRepository.getPath("/api/v1/tournaments/${tournament.id}/registrations")
            .onSuccess { res -> registrations = res.rows("items").ifEmpty { res.rows("content") } }
            .onFailure { e -> snackbarHostState.showSnackbar(e.message ?: "Failed to load registrations") }
        if (students.isEmpty()) {
            students = operationsRepository.getCollectionItems("default_academy", "students").getOrNull().orEmpty()
        }
        isLoading = false
    }

    if (showRegisterStudentsDialog) {
        AlertDialog(
            onDismissRequest = { showRegisterStudentsDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Register Academy Students", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.clickable { markPaidOffline = !markPaidOffline },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = markPaidOffline, onCheckedChange = { markPaidOffline = it })
                        Text("Mark fee paid offline", fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                    }
                    Column(modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState())) {
                        students.forEach { s ->
                            val sId = s.text("id")
                            val sName = s.text("fullName").ifBlank { s.text("name") }
                            val checked = sId in selectedStudentIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedStudentIds = if (checked) selectedStudentIds - sId else selectedStudentIds + sId
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        selectedStudentIds = if (isChecked) selectedStudentIds + sId else selectedStudentIds - sId
                                    }
                                )
                                Text(sName, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedStudentIds.isEmpty()) return@Button
                        showRegisterStudentsDialog = false
                        scope.launch {
                            operationsRepository.postPath(
                                "/api/v1/tournaments/${tournament.id}/register-students",
                                mapOf("studentIds" to selectedStudentIds.toList(), "markPaidOffline" to markPaidOffline)
                            ).onSuccess {
                                selectedStudentIds = emptySet()
                                reloadNonce++
                                snackbarHostState.showSnackbar("Students registered")
                            }.onFailure { e ->
                                snackbarHostState.showSnackbar(e.message ?: "Registration failed")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) { Text("Register (${selectedStudentIds.size})", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showRegisterStudentsDialog = false }) { Text("Cancel") } }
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Registrations", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text(tournament.title, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.24f))
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable { showRegisterStudentsDialog = true }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Students", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }

                if (isLoading) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GlassPalette.ElectricBlue)
                    }
                } else if (registrations.isEmpty()) {
                    EmptyState(icon = "📋", title = "No Registrations Yet", subtitle = "Tap + Students or share the registration link.", modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(registrations) { reg ->
                            val regId = reg.text("id")
                            val appStatus = reg.text("applicationStatus").uppercase().ifBlank { reg.text("status").uppercase() }
                            val payStatus = reg.text("paymentStatus").uppercase()
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(reg.text("participantName"), fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                            Text(
                                                text = listOfNotNull(
                                                    reg.text("registrationNumber").takeIf { it.isNotBlank() },
                                                    reg.text("phone").takeIf { it.isNotBlank() },
                                                    payStatus.takeIf { it.isNotBlank() }
                                                ).joinToString(" · "),
                                                fontSize = 11.sp,
                                                color = GlassPalette.DarkMuted
                                            )
                                        }
                                        MiniInfoPill(
                                            text = appStatus,
                                            color = when (appStatus) {
                                                "APPROVED", "CONFIRMED" -> EmeraldSuccess
                                                "REJECTED" -> CrimsonError
                                                else -> AmberWarn
                                            }
                                        )
                                    }
                                    if (appStatus == "PENDING") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    scope.launch {
                                                        operationsRepository.postPath(
                                                            "/api/v1/tournaments/${tournament.id}/registrations/$regId/review",
                                                            mapOf("decision" to "APPROVED")
                                                        ).onSuccess { reloadNonce++ }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                modifier = Modifier.weight(1f).height(34.dp)
                                            ) { Text("Approve", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                            OutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        operationsRepository.postPath(
                                                            "/api/v1/tournaments/${tournament.id}/registrations/$regId/review",
                                                            mapOf("decision" to "REJECTED")
                                                        ).onSuccess { reloadNonce++ }
                                                    }
                                                },
                                                border = BorderStroke(1.dp, CrimsonError),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                modifier = Modifier.weight(1f).height(34.dp)
                                            ) { Text("Reject", color = CrimsonError, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TournamentDetailView(
    event: TournamentEventItem,
    userRole: UserRole,
    onBack: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    val razorpayLauncher = rememberPlatformRazorpayLauncher()
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var fullName by remember { mutableStateOf("") }
    var dobIso by remember { mutableStateOf("") }
    var showDobPicker by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Select") }
    var genderExpanded by remember { mutableStateOf(false) }
    var guardianName by remember { mutableStateOf("") }
    var academyClub by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    if (showDobPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDobPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dobIso = it.toFormattedDate("yyyy-MM-dd") }
                    showDobPicker = false
                }) { Text("OK", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showDobPicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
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
                        .background(Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(event.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(
                            onClick = {
                                val url = event.publicUrl.ifBlank { "/tournaments/${event.publicCode}" }
                                clipboard.setText(AnnotatedString(url))
                                scope.launch { snackbarHostState.showSnackbar("Tournament link copied") }
                            },
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                        ) { Icon(Icons.Default.Share, "Share", tint = Color.White, modifier = Modifier.size(18.dp)) }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Summary Card matching Screenshot 5
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${event.emoji} ${event.title}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                                    Text("Organised by ${event.host.ifBlank { "Academy" }} · ${event.tournamentType} · ${event.sport}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (event.registrationFee <= 0.0) "Free" else "₹${event.registrationFee.toInt()}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Text("registration fee", fontSize = 10.sp, color = GlassPalette.DarkMuted)
                                }
                            }
                            if (event.description.isNotBlank()) Text(event.description, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                            Text("📅 Tournament on ${isoToLocalLabel(event.tournamentDate)}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            if (event.registrationStartDate.isNotBlank() && event.registrationCloseDate.isNotBlank()) {
                                Text("📅 Registration ${isoToLocalLabel(event.registrationStartDate)} – ${isoToLocalLabel(event.registrationCloseDate)}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            }
                            if (event.venue.isNotBlank() || event.venueAddress.isNotBlank()) {
                                Text("📍 ${event.venueAddress.ifBlank { event.venue }}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            }
                            Text("👥 ${event.availableSeats} of ${event.maxParticipants} seats available", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            Text("Registration Status: ${event.status} · Participation: ${event.participationMode}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                            if (event.ageGroup.isNotBlank()) Text("Age group: ${event.ageGroup}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            if (event.eligibilityCriteria.isNotBlank()) Text("Eligibility: ${event.eligibilityCriteria}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                        }
                    }

                    // Participant details form matching Screenshot 6
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Participant details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full name *") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            DatePickerTile("Date of birth *", dobIso.ifBlank { "Pick date of birth" }, Modifier.fillMaxWidth()) { showDobPicker = true }
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' } },
                                label = { Text("Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box {
                                PickerRow("Gender", gender) { genderExpanded = true }
                                DropdownMenu(expanded = genderExpanded, onDismissRequest = { genderExpanded = false }) {
                                    listOf("Male", "Female", "Other").forEach { g ->
                                        DropdownMenuItem(text = { Text(g) }, onClick = { gender = g; genderExpanded = false })
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = guardianName,
                                onValueChange = { guardianName = it },
                                label = { Text("Guardian name") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = academyClub,
                                onValueChange = { academyClub = it },
                                label = { Text("Academy / club") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Notes") },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                colors = glassTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    if (fullName.isBlank() || dobIso.isBlank()) {
                                        scope.launch { snackbarHostState.showSnackbar("Full name and date of birth are required") }
                                        return@Button
                                    }
                                    if (email.isBlank() && phone.isBlank()) {
                                        scope.launch { snackbarHostState.showSnackbar("Provide an email or phone number") }
                                        return@Button
                                    }
                                    scope.launch {
                                        isSubmitting = true
                                        val payload = buildMap<String, Any> {
                                            put("participantName", fullName.trim())
                                            put("dateOfBirth", dobIso)
                                            if (email.isNotBlank()) put("email", email.trim())
                                            if (phone.isNotBlank()) put("phone", phone.trim())
                                            if (gender != "Select") put("gender", gender.uppercase())
                                            if (guardianName.isNotBlank()) put("guardianName", guardianName.trim())
                                            if (academyClub.isNotBlank()) put("participantAcademyName", academyClub.trim())
                                            if (notes.isNotBlank()) put("notes", notes.trim())
                                        }
                                        operationsRepository.postPath("/api/v1/tournaments/${event.id}/register", payload)
                                            .onSuccess { res ->
                                                val payRequired = res["paymentRequired"] as? Boolean ?: false
                                                val checkout = res.child("checkout")
                                                val orderId = checkout.text("orderId")
                                                val keyId = checkout.text("keyId")
                                                val paise = checkout.number("amountInPaise")?.toLong() ?: (event.registrationFee * 100).toLong()
                                                if (payRequired && orderId.isNotBlank() && keyId.isNotBlank()) {
                                                    razorpayLauncher.startCheckout(
                                                        RazorpayCheckoutRequest(
                                                            keyId = keyId,
                                                            orderId = orderId,
                                                            amountInPaise = paise,
                                                            name = event.title,
                                                            description = "Tournament registration",
                                                            prefillName = fullName.trim(),
                                                            prefillEmail = email.trim(),
                                                            prefillContact = phone.trim()
                                                        ),
                                                        onSuccess = { paymentId, rzpOrderId, signature ->
                                                            scope.launch {
                                                                operationsRepository.postPath(
                                                                    "/api/v1/tournaments/payments/verify",
                                                                    mapOf(
                                                                        "razorpayOrderId" to rzpOrderId,
                                                                        "razorpayPaymentId" to paymentId,
                                                                        "razorpaySignature" to signature
                                                                    )
                                                                ).onSuccess {
                                                                    snackbarHostState.showSnackbar("Registered & paid successfully!")
                                                                }.onFailure { err ->
                                                                    snackbarHostState.showSnackbar(err.message ?: "Payment verification failed")
                                                                }
                                                            }
                                                        },
                                                        onFailure = { _, desc, cancelled ->
                                                            scope.launch {
                                                                snackbarHostState.showSnackbar(if (cancelled) "Payment cancelled" else desc)
                                                            }
                                                        }
                                                    )
                                                } else {
                                                    snackbarHostState.showSnackbar("Registration submitted!")
                                                }
                                            }
                                            .onFailure { e ->
                                                snackbarHostState.showSnackbar(e.message ?: "Registration failed")
                                            }
                                        isSubmitting = false
                                    }
                                },
                                enabled = !isSubmitting && event.registrationOpen,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = if (!event.registrationOpen) "Registration Closed"
                                        else if (event.registrationFee <= 0.0) "Register"
                                        else "Register & pay ₹${event.registrationFee.toInt()}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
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

@Composable
private fun TournChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.85f))
            .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
    }
}

@Composable
private fun MiniInfoPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun PickerRow(label: String, value: String, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPalette.PureWhite)
                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(value, fontSize = 13.sp, color = GlassPalette.ObsidianBlack, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ArrowDropDown, null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun DatePickerTile(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPalette.PureWhite)
                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(value)) isoToLocalLabel(value) else value,
                fontSize = 12.sp,
                color = GlassPalette.ObsidianBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(15.dp))
        }
    }
}
