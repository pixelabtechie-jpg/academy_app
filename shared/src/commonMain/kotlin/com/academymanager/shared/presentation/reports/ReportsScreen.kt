package com.academymanager.shared.presentation.reports

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.presentation.dashboard.DashboardUiState
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.child
import com.academymanager.shared.util.count
import com.academymanager.shared.util.lastDayOfMonth
import com.academymanager.shared.util.monthStart
import com.academymanager.shared.util.number
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import com.academymanager.shared.util.toMonthKey
import com.academymanager.shared.util.toMonthLabel
import com.academymanager.shared.util.today
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.koin.compose.koinInject

private val ReportEmerald = Color(0xFF059669)
private val ReportRed = Color(0xFFDC2626)
private val ReportAmber = Color(0xFFD97706)
private val ReportTeal = Color(0xFF0D9488)
private val ReportOrange = Color(0xFFF97316)

/** The ranges /api/v1/reports/analytics offers; it has no weekly one. */
private val REPORT_PERIODS = listOf("1M" to "Month", "3M" to "3 Months", "6M" to "6 Months", "1Y" to "Year")

private enum class FilterPanel { NONE, COACH, LOCATION, BATCH }
private enum class CenterTab(val label: String) { OVERVIEW("Overview"), REVENUE("Revenue"), BATCHES("Batches"), STUDENTS("Students") }
private enum class CenterPeriodFilter(val label: String) {
    TODAY("Today"),
    WEEK("Week"),
    MONTH("Month"),
    LAST_MONTH("Last Month"),
    QUARTER("Quarter"),
    YEAR("Year")
}

private data class CenterPeriodRange(
    val from: LocalDate,
    val to: LocalDate,
    val monthKey: String,
    val subtitle: String,
    val useRangeSummary: Boolean
)

private fun resolveCenterPeriodRange(filter: CenterPeriodFilter): CenterPeriodRange {
    val now = today()
    val thisMonth = monthStart(0)
    return when (filter) {
        CenterPeriodFilter.TODAY -> CenterPeriodRange(
            from = now,
            to = now,
            monthKey = thisMonth.toMonthKey(),
            subtitle = "Today · ${isoToLocalLabel(now.toString())}",
            useRangeSummary = true
        )
        CenterPeriodFilter.WEEK -> {
            val weekStart = now.minus(now.dayOfWeek.ordinal, DateTimeUnit.DAY)
            CenterPeriodRange(
                from = weekStart,
                to = now,
                monthKey = thisMonth.toMonthKey(),
                subtitle = "This week · ${isoToLocalLabel(weekStart.toString())} – ${isoToLocalLabel(now.toString())}",
                useRangeSummary = true
            )
        }
        CenterPeriodFilter.MONTH -> CenterPeriodRange(
            from = thisMonth,
            to = thisMonth.lastDayOfMonth(),
            monthKey = thisMonth.toMonthKey(),
            subtitle = "This month · ${thisMonth.toMonthLabel()}",
            useRangeSummary = false
        )
        CenterPeriodFilter.LAST_MONTH -> {
            val lastMonth = monthStart(-1)
            CenterPeriodRange(
                from = lastMonth,
                to = lastMonth.lastDayOfMonth(),
                monthKey = lastMonth.toMonthKey(),
                subtitle = "Last month · ${lastMonth.toMonthLabel()}",
                useRangeSummary = false
            )
        }
        CenterPeriodFilter.QUARTER -> {
            val quarterStart = monthStart(-2)
            CenterPeriodRange(
                from = quarterStart,
                to = thisMonth.lastDayOfMonth(),
                monthKey = thisMonth.toMonthKey(),
                subtitle = "Quarter · ${quarterStart.toMonthLabel()} – ${thisMonth.toMonthLabel()}",
                useRangeSummary = true
            )
        }
        CenterPeriodFilter.YEAR -> {
            val yearStart = LocalDate(now.year, 1, 1)
            CenterPeriodRange(
                from = yearStart,
                to = now,
                monthKey = thisMonth.toMonthKey(),
                subtitle = "This year · ${now.year}",
                useRangeSummary = true
            )
        }
    }
}

