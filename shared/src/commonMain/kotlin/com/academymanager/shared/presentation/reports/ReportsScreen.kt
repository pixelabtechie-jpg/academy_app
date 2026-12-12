package com.academymanager.shared.presentation.reports

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.presentation.dashboard.DashboardUiState
import org.koin.compose.koinInject

private val ReportEmerald = Color(0xFF059669)
private val ReportRed = Color(0xFFDC2626)
private val ReportAmber = Color(0xFFD97706)

private data class OverdueStudentRow(
    val name: String,
    val dueDate: String,
    val amount: String
)

private data class CollectedPaymentRow(
    val studentName: String,
    val subtitle: String,
    val amount: String
)

private data class PendingFeeRow(
    val studentName: String,
    val subtitle: String,
    val amount: String
)

private data class CenterBatchRow(
    val name: String,
    val subtitle: String,
    val schedule: String,
    val collected: String,
    val due: String
)

private data class CenterReportData(
    val id: String,
    val name: String,
    val sport: String,
    val batchCount: Int,
    val studentCount: Int,
    val coachCount: Int,
    val activeStudents: Int,
    val inactiveStudents: Int,
    val newStudentsPeriod: Int,
    val feeRatePercent: Int,
    val collected: String,
    val pending: String,
    val expected: String,
    val previousMonth: String,
    val attendancePercent: Int,
    val collectedPayments: List<CollectedPaymentRow>,
    val pendingFees: List<PendingFeeRow>,
    val batches: List<CenterBatchRow>
)

private data class CoachReportData(
    val name: String,
    val subtitle: String,
    val rateLabel: String,
    val collected: String,
    val pending: String,
    val isPendingZero: Boolean
)

private data class BatchAttendanceRow(
    val name: String,
    val centerLabel: String,
    val percent: Int
)

