package com.academymanager.shared.presentation.owner

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.randomUuid
import com.academymanager.core.common.toFormattedDate

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassDatePickerDialog
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.presentation.students.StudentViewModel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val EmeraldSuccess = Color(0xFF10B981)

private data class TournamentAllocationHistory(
    val id: String,
    val description: String,
    val totalCost: Int,
    val studentCount: Int,
    val perPlayer: Int,
    val month: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentFeesScreen(
    onBack: () -> Unit,
    studentViewModel: StudentViewModel = koinViewModel()
) {
    val studentListState by studentViewModel.listState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Create, 1 = History

    var description by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(currentTimeMillis().toFormattedDate("yyyy-MM-dd")) }
    var endDate by remember { mutableStateOf(currentTimeMillis().toFormattedDate("yyyy-MM-dd")) }
    var totalCost by remember { mutableStateOf("") }
    var feeMonth by remember { mutableStateOf(currentTimeMillis().toFormattedDate("yyyy-MM")) }
    var notes by remember { mutableStateOf("") }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showFeeMonthPicker by remember { mutableStateOf(false) }

    val selectedStudents = remember { mutableStateListOf<String>() }
    var showSelectStudentsSheet by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<TournamentAllocationHistory>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val operationsRepository: OperationsRepository = koinInject()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getCollectionItems("default_academy", "tournament_fees").onSuccess { items ->
            history.clear()
            items.forEach { m ->
                history.add(
                    TournamentAllocationHistory(
                        id = (m["id"] as? String).orEmpty().ifBlank { randomUuid() },
                        description = (m["description"] as? String).orEmpty(),
                        totalCost = (m["totalCost"] as? Number)?.toInt() ?: 0,
                        studentCount = (m["studentCount"] as? Number)?.toInt() ?: 0,
                        perPlayer = (m["perStudentAmount"] as? Number)?.toInt() ?: 0,
                        month = (m["billingMonth"] as? String).orEmpty()
                    )
                )
            }
        }.onFailure { snackbarHostState.showSnackbar(it.message ?: "Couldn't load past allocations") }
    }

    val studentOptions = remember(studentListState.students) {
        studentListState.students.map { Triple(it.id, it.name, it.phone) }
    }

    if (showReviewDialog) {
        val costInt = totalCost.toIntOrNull() ?: 0
        val count = selectedStudents.size.coerceAtLeast(1)
        val perPlayer = costInt / count
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Confirm Fee Allocation", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = {
                Text(
                    text = "Split ₹$costInt across ${selectedStudents.size} player(s) (₹$perPlayer each) and add to $feeMonth fee statement?",
                    color = GlassPalette.DarkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val payload = buildMap<String, Any> {
                            put("description", description.ifBlank { "Tournament Fee" })
                            put("startDate", startDate)
                            put("endDate", endDate)
                            put("totalCost", costInt.toDouble())
                            put("billingMonth", feeMonth)
                            if (notes.isNotBlank()) put("notes", notes.trim())
                            put("studentIds", selectedStudents.toList())
                        }
                        scope.launch {
                            operationsRepository.addCollectionItem("default_academy", "tournament_fees", payload).fold(
                                onSuccess = { newId ->
                                    history.add(
                                        0,
                                        TournamentAllocationHistory(
                                            id = newId.ifBlank { randomUuid() },
                                            description = description.ifBlank { "Tournament Fee" },
                                            totalCost = costInt,
                                            studentCount = selectedStudents.size,
                                            perPlayer = perPlayer,
                                            month = feeMonth
                                        )
                                    )
                                    showReviewDialog = false
                                    description = ""
                                    totalCost = ""
                                    notes = ""
                                    selectedStudents.clear()
                                    selectedTab = 1
                                    snackbarHostState.showSnackbar("Tournament fee split allocated")
                                },
                                onFailure = { e ->
                                    showReviewDialog = false
                                    snackbarHostState.showSnackbar(e.message ?: "Failed to allocate tournament fee")
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) {
                    Text("Allocate", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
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
                        .background(
                            Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue))
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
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
                            Text("TOURNAMENT FEE ALLOCATION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.78f), letterSpacing = 0.8.sp)
                            Text("Split one cost across N players", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Each player's share is added to their monthly fee as a separate line — never a debit or wallet deduction.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }

                // 2-Tab Bar: Create | History
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                        .border(0.5.dp, GlassPalette.Hairline)
                ) {
                    listOf("Create", "History").forEachIndexed { idx, label ->
                        val selected = selectedTab == idx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = idx },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(vertical = 13.dp),
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .background(if (selected) GlassPalette.ElectricBlue else Color.Transparent)
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Tournament Details", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp)

                                Text("DESCRIPTION *", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    placeholder = { Text("e.g. KSCA U-14 Entry Fee") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("START DATE *", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = startDate,
                                                onValueChange = { startDate = it },
                                                readOnly = true,
                                                trailingIcon = {
                                                    IconButton(onClick = { showStartDatePicker = true }) {
                                                        Icon(Icons.Default.DateRange, contentDescription = "Pick Start Date", tint = GlassPalette.ElectricBlue)
                                                    }
                                                },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = glassTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Box(modifier = Modifier.matchParentSize().clickable { showStartDatePicker = true })
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("END DATE *", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = endDate,
                                                onValueChange = { endDate = it },
                                                readOnly = true,
                                                trailingIcon = {
                                                    IconButton(onClick = { showEndDatePicker = true }) {
                                                        Icon(Icons.Default.DateRange, contentDescription = "Pick End Date", tint = GlassPalette.ElectricBlue)
                                                    }
                                                },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = glassTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Box(modifier = Modifier.matchParentSize().clickable { showEndDatePicker = true })
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("TOTAL COST (₹) *", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                        OutlinedTextField(
                                            value = totalCost,
                                            onValueChange = { totalCost = it.filter { c -> c.isDigit() } },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = glassTextFieldColors(),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("ADD TO FEE MONTH *", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = feeMonth,
                                                onValueChange = { feeMonth = it },
                                                readOnly = true,
                                                trailingIcon = {
                                                    IconButton(onClick = { showFeeMonthPicker = true }) {
                                                        Icon(Icons.Default.DateRange, contentDescription = "Pick Fee Month", tint = GlassPalette.ElectricBlue)
                                                    }
                                                },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = glassTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Box(modifier = Modifier.matchParentSize().clickable { showFeeMonthPicker = true })
                                        }
                                    }
                                }
                                if (showStartDatePicker) {
                                    GlassDatePickerDialog(
                                        onDismiss = { showStartDatePicker = false },
                                        pattern = "yyyy-MM-dd",
                                        onDateSelected = { startDate = it }
                                    )
                                }
                                if (showEndDatePicker) {
                                    GlassDatePickerDialog(
                                        onDismiss = { showEndDatePicker = false },
                                        pattern = "yyyy-MM-dd",
                                        onDateSelected = { endDate = it }
                                    )
                                }
                                if (showFeeMonthPicker) {
                                    GlassDatePickerDialog(
                                        onDismiss = { showFeeMonthPicker = false },
                                        pattern = "yyyy-MM",
                                        onDateSelected = { feeMonth = it }
                                    )
                                }

                                Text("NOTES (OPTIONAL)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    minLines = 2,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showSelectStudentsSheet = true },
                            cornerRadius = 18.dp,
                            alpha = 0.90f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Participating Students", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    Text(
                                        text = if (selectedStudents.isEmpty()) "Tap to select students"
                                        else "${selectedStudents.size} student(s) selected",
                                        fontSize = 12.sp,
                                        color = if (selectedStudents.isEmpty()) GlassPalette.DarkMuted else GlassPalette.ElectricBlue,
                                        fontWeight = if (selectedStudents.isEmpty()) FontWeight.Normal else FontWeight.SemiBold
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.DarkMuted)
                            }
                        }

                        Button(
                            onClick = { showReviewDialog = true },
                            enabled = description.isNotBlank() && (totalCost.toIntOrNull() ?: 0) > 0 && selectedStudents.isNotEmpty(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Text("Review Allocation →", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                } else {
                    if (history.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No tournament allocations yet.", color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(history, key = { it.id }) { item ->
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.description, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                            Text("${item.studentCount} players · ${item.month}", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("₹${item.totalCost}", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ElectricBlue)
                                            Text("₹${item.perPlayer}/player", fontSize = 11.sp, color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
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

    if (showSelectStudentsSheet) {
        var search by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showSelectStudentsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showSelectStudentsSheet = false }) {
                            Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted)
                        }
                        Text("Select Students", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                    }
                    Button(
                        onClick = { showSelectStudentsSheet = false },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                    ) {
                        Text("Done · ${selectedStudents.size}", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search students...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                val filteredOpts = studentOptions.filter { search.isBlank() || it.second.contains(search, true) }
                LazyColumn(modifier = Modifier.height(380.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(filteredOpts) { (id, name, phone) ->
                        val checked = id in selectedStudents
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (checked) selectedStudents.remove(id) else selectedStudents.add(id)
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) {
                                        if (!selectedStudents.contains(id)) selectedStudents.add(id)
                                    } else {
                                        selectedStudents.remove(id)
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = GlassPalette.ElectricBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                Text("$phone · Monthly ₹2,500", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
