package com.academymanager.shared.presentation.webmodules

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.toFormattedDate
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassDatePickerDialog
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainingSchedulesScreen(
    onBack: () -> Unit,
    operationsRepository: OperationsRepository = koinInject()
) {
    var schedules by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }

    var title by remember { mutableStateOf("") }
    var scheduleDate by remember { mutableStateOf(currentTimeMillis().toFormattedDate("yyyy-MM-dd")) }
    var startTime by remember { mutableStateOf("06:00") }
    var endTime by remember { mutableStateOf("08:00") }
    var focusArea by remember { mutableStateOf("") }
    var drillPlan by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("PLANNED") }
    var showDatePicker by remember { mutableStateOf(false) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            isLoading = true
            operationsRepository.getPath("/api/v1/training-schedules?size=100").onSuccess { res ->
                schedules = extractRows(res)
            }.onFailure {
                snackbar.showSnackbar(it.message ?: "Failed to load training schedules")
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { load() }

    if (showDatePicker) {
        GlassDatePickerDialog(
            onDismiss = { showDatePicker = false },
            pattern = "yyyy-MM-dd",
            onDateSelected = { scheduleDate = it }
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = GlassPalette.PureWhite,
            title = {
                Text(
                    if (editingId == null) "New Training Schedule" else "Edit Schedule",
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = scheduleDate,
                            onValueChange = { scheduleDate = it },
                            label = { Text("Date *") },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = true }) {
                                    Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("Start") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            label = { Text("End") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = focusArea,
                        onValueChange = { focusArea = it },
                        label = { Text("Focus Area") },
                        placeholder = { Text("e.g. Batting, Fitness, Fielding") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = drillPlan,
                        onValueChange = { drillPlan = it },
                        label = { Text("Drill Plan") },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PLANNED", "IN_PROGRESS", "COMPLETED", "CANCELLED").forEach { s ->
                            val selected = status == s
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                    .clickable { status = s }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(s, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.ObsidianBlack)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val payload = buildMap<String, Any> {
                            put("title", title.trim())
                            put("scheduleDate", scheduleDate.trim())
                            if (startTime.isNotBlank()) put("startTime", startTime.trim())
                            if (endTime.isNotBlank()) put("endTime", endTime.trim())
                            if (focusArea.isNotBlank()) put("focusArea", focusArea.trim())
                            if (drillPlan.isNotBlank()) put("drillPlan", drillPlan.trim())
                            put("status", status)
                        }
                        scope.launch {
                            val result = if (editingId == null) {
                                operationsRepository.postPath("/api/v1/training-schedules", payload)
                            } else {
                                operationsRepository.putPath("/api/v1/training-schedules/$editingId", payload)
                            }
                            result.onSuccess {
                                showDialog = false
                                snackbar.showSnackbar(if (editingId == null) "Schedule created" else "Schedule updated")
                                load()
                            }.onFailure {
                                snackbar.showSnackbar(it.message ?: "Failed to save schedule")
                            }
                        }
                    },
                    enabled = title.isNotBlank() && scheduleDate.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue)
                ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel", color = GlassPalette.DarkMuted) }
            }
        )
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                    ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Training Schedules", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        Text("${schedules.size} session(s)", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(
                        onClick = {
                            editingId = null
                            title = ""
                            scheduleDate = currentTimeMillis().toFormattedDate("yyyy-MM-dd")
                            startTime = "06:00"
                            endTime = "08:00"
                            focusArea = ""
                            drillPlan = ""
                            status = "PLANNED"
                            showDialog = true
                        },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f))
                    ) { Icon(Icons.Default.Add, "Add", tint = Color.White) }
                }

                if (isLoading) {
                    LoadingScreen(modifier = Modifier.weight(1f))
                } else if (schedules.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        EmptyState(icon = "📅", title = "No schedules yet", subtitle = "Tap + to plan a training session")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(schedules) { item ->
                            val id = (item["id"] as? String).orEmpty()
                            val itemTitle = (item["title"] as? String).orEmpty()
                            val date = (item["scheduleDate"] as? String).orEmpty()
                            val st = (item["startTime"] as? String).orEmpty()
                            val et = (item["endTime"] as? String).orEmpty()
                            val focus = (item["focusArea"] as? String).orEmpty()
                            val drill = (item["drillPlan"] as? String).orEmpty()
                            val itemStatus = (item["status"] as? String).orEmpty().ifBlank { "PLANNED" }
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.92f) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(itemTitle, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp)
                                        Text(
                                            listOfNotNull(date.takeIf { it.isNotBlank() }, if (st.isNotBlank() || et.isNotBlank()) "$st - $et" else null).joinToString(" · "),
                                            fontSize = 12.sp,
                                            color = GlassPalette.ElectricBlue,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (focus.isNotBlank()) Text("Focus: $focus", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                        if (drill.isNotBlank()) Text(drill, fontSize = 12.sp, color = GlassPalette.ObsidianBlack.copy(alpha = 0.8f))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(GlassPalette.IceBlue)
                                                .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.25f), RoundedCornerShape(50))
                                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                        ) {
                                            Text(itemStatus, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingId = id
                                            title = itemTitle
                                            scheduleDate = date.ifBlank { currentTimeMillis().toFormattedDate("yyyy-MM-dd") }
                                            startTime = st
                                            endTime = et
                                            focusArea = focus
                                            drillPlan = drill
                                            status = itemStatus
                                            showDialog = true
                                        }) { Icon(Icons.Default.Edit, "Edit", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp)) }
                                        IconButton(onClick = {
                                            scope.launch {
                                                operationsRepository.deletePath("/api/v1/training-schedules/$id")
                                                    .onSuccess { load() }
                                                    .onFailure { snackbar.showSnackbar(it.message ?: "Delete failed") }
                                            }
                                        }) { Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp)) }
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

@Suppress("UNCHECKED_CAST")
internal fun extractRows(map: Map<String, Any?>): List<Map<String, Any?>> {
    val data = map["data"]
    val direct = map["items"] ?: map["content"]
    val list = when {
        direct is List<*> -> direct
        data is List<*> -> data
        data is Map<*, *> -> data["items"] as? List<*> ?: data["content"] as? List<*>
        else -> null
    }
    return list?.filterIsInstance<Map<String, Any?>>().orEmpty()
}