@Composable
fun ReportsTabContent(
    uiState: DashboardUiState,
    onExportClick: (String) -> Unit
) {
    var selectedCenter by remember { mutableStateOf<CenterReportData?>(null) }
    val operationsRepository: OperationsRepository = koinInject()
    var liveAttendancePercent by remember { mutableStateOf<Int?>(null) }
    var liveCollectedTotal by remember { mutableStateOf<Double?>(null) }
    var livePendingTotal by remember { mutableStateOf<Double?>(null) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getPath("/api/v1/attendance/reports").onSuccess { res ->
            (res["attendancePercentage"] as? Number)?.toDouble()?.toInt()?.let { liveAttendancePercent = it }
        }
        operationsRepository.getPath("/api/v1/fees/kpis").onSuccess { res ->
            (res["collectedThisMonth"] as? Number)?.toDouble()?.let { liveCollectedTotal = it }
            (res["totalOutstanding"] as? Number)?.toDouble()?.let { livePendingTotal = it }
        }
    }

    val centers = remember {
        listOf(
            CenterReportData(
                id = "c1",
                name = "S18 SPORTS ARENA",
                sport = "Cricket",
                batchCount = 1,
                studentCount = 11,
                coachCount = 1,
                activeStudents = 11,
                inactiveStudents = 1,
                newStudentsPeriod = 0,
                feeRatePercent = 29,
                collected = "₹9,000",
                pending = "₹19,500",
                expected = "₹31,500",
                previousMonth = "₹31,000",
                attendancePercent = 48,
                collectedPayments = listOf(
                    CollectedPaymentRow("MD Abbas KHAn", "S18 Sports Weekdays · 06 Dec 2026 · upi", "₹3,000"),
                    CollectedPaymentRow("Trivikram", "S18 Sports Weekdays · 01 Dec 2026 · cash", "₹3,000"),
                    CollectedPaymentRow("Aqueel khan", "S18 Sports Weekdays · 01 Dec 2026 · cash", "₹3,000")
                ),
                pendingFees = listOf(
                    PendingFeeRow("Nishant km", "S18 Sports Weekdays · Due since 01 Dec 2026 · 6d overdue", "₹3,000"),
                    PendingFeeRow("Mohammed Bilal", "S18 Sports Weekdays · Due since 01 Dec 2026 · 6d overdue", "₹3,000"),
                    PendingFeeRow("Mohammed Hussain", "S18 Sports Weekdays · Due since 01 Dec 2026 · 6d overdue", "₹3,000"),
                    PendingFeeRow("Shreyas", "S18 Sports Weekdays · Due since 01 Dec 2026 · 6d overdue", "₹3,000"),
                    PendingFeeRow("Mohammed afnan", "S18 Sports Weekdays · Due since 01 Dec 2026 · 6d overdue", "₹2,500"),
                    PendingFeeRow("Abdul Sufian", "S18 Sports Weekdays · Due since 01 Dec 2026 · 6d overdue", "₹2,500"),
                    PendingFeeRow("Mohammed Uzair", "S18 Sports Weekdays · Due since 01 Dec 2026 · 6d overdue", "₹2,500")
                ),
                batches = listOf(
                    CenterBatchRow(
                        name = "S18 Sports Weekdays",
                        subtitle = "Cricket · Lokesh · 11 students",
                        schedule = "Tue/Fri/Wed · 7:00PM–8:00PM",
                        collected = "₹9,000",
                        due = "₹19,500 due"
                    )
                )
            ),
            CenterReportData(
                id = "c2",
                name = "Harmons Blues Multi Sport",
                sport = "Football",
                batchCount = 1,
                studentCount = 4,
                coachCount = 1,
                activeStudents = 4,
                inactiveStudents = 0,
                newStudentsPeriod = 1,
                feeRatePercent = 67,
                collected = "₹7,000",
                pending = "₹3,500",
                expected = "₹10,500",
                previousMonth = "₹9,000",
                attendancePercent = 67,
                collectedPayments = listOf(
                    CollectedPaymentRow("Aarav Sharma", "Harmons · 03 Dec 2026 · upi", "₹3,500"),
                    CollectedPaymentRow("Kabir Verma", "Harmons · 02 Dec 2026 · cash", "₹3,500")
                ),
                pendingFees = listOf(
                    PendingFeeRow("Rohan Mehta", "Harmons · Due since 01 Dec 2026 · 6d overdue", "₹3,500")
                ),
                batches = listOf(
                    CenterBatchRow(
                        name = "Harmons",
                        subtitle = "Football · Vithal R · 4 students",
                        schedule = "Mon/Wed/Fri · 5:00PM–6:30PM",
                        collected = "₹7,000",
                        due = "₹3,500 due"
                    )
                )
            ),
            CenterReportData(
                id = "c3",
                name = "LR Bande Concept",
                sport = "Cricket",
                batchCount = 1,
                studentCount = 6,
                coachCount = 1,
                activeStudents = 6,
                inactiveStudents = 0,
                newStudentsPeriod = 0,
                feeRatePercent = 13,
                collected = "₹3,000",
                pending = "₹15,000",
                expected = "₹18,000",
                previousMonth = "₹18,000",
                attendancePercent = 44,
                collectedPayments = listOf(
                    CollectedPaymentRow("Zaid Khan", "LR Bande Concept · 04 Dec 2026 · upi", "₹3,000")
                ),
                pendingFees = listOf(
                    PendingFeeRow("Mohammed Tahir", "LR Bande Concept · Due since 01 Dec 2026 · 6d overdue", "₹3,000"),
                    PendingFeeRow("Dhanas A S Dhanush", "LR Bande Concept · Due since 01 Dec 2026 · 6d overdue", "₹3,000")
                ),
                batches = listOf(
                    CenterBatchRow(
                        name = "LR Bande Concept",
                        subtitle = "Cricket · Jyothi · 6 students",
                        schedule = "Tue/Thu/Sat · 4:30PM–6:00PM",
                        collected = "₹3,000",
                        due = "₹15,000 due"
                    )
                )
            ),
            CenterReportData(
                id = "c4",
                name = "Siddu Sports Arena Avenue",
                sport = "Cricket",
                batchCount = 1,
                studentCount = 3,
                coachCount = 1,
                activeStudents = 3,
                inactiveStudents = 0,
                newStudentsPeriod = 0,
                feeRatePercent = 0,
                collected = "₹0",
                pending = "₹3,500",
                expected = "₹8,500",
                previousMonth = "₹6,000",
                attendancePercent = 50,
                collectedPayments = emptyList(),
                pendingFees = listOf(
                    PendingFeeRow("Vikram Rao", "Siddu Sports Arena · Due since 01 Dec 2026 · 6d overdue", "₹3,500")
                ),
                batches = listOf(
                    CenterBatchRow(
                        name = "Siddu Sports Arena",
                        subtitle = "Cricket · Arvind S · 3 students",
                        schedule = "Sat/Sun · 7:00AM–9:00AM",
                        collected = "₹0",
                        due = "₹3,500 due"
                    )
                )
            )
        )
    }

    val center = selectedCenter
    if (center != null) {
        CenterPerformanceScreen(
            center = center,
            onBack = { selectedCenter = null },
            onShareClick = { onExportClick("Center Report (${center.name})") }
        )
        return
    }

    var selectedPeriod by remember { mutableStateOf("Month") }
    var selectedSport by remember { mutableStateOf("All") }
    var selectedLocation by remember { mutableStateOf("All") }
    var selectedBatch by remember { mutableStateOf("All") }

    val overdueStudents = remember {
        listOf(
            OverdueStudentRow("Nishant km", "Due · 2026-12-01", "₹3.0K"),
            OverdueStudentRow("Mohammed Bilal", "Due · 2026-12-01", "₹3.0K"),
            OverdueStudentRow("Mohammed Hussain", "Due · 2026-12-01", "₹3.0K"),
            OverdueStudentRow("Mohammed Tahir", "Due · 2026-12-01", "₹3.0K"),
            OverdueStudentRow("Dhanas A S Dhanush", "Due · 2026-12-01", "₹3.0K")
        )
    }

    val coaches = remember {
        listOf(
            CoachReportData("Blues Cricket Fraud", "0 batches · 0 students", "—", "₹0", "₹0", true),
            CoachReportData("Lokesh", "1 batch · 11 students", "50%", "₹0", "₹23.5K", false),
            CoachReportData("Jyothi", "1 batch · 6 students", "50%", "₹0", "₹2.5K", false),
            CoachReportData("Arvind S", "0 batches · 0 students", "—", "₹0", "₹0", true),
            CoachReportData("Vithal R", "1 batch · 4 students", "67%", "₹0", "₹4.5K", false),
            CoachReportData("Sumithra", "0 batches · 0 students", "—", "₹0", "₹0", true)
        )
    }

    val batchAttendance = remember {
        listOf(
            BatchAttendanceRow("S18 Sports Weekdays", "S18 SPORTS ARENA · 11 students", 48),
            BatchAttendanceRow("LR Bande Concept", "LR Bande Concept · 6 students", 44),
            BatchAttendanceRow("Siddu Sports Arena", "Siddu Sports Arena Avenue · 3 students", 50),
            BatchAttendanceRow("Harmons", "Harmons Blues Multi Sport · 4 students", 67)
        )
    }

    val filteredCenters = remember(centers, selectedSport, selectedLocation) {
        centers.filter {
            (selectedSport == "All" || it.sport.equals(selectedSport, ignoreCase = true)) &&
                (selectedLocation == "All" || it.name == selectedLocation)
        }
    }

    val filteredAttendance = remember(batchAttendance, selectedBatch) {
        batchAttendance.filter { selectedBatch == "All" || it.name == selectedBatch }
    }

    val periodDateLabel = when (selectedPeriod) {
        "Week" -> "01 Dec - 07 Dec 2026"
        "Year" -> "01 Jan - 31 Dec 2026"
        else -> "01 Dec - 31 Dec 2026"
    }

    val collectionRate = remember(uiState.totalRevenue, uiState.pendingDuesAmount, selectedPeriod) {
        if (uiState.totalRevenue > 0.0) {
            val total = (uiState.totalRevenue + uiState.pendingDuesAmount).coerceAtLeast(1.0)
            ((uiState.totalRevenue / total) * 100).toInt().coerceIn(0, 100)
        } else {
            when (selectedPeriod) {
                "Week" -> 34
                "Year" -> 62
                else -> 28
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header + Period Tabs + Export + Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Text(
                        text = "Reports",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlassPalette.ObsidianBlack
                    )
                    Text(
                        text = periodDateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                }

                // Period Segmented Glass Pill Switcher (Week | Month | Year)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Week", "Month", "Year").forEach { period ->
                        val selected = selectedPeriod == period
                        val bg by animateColorAsState(
                            targetValue = if (selected) GlassPalette.ElectricBlue else Color.Transparent,
                            animationSpec = tween(220),
                            label = "period_bg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) Color.White else GlassPalette.DarkMuted,
                            animationSpec = tween(220),
                            label = "period_fg"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .clickable { selectedPeriod = period }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = period,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = fg
                            )
                        }
                    }
                }

                // Export PDF / Export Excel buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                ) {
                    OutlinedButton(
                        onClick = { onExportClick("PDF") },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GlassPalette.DangerBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = GlassPalette.PureWhite,
                            contentColor = ReportRed
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Export PDF", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onExportClick("Excel") },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Export Excel", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                // Filter Pills Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Filters",
                            tint = GlassPalette.ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    FilterDropdownChip(
                        label = if (selectedSport == "All") "All Sports" else selectedSport,
                        options = listOf("All", "Cricket", "Football"),
                        onSelect = { selectedSport = it }
                    )
                    FilterDropdownChip(
                        label = if (selectedLocation == "All") "All Centers" else selectedLocation,
                        options = listOf("All") + centers.map { it.name },
                        onSelect = { selectedLocation = it }
                    )
                    FilterDropdownChip(
                        label = if (selectedBatch == "All") "All Batches" else selectedBatch,
                        options = listOf("All") + batchAttendance.map { it.name },
                        onSelect = { selectedBatch = it }
                    )
                }
            }
        }

        // 2. REVENUE OVERVIEW
        item {
            ReportSectionTitle(icon = Icons.Default.Info, title = "REVENUE OVERVIEW", tint = GlassPalette.ElectricBlue)
            Spacer(modifier = Modifier.height(6.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(148.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 14.dp.toPx()
                            drawArc(
                                color = Color(0xFFE2E8F0),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = if (collectionRate < 40) ReportRed else GlassPalette.ElectricBlue,
                                startAngle = -90f,
                                sweepAngle = (collectionRate / 100f) * 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$collectionRate%",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (collectionRate < 40) ReportRed else GlassPalette.ElectricBlue
                            )
                            Text(
                                text = "COLLECTION RATE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("₹19.0K", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = ReportEmerald)
                            Text("Collected", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("₹68.5K", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
                            Text("Expected", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                    }
                }
            }
        }

        // 3. PENDING REVENUE
        item {
            ReportSectionTitle(icon = Icons.Default.Warning, title = "PENDING REVENUE", tint = ReportRed)
            Spacer(modifier = Modifier.height(6.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.DangerTint)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("₹41.5K", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = ReportRed)
                                Text("Pending Revenue", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.WarningTint)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("15", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = ReportAmber)
                                Text("Overdue", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            }
                        }
                    }

                    Text(
                        text = "Top overdue students",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted
                    )

                    overdueStudents.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(ReportRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.name.first().uppercaseChar().toString(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GlassPalette.ObsidianBlack
                                )
                                Text(
                                    text = item.dueDate,
                                    fontSize = 11.sp,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                            Text(
                                text = item.amount,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = ReportRed
                            )
                        }
                        if (index < overdueStudents.lastIndex) {
                            HorizontalDivider(color = GlassPalette.Hairline)
                        }
                    }
                }
            }
        }

        // 4. PROFIT & LOSS
        item {
            ReportSectionTitle(icon = Icons.Default.Star, title = "PROFIT & LOSS", tint = ReportEmerald)
            Spacer(modifier = Modifier.height(6.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ProfitBarColumn(label = "Fee Income", value = "₹19.0K", heightFraction = 0.88f, color = ReportEmerald)
                        ProfitBarColumn(label = "Other Income", value = "₹0", heightFraction = 0.08f, color = GlassPalette.ElectricBlue)
                        ProfitBarColumn(label = "Expenses", value = "₹0", heightFraction = 0.08f, color = ReportRed)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.SuccessTint)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Net Profit",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ReportEmerald
                        )
                        Text(
                            text = "₹19.0K",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReportEmerald
                        )
                    }
                }
            }
        }

        // 5. CENTER PERFORMANCE (Tap any center card to open CenterPerformanceScreen)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReportSectionTitle(icon = Icons.Default.LocationOn, title = "CENTER PERFORMANCE", tint = GlassPalette.ElectricBlue)
                Text(
                    text = "Tap center for details",
                    fontSize = 11.sp,
                    color = GlassPalette.ElectricBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        items(filteredCenters.size, key = { filteredCenters[it].id }) { idx ->
            val item = filteredCenters[idx]
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedCenter = item },
                cornerRadius = 20.dp,
                alpha = 0.90f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassPalette.IceBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = GlassPalette.ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.batchCount} batch · ${item.studentCount} students",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (item.feeRatePercent >= 50) GlassPalette.SuccessTint
                                    else GlassPalette.DangerTint
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${item.feeRatePercent}% Fee",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.feeRatePercent >= 50) ReportEmerald else ReportRed
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open center performance",
                            tint = GlassPalette.MutedSlate,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    HorizontalDivider(color = GlassPalette.Hairline)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CenterMetricCol("Collected", item.collected, ReportEmerald)
                        CenterMetricCol("Pending", item.pending, ReportRed)
                        CenterMetricCol("Attendance", "${item.attendancePercent}%", GlassPalette.ElectricBlue)
                    }
                }
            }
        }

        // 6. COACH PERFORMANCE
        item {
            ReportSectionTitle(icon = Icons.Default.Person, title = "COACH PERFORMANCE", tint = GlassPalette.ElectricBlue)
        }

        items(coaches.size, key = { coaches[it].name }) { idx ->
            val coach = coaches[idx]
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassPalette.ElectricBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = coach.name.first().uppercaseChar().toString(),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = coach.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack
                            )
                            Text(
                                text = coach.subtitle,
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(GlassPalette.WarningTint)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = coach.rateLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReportAmber
                            )
                        }
                    }

                    HorizontalDivider(color = GlassPalette.Hairline)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CenterMetricCol("Collected", coach.collected, ReportEmerald)
                        CenterMetricCol("Pending", coach.pending, if (coach.isPendingZero) GlassPalette.DarkMuted else ReportRed)
                    }
                }
            }
        }

        // 7. BATCH ATTENDANCE
        item {
            ReportSectionTitle(icon = Icons.Default.DateRange, title = "BATCH ATTENDANCE", tint = GlassPalette.ElectricBlue)
            Spacer(modifier = Modifier.height(6.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    filteredAttendance.forEach { batch ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = batch.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Text(
                                        text = batch.centerLabel,
                                        fontSize = 11.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                }
                                Text(
                                    text = "${batch.percent}%",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = if (batch.percent >= 60) ReportEmerald else if (batch.percent >= 48) ReportAmber else ReportRed
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(GlassPalette.Hairline)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(batch.percent / 100f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (batch.percent >= 60) ReportEmerald
                                            else if (batch.percent >= 48) ReportAmber
                                            else ReportRed
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. STUDENT SUMMARY
        item {
            ReportSectionTitle(icon = Icons.Default.AccountCircle, title = "STUDENT SUMMARY", tint = GlassPalette.ElectricBlue)
            Spacer(modifier = Modifier.height(6.dp))
            val totalStudents = uiState.stats.totalStudents.takeIf { it > 0 } ?: 21
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier.size(96.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 12.dp.toPx()
                            drawArc(
                                color = Color(0xFF0EA5E9),
                                startAngle = -90f,
                                sweepAngle = 335f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = ReportEmerald,
                                startAngle = 245f,
                                sweepAngle = 25f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$totalStudents", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = GlassPalette.ObsidianBlack)
                            Text("Total", fontSize = 10.sp, color = GlassPalette.DarkMuted)
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudentSummaryLegendRow("Active Students", "$totalStudents", GlassPalette.ElectricBlue)
                        StudentSummaryLegendRow("New This Period", "1", ReportEmerald)
                        StudentSummaryLegendRow("Dropouts", "0", ReportRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterPerformanceScreen(
    center: CenterReportData,
    onBack: () -> Unit,
    onShareClick: () -> Unit
) {
    var selectedRange by remember { mutableStateOf("Month") }
    var selectedTab by remember { mutableStateOf("Overview") }
    val ranges = remember { listOf("Today", "Week", "Month", "Last Month", "Quarter") }
    val tabs = remember { listOf("Overview", "Revenue", "Batches", "Students") }

    val periodSubtitle = when (selectedRange) {
        "Today" -> "Today · December 2026"
        "Week" -> "This week · December 2026"
        "Last Month" -> "Last month · November 2026"
        "Quarter" -> "This quarter · Q4 2026"
        else -> "This month · December 2026"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Hero Header matching app's DeepBlue -> ElectricBlue theme
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                    )
                )
                .padding(top = 10.dp, bottom = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CENTER PERFORMANCE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.78f),
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = center.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = periodSubtitle,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.White
                        )
                    }
                }

                // Period Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ranges.forEach { range ->
                        val selected = selectedRange == range
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) Color.White else Color.White.copy(alpha = 0.16f))
                                .clickable { selectedRange = range }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = range,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) GlassPalette.ElectricBlue else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Sub-Tabs Bar (Overview | Revenue | Batches | Students)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassPalette.PureWhite)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { tab ->
                val selected = selectedTab == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = tab }
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tab,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(if (selected) GlassPalette.ElectricBlue else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = GlassPalette.Hairline)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                "Overview" -> {
                    item {
                        MetricGridRow(
                            leftTitle = "BATCHES",
                            leftValue = "${center.batchCount}",
                            leftTint = GlassPalette.ElectricBlue,
                            rightTitle = "STUDENTS",
                            rightValue = "${center.studentCount}",
                            rightTint = GlassPalette.DeepBlue
                        )
                    }
                    item {
                        MetricGridRow(
                            leftTitle = "COACHES",
                            leftValue = "${center.coachCount}",
                            leftTint = Color(0xFF7C3AED),
                            rightTitle = "COLLECTED",
                            rightValue = center.collected,
                            rightTint = ReportEmerald
                        )
                    }
                    item {
                        MetricGridRow(
                            leftTitle = "PENDING",
                            leftValue = center.pending,
                            leftTint = ReportRed,
                            rightTitle = "EXPECTED",
                            rightValue = center.expected,
                            rightTint = ReportAmber
                        )
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Collection Progress",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Text(
                                        text = "${center.feeRatePercent}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GlassPalette.ElectricBlue
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(GlassPalette.Hairline)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(center.feeRatePercent / 100f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(GlassPalette.ElectricBlue)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${center.collected} of ${center.expected}", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    Text("Pending: ${center.pending}", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                            }
                        }
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Attendance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                Text("${center.attendancePercent}%", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = ReportRed)
                                Text("for the selected period", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            }
                        }
                    }
                }

                "Revenue" -> {
                    item {
                        MetricGridRow(
                            leftTitle = "EXPECTED",
                            leftValue = center.expected,
                            leftTint = GlassPalette.ObsidianBlack,
                            rightTitle = "COLLECTED",
                            rightValue = center.collected,
                            rightTint = ReportEmerald
                        )
                    }
                    item {
                        MetricGridRow(
                            leftTitle = "PENDING",
                            leftValue = center.pending,
                            leftTint = ReportRed,
                            rightTitle = "RATE",
                            rightValue = "${center.feeRatePercent}%",
                            rightTint = GlassPalette.ElectricBlue
                        )
                    }
                    item {
                        MetricGridRow(
                            leftTitle = "THIS MONTH",
                            leftValue = center.collected,
                            leftTint = ReportEmerald,
                            rightTitle = "PREVIOUS",
                            rightValue = center.previousMonth,
                            rightTint = GlassPalette.DarkMuted
                        )
                    }
                    item {
                        Text(
                            text = "COLLECTED PAYMENTS · ${center.collectedPayments.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.DarkMuted,
                            letterSpacing = 0.7.sp
                        )
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (center.collectedPayments.isEmpty()) {
                                    Text("No collected payments in this period.", style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)
                                } else {
                                    center.collectedPayments.forEachIndexed { idx, p ->
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(p.studentName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                                Text(p.subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                            }
                                            Text(p.amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, color = ReportEmerald)
                                        }
                                        if (idx < center.collectedPayments.lastIndex) {
                                            HorizontalDivider(color = GlassPalette.Hairline)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = "PENDING FEES · ${center.pendingFees.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.DarkMuted,
                            letterSpacing = 0.7.sp
                        )
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (center.pendingFees.isEmpty()) {
                                    Text("No pending fees.", style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)
                                } else {
                                    center.pendingFees.forEachIndexed { idx, f ->
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(f.studentName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                                Text(f.subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                            }
                                            Text(f.amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, color = ReportRed)
                                        }
                                        if (idx < center.pendingFees.lastIndex) {
                                            HorizontalDivider(color = GlassPalette.Hairline)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Batches" -> {
                    item {
                        Text(
                            text = "BATCHES AT THIS CENTER · ${center.batches.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.DarkMuted,
                            letterSpacing = 0.7.sp
                        )
                    }
                    items(center.batches.size, key = { center.batches[it].name }) { idx ->
                        val batch = center.batches[idx]
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(batch.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    Text(batch.subtitle, fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                    Text(batch.schedule, fontSize = 11.sp, color = GlassPalette.MutedSlate)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(batch.collected, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, color = ReportEmerald)
                                    Text(batch.due, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ReportRed)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlassPalette.MutedSlate)
                            }
                        }
                    }
                }

                "Students" -> {
                    item {
                        MetricGridRow(
                            leftTitle = "ACTIVE",
                            leftValue = "${center.activeStudents}",
                            leftTint = ReportEmerald,
                            rightTitle = "INACTIVE",
                            rightValue = "${center.inactiveStudents}",
                            rightTint = ReportRed
                        )
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                CenterMetricCard(
                                    title = "NEW (PERIOD)",
                                    value = "${center.newStudentsPeriod}",
                                    tint = GlassPalette.ElectricBlue
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTab = "Batches" },
                            cornerRadius = 20.dp,
                            alpha = 0.90f
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Full roster", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                Text("Open batches above to see students per batch.", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricGridRow(
    leftTitle: String,
    leftValue: String,
    leftTint: Color,
    rightTitle: String,
    rightValue: String,
    rightTint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            CenterMetricCard(title = leftTitle, value = leftValue, tint = leftTint)
        }
        Box(modifier = Modifier.weight(1f)) {
            CenterMetricCard(title = rightTitle, value = rightValue, tint = rightTint)
        }
    }
}

@Composable
private fun CenterMetricCard(title: String, value: String, tint: Color) {
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.6.sp)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = tint)
        }
    }
}

@Composable
private fun FilterDropdownChip(
    label: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(50))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = "$label ▾",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = GlassPalette.ObsidianBlack,
                maxLines = 1
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ReportSectionTitle(icon: ImageVector, title: String, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = GlassPalette.DarkMuted,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun ProfitBarColumn(label: String, value: String, heightFraction: Float, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.fillMaxHeight()
    ) {
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(34.dp)
                .fillMaxHeight(heightFraction.coerceIn(0.08f, 0.72f))
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = GlassPalette.DarkMuted)
    }
}

@Composable
private fun CenterMetricCol(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = color)
        Text(label, fontSize = 10.sp, color = GlassPalette.DarkMuted)
    }
}

@Composable
private fun StudentSummaryLegendRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)
        }
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
    }
}
