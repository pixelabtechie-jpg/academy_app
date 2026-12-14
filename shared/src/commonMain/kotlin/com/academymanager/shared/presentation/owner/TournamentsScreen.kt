package com.academymanager.shared.presentation.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.domain.repository.OperationsRepository
import org.koin.compose.koinInject
import com.academymanager.core.ui.components.glassTextFieldColors
import kotlinx.coroutines.launch

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)

enum class TournamentRegMode { CLOSED, INDIVIDUAL_OPEN, TEAM_OPEN }

data class TournamentEventItem(
    val id: String,
    val title: String,
    val sport: String,
    val venue: String,
    val host: String,
    val dates: String,
    val statusFilter: String, // Live, Upcoming, Past
    val regMode: TournamentRegMode,
    val emoji: String
)

@Composable
fun TournamentsScreen(onBack: () -> Unit) {
    val tournaments = remember { androidx.compose.runtime.mutableStateListOf<TournamentEventItem>() }
    val operationsRepository: OperationsRepository = koinInject()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getCollectionItems("default_academy", "tournaments").onSuccess { items ->
            tournaments.clear()
            items.forEach { m ->
                val sport = (m["sport"] as? String).orEmpty().ifBlank { "Sports" }
                val start = (m["tournamentDate"] as? String).orEmpty()
                val end = (m["tournamentEndDate"] as? String).orEmpty().ifBlank { start }
                val regOpen = m["registrationOpen"] as? Boolean ?: false
                val mode = (m["participationMode"] as? String).orEmpty().uppercase()
                val regMode = when {
                    !regOpen -> TournamentRegMode.CLOSED
                    mode == "TEAM" -> TournamentRegMode.TEAM_OPEN
                    else -> TournamentRegMode.INDIVIDUAL_OPEN
                }
                val rawStatus = (m["status"] as? String).orEmpty().uppercase()
                val filterStatus = when (rawStatus) {
                    "LIVE", "ONGOING", "IN_PROGRESS" -> "Live"
                    "COMPLETED", "PAST", "CLOSED" -> "Past"
                    else -> "Upcoming"
                }
                val emoji = when {
                    sport.contains("badminton", true) -> "🏸"
                    sport.contains("football", true) -> "⚽"
                    sport.contains("cricket", true) -> "🏏"
                    else -> "🏆"
                }
                tournaments.add(
                    TournamentEventItem(
                        id = (m["id"] as? String).orEmpty(),
                        title = (m["name"] as? String).orEmpty(),
                        sport = sport,
                        venue = (m["venue"] as? String).orEmpty().ifBlank { (m["city"] as? String).orEmpty() },
                        host = (m["academyName"] as? String).orEmpty(),
                        dates = if (start.isNotBlank()) "$start — $end" else "",
                        statusFilter = filterStatus,
                        regMode = regMode,
                        emoji = emoji
                    )
                )
            }
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedSport by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf("Upcoming") }
    var selectedTournament by remember { mutableStateOf<TournamentEventItem?>(null) }

    selectedTournament?.let { event ->
        TournamentDetailView(
            event = event,
            onBack = { selectedTournament = null }
        )
        return
    }

    val filtered = remember(tournaments, searchQuery, selectedSport, selectedStatus) {
        tournaments.filter { t ->
            val matchesSport = selectedSport == "All" || t.sport.equals(selectedSport, true)
            val matchesStatus = t.statusFilter.equals(selectedStatus, true)
            val matchesSearch = searchQuery.isBlank() ||
                t.title.contains(searchQuery, true) ||
                t.venue.contains(searchQuery, true)
            matchesSport && matchesStatus && matchesSearch
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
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
                            Text("Tournaments", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Browse events across all sports", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search tournaments or venues") },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("All", "Badminton", "Football", "Cricket").forEach { sp ->
                                    TournChip(sp, selectedSport == sp) { selectedSport = sp }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Live", "Upcoming", "Past").forEach { st ->
                                    TournChip(st, selectedStatus == st) { selectedStatus = st }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("For You", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text("0", color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.86f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Star, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Nothing coming up yet", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                Text(
                                    text = "Tournaments hosted by or featuring your academy will land here.",
                                    fontSize = 11.sp,
                                    color = GlassPalette.DarkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Discover", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text("${filtered.size}", color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    items(filtered, key = { it.id }) { event ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTournament = event },
                            cornerRadius = 18.dp,
                            alpha = 0.90f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(event.emoji, fontSize = 26.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(GlassPalette.IceBlue)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(event.sport.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                    }
                                    Text(
                                        text = event.title,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack,
                                        fontSize = 14.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(event.venue, fontSize = 11.sp, color = GlassPalette.DarkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentDetailView(
    event: TournamentEventItem,
    onBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
                            Text(
                                text = event.title,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                scope.launch { snackbarHostState.showSnackbar("Sharing tournaments isn't available in the app yet.") }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Default.Share, "Share", tint = Color.White, modifier = Modifier.size(18.dp))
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
                    // Hero summary card
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(event.emoji, fontSize = 40.sp)
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlassPalette.ObsidianBlack,
                                textAlign = TextAlign.Center
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(event.dates, fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = CrimsonError, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(event.venue, fontSize = 12.sp, color = GlassPalette.DarkMuted, textAlign = TextAlign.Center)
                            }
                            Text("Hosted by ${event.host}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)

                            val (badgeText, badgeColor, badgeBg) = when (event.regMode) {
                                TournamentRegMode.CLOSED -> Triple("REGISTRATION CLOSED", CrimsonError, GlassPalette.DangerTintStrong)
                                TournamentRegMode.INDIVIDUAL_OPEN -> Triple("REGISTRATION OPEN", EmeraldSuccess, GlassPalette.SuccessTint)
                                TournamentRegMode.TEAM_OPEN -> Triple("TEAM REGISTRATION OPEN", EmeraldSuccess, GlassPalette.SuccessTint)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(badgeBg)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(badgeText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                            }
                        }
                    }

                    when (event.regMode) {
                        TournamentRegMode.CLOSED -> {
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.88f) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Tournament Highlights", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    Text("• Total Prize Money: ₹1 LAKH+", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                    Text("• Categories: U-9, U-11, U-13, U-17, Open & Amateur (Singles & Doubles)", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                    Text("• Registration Fee: ₹500–₹700 singles, ₹800–₹1,200 doubles", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.WarningTint)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "Registration for this championship is not open. Please check back later.",
                                    fontSize = 12.sp,
                                    color = GlassPalette.WarningText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        TournamentRegMode.INDIVIDUAL_OPEN -> {
                            val selectedEvents = remember { mutableStateListOf<String>() }
                            val categories = listOf(
                                Triple("u9_bs", "U-9 Boys Singles", 500),
                                Triple("u9_gs", "U-9 Girls Singles", 500),
                                Triple("u11_bs", "U-11 Boys Singles", 500),
                                Triple("u11_gs", "U-11 Girls Singles", 500),
                                Triple("u13_xd", "U-13 Mixed Doubles", 500),
                                Triple("open_ms", "Men's Singles", 800),
                                Triple("open_ws", "Women's Singles", 800)
                            )
                            var fullName by remember { mutableStateOf("") }
                            var phone by remember { mutableStateOf("") }
                            var email by remember { mutableStateOf("") }
                            var txnRef by remember { mutableStateOf("") }

                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("1. SELECT EVENTS", fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, fontSize = 12.sp)
                                    categories.forEach { (id, label, fee) ->
                                        val checked = id in selectedEvents
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (checked) GlassPalette.IceBlue else GlassPalette.CoolWhite)
                                                .clickable {
                                                    if (checked) selectedEvents.remove(id) else selectedEvents.add(id)
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = {
                                                    if (it) selectedEvents.add(id) else selectedEvents.remove(id)
                                                },
                                                colors = CheckboxDefaults.colors(checkedColor = GlassPalette.ElectricBlue)
                                            )
                                            Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                                            Text("₹$fee", fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                        }
                                    }
                                }
                            }

                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("2. YOUR DETAILS", fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, fontSize = 12.sp)
                                    OutlinedTextField(
                                        value = fullName, onValueChange = { fullName = it },
                                        label = { Text("Full Name *") }, singleLine = true,
                                        shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                                        label = { Text("Phone *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true, shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = email, onValueChange = { email = it },
                                        label = { Text("Email") }, singleLine = true,
                                        shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            val totalPayable = categories.filter { it.first in selectedEvents }.sumOf { it.third }
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("3. PAYMENT", fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, fontSize = 12.sp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassPalette.IceBlue)
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("TOTAL PAYABLE", fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue, fontSize = 12.sp)
                                        Text("₹$totalPayable", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ElectricBlue, fontSize = 20.sp)
                                    }
                                    OutlinedTextField(
                                        value = txnRef, onValueChange = { txnRef = it },
                                        label = { Text("UPI Transaction ID / Reference") }, singleLine = true,
                                        shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            scope.launch { snackbarHostState.showSnackbar("Registering in the app isn't available yet. Nothing was submitted.") }
                                        },
                                        enabled = fullName.isNotBlank() && phone.length >= 10 && selectedEvents.isNotEmpty(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                                        modifier = Modifier.fillMaxWidth().height(52.dp)
                                    ) {
                                        Text("Submit Registration", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        TournamentRegMode.TEAM_OPEN -> {
                            var teamName by remember { mutableStateOf("") }
                            var clubName by remember { mutableStateOf("") }
                            var managerName by remember { mutableStateOf("") }
                            var managerPhone by remember { mutableStateOf("") }
                            var coachName by remember { mutableStateOf("") }
                            val squadPlayers = remember { mutableStateListOf("", "", "") }

                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("STEP 1 · CATEGORY", fontWeight = FontWeight.Bold, color = EmeraldSuccess, fontSize = 11.sp)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(GlassPalette.SuccessTint)
                                            .border(1.dp, EmeraldSuccess.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                            .padding(12.dp)
                                    ) {
                                        Column {
                                            Text("U11", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                                            Text("5v5 · Squad up to 7 · 15 min matches · ₹3,500", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                        }
                                    }

                                    Text("STEP 2 · TEAM DETAILS", fontWeight = FontWeight.Bold, color = EmeraldSuccess, fontSize = 11.sp)
                                    OutlinedTextField(
                                        value = teamName, onValueChange = { teamName = it },
                                        label = { Text("Team Name *") }, placeholder = { Text("e.g. Blush Blues FC") },
                                        singleLine = true, shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = clubName, onValueChange = { clubName = it },
                                        label = { Text("Club / School / Academy") }, singleLine = true,
                                        shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )

                                    Text("STEP 3 · TEAM MANAGER + COACH", fontWeight = FontWeight.Bold, color = EmeraldSuccess, fontSize = 11.sp)
                                    OutlinedTextField(
                                        value = managerName, onValueChange = { managerName = it },
                                        label = { Text("Manager Name *") }, singleLine = true,
                                        shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = managerPhone, onValueChange = { managerPhone = it.filter { c -> c.isDigit() }.take(10) },
                                        label = { Text("Manager Phone *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true, shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = coachName, onValueChange = { coachName = it },
                                        label = { Text("Coach Name") }, singleLine = true,
                                        shape = RoundedCornerShape(14.dp), colors = glassTextFieldColors(), modifier = Modifier.fillMaxWidth()
                                    )

                                    Text("STEP 4 · SQUAD", fontWeight = FontWeight.Bold, color = EmeraldSuccess, fontSize = 11.sp)
                                    squadPlayers.forEachIndexed { idx, playerName ->
                                        OutlinedTextField(
                                            value = playerName,
                                            onValueChange = { squadPlayers[idx] = it },
                                            placeholder = { Text("Player ${idx + 1} name") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = glassTextFieldColors(),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassPalette.SuccessTint)
                                            .clickable { squadPlayers.add("") }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("+ Add Player", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }

                                    Button(
                                        onClick = {
                                            scope.launch { snackbarHostState.showSnackbar("Registering in the app isn't available yet. Nothing was submitted.") }
                                        },
                                        enabled = teamName.isNotBlank() && managerName.isNotBlank() && managerPhone.length >= 10,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                                        modifier = Modifier.fillMaxWidth().height(52.dp)
                                    ) {
                                        Text("Submit Team Registration →", color = Color.White, fontWeight = FontWeight.Bold)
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

@Composable
private fun TournChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.88f))
            .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
    }
}