private data class BatchSelection(
    val batchId: String,
    val batchName: String,
    val centerName: String,
    val sport: String,
    val revenue: Double,
    val pending: Double = 0.0,
    val attendancePercent: Int,
    val studentCount: Int
)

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsTabContent(
    uiState: DashboardUiState,
    onExportClick: (String) -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    var selectedCenter by remember { mutableStateOf<Map<*, *>?>(null) }
    var selectedBatch by remember { mutableStateOf<BatchSelection?>(null) }
    var selectedPeriod by remember { mutableStateOf("1M") }
    var report by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var profitLossReport by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var coachFeesReport by remember { mutableStateOf<Map<String, Any?>?>(null) }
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
        profitLossReport = operationsRepository.getPath("/api/v1/reports/profit-loss").getOrNull()
        coachFeesReport = operationsRepository.getPath("/api/v1/reports/coach-fees").getOrNull()
    }

    selectedBatch?.let { batch ->
        BatchPerformanceScreen(
            batch = batch,
            onBack = { selectedBatch = null },
            onShareClick = { onExportClick("Batch Report (${batch.batchName})") }
        )
        return
    }

    selectedCenter?.let { center ->
        CenterPerformanceScreen(
            centerId = center.text("centerId"),
            centerName = center.text("center"),
            revenueByBatch = report.rows("revenueByBatch"),
            onBack = { selectedCenter = null },
            onShareClick = { onExportClick("Center Report (${center.text("center")})") },
            onSelectBatch = { selectedBatch = it }
        )
        return
    }

    var activeFilterPanel by remember { mutableStateOf(FilterPanel.NONE) }
    var selectedCoach by remember { mutableStateOf("All") }
    var selectedLocation by remember { mutableStateOf("All") }
    var selectedBatchFilter by remember { mutableStateOf("All") }

    val centers = report.rows("centerPerformance")
    val coaches = report.rows("coachPerformance")
    val batches = report.rows("revenueByBatch")

    val coachFeeById = remember(coachFeesReport) {
        coachFeesReport.rows("coaches").associateBy { it.text("coachId").ifBlank { it.text("coachName") } }
    }

    val coachOptions = remember(coaches) { listOf("All") + coaches.map { it.text("name") }.filter { it.isNotBlank() }.distinct() }
    val locationOptions = remember(centers) { listOf("All") + centers.map { it.text("center") }.filter { it.isNotBlank() }.distinct() }
    val batchOptions = remember(batches) { listOf("All") + batches.map { it.text("batch") }.filter { it.isNotBlank() }.distinct() }

    val filteredCenters = centers.filter { selectedLocation == "All" || it.text("center") == selectedLocation }
    val filteredCoaches = coaches.filter {
        (selectedLocation == "All" || it.text("center") == selectedLocation) &&
            (selectedCoach == "All" || it.text("name") == selectedCoach)
    }
    val filteredBatches = batches.filter {
        (selectedLocation == "All" || it.text("center") == selectedLocation) &&
            (selectedBatchFilter == "All" || it.text("batch") == selectedBatchFilter)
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

                // Expandable Coach / Location / Batch Filter Card
                ReportCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterTogglePill(
                            icon = Icons.Default.Person,
                            label = if (selectedCoach == "All") "All" else selectedCoach,
                            expanded = activeFilterPanel == FilterPanel.COACH,
                            active = selectedCoach != "All",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                activeFilterPanel = if (activeFilterPanel == FilterPanel.COACH) FilterPanel.NONE else FilterPanel.COACH
                            }
                        )
                        FilterTogglePill(
                            icon = Icons.Default.LocationOn,
                            label = if (selectedLocation == "All") "All" else selectedLocation,
                            expanded = activeFilterPanel == FilterPanel.LOCATION,
                            active = selectedLocation != "All",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                activeFilterPanel = if (activeFilterPanel == FilterPanel.LOCATION) FilterPanel.NONE else FilterPanel.LOCATION
                            }
                        )
                        FilterTogglePill(
                            icon = Icons.Default.DateRange,
                            label = if (selectedBatchFilter == "All") "All" else selectedBatchFilter,
                            expanded = activeFilterPanel == FilterPanel.BATCH,
                            active = selectedBatchFilter != "All",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                activeFilterPanel = if (activeFilterPanel == FilterPanel.BATCH) FilterPanel.NONE else FilterPanel.BATCH
                            }
                        )
                    }

                    AnimatedVisibility(visible = activeFilterPanel != FilterPanel.NONE) {
                        val (options, currentValue, onChoose) = when (activeFilterPanel) {
                            FilterPanel.COACH -> Triple(coachOptions, selectedCoach) { v: String -> selectedCoach = v }
                            FilterPanel.LOCATION -> Triple(locationOptions, selectedLocation) { v: String -> selectedLocation = v }
                            FilterPanel.BATCH -> Triple(batchOptions, selectedBatchFilter) { v: String -> selectedBatchFilter = v }
                            FilterPanel.NONE -> Triple(emptyList(), "All") { _: String -> }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalDivider(color = GlassPalette.Hairline)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                options.forEach { option ->
                                    val isSelected = option == currentValue
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (isSelected) ReportTeal.copy(alpha = 0.14f) else GlassPalette.SubtleFill)
                                            .border(
                                                1.dp,
                                                if (isSelected) ReportTeal.copy(alpha = 0.4f) else GlassPalette.Hairline,
                                                RoundedCornerShape(50)
                                            )
                                            .clickable { onChoose(option) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = option,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) ReportTeal else GlassPalette.ObsidianBlack,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = ReportTeal, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (report != null) {
            item {
                val collected = filteredCenters.sumOf { it.amount("collected") }
                val pending = filteredCenters.sumOf { it.amount("pending") }
                val expected = collected + pending
                val collectionRate = if (expected > 0) (collected * 100 / expected).toInt() else 0
                val ringColor = if (collectionRate < 40) ReportRed else if (collectionRate < 75) ReportOrange else ReportEmerald
                ReportSectionTitle(icon = Icons.Default.Info, title = "REVENUE OVERVIEW", tint = GlassPalette.ElectricBlue)
                Spacer(modifier = Modifier.height(6.dp))
                ReportCard {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier.size(152.dp),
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
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = (collectionRate.coerceIn(0, 100) / 100f) * 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$collectionRate%",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ringColor
                                )
                                Text(
                                    text = "Collection Rate",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = GlassPalette.DarkMuted
                                )
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        CenterMetricCol("Collected", shortRupees(collected), ReportEmerald)
                        CenterMetricCol("Expected", shortRupees(expected), GlassPalette.ObsidianBlack)
                        CenterMetricCol("Attendance", "${report.amount("attendanceRatePercent").toInt()}%", GlassPalette.ElectricBlue)
                    }
                }
            }
        }

        // PENDING REVENUE
        item {
            val overdue = overdueFees
            val centerPending = filteredCenters.sumOf { it.amount("pending") }
            val overdueTotal = overdue?.sumOf { it.amount("amount") } ?: 0.0
            val pendingDisplay = if (centerPending > 0) centerPending else overdueTotal
            ReportSectionTitle(icon = Icons.Default.Warning, title = "PENDING REVENUE", tint = ReportRed)
            Spacer(modifier = Modifier.height(6.dp))
            ReportCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ReportRed.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = ReportRed, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(shortRupees(pendingDisplay), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                        Text("Pending Amount", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ReportAmber.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = ReportAmber, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${overdue?.size ?: 0}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                        Text("Overdue", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                    }
                }

                when {
                    overdue == null -> ReportNote("Overdue fees couldn't be loaded.")
                    overdue.isEmpty() -> ReportNote("No overdue students.")
                    else -> {
                        HorizontalDivider(color = GlassPalette.Hairline)
                        Text(
                            text = "Top overdue students",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = GlassPalette.DarkMuted
                        )
                        overdue.take(5).forEach { fee ->
                            val name = fee.text("studentName").ifBlank { "Student" }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ReportRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = name.firstOrNull()?.uppercase() ?: "S",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Since ${isoToLocalLabel(fee.text("dueDate"))}",
                                        fontSize = 11.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                }
                                Text(shortRupees(fee.amount("amount")), fontWeight = FontWeight.Bold, color = ReportRed)
                            }
                        }
                    }
                }
            }
        }

        if (report != null) {
            // PROFIT & LOSS (3-bar: Fee Income, Other Income, Expenses + Net Profit banner)
            item {
                val fallback = report.child("thisMonthPerformance")
                val feeIncome = profitLossReport?.amount("totalIncome") ?: fallback.amount("income")
                val otherIncome = profitLossReport?.amount("otherIncome") ?: 0.0
                val expenses = profitLossReport?.amount("totalExpenses") ?: fallback.amount("expense")
                val netProfit = profitLossReport?.amount("netProfit") ?: fallback.amount("profit")
                val largest = maxOf(feeIncome, otherIncome, expenses, 1.0)
                ReportSectionTitle(icon = Icons.Default.Star, title = "PROFIT & LOSS", tint = ReportEmerald)
                Spacer(modifier = Modifier.height(6.dp))
                ReportCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ProfitBarColumn("Fee Income", shortRupees(feeIncome), (feeIncome / largest).toFloat(), ReportEmerald)
                        ProfitBarColumn("Other Income", shortRupees(otherIncome), (otherIncome / largest).toFloat(), GlassPalette.ElectricBlue)
                        ProfitBarColumn("Expenses", shortRupees(expenses), (expenses / largest).toFloat(), ReportRed)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background((if (netProfit < 0) ReportRed else ReportEmerald).copy(alpha = 0.12f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Net Profit",
                            fontWeight = FontWeight.Bold,
                            color = if (netProfit < 0) ReportRed else ReportEmerald
                        )
                        Text(
                            text = shortRupees(netProfit),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (netProfit < 0) ReportRed else ReportEmerald
                        )
                    }
                }
            }

            // CENTER PERFORMANCE
            item {
                ReportSectionTitle(icon = Icons.Default.LocationOn, title = "CENTER PERFORMANCE", tint = GlassPalette.ElectricBlue)
            }
            if (filteredCenters.isEmpty()) item { ReportCard { ReportNote("No centers to show.") } }
            items(filteredCenters.size) { index ->
                val center = filteredCenters[index]
                val collPct = center.count("collectionPercent")
                val collGood = collPct >= 50
                ReportCard(modifier = Modifier.clickable { selectedCenter = center }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ReportTeal.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = ReportTeal, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = center.text("center"),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${center.count("batches")} batches · ${center.count("students")} students · Tap for details →",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPillBadge(
                            value = "$collPct%",
                            label = "COLL",
                            color = if (collGood) ReportEmerald else ReportRed
                        )
                    }
                    HorizontalDivider(color = GlassPalette.Hairline)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        CenterMetricCol("Collected", shortRupees(center.amount("collected")), ReportEmerald)
                        CenterMetricCol("Pending", shortRupees(center.amount("pending")), ReportRed)
                        CenterMetricCol("Attendance", "${center.count("attendancePercent")}%", GlassPalette.ElectricBlue)
                    }
                }
            }

            // COACH PERFORMANCE
            item {
                ReportSectionTitle(icon = Icons.Default.Person, title = "COACH PERFORMANCE", tint = GlassPalette.ElectricBlue)
            }
            if (filteredCoaches.isEmpty()) item { ReportCard { ReportNote("No coaches to show.") } }
            items(filteredCoaches.size) { index ->
                val coach = filteredCoaches[index]
                val coachId = coach.text("coachId")
                val coachName = coach.text("name")
                val feeRow = coachFeeById[coachId] ?: coachFeeById[coachName]
                val attPct = coach.count("attendancePercent")
                val hasRecords = coach.count("records") > 0
                val studentsCount = feeRow?.count("students") ?: 0
                val collected = feeRow?.amount("collectedFees") ?: 0.0
                val pending = feeRow?.amount("pendingFees") ?: 0.0

                ReportCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ReportTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = coachName.firstOrNull()?.uppercase() ?: "C",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = coachName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.ObsidianBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${coach.count("batches")} batches · $studentsCount students",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPillBadge(
                            value = if (hasRecords) "$attPct%" else "—",
                            label = "ATT",
                            color = if (!hasRecords) GlassPalette.DarkMuted else if (attPct >= 75) ReportEmerald else if (attPct >= 40) ReportAmber else ReportRed
                        )
                    }
                    HorizontalDivider(color = GlassPalette.Hairline)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        CenterMetricCol("Collected", shortRupees(collected), ReportEmerald)
                        CenterMetricCol("Pending", shortRupees(pending), ReportRed)
                    }
                }
            }

            // BATCH ATTENDANCE
            item {
                ReportSectionTitle(icon = Icons.Default.DateRange, title = "BATCH ATTENDANCE", tint = GlassPalette.ElectricBlue)
                Spacer(modifier = Modifier.height(6.dp))
                ReportCard {
                    if (filteredBatches.isEmpty()) ReportNote("No batches to show.")
                    filteredBatches.forEachIndexed { idx, batch ->
                        val att = batch.count("attendancePercent")
                        val barColor = when {
                            att >= 75 -> ReportEmerald
                            att >= 40 -> ReportAmber
                            else -> ReportRed
                        }
                        if (idx > 0) HorizontalDivider(color = GlassPalette.Hairline)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedBatch = BatchSelection(
                                        batchId = batch.text("batchId"),
                                        batchName = batch.text("batch"),
                                        centerName = batch.text("center"),
                                        sport = batch.text("sport"),
                                        revenue = batch.amount("revenue"),
                                        attendancePercent = att,
                                        studentCount = batch.count("students")
                                    )
                                }
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = batch.text("batch"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${batch.text("center")} · ${batch.count("students")} students",
                                        fontSize = 11.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                }
                                Text(
                                    text = "$att%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = barColor
                                )
                            }
                            HorizontalProgressBar(progress = (att / 100f).coerceIn(0f, 1f), color = barColor)
                        }
                    }
                }
            }
        }

        // STUDENT SUMMARY (Donut + Legend)
        item {
            val activeCount = studentTotals?.count("active") ?: (report?.count("totalStudents") ?: uiState.stats.totalStudents)
            val newThisMonth = studentTotals?.count("newThisMonth") ?: 0
            val inactiveCount = studentTotals?.count("inactive") ?: 0
            val dropoutCount = studentTotals?.count("dropout") ?: 0
            val totalForRing = maxOf(activeCount + inactiveCount + dropoutCount, 1)

            ReportSectionTitle(icon = Icons.Default.AccountCircle, title = "STUDENT SUMMARY", tint = GlassPalette.ElectricBlue)
            Spacer(modifier = Modifier.height(6.dp))
            ReportCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 11.dp.toPx()
                            val activeSweep = (activeCount.toFloat() / totalForRing) * 360f
                            val inactiveSweep = (inactiveCount.toFloat() / totalForRing) * 360f
                            val dropoutSweep = (dropoutCount.toFloat() / totalForRing) * 360f
                            drawArc(
                                color = Color(0xFFE2E8F0),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke)
                            )
                            var start = -90f
                            if (activeSweep > 0f) {
                                drawArc(ReportTeal, start, activeSweep, false, style = Stroke(width = stroke))
                                start += activeSweep
                            }
                            if (inactiveSweep > 0f) {
                                drawArc(ReportAmber, start, inactiveSweep, false, style = Stroke(width = stroke))
                                start += inactiveSweep
                            }
                            if (dropoutSweep > 0f) {
                                drawArc(ReportRed, start, dropoutSweep, false, style = Stroke(width = stroke))
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$activeCount", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                            Text("Active", fontSize = 10.sp, color = GlassPalette.DarkMuted)
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudentSummaryLegendRow("Active Students", "$activeCount", ReportTeal)
                        StudentSummaryLegendRow("New This Period", "$newThisMonth", ReportEmerald)
                        StudentSummaryLegendRow("Inactive", "$inactiveCount", ReportAmber)
                        StudentSummaryLegendRow("Dropouts", "$dropoutCount", ReportRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterTogglePill(
    icon: ImageVector,
    label: String,
    expanded: Boolean,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active || expanded) ReportTeal.copy(alpha = 0.10f) else GlassPalette.SubtleFill)
            .border(
                1.dp,
                if (active || expanded) ReportTeal.copy(alpha = 0.4f) else GlassPalette.Hairline,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = if (active) ReportTeal else GlassPalette.DarkMuted, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) ReportTeal else GlassPalette.ObsidianBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = GlassPalette.DarkMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun StatusPillBadge(value: String, label: String, color: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun HorizontalProgressBar(progress: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFE2E8F0))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}

