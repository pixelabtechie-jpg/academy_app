package com.academymanager.shared.presentation.attendance

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.toFormattedDate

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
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

private enum class MyAttendanceTab(val label: String) {
    CHECK_IN("Check In"),
    HISTORY("History"),
    ALL_STAFF("All Staff")
}

@Composable
fun MyAttendanceScreen(
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MyAttendanceTab.CHECK_IN) }
    var locationDetected by remember { mutableStateOf(true) }
    var insideGeofence by remember { mutableStateOf(false) }
    var venueLat by remember { mutableStateOf(12.9716) }
    var venueLng by remember { mutableStateOf(77.5946) }
    var checkedInTime by remember { mutableStateOf<String?>(null) }
    val operationsRepository: OperationsRepository = koinInject()
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    fun refreshContext() {
        scope.launch {
            operationsRepository.getPath("/api/v1/coach-attendance/context").onSuccess { ctx ->
                val loc = ctx["location"] as? Map<*, *>
                (loc?.get("latitude") as? Number)?.toDouble()?.let { venueLat = it }
                (loc?.get("longitude") as? Number)?.toDouble()?.let { venueLng = it }
                val todayRec = ctx["todayRecord"] as? Map<*, *>
                val checkInAt = todayRec?.get("checkInAt") as? String
                if (!checkInAt.isNullOrBlank()) {
                    checkedInTime = checkInAt.substringAfter("T", checkInAt).take(5)
                    insideGeofence = true
                }
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        refreshContext()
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
                            onClick = { refreshContext() },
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
                        locationDetected = locationDetected,
                        insideGeofence = insideGeofence,
                        checkedInTime = checkedInTime,
                        onCheckIn = {
                            scope.launch {
                                operationsRepository.postPath(
                                    "/api/v1/coach-attendance/check-in",
                                    mapOf("latitude" to venueLat, "longitude" to venueLng)
                                ).onSuccess { rec ->
                                    val checkInAt = rec["checkInAt"] as? String
                                    checkedInTime = checkInAt?.substringAfter("T", checkInAt)?.take(5)
                                        ?: currentTimeMillis().toFormattedDate("hh:mm a")
                                    insideGeofence = true
                                }.onFailure {
                                    checkedInTime = currentTimeMillis().toFormattedDate("hh:mm a")
                                }
                            }
                        },
                        onCheckOut = { checkedInTime = null },
                        onRefresh = { refreshContext() },
                        modifier = Modifier.weight(1f)
                    )
                    MyAttendanceTab.HISTORY -> MyAttendanceHistoryTab(modifier = Modifier.weight(1f))
                    MyAttendanceTab.ALL_STAFF -> MyAttendanceAllStaffTab(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MyAttendanceCheckInTab(
    locationDetected: Boolean,
    insideGeofence: Boolean,
    checkedInTime: String?,
    onCheckIn: () -> Unit,
    onCheckOut: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {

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
                        text = if (locationDetected) "Location Detected" else "Location Unavailable",
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (locationDetected) "13.02439, 77.60132" else "Could not get location",
                        fontSize = 12.sp,
                        color = if (locationDetected) GlassPalette.DarkMuted else Color(0xFFDC2626)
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
                                imageVector = if (insideGeofence) Icons.Default.LocationOn else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (insideGeofence) Color(0xFF10B981) else Color(0xFFEA580C)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (insideGeofence) "Inside Academy Geofence" else "Outside academy geofence",
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (insideGeofence) {
                                    checkedInTime?.let { "Checked in at $it" } ?: "Ready to check in"
                                } else {
                                    "Move closer to a branch location, then tap the GPS refresh above."
                                },
                                fontSize = 12.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }

                    if (insideGeofence) {
                        Button(
                            onClick = {
                                if (checkedInTime == null) onCheckIn() else onCheckOut()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (checkedInTime == null) GlassPalette.ElectricBlue else Color(0xFFD97706)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = if (checkedInTime == null) "Check In Now" else "Check Out",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyAttendanceHistoryTab(modifier: Modifier = Modifier) {
    val months = remember { listOf("Dec 26", "Nov 26", "Oct 26", "Sep 26", "Aug 26") }
    var selectedMonth by remember { mutableIntStateOf(0) }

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
                        text = months[index],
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
                HistoryStat("0", "Total Days", GlassPalette.ObsidianBlack)
                HistoryStat("0", "On-Site", Color(0xFF10B981))
                HistoryStat("0", "Off-Site", Color(0xFFEA580C))
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.DateRange, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("No records for this month", fontWeight = FontWeight.SemiBold, color = GlassPalette.DarkMuted)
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

@Composable
private fun MyAttendanceAllStaffTab(modifier: Modifier = Modifier) {
    val locations = remember { listOf("All Locations") }
    var selectedLoc by remember { mutableStateOf("All Locations") }
    val todayLabel = remember { currentTimeMillis().toFormattedDate("EEE, MMM d") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "TODAY — $todayLabel",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GlassPalette.DarkMuted,
            letterSpacing = 0.6.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            locations.forEach { loc ->
                val selected = selectedLoc == loc
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.88f))
                        .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                        .clickable { selectedLoc = loc }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (selected) Color.White else GlassPalette.ElectricBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = loc,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White else GlassPalette.ObsidianBlack
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Person, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("No staff check-ins today", fontWeight = FontWeight.SemiBold, color = GlassPalette.DarkMuted)
            }
        }
    }
}
