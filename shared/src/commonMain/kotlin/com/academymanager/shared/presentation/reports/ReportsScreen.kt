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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.child
import com.academymanager.shared.util.count
import com.academymanager.shared.util.monthStart
import com.academymanager.shared.util.number
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import com.academymanager.shared.util.toMonthKey
import com.academymanager.shared.util.toMonthLabel
import com.academymanager.shared.util.today

private val ReportEmerald = Color(0xFF059669)
private val ReportRed = Color(0xFFDC2626)
private val ReportAmber = Color(0xFFD97706)

/** The ranges /api/v1/reports/analytics offers; it has no weekly one. */
private val REPORT_PERIODS = listOf("1M" to "Month", "3M" to "3 Months", "6M" to "6 Months", "1Y" to "Year")

/** "₹950", "₹19.0K", "₹1.2L". */
private fun shortRupees(value: Double): String {
    fun oneDecimal(v: Double): String = (kotlin.math.round(v * 10) / 10).toString()
    val size = kotlin.math.abs(value)
    return when {
        size >= 100_000 -> "₹${oneDecimal(value / 100_000)}L"
        size >= 1_000 -> "₹${oneDecimal(value / 1_000)}K"
        else -> "₹${value.toInt()}"
    }
}

@Composable
fun ReportsTabContent(
    uiState: DashboardUiState,
    onExportClick: (String) -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    var selectedCenter by remember { mutableStateOf<Map<*, *>?>(null) }
    var selectedPeriod by remember { mutableStateOf("1M") }
    var report by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var message by remember { mutableStateOf<String?>("Loading…") }
    var overdueFees by remember { mutableStateOf<List<Map<String, Any?>>?>(null) }
    var studentTotals by remember { mutableStateOf<Map<String, Any?>?>(null) }

    LaunchedEffect(selectedPeriod) {
        report = null
        message = "Loading…"
        operationsRepository.getPath("/api/v1/reports/analytics?period=$selectedPeriod")
            .onSuccess {
                report = it
                message = null
            }
            .onFailure { message = it.message ?: "Couldn't load reports." }
    }
    LaunchedEffect(Unit) {
        val today = today().toString()
        overdueFees = operationsRepository.getCollectionItems("default_academy", "fees").getOrNull()
            ?.filter { it.text("status") !in setOf("PAID", "PAUSED") && it.text("dueDate").isNotBlank() && it.text("dueDate") < today }
            ?.sortedBy { it.text("dueDate") }
        studentTotals = operationsRepository.getPath("/api/v1/students/kpis").getOrNull()
    }

    selectedCenter?.let { center ->
        CenterPerformanceScreen(
            centerId = center.text("centerId"),
            centerName = center.text("center"),
            onBack = { selectedCenter = null },
            onShareClick = { onExportClick("Center Report (${center.text("center")})") }
        )
        return
    }

    var selectedSport by remember { mutableStateOf("All") }
    var selectedLocation by remember { mutableStateOf("All") }

    val centers = report.rows("centerPerformance")
    val batches = report.rows("revenueByBatch")
    val filteredCenters = centers.filter { selectedLocation == "All" || it.text("center") == selectedLocation }
    val filteredCoaches = report.rows("coachPerformance").filter { selectedLocation == "All" || it.text("center") == selectedLocation }
    val filteredBatches = batches.filter {
        (selectedSport == "All" || it.text("sport") == selectedSport) &&
            (selectedLocation == "All" || it.text("center") == selectedLocation)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
                        text = message ?: report.text("periodLabel"),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassPalette.DarkMuted
                    )
                }

                // Period Segmented Glass Pill Switcher 
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    REPORT_PERIODS.forEach { (period, label) ->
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
                                text = label,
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterDropdownChip(
                        label = if (selectedLocation == "All") "All Centers" else selectedLocation,
                        options = listOf("All") + centers.map { it.text("center") }.distinct(),
                        onSelect = { selectedLocation = it }
                    )
                    FilterDropdownChip(
                        label = if (selectedSport == "All") "All Sports" else selectedSport,
                        options = listOf("All") + batches.map { it.text("sport") }.distinct(),
                        onSelect = { selectedSport = it }
                    )
                }
            }
        }

        if (report != null) {
            item {
                // Payments received in the period, against those plus everything still pending.
                val collected = filteredCenters.sumOf { it.amount("collected") }
                val pending = filteredCenters.sumOf { it.amount("pending") }
                val collectionRate = if (collected + pending > 0) (collected * 100 / (collected + pending)).toInt() else 0
                ReportSectionTitle(icon = Icons.Default.Info, title = "REVENUE OVERVIEW", tint = GlassPalette.ElectricBlue)
                Spacer(modifier = Modifier.height(6.dp))
                ReportCard {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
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

                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        CenterMetricCol("Collected", shortRupees(collected), ReportEmerald)
                        CenterMetricCol("Expected", shortRupees(collected + pending), GlassPalette.ObsidianBlack)
                        CenterMetricCol("Attendance", "${report.amount("attendanceRatePercent").toInt()}%", GlassPalette.ElectricBlue)
                    }
                }
            }
        }

        item {
            val overdue = overdueFees
            ReportSectionTitle(icon = Icons.Default.Warning, title = "OVERDUE FEES", tint = ReportRed)
            Spacer(modifier = Modifier.height(6.dp))
            ReportCard {
                when {
                    overdue == null -> ReportNote("Overdue fees couldn't be loaded.")
                    overdue.isEmpty() -> ReportNote("No overdue fees.")
                    else -> {
                        Text(
                            text = "${overdue.size} overdue · ${shortRupees(overdue.sumOf { it.amount("amount") })}",
                            fontWeight = FontWeight.ExtraBold,
                            color = ReportRed
                        )
                        overdue.take(5).forEach { fee ->
                            HorizontalDivider(color = GlassPalette.Hairline)
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fee.text("studentName"),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Text("Due ${isoToLocalLabel(fee.text("dueDate"))}", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                                Text(shortRupees(fee.amount("amount")), fontWeight = FontWeight.Bold, color = ReportRed)
                            }
                        }
                    }
                }
            }
        }

        if (report != null) {
            item {
                val result = report.child("thisMonthPerformance")
                val income = result.amount("income")
                val expense = result.amount("expense")
                val profit = result.amount("profit")
                val largest = maxOf(income, expense, 1.0)
                ReportSectionTitle(icon = Icons.Default.Star, title = "PROFIT & LOSS", tint = ReportEmerald)
                Spacer(modifier = Modifier.height(6.dp))
                ReportCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ProfitBarColumn("Income", shortRupees(income), (income / largest).toFloat(), ReportEmerald)
                        ProfitBarColumn("Expenses", shortRupees(expense), (expense / largest).toFloat(), ReportRed)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Net profit", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        Text(
                            text = shortRupees(profit),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (profit < 0) ReportRed else ReportEmerald
                        )
                    }
                }
            }

            item {
                ReportSectionTitle(icon = Icons.Default.LocationOn, title = "CENTER PERFORMANCE · tap for details", tint = GlassPalette.ElectricBlue)
            }
            if (filteredCenters.isEmpty()) item { ReportCard { ReportNote("No centers to show.") } }
            items(filteredCenters.size) { index ->
                val center = filteredCenters[index]
                ReportCard(modifier = Modifier.clickable { selectedCenter = center }) {
                    ReportItemHeading(
                        title = center.text("center"),
                        subtitle = "${center.count("batches")} batches · ${center.count("students")} students",
                        value = "${center.count("collectionPercent")}% fees",
                        good = center.count("collectionPercent") >= 50
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        CenterMetricCol("Collected", shortRupees(center.amount("collected")), ReportEmerald)
                        CenterMetricCol("Pending", shortRupees(center.amount("pending")), ReportRed)
                        CenterMetricCol("Attendance", "${center.count("attendancePercent")}%", GlassPalette.ElectricBlue)
                    }
                }
            }

            item {
                ReportSectionTitle(icon = Icons.Default.Person, title = "COACH PERFORMANCE", tint = GlassPalette.ElectricBlue)
                Spacer(modifier = Modifier.height(6.dp))
                ReportCard {
                    if (filteredCoaches.isEmpty()) ReportNote("No coaches to show.")
                    filteredCoaches.forEach { coach ->
                        ReportItemHeading(
                            title = coach.text("name"),
                            subtitle = "${coach.count("batches")} batches · ${coach.text("center")}",
                            value = if (coach.count("records") == 0) "—" else "${coach.count("attendancePercent")}% attendance",
                            good = coach.count("attendancePercent") >= 60
                        )
                    }
                }
            }

            item {
                ReportSectionTitle(icon = Icons.Default.DateRange, title = "BATCHES", tint = GlassPalette.ElectricBlue)
                Spacer(modifier = Modifier.height(6.dp))
                ReportCard {
                    if (filteredBatches.isEmpty()) ReportNote("No batches to show.")
                    filteredBatches.forEach { batch ->
                        ReportItemHeading(
                            title = batch.text("batch"),
                            subtitle = "${batch.text("center")} · ${batch.count("students")} students · ${shortRupees(batch.amount("revenue"))}",
                            value = "${batch.count("attendancePercent")}% attendance",
                            good = batch.count("attendancePercent") >= 60
                        )
                    }
                }
            }
        }

        item {
            ReportSectionTitle(icon = Icons.Default.AccountCircle, title = "STUDENT SUMMARY", tint = GlassPalette.ElectricBlue)
            Spacer(modifier = Modifier.height(6.dp))
            ReportCard {
                StudentSummaryLegendRow("Total students", "${report?.count("totalStudents") ?: uiState.stats.totalStudents}", GlassPalette.ElectricBlue)
                studentTotals?.let { totals ->
                    StudentSummaryLegendRow("Active", "${totals.count("active")}", ReportEmerald)
                    StudentSummaryLegendRow("Inactive", "${totals.count("inactive")}", ReportAmber)
                    StudentSummaryLegendRow("Dropouts", "${totals.count("dropout")}", ReportRed)
                    StudentSummaryLegendRow("New this month", "${totals.count("newThisMonth")}", GlassPalette.ElectricBlue)
                }
            }
        }
    }
}

