package com.academymanager.shared.presentation.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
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
import com.academymanager.shared.platform.RazorpayCheckoutRequest
import com.academymanager.shared.platform.rememberPlatformRazorpayLauncher
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.count
import com.academymanager.shared.util.flag
import com.academymanager.shared.util.prettyCode
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text

private val CrimsonError = Color(0xFFDC2626)

data class SubscriptionTierOption(
    val rangeLabel: String,
    val planName: String,
    val planCode: String,
    val maxStudents: Int,
    val priceMonthly: Int,
    val durationDays: Int
)

object SubscriptionPlanStore {
    val defaultTiers: List<SubscriptionTierOption> = listOf(
        SubscriptionTierOption("Up to 300", "Trial Plan · Free (30d)", "TRIAL", 300, 0, 30),
        SubscriptionTierOption("301–2,500", "Growth Plan · ₹79/mo", "GROWTH", 2500, 79, 365),
        SubscriptionTierOption("2,501–10,000", "Enterprise Plan · ₹199/mo", "ENTERPRISE", 10000, 199, 365)
    )

    private val _tiers = kotlinx.coroutines.flow.MutableStateFlow(defaultTiers)
    val tiers: kotlinx.coroutines.flow.StateFlow<List<SubscriptionTierOption>> = _tiers

    fun updateFromBackend(plans: List<Map<*, *>>) {
        val sorted = plans.mapNotNull { plan ->
            val maxStudents = plan.count("maxStudents")
            if (maxStudents <= 0) return@mapNotNull null
            val name = plan.text("name").ifBlank { plan.text("code") }
            val code = plan.text("code")
            val price = (plan.amount("priceMonthly").takeIf { it > 0.0 }
                ?: plan.amount("price").takeIf { it > 0.0 }
                ?: plan.amount("monthlyPrice")).toInt()
            val days = plan.count("durationDays")
            Triple(Triple(maxStudents, name, code), price, days)
        }.sortedBy { it.first.first }
        if (sorted.isEmpty()) return

        var prev = 0
        _tiers.value = sorted.map { (meta, price, days) ->
            val (maxS, name, code) = meta
            val range = if (prev == 0) "Up to $maxS" else "${prev + 1}–$maxS"
            prev = maxS
            val badge = if (price <= 0) {
                if (days > 0) "$name · Free (${days}d)" else "$name · Free"
            } else {
                "$name · ₹$price/mo"
            }
            SubscriptionTierOption(range, badge, code, maxS, price, days)
        }
    }
}

private data class SubscriptionAddOn(
    val id: String,
    val name: String,
    val description: String,
    val pricePerMonth: Int,
    val proratedPrice: Int,
    val note: String? = null
)

