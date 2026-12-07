package com.academymanager.app.presentation.attendance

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.domain.repository.CoachRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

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
    val role: String
)

@HiltViewModel
class StaffAttendanceViewModel @Inject constructor(
    private val coachRepository: CoachRepository,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase
) : ViewModel() {

    private val defaultStaff = listOf(
        StaffMemberItem("st_1", "Lokesh", "Coach"),
        StaffMemberItem("st_2", "Jyothi", "Coach"),
        StaffMemberItem("st_3", "Arvind. S", "Cricket Coach"),
        StaffMemberItem("st_4", "Vishal R", "Assistant Coach"),
        StaffMemberItem("st_5", "Sakthi", "Ops Manager")
    )

    private val _staff = MutableStateFlow(defaultStaff)
    val staff: StateFlow<List<StaffMemberItem>> = _staff.asStateFlow()

    // Map<DateKey, Map<StaffId, StaffMark>> — none selected by default
    private val _marksByDate = MutableStateFlow<Map<String, Map<String, StaffMark>>>(emptyMap())
    val marksByDate: StateFlow<Map<String, Map<String, StaffMark>>> = _marksByDate.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            val academyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
            coachRepository.getCoaches(academyId)
                .catch { }
                .collect { coaches ->
                    if (coaches.isNotEmpty()) {
                        val mapped = coaches.map { c ->
                            StaffMemberItem(c.id, c.name, "Coach")
                        }
                        _staff.value = mapped + StaffMemberItem("st_ops", "Sakthi", "Ops Manager")
                    }
                }
        }
    }

    fun setMark(dateKey: String, staffId: String, mark: StaffMark) {
        _marksByDate.update { all ->
            val dayMap = all[dateKey].orEmpty().toMutableMap()
            if (dayMap[staffId] == mark) {
                dayMap.remove(staffId)
            } else {
                dayMap[staffId] = mark
            }
            all + (dateKey to dayMap)
        }
    }
}

@Composable
fun StaffAttendanceScreen(
    onBack: () -> Unit,
    viewModel: StaffAttendanceViewModel = hiltViewModel()
) {
    val staffList by viewModel.staff.collectAsState()
    val marksByDate by viewModel.marksByDate.collectAsState()
    var selectedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val dateKeyFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val selectedDateKey = remember(selectedDateMillis) { dateKeyFmt.format(Date(selectedDateMillis)) }
    val currentDayMarks = marksByDate[selectedDateKey].orEmpty()

    val presentCount = currentDayMarks.values.count { it == StaffMark.PRESENT }
    val lateCount = currentDayMarks.values.count { it == StaffMark.LATE }
    val absentCount = currentDayMarks.values.count { it == StaffMark.ABSENT }
    val unmarkedCount = (staffList.size - currentDayMarks.size).coerceAtLeast(0)

    val days = remember(selectedDateMillis) {
        val cal = Calendar.getInstance()
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val numFmt = SimpleDateFormat("d", Locale.getDefault())
        (-5..0).map { offset ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            Triple(dayFmt.format(Date(c.timeInMillis)), numFmt.format(Date(c.timeInMillis)), c.timeInMillis)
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
                        Text(
                            text = "Staff Attendance",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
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
                        val isSelected = dateKeyFmt.format(Date(millis)) == selectedDateKey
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
