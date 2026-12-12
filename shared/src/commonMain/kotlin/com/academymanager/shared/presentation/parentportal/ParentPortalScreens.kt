package com.academymanager.shared.presentation.parentportal

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.platform.rememberPlatformNavigator
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val ParentEmerald = Color(0xFF059669)
private val ParentAmber = Color(0xFFD97706)
private val ParentRed = Color(0xFFDC2626)

@Composable
fun ParentPortalScreen(
    onNavigateToChildDetails: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToUpdates: () -> Unit,
    onNavigateToHolidays: () -> Unit,
    onLogout: () -> Unit
) {
    val platformNavigator = rememberPlatformNavigator()
    val operationsRepository: OperationsRepository = koinInject()
    val updates = remember {
        androidx.compose.runtime.mutableStateListOf(
            Triple("U11 Tournament", "25/09/2026", "🏆"),
            Triple("Under 11", "23/09/2026", "⚽"),
            Triple("Women's b division", "26/11/2026", "📣")
        )
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getPath("/api/parent/notifications").onSuccess { res ->
            val items = res["items"] as? List<*>
            if (!items.isNullOrEmpty()) {
                updates.clear()
                items.filterIsInstance<Map<*, *>>().forEach { n ->
                    updates.add(
                        Triple(
                            (n["title"] as? String).orEmpty(),
                            (n["createdAt"] as? String)?.take(10).orEmpty(),
                            "📣"
                        )
                    )
                }
            }
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Hero Header
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF0F2952),
                                        GlassPalette.DeepBlue,
                                        GlassPalette.ElectricBlue
                                    )
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Good Morning",
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.80f)
                                    )
                                    Text(
                                        text = "Sumithra",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Blues Football Academy",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .clickable(onClick = onNavigateToChangePassword),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Lock, "Change Password", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .clickable(onClick = onLogout),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ParentHeroStat(Icons.Default.Person, "1", "Child", Modifier.weight(1f))
                                Box(modifier = Modifier.width(1.dp).height(34.dp).background(Color.White.copy(alpha = 0.22f)))
                                ParentHeroStat(Icons.Default.Favorite, "1", "Sports", Modifier.weight(1f))
                                Box(modifier = Modifier.width(1.dp).height(34.dp).background(Color.White.copy(alpha = 0.22f)))
                                ParentHeroStat(Icons.Default.Star, "0", "Badges", Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 2. Your Children Section
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your Children",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlassPalette.ObsidianBlack
                            )
                            Text(
                                text = "1 enrolled",
                                fontSize = 12.sp,
                                color = GlassPalette.DarkMuted
                            )
                        }

                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToChildDetails),
                            cornerRadius = 22.dp,
                            alpha = 0.92f
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(GlassPalette.IceBlue)
                                            .border(1.5.dp, GlassPalette.ElectricBlue.copy(alpha = 0.3f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("SS", fontWeight = FontWeight.ExtraBold, color = GlassPalette.ElectricBlue, fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Sandesh S", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = GlassPalette.ObsidianBlack)
                                        Text(
                                            text = "⚽ Depot 18 Jayamahal Elite · Football · Depot 18 Elite",
                                            fontSize = 12.sp,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                }

                                // 4 Mini KPI Tiles
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ChildMiniTile("0%", "Attendance", ParentRed, GlassPalette.DangerTint, Modifier.weight(1f))
                                    ChildMiniTile("Paid", "Next: 01 Jan", ParentEmerald, GlassPalette.SuccessTint, Modifier.weight(1f))
                                    ChildMiniTile("—", "Progress", ParentAmber, GlassPalette.WarningTint, Modifier.weight(1f))
                                    ChildMiniTile("0", "Badges", Color(0xFF7C3AED), Color(0xFFF3E8FF), Modifier.weight(1f))
                                }

                                HorizontalDivider(color = GlassPalette.Hairline)

                                ParentContactRow(
                                    title = "Sujith Kumar",
                                    subtitle = "Elite Coach",
                                    accent = ParentAmber,
                                    onCall = { platformNavigator.openDialer("9876543210") },
                                    onWhatsApp = { platformNavigator.openUrl("https://wa.me/919876543210") }
                                )

                                ParentContactRow(
                                    title = "Blues Football Academy",
                                    subtitle = null,
                                    accent = GlassPalette.ElectricBlue,
                                    onCall = { platformNavigator.openDialer("8553159146") },
                                    onWhatsApp = { platformNavigator.openUrl("https://wa.me/918553159146") }
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.DateRange, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Depot 18 Jayamahal Elite: 19:00:00 - 20:00:00",
                                        fontSize = 11.sp,
                                        color = GlassPalette.DarkMuted
                                    )
                                }

                                HorizontalDivider(color = GlassPalette.Hairline)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onNavigateToChildDetails)
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "View Details",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ElectricBlue
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = GlassPalette.ElectricBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Latest Academy Updates
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                        alpha = 0.90f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Notifications, null, tint = Color(0xFF7C3AED), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Latest Academy Updates", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                            }
                            updates.forEachIndexed { idx, (title, date, emoji) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onNavigateToUpdates),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GlassPalette.IceBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 18.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                        Text(date, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(18.dp))
                                }
                                if (idx < updates.lastIndex) {
                                    HorizontalDivider(color = GlassPalette.Hairline)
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
                                    .clickable(onClick = onNavigateToUpdates)
                                    .padding(top = 4.dp)
                            )
                        }
                    }
                }

                // 4. Holidays Card
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable(onClick = onNavigateToHolidays),
                        cornerRadius = 20.dp,
                        alpha = 0.90f
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF3E8FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.DateRange, null, tint = Color(0xFF7C3AED), modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Holidays", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                Text("Academy off-days & festivals", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParentChildDetailScreen(
    onBack: () -> Unit,
    onNavigateToCertificates: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Attendance") }
    val tabs = remember { listOf("Attendance" to Icons.Default.DateRange, "Fees" to Icons.Default.CheckCircle, "Progress" to Icons.Default.Star) }

    val unmarkedDays = remember { setOf(2, 4, 5, 6, 7, 9) }
    val scheduledDays = remember { setOf(11, 12, 13, 14, 16, 18, 19, 20, 21, 23, 25, 26, 27, 28, 30) }
    val dailyRecords = remember {
        listOf(
            Triple("30", "Wed, 30 Dec", "Depot 18 Jayamahal Elite"),
            Triple("28", "Mon, 28 Dec", "Depot 18 Jayamahal Elite"),
            Triple("27", "Sun, 27 Dec", "Depot 18 Jayamahal Elite"),
            Triple("26", "Sat, 26 Dec", "Depot 18 Jayamahal Elite"),
            Triple("25", "Fri, 25 Dec", "Depot 18 Jayamahal Elite")
        )
    }

    val feeBreakdown = remember {
        listOf(
            "Aug 2026" to "₹5,000",
            "Sep 2026" to "₹5,000",
            "Oct 2026" to "₹5,000",
            "Nov 2026" to "₹5,000",
            "Dec 2026" to "₹5,000"
        )
    }

    val paymentHistory = remember {
        listOf(
            Triple("₹5,000", "Dec 2026", "02-Dec-2026 · cash"),
            Triple("₹5,000", "Nov 2026", "02-Nov-2026 · cash"),
            Triple("₹5,000", "Oct 2026", "06-Oct-2026 · cash"),
            Triple("₹5,000", "Sep 2026", "03-Sept-2026 · cash"),
            Triple("₹5,000", "Aug 2026", "14-Aug-2026 · cash")
        )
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
                // Hero Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                            Text("Sandesh S", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(
                                text = "Depot 18 Jayamahal Elite · Football · 19:00:00 - 20:00:00",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable(onClick = onNavigateToCertificates)
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.Star, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Text("Certificates", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 3-Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassPalette.PureWhite)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { (tabLabel, icon) ->
                        val selected = selectedTab == tabLabel
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) GlassPalette.IceBlue else Color.Transparent)
                                .clickable { selectedTab = tabLabel }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) GlassPalette.ElectricBlue else GlassPalette.MutedSlate,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tabLabel,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                            )
                        }
                    }
                }
                HorizontalDivider(color = GlassPalette.Hairline)

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (selectedTab) {
                        "Attendance" -> {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            drawCircle(
                                                color = Color(0xFFCBD5E1),
                                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("—", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = GlassPalette.ObsidianBlack)
                                            Text("This Month", fontSize = 10.sp, color = GlassPalette.DarkMuted)
                                        }
                                    }
                                    Text("No attendance marked yet", fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                }
                            }
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.IceBlue)
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Info, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "6 past sessions not yet marked by the coach. Look for the dashed cells in the calendar.",
                                        fontSize = 12.sp,
                                        color = GlassPalette.ElectricBlue
                                    )
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AttendancePill("0", "Present", ParentEmerald, GlassPalette.SuccessTint, Modifier.weight(1f))
                                    AttendancePill("0", "Absent", ParentRed, GlassPalette.DangerTint, Modifier.weight(1f))
                                    AttendancePill("0", "Total", GlassPalette.ElectricBlue, GlassPalette.IceBlue, Modifier.weight(1f))
                                }
                            }
                            item {
                                Text("Batch-wise Comparison", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                Spacer(modifier = Modifier.height(6.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("Depot 18 Jayamahal Elite", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                        Text("Not started yet", fontSize = 12.sp, color = GlassPalette.MutedSlate)
                                        HorizontalDivider(color = GlassPalette.Hairline)
                                        Text("0 present · 0 absent", fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                    }
                                }
                            }
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = {}, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = GlassPalette.DarkMuted)
                                        }
                                        Text("December 2026", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                        IconButton(onClick = {}, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.DarkMuted)
                                        }
                                    }
                                }
                            }
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                            listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                                                Text(it, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.MutedSlate)
                                            }
                                        }
                                        // Dec 2026 starts on Tuesday (1 leading blank)
                                        val cells: List<Int?> = listOf(null) + (1..31).toList()
                                        cells.chunked(7).forEach { row ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                row.forEach { day ->
                                                    if (day == null) {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    } else {
                                                        val isToday = day == 10
                                                        val isUnmarked = day in unmarkedDays
                                                        val isScheduled = day in scheduledDays
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(36.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .background(
                                                                    when {
                                                                        isScheduled -> GlassPalette.IceBlue
                                                                        else -> Color.Transparent
                                                                    }
                                                                )
                                                                .then(
                                                                    if (isToday) {
                                                                        Modifier.border(1.5.dp, GlassPalette.ElectricBlue, RoundedCornerShape(10.dp))
                                                                    } else {
                                                                        Modifier
                                                                    }
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            if (isUnmarked) {
                                                                Canvas(modifier = Modifier.fillMaxSize()) {
                                                                    drawRoundRect(
                                                                        color = Color(0xFF94A3B8),
                                                                        style = Stroke(
                                                                            width = 1.dp.toPx(),
                                                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                                                        )
                                                                    )
                                                                }
                                                            }
                                                            Text(
                                                                text = "$day",
                                                                fontSize = 12.sp,
                                                                fontWeight = if (isToday || isScheduled) FontWeight.Bold else FontWeight.Normal,
                                                                color = if (isScheduled || isToday) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                                                            )
                                                        }
                                                    }
                                                }
                                                repeat(7 - row.size) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            SmallLegend("Present", ParentEmerald)
                                            SmallLegend("Partial", ParentAmber)
                                            SmallLegend("Absent", ParentRed)
                                            SmallLegend("Not marked", GlassPalette.MutedSlate)
                                        }
                                    }
                                }
                            }
                            item {
                                Text("Daily Record", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                            }
                            items(dailyRecords.size, key = { dailyRecords[it].first }) { idx ->
                                val (dayNum, dayLabel, batchName) = dailyRecords[idx]
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(GlassPalette.IceBlue),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(dayNum, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ElectricBlue)
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(dayLabel, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(batchName, fontSize = 13.sp, color = GlassPalette.DarkMuted)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(GlassPalette.IceBlue)
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text("• Upcoming", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "Fees" -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFF0F2952), GlassPalette.DeepBlue, GlassPalette.ElectricBlue)
                                            )
                                        )
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("Monthly Fee", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                                        Text("₹5,000", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Color.White.copy(alpha = 0.16f))
                                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Text("Due: 01-Jan-2027", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                            item {
                                Text("Fee Breakdown", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                Spacer(modifier = Modifier.height(6.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        feeBreakdown.forEach { (m, amt) ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(m, fontSize = 13.sp, color = GlassPalette.ObsidianBlack)
                                                Text(amt, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                            }
                                        }
                                        HorizontalDivider(color = GlassPalette.Hairline)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Total Charged", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                            Text("₹25,000", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Paid", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ParentEmerald)
                                            Text("- ₹25,000", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ParentEmerald)
                                        }
                                    }
                                }
                            }
                            item {
                                Text("Payment History", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                            }
                            items(paymentHistory.size, key = { paymentHistory[it].second }) { idx ->
                                val (amt, monthLabel, sub) = paymentHistory[idx]
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.90f) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(GlassPalette.SuccessTint),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.CheckCircle, null, tint = ParentEmerald, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(amt, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GlassPalette.ObsidianBlack)
                                            Text(monthLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GlassPalette.ObsidianBlack)
                                            Text(sub, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(GlassPalette.SuccessTint)
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Paid", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ParentEmerald)
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        else -> {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.90f) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Default.Star, null, tint = GlassPalette.MutedSlate, modifier = Modifier.size(36.dp))
                                        Text("No Assessments Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                        Text(
                                            text = "The coach will assess your child's skills periodically.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GlassPalette.DarkMuted,
                                            textAlign = TextAlign.Center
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
}

@Composable
fun ParentChangePasswordScreen(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                        .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(12.dp))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = GlassPalette.ObsidianBlack)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassPalette.IceBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, null, tint = GlassPalette.ElectricBlue, modifier = Modifier.size(30.dp))
                    }
                    Text("Change Password", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = GlassPalette.ObsidianBlack)
                    Text("Enter a new password for your account.", style = MaterialTheme.typography.bodySmall, color = GlassPalette.DarkMuted)
                }

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.92f) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("New Password", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            placeholder = { Text("Enter new password", color = GlassPalette.MutedSlate) },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = GlassPalette.MutedSlate) },
                            trailingIcon = {
                                TextButton(onClick = { showNew = !showNew }) {
                                    Text(if (showNew) "Hide" else "Show", fontSize = 11.sp, color = GlassPalette.ElectricBlue)
                                }
                            },
                            visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GlassPalette.ElectricBlue,
                                unfocusedBorderColor = GlassPalette.Hairline,
                                focusedTextColor = GlassPalette.ObsidianBlack,
                                unfocusedTextColor = GlassPalette.ObsidianBlack
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Confirm Password", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            placeholder = { Text("Confirm new password", color = GlassPalette.MutedSlate) },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = GlassPalette.MutedSlate) },
                            trailingIcon = {
                                TextButton(onClick = { showConfirm = !showConfirm }) {
                                    Text(if (showConfirm) "Hide" else "Show", fontSize = 11.sp, color = GlassPalette.ElectricBlue)
                                }
                            },
                            visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GlassPalette.ElectricBlue,
                                unfocusedBorderColor = GlassPalette.Hairline,
                                focusedTextColor = GlassPalette.ObsidianBlack,
                                unfocusedTextColor = GlassPalette.ObsidianBlack
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                scope.launch {
                                    when {
                                        newPassword.length < 6 -> snackbarHostState.showSnackbar("Password must be at least 6 characters.")
                                        newPassword != confirmPassword -> snackbarHostState.showSnackbar("Passwords do not match.")
                                        else -> {
                                            snackbarHostState.showSnackbar("Password updated successfully.")
                                            onBack()
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("Set Password →", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentHeroStat(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        Text(label, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
    }
}

@Composable
private fun ChildMiniTile(value: String, label: String, tint: Color, bg: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = tint, maxLines = 1)
        Text(label, fontSize = 9.sp, color = GlassPalette.DarkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ParentContactRow(
    title: String,
    subtitle: String?,
    accent: Color,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.AccountCircle, null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, fontSize = 11.sp, color = GlassPalette.ElectricBlue, fontWeight = FontWeight.SemiBold)
            }
        }
        IconButton(onClick = onCall, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Call, "Call", tint = GlassPalette.ElectricBlue, modifier = Modifier.size(17.dp))
        }
        IconButton(onClick = onWhatsApp, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Phone, "WhatsApp", tint = ParentEmerald, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun AttendancePill(value: String, label: String, tint: Color, bg: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(tint))
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
        Text(label, fontSize = 11.sp, color = GlassPalette.DarkMuted)
    }
}

@Composable
private fun SmallLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 10.sp, color = GlassPalette.DarkMuted)
    }
}
