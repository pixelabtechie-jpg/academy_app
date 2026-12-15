package com.academymanager.shared.presentation.attendance

import com.academymanager.core.common.currentTimeMillis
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.academymanager.core.common.isoToEpochMillis
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.shared.platform.rememberPlatformLocationFetcher
import com.academymanager.shared.util.child
import com.academymanager.shared.util.flag
import com.academymanager.shared.util.number
import com.academymanager.shared.util.prettyCode
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

private enum class MyAttendanceTab(val label: String) {
    CHECK_IN("Check In"),
    HISTORY("History")
}

private data class DeviceLocation(val latitude: Double, val longitude: Double)

private data class CheckInRecord(
    val dateMillis: Long,
    val status: String,
    val checkInAt: String,
    val distanceMeters: Double?,
    val checkOutAt: String = "",
    val workedMinutes: Long? = null
)

private fun Map<*, *>.toCheckInRecord(): CheckInRecord? {
    val date = isoToEpochMillis(text("attendanceDate")) ?: return null
    return CheckInRecord(
        dateMillis = date,
        status = text("status"),
        checkInAt = text("checkInAt"),
        distanceMeters = number("distanceMeters"),
        checkOutAt = text("checkOutAt"),
        workedMinutes = number("workedMinutes")?.toLong()
    )
}

