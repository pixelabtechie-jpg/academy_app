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
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.academymanager.shared.util.amount
import com.academymanager.shared.util.count
import com.academymanager.shared.util.prettyCode
import com.academymanager.shared.util.text

private val CrimsonError = Color(0xFFDC2626)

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
    val snackbarHostState = remember { SnackbarHostState() }
    val enabledIds = remember { mutableStateMapOf<String, Boolean>() }
    val operationsRepository: OperationsRepository = koinInject()
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    suspend fun loadSummary() {
        operationsRepository.getPath("/api/v1/billing/summary").onSuccess { summary = it }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        loadSummary()
        operationsRepository.getPath("/api/v1/billing/addons").onFailure {
            snackbarHostState.showSnackbar(it.message ?: "Couldn't load add-ons")
        }.onSuccess { res ->
            val items = res["items"] as? List<*> ?: return@onSuccess
            if (items.isNotEmpty()) {
                addOns.clear()
                enabledIds.clear()
                items.filterIsInstance<Map<*, *>>().forEach { m ->
                    val key = (m["addonKey"] as? String ?: m["key"] as? String ?: m["id"] as? String).orEmpty()
                    if (key.isNotBlank()) {
                        val price = (m["monthlyPrice"] as? Number)?.toInt() ?: (m["price"] as? Number)?.toInt() ?: 0
                        addOns.add(
                            SubscriptionAddOn(
                                id = key,
                                name = m.text("addonName").ifBlank { prettyCode(key) },
                                description = (m["description"] as? String).orEmpty(),
                                pricePerMonth = price,
                                proratedPrice = price
                            )
                        )
                        enabledIds[key] = m["enabled"] as? Boolean ?: m["active"] as? Boolean ?: false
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
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Active Students", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    Text(summary?.count("activeStudents")?.toString() ?: "—", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GlassPalette.ObsidianBlack)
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
                                text = "Billed on 1st of next month (prorated for partial usage)",
                                fontSize = 11.sp,
                                color = GlassPalette.DarkMuted
                            )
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
                                        .background(if (isEnabled) GlassPalette.DangerTint else GlassPalette.ElectricBlue)
                                        .border(
                                            1.dp,
                                            if (isEnabled) CrimsonError.copy(alpha = 0.25f) else GlassPalette.ElectricBlue,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            val next = !isEnabled
                                            enabledIds[addon.id] = next
                                            scope.launch {
                                                operationsRepository.postPath("/api/v1/billing/addons/${addon.id}/toggle")
                                                    .onSuccess { loadSummary() }
                                                    .onFailure {
                                                        enabledIds[addon.id] = isEnabled
                                                        snackbarHostState.showSnackbar(it.message ?: "Add-on not changed")
                                                    }
                                            }
                                        }
                                        .padding(vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isEnabled) "✕  Cancel Add-on" else "+  Enable · ₹${addon.pricePerMonth}/month",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isEnabled) CrimsonError else Color.White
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