/** One center for one month, from /api/v1/reports/centers/{id}, with Overview / Revenue / Batches / Students tabs. */
@Composable
private fun CenterPerformanceScreen(
    centerId: String,
    centerName: String,
    revenueByBatch: List<Map<*, *>>,
    onBack: () -> Unit,
    onShareClick: () -> Unit,
    onSelectBatch: (BatchSelection) -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    var selectedFilter by remember { mutableStateOf(CenterPeriodFilter.MONTH) }
    var selectedTab by remember { mutableStateOf(CenterTab.OVERVIEW) }
    var center by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var rangeSummary by remember { mutableStateOf<Map<*, *>?>(null) }
    var batchFinancials by remember { mutableStateOf<Map<String, Pair<Double, Double>>>(emptyMap()) }
    var message by remember { mutableStateOf<String?>("Loading…") }
    val periodRange = remember(selectedFilter) { resolveCenterPeriodRange(selectedFilter) }

    val revenueMap = remember(revenueByBatch) {
        revenueByBatch.associate { it.text("batchId") to it.amount("revenue") }
    }

    LaunchedEffect(centerId, selectedFilter) {
        center = null
        rangeSummary = null
        message = "Loading…"
        if (periodRange.useRangeSummary) {
            rangeSummary = operationsRepository
                .getPath("/api/v1/reports/centers?from=${periodRange.from}&to=${periodRange.to}&centerId=$centerId")
                .getOrNull()
                ?.rows("rows")
                ?.firstOrNull()
        }
        operationsRepository.getPath("/api/v1/reports/centers/$centerId?period=${periodRange.monthKey}")
            .onSuccess {
                center = it
                message = null
                val batches = it.rows("batches")
                val allFees = operationsRepository.getCollectionItems("default_academy", "fees").getOrNull().orEmpty()
                val financials = mutableMapOf<String, Pair<Double, Double>>()
                for (b in batches) {
                    val bId = b.text("batchId")
                    if (bId.isBlank()) continue
                    val studentIds = operationsRepository.getPath("/api/v1/batches/$bId/students")
                        .getOrNull()
                        ?.let { res -> res.rows("items").ifEmpty { res.rows("content") } }
                        ?.map { s -> s.text("id") }
                        ?.toSet()
                        .orEmpty()
                    val bCollected = revenueMap[bId] ?: allFees
                        .filter { f -> f.text("studentId") in studentIds && (f.text("paymentStatus").equals("PAID", true) || f.text("status").equals("PAID", true)) }
                        .sumOf { f -> f.amount("amount") }
                    val bDue = allFees
                        .filter { f ->
                            f.text("studentId") in studentIds &&
                                f.text("status").uppercase() !in setOf("PAID", "PAUSED") &&
                                f.text("paymentStatus").uppercase() !in setOf("PAID", "PAUSED")
                        }
                        .sumOf { f -> f.amount("amount") }
                    financials[bId] = bCollected to bDue
                }
                batchFinancials = financials
            }
            .onFailure { message = it.message ?: "Couldn't load this center." }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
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
                        text = "CENTER PERFORMANCE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Text(
                        text = centerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(periodRange.subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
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
                CenterPeriodFilter.entries.forEach { filter ->
                    val selected = selectedFilter == filter
                    Text(
                        text = filter.label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) GlassPalette.ElectricBlue else Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) GlassPalette.PureWhite else Color.White.copy(alpha = 0.16f))
                            .clickable { selectedFilter = filter }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 4 Tabs: Overview | Revenue | Batches | Students
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassPalette.PureWhite.copy(alpha = 0.92f))
        ) {
            CenterTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = tab }
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tab.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) ReportTeal else GlassPalette.DarkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(if (isSelected) ReportTeal else GlassPalette.Hairline)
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
                val summary = rangeSummary
                val collected = summary?.amount("collectedFees")
                    ?: data.amount("collectedAmount").let { if (it > 0) it else data.amount("monthlyRevenue") }
                val pending = summary?.amount("pendingFees") ?: data.amount("outstandingAmount")
                val expected = summary?.amount("totalFees")?.let { if (it > 0) it else collected + pending }
                    ?: data.amount("billedAmount").let { if (it > 0) it else collected + pending }
                val collectionRate = summary?.number("collectionPercent")?.toInt()
                    ?: data.number("collectionRate")?.toInt()
                    ?: if (expected > 0) (collected * 100 / expected).toInt() else 0
                val attendanceRate = summary?.number("attendancePercent")?.toInt()
                    ?: data.number("attendanceRate")?.toInt()
                val recentPayments = data.child("recentPayments").let { it.rows("items").ifEmpty { it.rows("content") } }
                val pendingStudents = data.child("pendingStudents").let { it.rows("items").ifEmpty { it.rows("content") } }

                when (selectedTab) {
                    CenterTab.OVERVIEW -> {
                        item {
                            MetricGridRow(
                                "BATCHES", "${data.count("activeBatches")}", GlassPalette.ElectricBlue,
                                "STUDENTS", "${data.count("totalStudents")}", ReportTeal
                            )
                        }
                        item {
                            MetricGridRow(
                                "COLLECTED", shortRupees(collected), ReportEmerald,
                                "PENDING", shortRupees(pending), ReportRed
                            )
                        }
                        item {
                            MetricGridRow(
                                "EXPECTED", shortRupees(expected), ReportAmber,
                                "PAYMENTS", "${data.count("paymentsCount")}", GlassPalette.ElectricBlue
                            )
                        }
                        item {
                            ReportCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Collection Progress", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    Text("$collectionRate%", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ReportTeal)
                                }
                                HorizontalProgressBar(progress = (collectionRate / 100f).coerceIn(0f, 1f), color = ReportTeal)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${shortRupees(collected)} of ${shortRupees(expected)}", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    Text("Pending: ${shortRupees(pending)}", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                            }
                        }
                        item {
                            ReportCard {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Attendance", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    Text(
                                        text = attendanceRate?.let { "$it%" } ?: "—",
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if ((attendanceRate ?: 0) >= 75) ReportEmerald else if ((attendanceRate ?: 0) >= 50) ReportAmber else ReportRed
                                    )
                                    Text("for the selected period", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                            }
                        }
                    }

                    CenterTab.REVENUE -> {
                        item {
                            MetricGridRow(
                                "EXPECTED", shortRupees(expected), GlassPalette.ObsidianBlack,
                                "COLLECTED", shortRupees(collected), ReportEmerald
                            )
                        }
                        item {
                            MetricGridRow(
                                "PENDING", shortRupees(pending), ReportRed,
                                "RATE", "$collectionRate%", ReportTeal
                            )
                        }
                        item {
                            MetricGridRow(
                                "THIS MONTH", shortRupees(data.amount("monthlyRevenue")), ReportEmerald,
                                "PREVIOUS", shortRupees(data.amount("previousMonthRevenue")), GlassPalette.DarkMuted
                            )
                        }
                        item {
                            ReportSectionTitle(icon = Icons.Default.CheckCircle, title = "COLLECTED PAYMENTS · ${recentPayments.size}", tint = ReportEmerald)
                            Spacer(modifier = Modifier.height(6.dp))
                            ReportCard {
                                if (recentPayments.isEmpty()) ReportNote("No collected payments for this period.")
                                recentPayments.forEachIndexed { idx, p ->
                                    if (idx > 0) HorizontalDivider(color = GlassPalette.Hairline)
                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(p.text("studentName"), fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                            Text(
                                                text = "${isoToLocalLabel(p.text("receivedOn"))} · ${p.text("paymentMethod").lowercase()}",
                                                fontSize = 11.sp,
                                                color = GlassPalette.DarkMuted
                                            )
                                        }
                                        Text(shortRupees(p.amount("amount")), fontWeight = FontWeight.Bold, color = ReportEmerald)
                                    }
                                }
                            }
                        }
                        item {
                            ReportSectionTitle(icon = Icons.Default.Warning, title = "PENDING FEES · ${pendingStudents.size}", tint = ReportRed)
                            Spacer(modifier = Modifier.height(6.dp))
                            ReportCard {
                                if (pendingStudents.isEmpty()) ReportNote("No pending fees at this center.")
                                pendingStudents.forEachIndexed { idx, ps ->
                                    if (idx > 0) HorizontalDivider(color = GlassPalette.Hairline)
                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(ps.text("studentName"), fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                            val due = ps.text("dueDate")
                                            Text(
                                                text = if (due.isNotBlank()) "Due since ${isoToLocalLabel(due)}" else ps.text("paymentStatus"),
                                                fontSize = 11.sp,
                                                color = GlassPalette.DarkMuted
                                            )
                                        }
                                        Text(shortRupees(ps.amount("remainingAmount")), fontWeight = FontWeight.Bold, color = ReportRed)
                                    }
                                }
                            }
                        }
                    }

                    CenterTab.BATCHES -> {
                        item {
                            ReportSectionTitle(icon = Icons.Default.DateRange, title = "BATCHES AT THIS CENTER · ${centerBatches.size}", tint = GlassPalette.ElectricBlue)
                        }
                        if (centerBatches.isEmpty()) item { ReportCard { ReportNote("No batches at this center.") } }
                        items(centerBatches.size) { index ->
                            val batch = centerBatches[index]
                            val bId = batch.text("batchId")
                            val rate = batch.number("attendanceRate")?.toInt() ?: 0
                            val (batchCollected, batchDue) = batchFinancials[bId] ?: (0.0 to 0.0)
                            ReportCard(
                                modifier = Modifier.clickable {
                                    onSelectBatch(
                                        BatchSelection(
                                            batchId = bId,
                                            batchName = batch.text("name"),
                                            centerName = centerName,
                                            sport = batch.text("sport"),
                                            revenue = batchCollected,
                                            pending = batchDue,
                                            attendancePercent = rate,
                                            studentCount = batch.count("students")
                                        )
                                    )
                                }
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(batch.text("name"), fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                        Text(
                                            text = "${batch.text("sport")} · ${batch.count("students")} students",
                                            fontSize = 11.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(shortRupees(batchCollected), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReportEmerald)
                                            Text("${shortRupees(batchDue)} due", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ReportRed)
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GlassPalette.DarkMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    CenterTab.STUDENTS -> {
                        item {
                            MetricGridRow(
                                "ACTIVE", "${students.count("active")}", ReportEmerald,
                                "INACTIVE", "${students.count("inactive")}", ReportRed
                            )
                        }
                        item {
                            MetricGridRow(
                                "NEW (PERIOD)", "${students.count("newThisMonth")}", ReportTeal,
                                "DROPOUTS", "${students.count("dropout")}", ReportAmber
                            )
                        }
                        item {
                            ReportCard {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Full roster", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    Text(
                                        text = "Open batches in the Batches tab to see students per batch.",
                                        fontSize = 12.sp,
                                        color = GlassPalette.DarkMuted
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

/** Batch Performance Detail screen, reached by tapping a batch in Batch Attendance or Center Batches. */
@Composable
private fun BatchPerformanceScreen(
    batch: BatchSelection,
    onBack: () -> Unit,
    onShareClick: () -> Unit
) {
    val operationsRepository: OperationsRepository = koinInject()
    var batchDetail by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var roster by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var collectedAmount by remember(batch.batchId, batch.revenue) { mutableStateOf(batch.revenue) }
    var pendingAmount by remember(batch.batchId, batch.pending) { mutableStateOf(batch.pending) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(batch.batchId) {
        isLoading = true
        val allBatches = operationsRepository.getCollectionItems("default_academy", "batches").getOrNull().orEmpty()
        batchDetail = allBatches.firstOrNull { it.text("id") == batch.batchId }
        val batchStudents = operationsRepository.getPath("/api/v1/batches/${batch.batchId}/students").getOrNull()
        val loadedRoster = batchStudents?.let { it.rows("items").ifEmpty { it.rows("content") } }?.takeIf { it.isNotEmpty() }
            ?: operationsRepository.getCollectionItems("default_academy", "students").getOrNull()
                ?.filter { it.text("batchId") == batch.batchId || it.text("batchName") == batch.batchName }
                .orEmpty()
        roster = loadedRoster
        val studentIds = loadedRoster.map { it.text("id") }.filter { it.isNotBlank() }.toSet()
        if (studentIds.isNotEmpty()) {
            val allFees = operationsRepository.getCollectionItems("default_academy", "fees").getOrNull().orEmpty()
            if (collectedAmount <= 0.0) {
                collectedAmount = allFees
                    .filter { it.text("studentId") in studentIds && (it.text("paymentStatus").equals("PAID", true) || it.text("status").equals("PAID", true)) }
                    .sumOf { it.amount("amount") }
            }
            if (pendingAmount <= 0.0) {
                pendingAmount = allFees
                    .filter {
                        it.text("studentId") in studentIds &&
                            it.text("status").uppercase() !in setOf("PAID", "PAUSED") &&
                            it.text("paymentStatus").uppercase() !in setOf("PAID", "PAUSED")
                    }
                    .sumOf { it.amount("amount") }
            }
        }
        isLoading = false
    }

    val days = batchDetail?.text("daysOfWeek")?.ifBlank { "Mon–Fri" } ?: "—"
    val schedule = batchDetail?.text("schedule")?.ifBlank {
        val st = batchDetail?.text("startTime").orEmpty()
        val et = batchDetail?.text("endTime").orEmpty()
        if (st.isNotBlank() && et.isNotBlank()) "$st–$et" else "—"
    } ?: "—"
    val monthlyFee = batchDetail?.amount("monthlyFee") ?: 0.0
    val status = batchDetail?.text("status")?.ifBlank { "ACTIVE" } ?: "ACTIVE"
    val activeRoster = roster.filter { it.text("status").uppercase() in setOf("", "ACTIVE") }
    val inactiveRoster = roster.filter { it.text("status").uppercase() == "INACTIVE" }
    val dropoutRoster = roster.filter { it.text("status").uppercase() == "DROPOUT" }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                    )
                )
                .padding(vertical = 14.dp, horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BATCH PERFORMANCE · ${batch.centerName}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = batch.batchName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${batch.sport.ifBlank { "General" }} · ${batch.studentCount} students",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                IconButton(onClick = onShareClick) {
                    Icon(Icons.Default.Share, "Share", tint = Color.White)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MetricGridRow(
                    "DAYS", days, GlassPalette.ObsidianBlack,
                    "SCHEDULE", schedule, GlassPalette.ObsidianBlack
                )
            }
            item {
                MetricGridRow(
                    "FEE/MO", if (monthlyFee > 0) shortRupees(monthlyFee) else "—", GlassPalette.ElectricBlue,
                    "STATUS", status, if (status.equals("ACTIVE", true)) ReportEmerald else ReportAmber
                )
            }
            item {
                val expectedAmount = maxOf(collectedAmount + pendingAmount, monthlyFee * maxOf(batch.studentCount, 1))
                val collectionPct = if (expectedAmount > 0) ((collectedAmount * 100.0) / expectedAmount).toInt().coerceIn(0, 100) else 0
                ReportCard {
                    Text("Financial Performance", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("COLLECTED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                            Text(shortRupees(collectedAmount), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ReportEmerald)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("EXPECTED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                            Text(shortRupees(expectedAmount), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("PENDING", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                            Text(shortRupees(pendingAmount), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ReportRed)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("COLLECTION %", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                            Text("$collectionPct%", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ReportTeal)
                        }
                    }
                    HorizontalProgressBar(progress = (collectionPct / 100f).coerceIn(0f, 1f), color = ReportTeal)
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        ReportCard {
                            Text("Students", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            StudentSummaryLegendRow("Active", "${activeRoster.size}", ReportEmerald)
                            StudentSummaryLegendRow("Inactive", "${inactiveRoster.size}", ReportRed)
                            StudentSummaryLegendRow("Dropouts", "${dropoutRoster.size}", ReportAmber)
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        ReportCard {
                            Text("Attendance", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                            Text(
                                text = "${batch.attendancePercent}%",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (batch.attendancePercent >= 75) ReportEmerald else if (batch.attendancePercent >= 40) ReportAmber else ReportRed
                            )
                            Text("Batch average", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                    }
                }
            }
            item {
                ReportSectionTitle(icon = Icons.Default.Person, title = "STUDENT ROSTER · ${roster.size}", tint = GlassPalette.ElectricBlue)
            }
            if (isLoading) {
                item { ReportCard { ReportNote("Loading students…") } }
            } else if (roster.isEmpty()) {
                item { ReportCard { ReportNote("No students in this batch.") } }
            } else {
                items(roster.size) { index ->
                    val st = roster[index]
                    val name = st.text("fullName").ifBlank { st.text("name") }
                    val phone = st.text("phone").ifBlank { st.text("parentPhone") }
                    val stStatus = st.text("status").ifBlank { "ACTIVE" }
                    ReportCard {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                if (phone.isNotBlank()) {
                                    Text(phone, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                            }
                            Text(
                                text = stStatus,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (stStatus.equals("ACTIVE", true)) ReportEmerald else ReportAmber
                            )
                        }
                    }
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
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(label, fontSize = 11.sp, color = GlassPalette.DarkMuted)
        }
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