@Composable
fun MyAttendanceScreen(
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MyAttendanceTab.CHECK_IN) }
    var device by remember { mutableStateOf<DeviceLocation?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var insideGeofence by remember { mutableStateOf(false) }
    var geofenceMessage by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(true) }
    var checkInError by remember { mutableStateOf<String?>(null) }
    var checkedInTime by remember { mutableStateOf<String?>(null) }
    var checkedOutTime by remember { mutableStateOf<String?>(null) }
    var workedMinutes by remember { mutableStateOf<Long?>(null) }
    val operationsRepository: OperationsRepository = koinInject()
    val locationFetcher = rememberPlatformLocationFetcher()
    val scope = rememberCoroutineScope()

    // The server owns the academy's coordinates and radius, so it decides whether the coach is close enough.
    suspend fun checkDistance(location: DeviceLocation) {
        operationsRepository.postPath(
            "/api/v1/coach-attendance/distance-check",
            mapOf("latitude" to location.latitude, "longitude" to location.longitude)
        ).onSuccess {
            insideGeofence = it.flag("withinRadius")
            geofenceMessage = it.text("message")
        }.onFailure {
            insideGeofence = false
            geofenceMessage = it.message ?: "Couldn't check your distance from the academy."
        }
    }

    fun refresh() {
        isBusy = true
        checkInError = null
        locationError = null
        scope.launch {
            operationsRepository.getPath("/api/v1/coach-attendance/context")
                .onSuccess { context ->
                    val todayRec = context.child("todayRecord")
                    checkedInTime = isoToLocalLabel(todayRec.text("checkInAt"), "hh:mm a")
                        .ifBlank { null }
                    checkedOutTime = isoToLocalLabel(todayRec.text("checkOutAt"), "hh:mm a")
                        .ifBlank { null }
                    workedMinutes = todayRec.number("workedMinutes")?.toLong()
                }
                .onFailure { checkInError = it.message ?: "Couldn't load your attendance." }
        }
        locationFetcher.fetchCurrentLocation(
            onSuccess = { latitude, longitude ->
                val location = DeviceLocation(latitude, longitude)
                device = location
                scope.launch {
                    checkDistance(location)
                    isBusy = false
                }
            },
            onError = {
                device = null
                insideGeofence = false
                locationError = it
                isBusy = false
            }
        )
    }

    fun checkIn() {
        val location = device ?: return
        if (isBusy) return
        isBusy = true
        checkInError = null
        scope.launch {
            operationsRepository.postPath(
                "/api/v1/coach-attendance/check-in",
                mapOf("latitude" to location.latitude, "longitude" to location.longitude, "accuracyMeters" to 10.0)
            ).onSuccess {
                checkedInTime = isoToLocalLabel(it.text("checkInAt"), "hh:mm a")
                    .ifBlank { currentTimeMillis().toFormattedDate("hh:mm a") }
                checkedOutTime = isoToLocalLabel(it.text("checkOutAt"), "hh:mm a").ifBlank { null }
                workedMinutes = it.number("workedMinutes")?.toLong()
            }.onFailure {
                checkInError = it.message ?: "Check-in failed. Please try again."
            }
            isBusy = false
        }
    }

    fun checkOut() {
        val location = device ?: return
        if (isBusy) return
        isBusy = true
        checkInError = null
        scope.launch {
            operationsRepository.postPath(
                "/api/v1/coach-attendance/check-out",
                mapOf("latitude" to location.latitude, "longitude" to location.longitude, "accuracyMeters" to 10.0)
            ).onSuccess {
                checkedOutTime = isoToLocalLabel(it.text("checkOutAt"), "hh:mm a")
                    .ifBlank { currentTimeMillis().toFormattedDate("hh:mm a") }
                workedMinutes = it.number("workedMinutes")?.toLong()
            }.onFailure {
                checkInError = it.message ?: "Check-out failed. Please try again."
            }
            isBusy = false
        }
    }

    LaunchedEffect(Unit) { refresh() }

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
                            Text(
                                text = "My Attendance",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }

                        IconButton(
                            onClick = { refresh() },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Default.Refresh, "Refresh GPS", tint = Color.White)
                        }
                    }
                }

                // 3-Tab Bar: Check In | History | All Staff
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                        .border(0.5.dp, GlassPalette.Hairline)
                ) {
                    MyAttendanceTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = tab },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = tab.label,
                                modifier = Modifier.padding(vertical = 13.dp),
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .background(if (isSelected) GlassPalette.ElectricBlue else Color.Transparent)
                            )
                        }
                    }
                }

                when (selectedTab) {
                    MyAttendanceTab.CHECK_IN -> MyAttendanceCheckInTab(
                        locationLabel = device?.let { "${it.latitude.rounded(5)}, ${it.longitude.rounded(5)}" },
                        locationError = locationError,
                        isBusy = isBusy,
                        insideGeofence = insideGeofence,
                        geofenceMessage = geofenceMessage,
                        checkedInTime = checkedInTime,
                        checkedOutTime = checkedOutTime,
                        workedMinutes = workedMinutes,
                        checkInError = checkInError,
                        onCheckIn = { checkIn() },
                        onCheckOut = { checkOut() },
                        onRefresh = { refresh() },
                        modifier = Modifier.weight(1f)
                    )
                    MyAttendanceTab.HISTORY -> MyAttendanceHistoryTab(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MyAttendanceCheckInTab(
    locationLabel: String?,
    locationError: String?,
    isBusy: Boolean,
    insideGeofence: Boolean,
    geofenceMessage: String,
    checkedInTime: String?,
    checkedOutTime: String?,
    workedMinutes: Long?,
    checkInError: String?,
    onCheckIn: () -> Unit,
    onCheckOut: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locationDetected = locationLabel != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (locationDetected) GlassPalette.SuccessTint else GlassPalette.DangerTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (locationDetected) Color(0xFF10B981) else Color(0xFFDC2626)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            locationDetected -> "Location Detected"
                            locationError == null -> "Finding your location…"
                            else -> "Location Unavailable"
                        },
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack,
                        fontSize = 15.sp
                    )
                    Text(
                        text = locationLabel ?: locationError ?: "This can take a few seconds",
                        fontSize = 12.sp,
                        color = if (locationError == null) GlassPalette.DarkMuted else Color(0xFFDC2626)
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.IceBlue)
                ) {
                    Icon(Icons.Default.Refresh, "Refresh", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                }
            }
        }

        if (locationDetected) {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (insideGeofence) GlassPalette.SuccessTint else GlassPalette.OrangeTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (insideGeofence || checkedInTime != null) Icons.Default.LocationOn else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (insideGeofence) Color(0xFF10B981) else Color(0xFFEA580C)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    checkedOutTime != null -> "Checked out today"
                                    checkedInTime != null -> "Checked in today"
                                    isBusy -> "Checking your distance…"
                                    insideGeofence -> "Inside the academy geofence"
                                    else -> "Can't check in from here"
                                },
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack,
                                fontSize = 15.sp
                            )
                            val statusSubtitle = when {
                                checkedInTime != null && checkedOutTime != null -> {
                                    val mins = workedMinutes?.let { " · ${it} min" }.orEmpty()
                                    "In: $checkedInTime · Out: $checkedOutTime$mins"
                                }
                                checkedInTime != null -> "Checked in at $checkedInTime"
                                else -> geofenceMessage
                            }
                            Text(
                                text = statusSubtitle,
                                fontSize = 12.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }

                    if (insideGeofence && checkedInTime == null) {
                        Button(
                            onClick = onCheckIn,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassPalette.ElectricBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Check In Now", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else if (insideGeofence && checkedInTime != null && checkedOutTime == null) {
                        Button(
                            onClick = onCheckOut,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0F766E),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Check Out Now", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        checkInError?.let {
            Text(text = it, fontSize = 13.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun Double.rounded(decimals: Int): String {
    var factor = 1.0
    repeat(decimals) { factor *= 10 }
    return (kotlin.math.round(this * factor) / factor).toString()
}

/** The current month and the four before it, as first days. */
private fun recentMonths(): List<LocalDate> {
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    val first = LocalDate(today.year, today.monthNumber, 1)
    return (0..4).map { first.minus(it, DateTimeUnit.MONTH) }
}

@Composable
private fun MyAttendanceHistoryTab(modifier: Modifier = Modifier) {
    val operationsRepository: OperationsRepository = koinInject()
    val months = remember { recentMonths() }
    var selectedMonth by remember { mutableIntStateOf(0) }
    var records by remember { mutableStateOf<List<CheckInRecord>>(emptyList()) }
    var message by remember { mutableStateOf<String?>("Loading…") }

    LaunchedEffect(selectedMonth) {
        records = emptyList()
        message = "Loading…"
        val from = months[selectedMonth]
        val to = from.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
        operationsRepository.getPath("/api/v1/coach-attendance/history?from=$from&to=$to")
            .onSuccess { result ->
                records = result.rows("items").mapNotNull { it.toCheckInRecord() }.sortedByDescending { it.dateMillis }
                message = if (records.isEmpty()) "No records for this month" else null
            }
            .onFailure { message = it.message ?: "Couldn't load your history." }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(months.size) { index ->
                val isSelected = selectedMonth == index
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.85f))
                        .border(1.dp, if (isSelected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(16.dp))
                        .clickable { selectedMonth = index }
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = isoToLocalLabel(months[index].toString(), "MMM yy"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isSelected) Color.White else GlassPalette.DarkMuted
                    )
                }
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            cornerRadius = 18.dp,
            alpha = 0.88f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HistoryStat("${records.size}", "Total Days", GlassPalette.ObsidianBlack)
                HistoryStat("${records.count { it.status == "PRESENT" }}", "Present", Color(0xFF10B981))
                HistoryStat("${records.count { it.status == "LATE" }}", "Late", Color(0xFFEA580C))
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            message?.let {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.DateRange, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, fontWeight = FontWeight.SemiBold, color = GlassPalette.DarkMuted)
                    }
                }
            }
            items(records) { record ->
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, alpha = 0.88f) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.dateMillis.toFormattedDate("EEE, dd MMM"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GlassPalette.ObsidianBlack
                            )
                            val inTime = isoToLocalLabel(record.checkInAt, "hh:mm a")
                            val outTime = isoToLocalLabel(record.checkOutAt, "hh:mm a")
                            val timeLabel = when {
                                inTime.isNotBlank() && outTime.isNotBlank() -> "$inTime – $outTime"
                                inTime.isNotBlank() -> "In $inTime"
                                else -> null
                            }
                            val minsLabel = record.workedMinutes?.let { "$it min" }
                            val distance = record.distanceMeters?.let { "${it.toInt()} m" }
                            Text(
                                text = listOfNotNull(timeLabel, minsLabel, distance).joinToString(" · "),
                                fontSize = 12.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                        Text(
                            text = prettyCode(record.status),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (record.status == "PRESENT") Color(0xFF10B981) else Color(0xFFEA580C)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryStat(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color)
        Text(label, fontSize = 11.sp, color = GlassPalette.DarkMuted, fontWeight = FontWeight.SemiBold)
    }
}