@Composable
private fun ReportCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    GlassCard(modifier = modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { content() }
    }
}

@Composable
private fun ReportNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)
}

@Composable
private fun ReportItemHeading(title: String, subtitle: String, value: String, good: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = GlassPalette.ObsidianBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (good) ReportEmerald else ReportAmber)
    }
}

/** One center for one month, from /api/v1/reports/centers/{id}. */
@Composable
private fun CenterPerformanceScreen(
    centerId: String,
    centerName: String,
    onBack: () -> Unit,
    onShareClick: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    var monthOffset by remember { mutableIntStateOf(0) }
    var center by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var message by remember { mutableStateOf<String?>("Loading…") }

    LaunchedEffect(centerId, monthOffset) {
        center = null
        message = "Loading…"
        operationsRepository.getPath("/api/v1/reports/centers/$centerId?period=${monthStart(monthOffset).toMonthKey()}")
            .onSuccess {
                center = it
                message = null
            }
            .onFailure { message = it.message ?: "Couldn't load this center." }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                    )
                )
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = centerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(monthStart(monthOffset).toMonthLabel(), fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                }
                IconButton(onClick = onShareClick) {
                    Icon(Icons.Default.Share, "Share", tint = Color.White)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (0 downTo -5).forEach { offset ->
                    val selected = monthOffset == offset
                    Text(
                        text = monthStart(offset).toMonthLabel(),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) GlassPalette.ElectricBlue else Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) GlassPalette.PureWhite else Color.White.copy(alpha = 0.16f))
                            .clickable { monthOffset = offset }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val data = center
            if (data == null) {
                item { ReportCard { ReportNote(message.orEmpty()) } }
            } else {
                val students = data.child("students")
                val centerBatches = data.rows("batches")
                item {
                    MetricGridRow(
                        "BATCHES", "${data.count("activeBatches")}", GlassPalette.ElectricBlue,
                        "STUDENTS", "${data.count("totalStudents")}", GlassPalette.ElectricBlue
                    )
                }
                item {
                    MetricGridRow(
                        "RECEIVED", shortRupees(data.amount("monthlyRevenue")), ReportEmerald,
                        "PREVIOUS MONTH", shortRupees(data.amount("previousMonthRevenue")), GlassPalette.DarkMuted
                    )
                }
                item {
                    MetricGridRow(
                        "BILLED", shortRupees(data.amount("billedAmount")), ReportAmber,
                        "OUTSTANDING", shortRupees(data.amount("outstandingAmount")), ReportRed
                    )
                }
                item {
                    MetricGridRow(
                        "COLLECTION RATE", data.number("collectionRate")?.let { "${it.toInt()}%" } ?: "—", GlassPalette.ElectricBlue,
                        "ATTENDANCE", data.number("attendanceRate")?.let { "${it.toInt()}%" } ?: "—", GlassPalette.ElectricBlue
                    )
                }
                item {
                    ReportCard {
                        StudentSummaryLegendRow("Active", "${students.count("active")}", ReportEmerald)
                        StudentSummaryLegendRow("Inactive", "${students.count("inactive")}", ReportAmber)
                        StudentSummaryLegendRow("Suspended", "${students.count("suspended")}", ReportAmber)
                        StudentSummaryLegendRow("Dropouts", "${students.count("dropout")}", ReportRed)
                        StudentSummaryLegendRow("New this month", "${students.count("newThisMonth")}", GlassPalette.ElectricBlue)
                    }
                }
                item {
                    ReportSectionTitle(icon = Icons.Default.DateRange, title = "BATCHES", tint = GlassPalette.ElectricBlue)
                    Spacer(modifier = Modifier.height(6.dp))
                    ReportCard {
                        if (centerBatches.isEmpty()) ReportNote("No batches at this center.")
                        centerBatches.forEach { batch ->
                            val rate = batch.number("attendanceRate")
                            ReportItemHeading(
                                title = batch.text("name"),
                                subtitle = "${batch.text("sport")} · ${batch.count("students")} students",
                                value = rate?.let { "${it.toInt()}% attendance" } ?: "—",
                                good = (rate ?: 0.0) >= 60
                            )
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
