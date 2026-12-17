package com.academymanager.shared.presentation.attendance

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.academymanager.core.common.addDaysToMillis
import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.toFormattedDate
import androidx.compose.runtime.LaunchedEffect
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.util.prettyCode
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text

private val EmeraldSuccess = Color(0xFF10B981)
private val AmberLate = Color(0xFFF59E0B)
private val CrimsonError = Color(0xFFDC2626)

enum class StaffMark(val code: String) {
    PRESENT("P"),
    LATE("L"),
    ABSENT("A")
}

data class StaffMemberItem(
    val id: String,
    val name: String,
    val role: String,
    val roleCode: String = "",
    val subAcademyId: String = ""
)

/** Daily staff register, stored by the backend (/api/v1/staff-attendance). */
class StaffAttendanceViewModel constructor(
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _staff = MutableStateFlow<List<StaffMemberItem>>(emptyList())
    val staff: StateFlow<List<StaffMemberItem>> = _staff.asStateFlow()

    // Map<DateKey, Map<StaffId, StaffMark>>
    private val _marksByDate = MutableStateFlow<Map<String, Map<String, StaffMark>>>(emptyMap())
    val marksByDate: StateFlow<Map<String, Map<String, StaffMark>>> = _marksByDate.asStateFlow()

    private val _savedMarksByDate = MutableStateFlow<Map<String, Map<String, StaffMark>>>(emptyMap())
    val savedMarksByDate: StateFlow<Map<String, Map<String, StaffMark>>> = _savedMarksByDate.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun clearSaveSuccess() {
        _saveSuccess.value = false
    }

    fun loadDate(dateKey: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            operationsRepository.getPath("/api/v1/staff-attendance?date=$dateKey")
                .onSuccess { register ->
                    val rows = register.rows("staff")
                    _staff.value = rows.map {
                        StaffMemberItem(
                            id = it.text("userId"),
                            name = it.text("staffName"),
                            role = prettyCode(it.text("staffRole")),
                            roleCode = it.text("staffRole"),
                            subAcademyId = it.text("subAcademyId")
                        )
                    }
                    val loadedMarks = rows.mapNotNull { row ->
                        StaffMark.entries.firstOrNull { it.name == row.text("status").uppercase() }
                            ?.let { row.text("userId") to it }
                    }.toMap()
                    _savedMarksByDate.update { it + (dateKey to loadedMarks) }
                    _marksByDate.update { it + (dateKey to loadedMarks) }
                }
                .onFailure { _error.value = it.message ?: "Failed to load staff attendance" }
            _isLoading.value = false
        }
    }

    fun setMark(dateKey: String, staffId: String, mark: StaffMark) {
        if (_staff.value.none { it.id == staffId }) return
        val previous = _marksByDate.value[dateKey]?.get(staffId)
        // The backend can change a mark but not clear it.
        if (previous == mark) return
        _error.value = null
        showMark(dateKey, staffId, mark)
    }

    fun saveAttendance(dateKey: String) {
        if (_isSaving.value) return
        val current = _marksByDate.value[dateKey].orEmpty()
        val saved = _savedMarksByDate.value[dateKey].orEmpty()
        val changed = current.entries.filter { (staffId, mark) -> saved[staffId] != mark }
        if (changed.isEmpty()) {
            if (current.isNotEmpty()) {
                _saveSuccess.value = true
            } else {
                _error.value = "Mark at least one staff member before saving"
            }
            return
        }

        viewModelScope.launch {
            _isSaving.value = true
            _error.value = null
            val staffById = _staff.value.associateBy { it.id }
            val newlySaved = mutableMapOf<String, StaffMark>()
            val failedNames = mutableListOf<String>()
            var lastFailureMessage: String? = null

            for ((staffId, mark) in changed) {
                val member = staffById[staffId] ?: continue
                operationsRepository.postPath(
                    "/api/v1/staff-attendance",
                    buildMap {
                        put("userId", member.id)
                        put("staffName", member.name)
                        put("staffRole", member.roleCode)
                        if (member.subAcademyId.isNotBlank()) put("subAcademyId", member.subAcademyId)
                        put("attendanceDate", dateKey)
                        put("status", mark.name)
                    }
                ).onSuccess {
                    newlySaved[staffId] = mark
                }.onFailure {
                    failedNames += member.name
                    lastFailureMessage = it.message
                }
            }

            if (newlySaved.isNotEmpty()) {
                _savedMarksByDate.update { all ->
                    all + (dateKey to (all[dateKey].orEmpty() + newlySaved))
                }
            }

            if (failedNames.isEmpty()) {
                _saveSuccess.value = true
            } else {
                _error.value = "Failed to save ${failedNames.joinToString(", ")}" +
                    (lastFailureMessage?.let { ": $it" } ?: "")
            }
            _isSaving.value = false
        }
    }

    private fun showMark(dateKey: String, staffId: String, mark: StaffMark?) {
        _marksByDate.update { all ->
            val day = all[dateKey].orEmpty()
            all + (dateKey to if (mark == null) day - staffId else day + (staffId to mark))
        }
    }
}

