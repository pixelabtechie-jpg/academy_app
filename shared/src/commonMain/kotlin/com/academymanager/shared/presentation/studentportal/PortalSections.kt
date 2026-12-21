package com.academymanager.shared.presentation.studentportal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.common.formatCurrencyInr
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.platform.RazorpayCheckoutRequest
import com.academymanager.shared.platform.rememberPlatformRazorpayLauncher
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.count
import com.academymanager.shared.util.flag
import com.academymanager.shared.util.lastDayOfMonth
import com.academymanager.shared.util.monthStart
import com.academymanager.shared.util.prettyCode
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import com.academymanager.shared.util.toMonthKey
import com.academymanager.shared.util.toMonthLabel
import com.academymanager.shared.util.today
import org.koin.compose.koinInject

internal val PortalEmerald = Color(0xFF059669)
internal val PortalAmber = Color(0xFFD97706)
internal val PortalRed = Color(0xFFDC2626)
internal val PortalPurple = Color(0xFF7C3AED)

/** One portal endpoint's answer. While [data] is null, [message] says why. */
internal class PortalData(val data: Map<String, Any?>?, val message: String?, val retry: () -> Unit)

/** Loads [path] and reloads it whenever the path changes or retry is called. */
@Composable
internal fun rememberPortalData(path: String): PortalData {
    val operationsRepository: OperationsRepository = koinInject()
    var attempt by remember { mutableIntStateOf(0) }
    var data by remember(path) { mutableStateOf<Map<String, Any?>?>(null) }
    var message by remember(path) { mutableStateOf<String?>("Loading…") }
    LaunchedEffect(path, attempt) {
        if (data == null) message = "Loading…"
        operationsRepository.getPath(path)
            .onSuccess {
                data = it
                message = null
            }
            .onFailure { message = it.message ?: "Couldn't load this. Please try again." }
    }
    return PortalData(data, message) { attempt++ }
}

