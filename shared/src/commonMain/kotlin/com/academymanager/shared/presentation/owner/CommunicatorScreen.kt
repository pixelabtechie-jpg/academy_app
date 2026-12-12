package com.academymanager.shared.presentation.owner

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlinx.coroutines.launch

private val EmeraldSuccess = Color(0xFF10B981)

private data class CommunicatorHistoryItem(
    val id: String,
    val name: String,
    val phone: String,
    val amount: String,
    val date: String
)

@Composable
fun CommunicatorScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Templates, 1 = History
    var usedMessages by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val operationsRepository: OperationsRepository = koinInject()

    val history = remember { mutableStateListOf<CommunicatorHistoryItem>() }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getPath("/api/v1/outreach/summary").onSuccess { s ->
            (s["usedThisMonth"] as? Number)?.toInt()?.let { usedMessages = it }
        }
        operationsRepository.getCollectionItems("default_academy", "outreach_messages").onSuccess { items ->
            history.clear()
            items.forEach { m ->
                history.add(
                    CommunicatorHistoryItem(
                        id = (m["id"] as? String).orEmpty().ifBlank { "${history.size}" },
                        name = (m["recipientName"] as? String).orEmpty(),
                        phone = (m["recipientPhone"] as? String).orEmpty(),
                        amount = (m["status"] as? String).orEmpty().ifBlank { "SENT" },
                        date = (m["createdAt"] as? String)?.take(10).orEmpty()
                    )
                )
            }
        }
    }

    val templates = remember {
        listOf(
            Triple("Fee Reminder", "Send fee reminder to students with pending dues", true),
            Triple("Fee Acknowledgement", "Auto-send when fee payment is received", true),
            Triple("Declare Holiday", "Notify students + parents about a holiday closure", false),
            Triple("Class Cancellation", "Notify students + parents about a cancelled class", false),
            Triple("Parent-Coach Meeting", "Invite parents to a parent-coach meeting", false),
            Triple("Staff Meeting", "Invite coaches to a staff meeting or briefing", false)
        )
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
                        Text("Communicator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }

                // Segmented Switcher: Templates | History
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    listOf("Templates", "History").forEachIndexed { idx, label ->
                        val selected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) GlassPalette.IceBlue else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(GlassPalette.SuccessTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Phone, null, tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("WhatsApp Connected", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                        Text("Auto-reminders enabled · 3 days before due", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                }
                            }
                        }

                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("WHATSAPP USAGE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                        Text("$usedMessages / 500 included", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                    }
                                    LinearProgressIndicator(
                                        progress = { (usedMessages / 500f).coerceIn(0f, 1f) },
                                        color = EmeraldSuccess,
                                        trackColor = GlassPalette.Hairline,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                        }

                        items(templates) { (title, sub, isAuto) ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassPalette.IceBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Notifications, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(title, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                            if (isAuto) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(GlassPalette.SuccessTint)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("AUTO", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                                }
                                            }
                                        }
                                        Text(sub, fontSize = 11.sp, color = GlassPalette.DarkMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = {
                                            usedMessages++
                                            scope.launch { snackbarHostState.showSnackbar("$title sent via WhatsApp") }
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GlassPalette.IceBlue)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(history, key = { it.id }) { item ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(GlassPalette.SuccessTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 14.sp)
                                        Text(item.phone, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(item.amount, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack, fontSize = 13.sp)
                                        Text(item.date, fontSize = 10.sp, color = GlassPalette.DarkMuted)
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(GlassPalette.SuccessTint)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("SENT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
