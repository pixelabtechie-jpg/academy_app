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

private val EmeraldSuccess = Color(0xFF10B981)
private val CrimsonError = Color(0xFFDC2626)

@Composable
fun BillingScreen(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val operationsRepository: OperationsRepository = koinInject()

    val pastBills = remember { androidx.compose.runtime.mutableStateListOf<Triple<String, String, String>>() }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getCollectionItems("default_academy", "billing_invoices").onSuccess { items ->
            pastBills.clear()
            items.forEach { m ->
                val month = (m["billingMonth"] as? String).orEmpty().ifBlank { "Invoice" }
                val count = (m["studentCount"] as? Number)?.toInt() ?: 0
                val total = (m["totalAmount"] as? Number)?.toInt() ?: 0
                val status = (m["status"] as? String).orEmpty().ifBlank { "PENDING" }
                pastBills.add(Triple(month, "$count students · ₹$total", status))
            }
        }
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
                            Text("₹289/mo · Up to 20 students", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.White)
                            Text("Currently using 21 / 20. Bill scales automatically if you grow.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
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
                                        Text("December 2026", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text("Ongoing · Bill generates on 1st January", fontSize = 11.sp, color = GlassPalette.DarkMuted)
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
                                BillingMiniStat("21", "Students", EmeraldSuccess, GlassPalette.SuccessTint, Modifier.weight(1f))
                                BillingMiniStat("₹449", "Base/mo", GlassPalette.PurpleAccent, GlassPalette.PurpleTint, Modifier.weight(1f))
                                BillingMiniStat("1", "Add-ons", GlassPalette.ElectricBlue, GlassPalette.IceBlue, Modifier.weight(1f))
                            }

                            Column {
                                LinearProgressIndicator(
                                    progress = { 3f / 31f },
                                    color = GlassPalette.ElectricBlue,
                                    trackColor = GlassPalette.Hairline,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Text(
                                    text = "Day 3 of 31",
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
                                BillingLineRow("Base Plan (31 days)", "₹449")
                                BillingLineRow("Users: 1 owner · ₹100 + 3 coaches · ₹50", "₹0")
                                BillingLineRow("WhatsApp Pro (31 days)", "₹399")
                                HorizontalDivider(color = GlassPalette.Hairline)
                                BillingLineRow("Subtotal", "₹848")
                                BillingLineRow("GST @ 18%", "₹153")
                                HorizontalDivider(color = GlassPalette.Hairline)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Estimated total", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                                    Text("₹1001", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ElectricBlue)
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
                                    text = "Bill generates on 1st of next month (prorated by days active)",
                                    fontSize = 11.sp,
                                    color = GlassPalette.ElectricBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // LATEST BILL
                    Text("LATEST BILL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.6.sp)
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlassPalette.SuccessTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("November 2026", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp)
                                    Text("20 students · Base ₹289 + Add-ons ₹399", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("₹812", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack, fontSize = 16.sp)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(GlassPalette.SuccessTint)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("PAID", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GlassPalette.SuccessTint)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Paid on 02 Dec 2026", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = EmeraldSuccess)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        scope.launch { snackbarHostState.showSnackbar("Invoice PDF ready to share") }
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Share, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share Invoice", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }

                    // ALL BILLS
                    Text("ALL BILLS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted, letterSpacing = 0.6.sp)
                    pastBills.forEach { (month, subtitle, status) ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch { snackbarHostState.showSnackbar("$month invoice ($status)") }
                                },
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
                                        .background(GlassPalette.SuccessTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(month, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                    Text(subtitle, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GlassPalette.SuccessTint)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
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
    var selectedYear by remember { mutableIntStateOf(2026) }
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

    fun loadHolidays() {
        kotlinx.coroutines.MainScope().launch {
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
            }
        }
    }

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
        }
    }

    var showNewSheet by remember { mutableStateOf(false) }
    var editingHoliday by remember { mutableStateOf<AcademyHolidayItem?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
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
                                scope.launch { snackbarHostState.showSnackbar("Indian public holidays synced for $selectedYear") }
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
                                            holidays.removeAll { it.id == item.id }
                                            scope.launch {
                                                operationsRepository.deleteCollectionItem("default_academy", "holidays", item.id)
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