/** Shows [content] once loaded; until then, what's happening and a way to retry. */
@Composable
internal fun PortalContent(source: PortalData, content: @Composable (Map<String, Any?>) -> Unit) {
    val data = source.data
    if (data != null) {
        content(data)
        return
    }
    PortalCard {
        Text(source.message.orEmpty(), fontSize = 13.sp, color = GlassPalette.DarkMuted)
        if (source.message != "Loading…") {
            TextButton(onClick = source.retry) {
                Text("Try again", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun PortalCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    GlassCard(modifier = modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            title?.let {
                Text(it, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
            }
            content()
        }
    }
}

@Composable
internal fun PortalHeader(title: String, subtitle: String, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.82f), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        trailing()
    }
}

@Composable
internal fun PortalRow(label: String, value: String, color: Color = GlassPalette.ObsidianBlack, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = color,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

private fun attendanceColor(status: String): Color = when (status.uppercase()) {
    "PRESENT" -> PortalEmerald
    "ABSENT" -> PortalRed
    "LATE" -> PortalAmber
    else -> GlassPalette.ElectricBlue
}

@Composable
private fun CountTile(value: String, label: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = color)
        Text(label, fontSize = 11.sp, color = GlassPalette.DarkMuted)
    }
}

/** Totals, a month calendar and that month's records. [basePath] is /api/student or /api/parent/students/{id}. */
@Composable
internal fun PortalAttendanceSection(basePath: String) {
    var monthOffset by remember { mutableIntStateOf(0) }
    val month = monthStart(monthOffset)
    val source = rememberPortalData("$basePath/attendance?month=${month.toMonthKey()}")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PortalContent(source) { data ->
            PortalCard(title = "Overall attendance · ${data.amount("attendancePercentage").toInt()}%") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountTile("${data.count("presentDays")}", "Present", PortalEmerald, Modifier.weight(1f))
                    CountTile("${data.count("absentDays")}", "Absent", PortalRed, Modifier.weight(1f))
                    CountTile("${data.count("lateDays")}", "Late", PortalAmber, Modifier.weight(1f))
                    CountTile("${data.count("leaveDays")}", "Leave", GlassPalette.ElectricBlue, Modifier.weight(1f))
                }
            }
        }
        PortalCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { monthOffset-- }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month", tint = GlassPalette.ElectricBlue)
                }
                Text(month.toMonthLabel(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                IconButton(onClick = { monthOffset++ }, enabled = monthOffset < 0) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        "Next month",
                        tint = if (monthOffset < 0) GlassPalette.ElectricBlue else GlassPalette.MutedSlate
                    )
                }
            }

            val records = source.data.rows("monthlyCalendar")
            val statusByDay = records.groupBy { it.text("date").takeLast(2).toIntOrNull() ?: 0 }
            val blanks = List<Int?>(month.dayOfWeek.ordinal) { null }
            val cells = blanks + (1..month.lastDayOfMonth().dayOfMonth).toList()
            val now = today()
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(
                        text = it,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.MutedSlate,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    week.forEach { day ->
                        if (day == null) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            // With several batches in one day, the worst mark is the one worth noticing.
                            val statuses = statusByDay[day].orEmpty().map { it.text("status") }
                            val status = listOf("ABSENT", "LATE", "PRESENT").firstOrNull { it in statuses } ?: statuses.firstOrNull()
                            val isToday = monthOffset == 0 && now.dayOfMonth == day
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(status?.let { attendanceColor(it).copy(alpha = 0.16f) } ?: Color.Transparent)
                                    .border(
                                        width = if (isToday) 1.5.dp else 0.5.dp,
                                        color = if (isToday) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$day",
                                    fontSize = 12.sp,
                                    fontWeight = if (status != null) FontWeight.Bold else FontWeight.Normal,
                                    color = status?.let { attendanceColor(it) } ?: GlassPalette.DarkMuted
                                )
                            }
                        }
                    }
                    repeat(7 - week.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }

            if (source.data != null) {
                HorizontalDivider(color = GlassPalette.Hairline)
                if (records.isEmpty()) {
                    Text("No attendance marked this month.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                }
                records.sortedByDescending { it.text("date") }.forEach { record ->
                    Column {
                        PortalRow(
                            label = "${isoToLocalLabel(record.text("date"), "EEE, dd MMM")} · ${record.text("batchName")}",
                            value = prettyCode(record.text("status")),
                            color = attendanceColor(record.text("status"))
                        )
                        record.text("remarks").takeIf { it.isNotBlank() }?.let {
                            Text(it, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                    }
                }
            }
        }
    }
}

private fun paymentLine(payment: Map<*, *>): String = listOf(
    isoToLocalLabel(payment.text("paymentDate")),
    prettyCode(payment.text("paymentMethod"))
).filter { it.isNotBlank() }.joinToString(" · ")

/** Dues, every fee and every payment. */
@Composable
internal fun PortalFeesSection(basePath: String) {
    val source = rememberPortalData("$basePath/fees")
    var openPayment by remember { mutableStateOf<Map<*, *>?>(null) }
    val operationsRepository: OperationsRepository = koinInject()
    val razorpayLauncher = rememberPlatformRazorpayLauncher()
    val scope = rememberCoroutineScope()
    var isPaying by remember { mutableStateOf(false) }
    var paymentMessage by remember { mutableStateOf<String?>(null) }
    var selectedMonths by remember { mutableStateOf(1) }
    val isParentPortal = basePath.startsWith("/api/parent/students/")
    val studentId = if (isParentPortal) {
        basePath.removePrefix("/api/parent/students/").substringBefore("/")
    } else ""

    PortalContent(source) { data ->
        fun startCheckout(amount: Double, durationMonths: Int? = null) {
            if (isPaying || studentId.isBlank()) return
            isPaying = true
            paymentMessage = null
            scope.launch {
                val itemPayload = buildMap<String, Any> {
                    put("studentId", studentId)
                    put("amount", amount)
                    if (durationMonths != null) put("durationMonths", durationMonths)
                }
                operationsRepository.postPath(
                    "/api/parent/payments/checkout",
                    mapOf("items" to listOf(itemPayload))
                ).onSuccess { checkout ->
                    val orderId = checkout.text("orderId")
                    val testMode = checkout.flag("testMode")
                    val keyId = checkout.text("razorpayKeyId")
                    if (testMode && orderId.isNotBlank()) {
                        operationsRepository.postPath(
                            "/api/parent/payments/$orderId/test-complete",
                            emptyMap()
                        ).onSuccess {
                            paymentMessage = "Payment completed successfully."
                            source.retry()
                        }.onFailure { err ->
                            paymentMessage = err.message ?: "Failed to complete payment."
                        }
                        isPaying = false
                    } else if (keyId.isNotBlank() && orderId.isNotBlank()) {
                        val amountPaise = kotlin.math.round(checkout.amount("amount") * 100.0).toLong()
                            .coerceAtLeast(kotlin.math.round(amount * 100.0).toLong())
                        razorpayLauncher.startCheckout(
                            request = RazorpayCheckoutRequest(
                                keyId = keyId,
                                orderId = orderId,
                                amountInPaise = amountPaise,
                                currency = checkout.text("currency").ifBlank { "INR" },
                                description = checkout.text("description").ifBlank {
                                    if (durationMonths != null) "Advance Fee ($durationMonths months)"
                                    else "Academy Fee Payment"
                                },
                                prefillName = checkout.text("payerName"),
                                prefillEmail = checkout.text("payerEmail")
                            ),
                            onSuccess = { paymentId, verifiedOrderId, signature ->
                                scope.launch {
                                    operationsRepository.postPath(
                                        "/api/parent/payments/verify",
                                        mapOf(
                                            "razorpayOrderId" to verifiedOrderId,
                                            "razorpayPaymentId" to paymentId,
                                            "razorpaySignature" to signature
                                        )
                                    ).onSuccess {
                                        paymentMessage = "Payment completed successfully."
                                        source.retry()
                                    }.onFailure { err ->
                                        paymentMessage = err.message ?: "Payment verification failed."
                                    }
                                    isPaying = false
                                }
                            },
                            onFailure = { code, description, cancelled ->
                                scope.launch {
                                    operationsRepository.postPath(
                                        "/api/v1/payments/orders/$orderId/failure",
                                        mapOf(
                                            "code" to code.toString(),
                                            "description" to description,
                                            "cancelled" to cancelled
                                        )
                                    )
                                    paymentMessage = description
                                    isPaying = false
                                }
                            }
                        )
                    } else {
                        paymentMessage = "Payment gateway is not configured."
                        isPaying = false
                    }
                }.onFailure { err ->
                    paymentMessage = err.message ?: "Unable to start payment."
                    isPaying = false
                }
            }
        }

        val fees = data.rows("allFees")
        val balance = data.amount("remainingFees")
        val monthlyFeeItem = fees.firstOrNull { fee ->
            val type = fee.text("feeType").uppercase()
            val title = fee.text("title").lowercase()
            type == "MONTHLY" || type == "TUITION" ||
                (type !in setOf("UNIFORM", "TOURNAMENT", "REGISTRATION", "ONE_TIME") &&
                    (title.contains("monthly") || title.contains("tuition")))
        }
        val monthlyBase = data.amount("monthlyFee").takeIf { it > 0.0 }
            ?: monthlyFeeItem?.amount("amount")?.takeIf { it > 0.0 }
            ?: 0.0
        val discountMap = (data["durationDiscounts"] as? Map<*, *>)?.let { m ->
            mapOf(
                3 to ((m["3"] ?: m[3]) as? Number)?.toInt()?.coerceIn(0, 90),
                6 to ((m["6"] ?: m[6]) as? Number)?.toInt()?.coerceIn(0, 90),
                12 to ((m["12"] ?: m[12]) as? Number)?.toInt()?.coerceIn(0, 90)
            ).mapValues { it.value ?: 0 }
        } ?: com.academymanager.shared.presentation.settings.DurationDiscountStore.parseJson(
            data.text("durationDiscountsJson")
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PortalCard(title = "Fees") {
                if (fees.isEmpty()) {
                    Text("No fees charged yet.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                }
                fees.forEach { fee ->
                    val remaining = fee.amount("remainingAmount")
                    val state = when {
                        remaining <= 0.0 -> "Paid"
                        fee.flag("overdue") -> "Overdue · ${formatCurrencyInr(remaining)} left"
                        else -> "Due ${isoToLocalLabel(fee.text("dueDate"))} · ${formatCurrencyInr(remaining)} left"
                    }
                    Column {
                        PortalRow(fee.text("title"), formatCurrencyInr(fee.amount("amount")))
                        Text(
                            text = state,
                            fontSize = 11.sp,
                            color = if (remaining <= 0.0) PortalEmerald else if (fee.flag("overdue")) PortalRed else PortalAmber
                        )
                    }
                }
                HorizontalDivider(color = GlassPalette.Hairline)
                PortalRow("Total charged", formatCurrencyInr(data.amount("totalCourseFees")), bold = true)
                PortalRow("Paid", formatCurrencyInr(data.amount("totalAmountPaid")), PortalEmerald)
                PortalRow("Balance due", formatCurrencyInr(balance), if (balance > 0) PortalRed else PortalEmerald, bold = true)

                if (isParentPortal && balance > 0.0 && studentId.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { startCheckout(balance, null) },
                        enabled = !isPaying,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isPaying) "Processing..." else "Pay Balance Due (${formatCurrencyInr(balance)})",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                paymentMessage?.let { msg ->
                    Text(
                        text = msg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (msg.contains("completed", ignoreCase = true)) PortalEmerald else PortalRed
                    )
                }
            }

            if (isParentPortal && studentId.isNotBlank() && monthlyBase > 0.0) {
                val grossAmount = monthlyBase * selectedMonths
                val discountPct = if (selectedMonths == 1) 0 else (discountMap[selectedMonths] ?: 0)
                val discountValue = grossAmount * discountPct / 100.0
                val payableAmount = (grossAmount - discountValue).coerceAtLeast(1.0)

                PortalCard(title = "Advance Monthly Plan") {
                    Text(
                        text = "Applies only to monthly fee (${formatCurrencyInr(monthlyBase)}/mo) and does not change your balance due.",
                        fontSize = 11.sp,
                        color = GlassPalette.DarkMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 3, 6, 12).forEach { months ->
                            val selected = selectedMonths == months
                            val pct = if (months == 1) 0 else (discountMap[months] ?: 0)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                    .border(
                                        1.dp,
                                        if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedMonths = months }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${months}M",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else GlassPalette.ObsidianBlack
                                )
                                Text(
                                    text = if (pct > 0) "$pct% off" else "No disc.",
                                    fontSize = 10.sp,
                                    color = if (selected) Color.White.copy(alpha = 0.85f) else if (pct > 0) PortalEmerald else GlassPalette.MutedSlate
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = GlassPalette.Hairline)
                    PortalRow("Monthly fee ($selectedMonths mo)", formatCurrencyInr(grossAmount))
                    if (discountPct > 0) {
                        PortalRow("Discount ($discountPct%)", "-${formatCurrencyInr(discountValue)}", PortalEmerald)
                    }
                    PortalRow("Plan Payable", formatCurrencyInr(payableAmount), GlassPalette.ElectricBlue, bold = true)

                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { startCheckout(payableAmount, selectedMonths) },
                        enabled = !isPaying,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PortalEmerald,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isPaying) "Processing..." else "Pay ${formatCurrencyInr(payableAmount)} ($selectedMonths mo)",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            PortalCard(title = "Payments") {
                val payments = data.rows("paymentHistory")
                if (payments.isEmpty()) {
                    Text("No payments recorded yet.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                }
                payments.forEach { payment ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openPayment = payment }
                            .padding(vertical = 2.dp)
                    ) {
                        PortalRow(payment.text("feeTitle"), formatCurrencyInr(payment.amount("amountPaid")))
                        Text(paymentLine(payment), fontSize = 11.sp, color = GlassPalette.DarkMuted)
                    }
                }
            }
        }
    }

    openPayment?.let { payment ->
        AlertDialog(
            onDismissRequest = { openPayment = null },
            containerColor = GlassPalette.PureWhite,
            title = {
                Text(formatCurrencyInr(payment.amount("amountPaid")), fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PortalRow("Fee", payment.text("feeTitle"))
                    PortalRow("Date", isoToLocalLabel(payment.text("paymentDate")))
                    PortalRow("Mode", prettyCode(payment.text("paymentMethod")))
                    payment.text("receiptNumber").takeIf { it.isNotBlank() }?.let { PortalRow("Receipt no.", it) }
                    payment.text("referenceNo").takeIf { it.isNotBlank() }?.let { PortalRow("Reference", it) }
                }
            },
            confirmButton = {
                TextButton(onClick = { openPayment = null }) { Text("Close", color = GlassPalette.ElectricBlue) }
            }
        )
    }
}

@Composable
private fun PercentBar(percent: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(GlassPalette.Hairline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth((percent / 100).toFloat().coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(GlassPalette.ElectricBlue)
        )
    }
}

/** Results by subject, individual assessments and achievements. */
@Composable
internal fun PortalPerformanceSection(basePath: String) {
    PortalContent(rememberPortalData("$basePath/performance")) { data ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val completed = data.count("completedTestsCount")
            PortalCard(title = "Overall") {
                if (completed == 0) {
                    Text("No assessments yet. Results appear here once a coach records them.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
                } else {
                    PortalRow("Average score", "${data.amount("overallPercentage").toInt()}%", GlassPalette.ElectricBlue, bold = true)
                    PercentBar(data.amount("overallPercentage"))
                }
                PortalRow("Completed", "$completed")
                PortalRow("Pending", "${data.count("pendingTestsCount")}")
            }
            data.rows("subjectPerformance").takeIf { it.isNotEmpty() }?.let { subjects ->
                PortalCard(title = "By subject") {
                    subjects.forEach { subject ->
                        val percent = subject.amount("averagePercentage")
                        PortalRow(subject.text("subjectName"), "${percent.toInt()}%")
                        PercentBar(percent)
                    }
                }
            }
            data.rows("examResults").takeIf { it.isNotEmpty() }?.let { results ->
                PortalCard(title = "Assessments") {
                    results.forEach { result ->
                        Column {
                            PortalRow(
                                result.text("title"),
                                listOf("${result.amount("percentage").toInt()}%", result.text("grade")).filter { it.isNotBlank() }.joinToString(" · ")
                            )
                            Text(isoToLocalLabel(result.text("examDate")), fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                    }
                }
            }
            data.rows("achievements").takeIf { it.isNotEmpty() }?.let { achievements ->
                PortalCard(title = "Achievements") {
                    achievements.forEach { item ->
                        Column {
                            PortalRow(item.text("title"), isoToLocalLabel(item.text("earnedDate")))
                            Text(item.text("description"), fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                    }
                }
            }
        }
    }
}

/** The most recent academy messages sent to this account. */
@Composable
internal fun PortalUpdatesCard(updates: List<Map<*, *>>, onViewAll: () -> Unit, modifier: Modifier = Modifier) {
    PortalCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Notifications, null, tint = PortalPurple, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Latest Academy Updates", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
        }
        if (updates.isEmpty()) {
            Text("No updates yet.", fontSize = 13.sp, color = GlassPalette.DarkMuted)
        }
        updates.take(3).forEach { update ->
            Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onViewAll)) {
                Text(update.text("title"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                Text(isoToLocalLabel(update.text("createdAt")), fontSize = 11.sp, color = GlassPalette.DarkMuted)
            }
        }
        Text(
            text = "View All Updates →",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = GlassPalette.ElectricBlue,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onViewAll)
        )
    }
}