@Composable
fun SubscriptionScreen(onBack: () -> Unit) {
    val addOns = remember { androidx.compose.runtime.mutableStateListOf<SubscriptionAddOn>() }
    var summary by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var currentSub by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var plans by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var billingCycle by remember { mutableStateOf("MONTHLY") }
    var processingCheckoutId by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val enabledIds = remember { mutableStateMapOf<String, Boolean>() }
    val operationsRepository: OperationsRepository = koinInject()
    val razorpayLauncher = rememberPlatformRazorpayLauncher()
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    suspend fun loadSummary() {
        operationsRepository.getPath("/api/v1/billing/summary").onSuccess { summary = it }
        operationsRepository.getPath("/api/v1/subscriptions/current").onSuccess { sub ->
            currentSub = sub
            enabledIds.clear()
            sub.rows("activeAddons").forEach { active ->
                val addonId = active.text("addonId")
                val status = active.text("status")
                if (addonId.isNotBlank() && (status.isBlank() || status.equals("ACTIVE", ignoreCase = true))) {
                    enabledIds[addonId] = true
                }
            }
        }
    }

    fun startSubscriptionCheckout(
        targetId: String,
        payload: Map<String, Any>,
        fallbackAmountInr: Int,
        fallbackDescription: String,
        successMessage: String
    ) {
        processingCheckoutId = targetId
        scope.launch {
            operationsRepository.postPath("/api/v1/subscriptions/checkout", payload)
                .onSuccess { order ->
                    val orderId = order.text("orderId")
                    val keyId = order.text("razorpayKeyId")
                    if (order.flag("testMode") && orderId.isNotBlank()) {
                        operationsRepository.postPath(
                            "/api/v1/subscriptions/checkout/$orderId/test-complete",
                            emptyMap()
                        ).onSuccess {
                            loadSummary()
                            snackbarHostState.showSnackbar(successMessage)
                        }.onFailure { err ->
                            snackbarHostState.showSnackbar(err.message ?: "Payment verification failed")
                        }
                        processingCheckoutId = null
                    } else if (keyId.isNotBlank() && orderId.isNotBlank()) {
                        val amountPaise = kotlin.math.round(order.amount("amount") * 100.0).toLong()
                            .coerceAtLeast(fallbackAmountInr * 100L)
                        razorpayLauncher.startCheckout(
                            request = RazorpayCheckoutRequest(
                                keyId = keyId,
                                orderId = orderId,
                                amountInPaise = amountPaise,
                                currency = order.text("currency").ifBlank { "INR" },
                                description = order.text("itemName").ifBlank { fallbackDescription }
                            ),
                            onSuccess = { paymentId, verifiedOrderId, signature ->
                                scope.launch {
                                    operationsRepository.postPath(
                                        "/api/v1/subscriptions/verify-payment",
                                        mapOf(
                                            "razorpayOrderId" to verifiedOrderId,
                                            "razorpayPaymentId" to paymentId,
                                            "razorpaySignature" to signature
                                        )
                                    ).onSuccess {
                                        loadSummary()
                                        snackbarHostState.showSnackbar(successMessage)
                                    }.onFailure { err ->
                                        snackbarHostState.showSnackbar(err.message ?: "Payment verification failed")
                                    }
                                    processingCheckoutId = null
                                }
                            },
                            onFailure = { code, description, cancelled ->
                                scope.launch {
                                    operationsRepository.postPath(
                                        "/api/v1/subscriptions/payment-failed",
                                        mapOf(
                                            "razorpayOrderId" to orderId,
                                            "code" to code.toString(),
                                            "description" to description,
                                            "cancelled" to cancelled
                                        )
                                    )
                                    snackbarHostState.showSnackbar(description)
                                    processingCheckoutId = null
                                }
                            }
                        )
                    } else {
                        snackbarHostState.showSnackbar("Payment gateway is not configured")
                        processingCheckoutId = null
                    }
                }
                .onFailure { err ->
                    snackbarHostState.showSnackbar(err.message ?: "Unable to start checkout")
                    processingCheckoutId = null
                }
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        loadSummary()
        operationsRepository.getPath("/api/v1/subscriptions/plans").onSuccess { res ->
            plans = res.rows("items").ifEmpty { res.rows("data") }.ifEmpty { res.rows("content") }
            if (plans.isNotEmpty()) SubscriptionPlanStore.updateFromBackend(plans)
        }
        operationsRepository.getPath("/api/v1/subscriptions/addons").onFailure {
            snackbarHostState.showSnackbar(it.message ?: "Couldn't load add-ons")
        }.onSuccess { res ->
            val items = res.rows("items")
            if (items.isNotEmpty()) {
                addOns.clear()
                items.forEach { m ->
                    val id = m.text("id").ifBlank { m.text("code") }
                    if (id.isNotBlank()) {
                        val price = (m.amount("price").takeIf { it > 0.0 } ?: m.amount("monthlyPrice")).toInt()
                        val durationDays = m.count("durationDays")
                        addOns.add(
                            SubscriptionAddOn(
                                id = id,
                                name = m.text("name").ifBlank { m.text("addonName").ifBlank { prettyCode(m.text("code")) } },
                                description = m.text("description"),
                                pricePerMonth = price,
                                proratedPrice = price,
                                note = if (durationDays > 0) "Valid for $durationDays days" else null
                            )
                        )
                    }
                }
            }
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(
                            Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue))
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
                        Text("Subscription", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GlassPalette.IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Star, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("CURRENT PLAN", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack, letterSpacing = 0.6.sp)
                                Spacer(modifier = Modifier.weight(1f))
                                val planTitle = currentSub?.text("planName")?.takeIf { it.isNotBlank() }
                                    ?: summary?.text("planName")?.takeIf { it.isNotBlank() }
                                if (!planTitle.isNullOrBlank()) {
                                    Text(
                                        text = planTitle,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ElectricBlue
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Active Students", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    val activeCount = summary?.count("activeStudents")?.toString() ?: "—"
                                    val maxStudents = summary?.count("maxStudents")?.takeIf { it > 0 }
                                    Text(
                                        text = if (maxStudents != null) "$activeCount / $maxStudents" else activeCount,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                }
                                Column {
                                    Text("Base Price", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    Text(summary?.let { "₹${it.amount("baseMonthlyPrice").toInt()}/mo" } ?: "—", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GlassPalette.ObsidianBlack)
                                }
                                Column {
                                    Text("Active Add-ons", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    Text(summary?.count("activeAddonsCount")?.toString() ?: "—", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GlassPalette.ObsidianBlack)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Estimated this month", fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                Text(summary?.let { "₹${it.amount("estimatedTotal").toInt()}" } ?: "—", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GlassPalette.ElectricBlue)
                            }

                            Text(
                                text = currentSub?.let { sub ->
                                    val days = sub.count("daysRemaining")
                                    val status = sub.text("status").ifBlank { "ACTIVE" }
                                    "Status: ${prettyCode(status)} · $days days remaining"
                                } ?: "Billed on 1st of next month (prorated for partial usage)",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }

                    if (plans.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Available Plans", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(50))
                                    .padding(2.dp)
                            ) {
                                listOf("MONTHLY" to "Monthly", "YEARLY" to "Yearly").forEach { (code, label) ->
                                    val selected = billingCycle == code
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) GlassPalette.ElectricBlue else Color.Transparent)
                                            .clickable { billingCycle = code }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlassPalette.DarkMuted
                                        )
                                    }
                                }
                            }
                        }
                        plans.sortedBy { it.count("maxStudents") }.forEach { plan ->
                            val planId = plan.text("id")
                            val planCode = plan.text("code")
                            val planName = plan.text("name").ifBlank { planCode }
                            val description = plan.text("description")
                            val durationDays = plan.count("durationDays")
                            val monthlyPrice = (plan.amount("priceMonthly").takeIf { it > 0.0 }
                                ?: plan.amount("price").takeIf { it > 0.0 }
                                ?: plan.amount("monthlyPrice")).toInt()
                            val yearlyPrice = plan.amount("priceYearly").toInt()
                            val selectedPrice = if (billingCycle == "YEARLY" && yearlyPrice > 0) yearlyPrice else monthlyPrice
                            val maxStudents = plan.count("maxStudents")
                            val maxUsers = plan.count("maxUsers")
                            val maxBranches = plan.count("maxBranches")
                            val features = plan.rows("features")
                            val limitsSummary = buildList {
                                if (maxStudents > 0) add("$maxStudents students")
                                if (maxUsers > 0) add("$maxUsers users")
                                if (maxBranches > 0) add("$maxBranches locations")
                            }.joinToString(" · ")
                            val priceSummary = when {
                                monthlyPrice <= 0 && yearlyPrice <= 0 -> if (durationDays > 0) "Free · $durationDays days" else "Free"
                                billingCycle == "YEARLY" && yearlyPrice > 0 -> "₹$yearlyPrice/yr (₹$monthlyPrice/mo)"
                                yearlyPrice > 0 -> "₹$monthlyPrice/mo · ₹$yearlyPrice/yr"
                                else -> "₹$monthlyPrice/mo"
                            }
                            val isCurrent = (currentSub?.text("planId") == planId && planId.isNotBlank()) ||
                                (currentSub?.text("planCode").equals(planCode, ignoreCase = true) && planCode.isNotBlank())
                            val isFreePlan = selectedPrice <= 0
                            val isBusy = processingCheckoutId == planId
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(planName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text(priceSummary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ElectricBlue)
                                        if (description.isNotBlank()) {
                                            Text(description, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                        }
                                        if (limitsSummary.isNotBlank()) {
                                            Text("Max: $limitsSummary", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = GlassPalette.ObsidianBlack)
                                        }
                                        if (features.isNotEmpty()) {
                                            val featureLine = features.take(4).joinToString(" · ") { pf ->
                                                val key = prettyCode(pf.text("featureKey"))
                                                val limit = pf.count("limitValue")
                                                if (limit > 0) "$key: $limit" else key
                                            }
                                            Text(featureLine, fontSize = 10.sp, color = GlassPalette.DarkMuted)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isCurrent || isFreePlan) GlassPalette.IceBlue else GlassPalette.ElectricBlue)
                                            .clickable(enabled = processingCheckoutId == null && planId.isNotBlank() && !isFreePlan) {
                                                startSubscriptionCheckout(
                                                    targetId = planId,
                                                    payload = mapOf(
                                                        "itemType" to "PLAN",
                                                        "planId" to planId,
                                                        "billingCycle" to billingCycle
                                                    ),
                                                    fallbackAmountInr = selectedPrice,
                                                    fallbackDescription = "$planName (${if (billingCycle == "YEARLY") "Yearly" else "Monthly"})",
                                                    successMessage = "Plan updated to $planName"
                                                )
                                            }
                                            .padding(horizontal = 14.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = when {
                                                isBusy -> "Processing..."
                                                isCurrent && isFreePlan -> "Current"
                                                isFreePlan -> "Trial"
                                                isCurrent -> "Renew"
                                                else -> "Upgrade"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (isCurrent || isFreePlan) GlassPalette.ElectricBlue else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(GlassPalette.WarningTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Star, null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Premium Add-ons", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                            Text("Enable extras to unlock premium features. Cancel anytime — stays active until end of cycle.", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                        }
                    }

                    addOns.forEach { addon ->
                        val isEnabled = enabledIds[addon.id] == true
                        val isAddonBusy = processingCheckoutId == addon.id
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(addon.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                        Text(addon.description, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("₹${addon.pricePerMonth}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
                                        Text("/month", fontSize = 10.sp, color = GlassPalette.DarkMuted)
                                    }
                                }

                                addon.note?.let {
                                    Text(it, fontSize = 11.sp, color = GlassPalette.ElectricBlue, fontWeight = FontWeight.SemiBold)
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isEnabled) GlassPalette.IceBlue else GlassPalette.ElectricBlue)
                                        .border(
                                            1.dp,
                                            GlassPalette.ElectricBlue.copy(alpha = if (isEnabled) 0.35f else 1f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable(enabled = processingCheckoutId == null) {
                                            startSubscriptionCheckout(
                                                targetId = addon.id,
                                                payload = mapOf(
                                                    "itemType" to "ADDON",
                                                    "addonId" to addon.id,
                                                    "quantity" to 1,
                                                    "billingCycle" to "MONTHLY"
                                                ),
                                                fallbackAmountInr = addon.pricePerMonth,
                                                fallbackDescription = addon.name,
                                                successMessage = "Add-on ${addon.name} enabled"
                                            )
                                        }
                                        .padding(vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when {
                                            isAddonBusy -> "Processing..."
                                            isEnabled -> "✓  Active · Buy Again · ₹${addon.pricePerMonth}"
                                            else -> "+  Enable · ₹${addon.pricePerMonth}/month"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isEnabled) GlassPalette.ElectricBlue else Color.White
                                    )
                                }
                            }
                        }
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, alpha = 0.85f) {
                        Text(
                            text = "No payment required upfront. You'll be invoiced on the 1st of next month for this month's usage.",
                            fontSize = 11.sp,
                            color = GlassPalette.DarkMuted,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
