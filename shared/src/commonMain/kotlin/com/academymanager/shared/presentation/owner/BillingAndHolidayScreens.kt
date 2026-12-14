package com.academymanager.shared.presentation.owner

import com.academymanager.core.common.currentTimeMillis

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import com.academymanager.core.common.epochMillisForDate
import com.academymanager.core.common.randomUuid
import com.academymanager.core.common.toFormattedDate
import com.academymanager.core.common.yearOfMillis
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.count
import com.academymanager.shared.util.lastDayOfMonth
import com.academymanager.shared.util.prettyCode
import com.academymanager.shared.util.text
import com.academymanager.shared.util.today
import com.academymanager.shared.util.toMonthLabel

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)

@Composable
fun BillingScreen(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val operationsRepository: OperationsRepository = koinInject()

    var summary by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var invoices by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getPath("/api/v1/billing/summary")
            .onSuccess { summary = it }
            .onFailure { snackbarHostState.showSnackbar(it.message ?: "Couldn't load billing") }
        operationsRepository.getCollectionItems("default_academy", "billing_invoices")
            .onSuccess { invoices = it }
            .onFailure { snackbarHostState.showSnackbar(it.message ?: "Couldn't load past bills") }
    }

    fun rupees(key: String): String = summary?.let { "₹${it.amount(key).toInt()}" } ?: "—"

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
                        Column {
                            Text("Billing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Bills auto-generate on the 1st of each month", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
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
                    // YOUR PLAN Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(GlassPalette.ElectricBlue, Color(0xFF4F46E5))
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Star, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("YOUR PLAN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f), letterSpacing = 0.8.sp)
                            Text("${prettyCode(summary.text("planName")).ifBlank { "—" }} · Up to ${summary.count("maxStudents")} students", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.White)
                            Text("Currently using ${summary.count("activeStudents")} / ${summary.count("maxStudents")}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                    }

                    // Current Month Live Bill Card
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassPalette.IceBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(today().toMonthLabel(), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text("Ongoing · Bill generates on the 1st of next month", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(GlassPalette.IceBlue)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("● LIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BillingMiniStat("${summary.count("activeStudents")}", "Students", EmeraldSuccess, GlassPalette.SuccessTint, Modifier.weight(1f))
                                BillingMiniStat(rupees("baseMonthlyPrice"), "Base/mo", GlassPalette.PurpleAccent, GlassPalette.PurpleTint, Modifier.weight(1f))
                                BillingMiniStat("${summary.count("activeAddonsCount")}", "Add-ons", GlassPalette.ElectricBlue, GlassPalette.IceBlue, Modifier.weight(1f))
                            }

                            Column {
                                LinearProgressIndicator(
                                    progress = { today().dayOfMonth.toFloat() / today().lastDayOfMonth().dayOfMonth },
                                    color = GlassPalette.ElectricBlue,
                                    trackColor = GlassPalette.Hairline,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Text(
                                    text = "Day ${today().dayOfMonth} of ${today().lastDayOfMonth().dayOfMonth}",
                                    fontSize = 10.sp,
                                    color = GlassPalette.DarkMuted,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 4.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPalette.CoolWhite)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BillingLineRow("Base plan", rupees("baseMonthlyPrice"))
                                BillingLineRow("Add-ons", rupees("addonsTotal"))
                                HorizontalDivider(color = GlassPalette.Hairline)
                                BillingLineRow("Subtotal", rupees("subtotal"))
                                BillingLineRow("GST @ 18%", rupees("gstAmount"))
                                HorizontalDivider(color = GlassPalette.Hairline)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Estimated total", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                                    Text(rupees("estimatedTotal"), fontWeight = FontWeight.ExtraBold, color = GlassPalette.ElectricBlue)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPalette.IceBlue)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Unpaid so far: ${rupees("unpaidTotal")} · Paid so far: ${rupees("totalPaid")}",
                                    fontSize = 11.sp,
                                    color = GlassPalette.ElectricBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // ALL BILLS
                    Text("ALL BILLS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.6.sp)
                    if (invoices.isEmpty()) {
                        Text("No bills yet.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                    }
                    invoices.forEach { bill ->
                        val month = bill.text("billingMonth").ifBlank { "Invoice" }
                        val status = bill.text("status").ifBlank { "PENDING" }
                        val isPaid = status.equals("PAID", ignoreCase = true)
                        val subtitle = "${bill.count("studentCount")} students · ₹${bill.amount("totalAmount").toInt()}" +
                            if (isPaid) " · paid ${isoToLocalLabel(bill.text("paidAt"))}" else ""
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth(),
                            cornerRadius = 16.dp,
                            alpha = 0.88f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isPaid) GlassPalette.SuccessTint else GlassPalette.WarningTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = if (isPaid) EmeraldSuccess else Color(0xFFD97706), modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(month, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                    Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isPaid) GlassPalette.SuccessTint else GlassPalette.WarningTint)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isPaid) EmeraldSuccess else Color(0xFFD97706))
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
private fun BillingMiniStat(value: String, label: String, color: Color, bg: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = color)
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun BillingLineRow(label: String, amount: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = GlassPalette.DarkMuted, modifier = Modifier.weight(1f))
        Text(amount, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
    }
}

enum class HolidayType(val label: String, val color: Color, val bg: Color) {
    PUBLIC("Public", GlassPalette.ElectricBlue, GlassPalette.IceBlue),
    RELIGIOUS("Religious", GlassPalette.PurpleAccent, GlassPalette.PurpleTint),
    ACADEMY("Academy", EmeraldSuccess, GlassPalette.SuccessTint),
    OTHER("Other", Color(0xFFD97706), GlassPalette.WarningTint)
}

data class AcademyHolidayItem(
    val id: String,
    val name: String,
    val dateMillis: Long,
    val type: HolidayType,
    val description: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayCalendarScreen(onBack: () -> Unit) {
    var selectedYear by remember { mutableIntStateOf(yearOfMillis(currentTimeMillis())) }
    val holidays = remember { mutableStateListOf<AcademyHolidayItem>() }
    val operationsRepository: OperationsRepository = koinInject()

    fun parseIsoMillis(iso: String?): Long {
        val parts = iso?.take(10)?.split("-") ?: return currentTimeMillis()
        if (parts.size != 3) return currentTimeMillis()
        val y = parts[0].toIntOrNull() ?: return currentTimeMillis()
        val m = (parts[1].toIntOrNull() ?: 1) - 1
        val d = parts[2].toIntOrNull() ?: 1
        return dateMillis(y, m, d)
    }

    val snackbarHostState = remember { SnackbarHostState() }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getCollectionItems("default_academy", "holidays").onSuccess { items ->
            holidays.clear()
            items.forEach { m ->
                val typeStr = (m["holidayType"] as? String).orEmpty().uppercase()
                val hType = HolidayType.entries.firstOrNull { it.name == typeStr } ?: HolidayType.PUBLIC
                holidays.add(
                    AcademyHolidayItem(
                        id = (m["id"] as? String).orEmpty().ifBlank { randomUuid() },
                        name = (m["name"] as? String).orEmpty(),
                        dateMillis = parseIsoMillis(m["holidayDate"] as? String),
                        type = hType,
                        description = (m["description"] as? String).orEmpty()
                    )
                )
            }
        }.onFailure { snackbarHostState.showSnackbar(it.message ?: "Couldn't load holidays") }
    }

    var showNewSheet by remember { mutableStateOf(false) }
    var editingHoliday by remember { mutableStateOf<AcademyHolidayItem?>(null) }
    val scope = rememberCoroutineScope()

    val yearHolidays = remember(holidays.toList(), selectedYear) {
        holidays.filter {
            yearOfMillis(it.dateMillis) == selectedYear
        }.sortedBy { it.dateMillis }
    }

    val groupedByMonth = remember(yearHolidays) {
        yearHolidays.groupBy { it.dateMillis.toFormattedDate("MMMM yyyy").uppercase() }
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
                // Header + Year Selector
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                Text("Holiday Calendar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text("Closures and off-days for the academy", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedYear-- }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Prev Year", tint = Color.White)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$selectedYear", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
                                Text("${yearHolidays.size} holidays", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            }
                            IconButton(onClick = { selectedYear++ }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next Year", tint = Color.White)
                            }
                        }
                    }
                }

                // Action Row: + Add Holiday | Import Indian
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showNewSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Holiday", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                            .clickable {
                                scope.launch { snackbarHostState.showSnackbar("Importing public holidays isn't available yet. Add them one by one.") }
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import Indian", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }


                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    groupedByMonth.forEach { (monthHeader, itemsInMonth) ->
                        item(key = "hdr_$monthHeader") {
                            Text(
                                text = monthHeader,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlassPalette.DarkMuted,
                                letterSpacing = 0.7.sp,
                                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                            )
                        }
                        items(itemsInMonth, key = { it.id }) { item ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassPalette.IceBlue),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = item.dateMillis.toFormattedDate("dd"),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = GlassPalette.ElectricBlue
                                        )
                                        Text(
                                            text = item.dateMillis.toFormattedDate("MMM").uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GlassPalette.ElectricBlue
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text(item.dateMillis.toFormattedDate("EEE"), fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(item.type.bg)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(item.type.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = item.type.color)
                                        }
                                    }
                                    IconButton(
                                        onClick = { editingHoliday = item },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(GlassPalette.SubtleFill)
                                    ) {
                                        Icon(Icons.Default.Edit, "Edit", tint = GlassPalette.DarkMuted, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                operationsRepository.deleteCollectionItem("default_academy", "holidays", item.id)
                                                    .onSuccess { holidays.removeAll { it.id == item.id } }
                                                    .onFailure { snackbarHostState.showSnackbar(it.message ?: "Holiday not deleted") }
                                            }
                                        },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(GlassPalette.DangerTint)
                                    ) {
                                        Icon(Icons.Default.Delete, "Delete", tint = CrimsonError, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            HolidayFormSheetContent(
                initial = null,
                onDismiss = { showNewSheet = false },
                onSave = { name, dateMillis, type, desc ->
                    val payload = buildMap<String, Any> {
                        put("name", name.trim())
                        put("holidayDate", dateMillis.toFormattedDate("yyyy-MM-dd"))
                        put("holidayType", type.name)
                        if (desc.isNotBlank()) put("description", desc.trim())
                    }
                    scope.launch {
                        operationsRepository.addCollectionItem("default_academy", "holidays", payload).fold(
                            onSuccess = { newId ->
                                holidays.add(
                                    AcademyHolidayItem(
                                        id = newId.ifBlank { randomUuid() },
                                        name = name.trim(),
                                        dateMillis = dateMillis,
                                        type = type,
                                        description = desc.trim()
                                    )
                                )
                                showNewSheet = false
                            },
                            onFailure = { e ->
                                snackbarHostState.showSnackbar(e.message ?: "Failed to save holiday")
                            }
                        )
                    }
                }
            )
        }
    }

    editingHoliday?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { editingHoliday = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite
        ) {
            HolidayFormSheetContent(
                initial = target,
                onDismiss = { editingHoliday = null },
                onSave = { name, dateMillis, type, desc ->
                    val payload = buildMap<String, Any> {
                        put("name", name.trim())
                        put("holidayDate", dateMillis.toFormattedDate("yyyy-MM-dd"))
                        put("holidayType", type.name)
                        if (desc.isNotBlank()) put("description", desc.trim())
                    }
                    scope.launch {
                        operationsRepository.updateCollectionItem("default_academy", "holidays", target.id, payload).fold(
                            onSuccess = {
                                val idx = holidays.indexOfFirst { it.id == target.id }
                                if (idx >= 0) {
                                    holidays[idx] = target.copy(
                                        name = name.trim(),
                                        dateMillis = dateMillis,
                                        type = type,
                                        description = desc.trim()
                                    )
                                }
                                editingHoliday = null
                            },
                            onFailure = { e ->
                                snackbarHostState.showSnackbar(e.message ?: "Failed to update holiday")
                            }
                        )
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HolidayFormSheetContent(
    initial: AcademyHolidayItem?,
    onDismiss: () -> Unit,
    onSave: (name: String, dateMillis: Long, type: HolidayType, description: String) -> Unit
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var dateMillis by remember(initial?.id) { mutableLongStateOf(initial?.dateMillis ?: currentTimeMillis()) }
    var type by remember(initial?.id) { mutableStateOf(initial?.type ?: HolidayType.ACADEMY) }
    var description by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dateMillis = it }
                    showDatePicker = false
                }) {
                    Text("Select", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    val formattedDate = remember(dateMillis) {
        (dateMillis).toFormattedDate("EEE, dd MMMM yyyy")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (initial == null) "New Holiday" else "Edit Holiday",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = GlassPalette.ObsidianBlack
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, "Close", tint = GlassPalette.DarkMuted)
            }
        }

        Text("NAME", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = { Text("e.g. Diwali, Annual Day") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text("DATE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPalette.CoolWhite)
                .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                .clickable { showDatePicker = true }
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(formattedDate, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.DarkMuted)
        }

        Text("TYPE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HolidayType.entries.forEach { t ->
                val selected = type == t
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) t.color else t.bg)
                        .clickable { type = t }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = t.label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (selected) Color.White else t.color
                    )
                }
            }
        }

        Text("DESCRIPTION (OPTIONAL)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            placeholder = { Text("Notes for staff (e.g. half-day, no batches)") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = glassTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPalette.IceBlue)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Coaches won't be marked absent on this day, and fixed-monthly salary deductions will skip it.",
                fontSize = 11.sp,
                color = GlassPalette.ElectricBlue
            )
        }

        Button(
            onClick = { onSave(name, dateMillis, type, description) },
            enabled = name.isNotBlank(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (initial == null) "Add Holiday" else "Save Changes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

private fun dateMillis(year: Int, monthZeroBased: Int, day: Int): Long =
    epochMillisForDate(year, monthZeroBased + 1, day)