@Composable
fun StaffAttendanceScreen(
    onBack: () -> Unit,
    viewModel: StaffAttendanceViewModel = koinViewModel()
) {
    val staffList by viewModel.staff.collectAsState()
    val marksByDate by viewModel.marksByDate.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val error by viewModel.error.collectAsState()
    var selectedDateMillis by remember { mutableLongStateOf(currentTimeMillis()) }
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedDateKey = remember(selectedDateMillis) { selectedDateMillis.toFormattedDate("yyyy-MM-dd") }
    val currentDayMarks = marksByDate[selectedDateKey].orEmpty()

    LaunchedEffect(selectedDateKey) { viewModel.loadDate(selectedDateKey) }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            snackbarHostState.showSnackbar("Staff attendance saved successfully")
            viewModel.clearSaveSuccess()
        }
    }

    val presentCount = remember(currentDayMarks) { currentDayMarks.values.count { it == StaffMark.PRESENT } }
    val lateCount = remember(currentDayMarks) { currentDayMarks.values.count { it == StaffMark.LATE } }
    val absentCount = remember(currentDayMarks) { currentDayMarks.values.count { it == StaffMark.ABSENT } }
    val unmarkedCount = remember(staffList.size, currentDayMarks.size) { (staffList.size - currentDayMarks.size).coerceAtLeast(0) }

    val days = remember(selectedDateMillis) {
        val now = currentTimeMillis()
        (-5..0).map { offset ->
            val m = addDaysToMillis(now, offset)
            Triple(m.toFormattedDate("EEE"), m.toFormattedDate("d"), m)
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) }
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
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
                            Text(
                                text = "Staff Attendance",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable(enabled = !isSaving && staffList.isNotEmpty()) {
                                    viewModel.saveAttendance(selectedDateKey)
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Save",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // 6-Day Date Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    days.forEach { (dayLabel, dayNum, millis) ->
                        val isSelected = millis.toFormattedDate("yyyy-MM-dd") == selectedDateKey
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.85f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedDateMillis = millis }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dayLabel,
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White.copy(alpha = 0.85f) else GlassPalette.DarkMuted,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dayNum,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) Color.White else GlassPalette.ObsidianBlack
                            )
                        }
                    }
                }

                // Summary Counts Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StaffStatBadge("P $presentCount", EmeraldSuccess, GlassPalette.SuccessTint)
                        StaffStatBadge("L $lateCount", AmberLate, GlassPalette.WarningTint)
                        StaffStatBadge("A $absentCount", CrimsonError, GlassPalette.DangerTint)
                        StaffStatBadge("? $unmarkedCount", GlassPalette.DarkMuted, GlassPalette.SubtleFill)
                    }
                    Text(
                        text = "${staffList.size} staff",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GlassPalette.DarkMuted
                    )
                }

                val notice = error ?: when {
                    isLoading && staffList.isEmpty() -> "Loading staff…"
                    staffList.isEmpty() -> "No active coaches or managers yet."
                    else -> null
                }
                notice?.let {
                    Text(
                        text = it,
                        fontSize = 13.sp,
                        color = if (error != null) CrimsonError else GlassPalette.DarkMuted,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(staffList, key = { _, item -> item.id }) { index, member ->
                        val mark = currentDayMarks[member.id]
                        val avatarColor = when (index % 3) {
                            0 -> GlassPalette.ElectricBlue
                            1 -> Color(0xFFF97316)
                            else -> Color(0xFF0D9488)
                        }
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(avatarColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = member.name.split(" ")
                                            .mapNotNull { it.firstOrNull()?.uppercase() }
                                            .take(2)
                                            .joinToString(""),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.name,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = member.role,
                                        fontSize = 12.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StaffMarkButton("P", mark == StaffMark.PRESENT, EmeraldSuccess) {
                                        viewModel.setMark(selectedDateKey, member.id, StaffMark.PRESENT)
                                    }
                                    StaffMarkButton("L", mark == StaffMark.LATE, AmberLate) {
                                        viewModel.setMark(selectedDateKey, member.id, StaffMark.LATE)
                                    }
                                    StaffMarkButton("A", mark == StaffMark.ABSENT, CrimsonError) {
                                        viewModel.setMark(selectedDateKey, member.id, StaffMark.ABSENT)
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
private fun StaffStatBadge(text: String, color: Color, bg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun StaffMarkButton(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) activeColor else GlassPalette.SubtleFill)
            .border(
                1.dp,
                if (selected) activeColor else GlassPalette.Hairline,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (selected) Color.White else GlassPalette.DarkMuted
        )
    }
}
