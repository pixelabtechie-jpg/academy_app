package com.academymanager.shared.presentation.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.shared.platform.rememberPlatformNavigator

private enum class FaqRoleFilter(val label: String) {
    ALL("All"),
    OWNER("Owner"),
    COACH("Coach"),
    PARENT("Parent")
}

private enum class FaqCategory(
    val title: String,
    val accent: Color,
    val icon: ImageVector
) {
    GETTING_STARTED("GETTING STARTED", Color(0xFF4F46E5), Icons.Default.Info),
    STUDENTS_BATCHES("STUDENTS & BATCHES", Color(0xFF059669), Icons.Default.Person),
    ATTENDANCE("ATTENDANCE", Color(0xFFD97706), Icons.Default.CheckCircle),
    FEES_BILLING("FEES & BILLING", Color(0xFF2563EB), Icons.Default.ShoppingCart),
    COMMUNICATION("COMMUNICATION", Color(0xFF16A34A), Icons.Default.Notifications),
    COACHES_STAFF("COACHES & STAFF", Color(0xFF7C3AED), Icons.Default.Person),
    ACCOUNT_PROFILE("ACCOUNT & PROFILE", Color(0xFF475569), Icons.Default.Lock),
    TROUBLESHOOTING("TROUBLESHOOTING", Color(0xFFDC2626), Icons.Default.Warning),
    INTEGRATIONS("INTEGRATIONS", Color(0xFF0284C7), Icons.Default.Build)
}

private data class FaqArticle(
    val id: String,
    val category: FaqCategory,
    val question: String,
    val steps: List<String>,
    val roles: Set<FaqRoleFilter>
)

@Composable
fun HelpFaqScreen(
    onBack: () -> Unit
) {
    val platformNavigator = rememberPlatformNavigator()
    var searchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(FaqRoleFilter.ALL) }
    val expandedState = remember { mutableStateMapOf<String, Boolean>() }

    val articles = remember { buildFaqArticles() }

    val filteredArticles = remember(articles, searchQuery, selectedRole) {
        val q = searchQuery.trim()
        articles.filter { article ->
            val roleMatch = selectedRole == FaqRoleFilter.ALL || selectedRole in article.roles
            val queryMatch = q.isBlank() ||
                article.question.contains(q, ignoreCase = true) ||
                article.category.title.contains(q, ignoreCase = true) ||
                article.steps.any { it.contains(q, ignoreCase = true) }
            roleMatch && queryMatch
        }
    }

    val grouped = remember(filteredArticles) {
        FaqCategory.entries.mapNotNull { cat ->
            val items = filteredArticles.filter { it.category == cat }
            if (items.isEmpty()) null else cat to items
        }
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
                // Hero Header + Search Bar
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
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Help & FAQ",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${filteredArticles.size} articles",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text("Search FAQs...", color = GlassPalette.MutedSlate, fontSize = 14.sp)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = GlassPalette.MutedSlate
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = GlassPalette.DarkMuted
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = GlassPalette.PureWhite,
                                unfocusedContainerColor = GlassPalette.PureWhite,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = GlassPalette.ObsidianBlack,
                                unfocusedTextColor = GlassPalette.ObsidianBlack
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Role Filter Chips (All | Owner | Coach | Parent)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FaqRoleFilter.entries.forEach { role ->
                        val selected = selectedRole == role
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) GlassPalette.ElectricBlue
                                    else GlassPalette.PureWhite.copy(alpha = 0.88f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { selectedRole = role }
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = role.label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (selected) Color.White else GlassPalette.DarkMuted
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (grouped.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "No matching FAQs",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ObsidianBlack
                                    )
                                    Text(
                                        text = "Try a different keyword or switch the role filter.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GlassPalette.DarkMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        grouped.forEach { (category, categoryArticles) ->
                            item(key = "hdr_${category.name}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(category.accent)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = category.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = category.accent,
                                        letterSpacing = 0.8.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${categoryArticles.size}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.MutedSlate
                                    )
                                }
                            }

                            items(categoryArticles.size, key = { categoryArticles[it].id }) { idx ->
                                val article = categoryArticles[idx]
                                val expanded = expandedState[article.id] ?: false
                                FaqArticleCard(
                                    article = article,
                                    expanded = expanded,
                                    onToggle = { expandedState[article.id] = !expanded }
                                )
                            }
                        }
                    }

                    // Need more help? Footer Card
                    item(key = "need_more_help") {
                        Spacer(modifier = Modifier.height(6.dp))
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, alpha = 0.92f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(GlassPalette.IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = GlassPalette.ElectricBlue,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = "Need more help?",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GlassPalette.ObsidianBlack
                                )
                                Text(
                                    text = "Can't find what you're looking for? Reach out to our support team and we'll get back to you within 24 hours.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlassPalette.DarkMuted,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { platformNavigator.openEmail("support@academymanager.app") },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GlassPalette.ElectricBlue,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Email Support", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { platformNavigator.openUrl("https://wa.me/918553159146") },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, GlassPalette.ElectricBlue),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = GlassPalette.ElectricBlue
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("WhatsApp Us", fontWeight = FontWeight.Bold)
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
private fun FaqArticleCard(
    article: FaqArticle,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val accent = article.category.accent
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        cornerRadius = 20.dp,
        alpha = 0.90f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = article.category.icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = article.question,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = GlassPalette.DarkMuted
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    article.steps.forEachIndexed { index, stepText ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodySmall,
                                color = GlassPalette.ObsidianBlack,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildFaqArticles(): List<FaqArticle> = listOf(
    // GETTING STARTED (2)
    FaqArticle(
        id = "gs_1",
        category = FaqCategory.GETTING_STARTED,
        question = "Set up your academy in 5 minutes",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Tap \"Add Location\" on the home screen and enter your court/centre name and address",
            "Tap \"Add Coach\" to invite a coach (or skip if you coach alone)",
            "Tap \"Add Batch\" — choose timing, days, sport, and default monthly fees",
            "Tap \"Add Student\" — pick the batch, enter name and parent's phone",
            "You're done! The student will start appearing in your batch roster",
            "Optional: Set up Razorpay (Settings → Payment Gateway) to accept online fees"
        )
    ),
    FaqArticle(
        id = "gs_2",
        category = FaqCategory.GETTING_STARTED,
        question = "What's the difference between Owner, Coach, Manager, and Sub-owner?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH, FaqRoleFilter.PARENT),
        steps = listOf(
            "Owner — Full access. The person who signed up and owns the academy.",
            "Sub-owner / Manager — Trusted person added by the Owner. Can manage most things but cannot delete the academy or change billing.",
            "Coach — Can mark attendance, view their assigned batches and students, manage their own performance notes. Cannot access financials.",
            "Coaches see only their own assigned batches by default. The Owner can adjust permissions per coach.",
            "Parent / Student — Read-only access to their own fees and attendance, plus pay fees online."
        )
    ),

    // STUDENTS & BATCHES (4)
    FaqArticle(
        id = "sb_1",
        category = FaqCategory.STUDENTS_BATCHES,
        question = "How do I add a new student?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH),
        steps = listOf(
            "Tap \"Add Student\" from the home Quick Actions, OR go to Students → \"+\"",
            "Select the batch the student will join",
            "Enter the student's name and the parent's phone number (required)",
            "Optional: add date of birth, gender, alternate phone, and a profile photo",
            "Monthly fee is auto-filled from the batch's default fee — you can override it per student",
            "Tap Save. The student appears in the batch roster and starts being billed from today"
        )
    ),
    FaqArticle(
        id = "sb_2",
        category = FaqCategory.STUDENTS_BATCHES,
        question = "Active vs Inactive vs Dropout — what do they mean?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH),
        steps = listOf(
            "Active — Currently training. Counted in your monthly billing. Appears in attendance lists.",
            "Inactive — Temporarily paused (vacation, exam break). NOT counted in billing. Hidden from daily attendance.",
            "Dropout — Permanently left the academy. NOT counted in billing. Past records preserved for reports.",
            "To change status: open student profile → tap Status → pick the new state.",
            "Owners can re-activate a Dropout student at any time without losing their history."
        )
    ),
    FaqArticle(
        id = "sb_3",
        category = FaqCategory.STUDENTS_BATCHES,
        question = "How do I move a student to a different batch?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH),
        steps = listOf(
            "Open the student's profile",
            "Tap Edit (pencil icon) at the top right",
            "Tap the Batch field and pick the new batch from the list",
            "Save. The student appears immediately in the new batch and is removed from the old one",
            "Past attendance and fee history stay attached to the student — nothing is lost"
        )
    ),
    FaqArticle(
        id = "sb_4",
        category = FaqCategory.STUDENTS_BATCHES,
        question = "How do I export student list to Excel?",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Go to Students from the home screen",
            "Tap the menu (⋮) at the top right",
            "Tap \"Export to Excel\"",
            "The Excel file downloads and the share sheet opens — save or share via WhatsApp/email",
            "The export includes name, phone, batch, status, fees, joining date, and outstanding balance"
        )
    ),

    // ATTENDANCE (3)
    FaqArticle(
        id = "att_1",
        category = FaqCategory.ATTENDANCE,
        question = "How do I mark attendance for a batch?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH),
        steps = listOf(
            "Open the batch from the home screen or \"Today's Batches\"",
            "You'll see the roster with Present/Absent buttons next to each student",
            "Tap Present or Absent for each student",
            "Tap \"Save Attendance\" at the bottom",
            "Attendance is recorded for today's date. Parents are notified automatically if push notifications are on."
        )
    ),
    FaqArticle(
        id = "att_2",
        category = FaqCategory.ATTENDANCE,
        question = "Can I edit attendance from yesterday or earlier?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH),
        steps = listOf(
            "Yes. Go to the batch → tap the date picker at the top",
            "Pick the date you want to edit",
            "Update Present/Absent marks",
            "Save. The audit log records who changed what and when.",
            "Owners can edit any past date. Coaches can edit attendance up to 3 days back by default (configurable in Settings)."
        )
    ),
    FaqArticle(
        id = "att_3",
        category = FaqCategory.ATTENDANCE,
        question = "Where can I see attendance reports?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH, FaqRoleFilter.PARENT),
        steps = listOf(
            "Go to Home → \"Reports\" (or Drawer menu → Reports)",
            "Tap \"Attendance\" tab",
            "Pick a date range (this week, this month, custom)",
            "See per-student attendance %, per-batch attendance, and trend graphs",
            "Tap \"Export\" to download as Excel for sharing with parents at month-end"
        )
    ),

    // FEES & BILLING (7)
    FaqArticle(
        id = "fb_1",
        category = FaqCategory.FEES_BILLING,
        question = "How do I collect fees online from a parent?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.PARENT),
        steps = listOf(
            "Make sure Razorpay is connected (Settings → Payment Gateway)",
            "Send the parent a WhatsApp fee reminder from the student's profile — they get a \"Pay Now\" link",
            "OR: the parent opens the app, sees the outstanding amount, and taps \"Pay Now\" themselves",
            "They pay via UPI, card, or net banking through Razorpay's secure checkout",
            "Payment is recorded instantly and the running balance updates. A digital receipt is generated automatically."
        )
    ),
    FaqArticle(
        id = "fb_2",
        category = FaqCategory.FEES_BILLING,
        question = "How do I record a cash/offline payment?",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Open the student's profile",
            "Tap \"Record Payment\"",
            "Enter the amount received",
            "Pick the payment mode (Cash / Cheque / Bank Transfer / UPI direct)",
            "Optional: enter a reference number (cheque #, UTR)",
            "Tap Save. The outstanding balance reduces immediately and an audit trail entry is created."
        )
    ),
    FaqArticle(
        id = "fb_3",
        category = FaqCategory.FEES_BILLING,
        question = "Can I record a partial fee payment?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.PARENT),
        steps = listOf(
            "Yes. Academy Manager uses a \"running balance\" model — every rupee paid reduces the outstanding amount.",
            "Example: Student owes ₹2,000. Parent pays ₹700 today.",
            "Record the ₹700 as you would any payment (online or cash).",
            "The outstanding balance becomes ₹1,300 immediately.",
            "You can collect the remaining ₹1,300 later as a separate payment.",
            "No need to wait for a \"full month\" payment — partial collections are fully supported."
        )
    ),
    FaqArticle(
        id = "fb_4",
        category = FaqCategory.FEES_BILLING,
        question = "Why isn't \"Pay Now\" showing for a student?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.PARENT),
        steps = listOf(
            "The \"Pay Now\" button appears only when the student has an outstanding balance.",
            "Check: Is the student status Active? Inactive/Dropout students are not billed.",
            "Check: Is the student's monthly fee set to ₹0? If yes, no charges accrue.",
            "Check: Has the student already paid up? Outstanding ₹0 = no Pay Now button.",
            "If outstanding is positive but the button is still missing, force-reload the app (close and reopen)."
        )
    ),
    FaqArticle(
        id = "fb_5",
        category = FaqCategory.FEES_BILLING,
        question = "How do I send fee reminders on WhatsApp?",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Go to \"Pending Fees\" from the home screen",
            "You see all students with outstanding balances",
            "Tap \"WhatsApp\" next to any student — opens WhatsApp with a pre-filled message",
            "For bulk: tap the menu (⋮) → \"Send Bulk Reminders\" → select students → send",
            "Bulk reminders use your own WhatsApp (Self Mode) by default — no API keys needed."
        )
    ),
    FaqArticle(
        id = "fb_6",
        category = FaqCategory.FEES_BILLING,
        question = "How does Academy Manager's monthly billing work?",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "You're billed monthly based on the number of active students in your academy.",
            "Bills are generated on the 1st of each month for the previous month's student count.",
            "You can pay your Academy Manager bill via UPI/card/net banking (Razorpay) — a 3% convenience fee applies on online payments.",
            "Or wait for the academy admin to mark the bill paid after receiving cash/cheque.",
            "View all your bills under Drawer → Billing.",
            "Bills become \"Overdue\" 3 days after generation. Stay current to avoid service interruption."
        )
    ),
    FaqArticle(
        id = "fb_7",
        category = FaqCategory.FEES_BILLING,
        question = "My account is suspended — how do I restore it?",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Suspension happens when your Academy Manager platform bill is unpaid for too long.",
            "Open Drawer → Billing — you'll see the outstanding amount.",
            "Tap \"Pay Now\" and complete the payment via Razorpay.",
            "Your account unsuspends within 5 minutes of successful payment.",
            "If you paid in cash/cheque to your Academy Manager rep, ask them to mark it paid in the admin panel.",
            "Email billing@academymanager.app if the suspension persists after payment."
        )
    ),

    // COMMUNICATION (2)
    FaqArticle(
        id = "com_1",
        category = FaqCategory.COMMUNICATION,
        question = "What's the difference between WhatsApp Self Mode and API Mode?",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Self Mode (default) — Messages open in YOUR phone's WhatsApp, you tap Send. Free, no setup, works immediately.",
            "API Mode — Messages send automatically through WhatsApp Business API in the background. No tapping needed. But: requires Meta Business setup, paid per message, takes 1-2 weeks to approve.",
            "Use Self Mode if you have under 50 students or are just starting out.",
            "Use API Mode when you're scaling and want fully automated reminders without manual tapping.",
            "Switch in Settings → WhatsApp Settings → toggle \"Use Business API\"."
        )
    ),
    FaqArticle(
        id = "com_2",
        category = FaqCategory.COMMUNICATION,
        question = "Why am I not receiving push notifications?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH, FaqRoleFilter.PARENT),
        steps = listOf(
            "Check your phone's notification settings: Settings → Apps → Academy Manager → Notifications → ensure ON",
            "On Android 13+, the app asks for notification permission. If you said No earlier, you'll need to enable it manually.",
            "Check \"Do Not Disturb\" mode is off",
            "Check battery saver isn't restricting background apps for Academy Manager",
            "Force-close the app, reopen — this refreshes the push token on cold start",
            "If still nothing after 10 minutes, log out and log back in — re-registers your device"
        )
    ),

    // COACHES & STAFF (2)
    FaqArticle(
        id = "cs_1",
        category = FaqCategory.COACHES_STAFF,
        question = "How do I add a coach and set their permissions?",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Go to Manage Coaches from the home screen",
            "Tap \"+ Add Coach\"",
            "Enter name, email, phone, and password",
            "Pick which sports they coach",
            "Tap Save — the coach gets login credentials and can log in immediately",
            "To set permissions: open the coach's profile → tap \"Permissions\" → toggle which sections they can access (Enquiries, Accounts, Reports, etc.)",
            "By default, coaches see only their assigned batches and students."
        )
    ),
    FaqArticle(
        id = "cs_2",
        category = FaqCategory.COACHES_STAFF,
        question = "How do I deactivate a coach who left?",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Open the coach's profile in Manage Coaches",
            "Toggle the \"Active\" switch OFF",
            "The coach immediately loses login access — their session is invalidated",
            "Past attendance they marked stays preserved (it belongs to the academy, not the coach)",
            "Don't delete the coach — deactivation keeps audit history. Only delete if it was a test account."
        )
    ),

    // ACCOUNT & PROFILE (2)
    FaqArticle(
        id = "ap_1",
        category = FaqCategory.ACCOUNT_PROFILE,
        question = "I forgot my password — how do I reset it?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH, FaqRoleFilter.PARENT),
        steps = listOf(
            "On the login screen, tap \"Login with OTP\" instead of password",
            "Enter your registered phone number",
            "You'll receive a 6-digit OTP via SMS (and WhatsApp if available)",
            "Enter the OTP — you're logged in",
            "Once inside, go to Drawer → Edit Profile → Change Password to set a new one",
            "OTP login works even without remembering your password, so you're never locked out."
        )
    ),
    FaqArticle(
        id = "ap_2",
        category = FaqCategory.ACCOUNT_PROFILE,
        question = "How do I change my registered email or phone number?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH, FaqRoleFilter.PARENT),
        steps = listOf(
            "Open Drawer → Edit Profile",
            "Tap on the field you want to change (Email or Phone)",
            "Enter the new value",
            "Tap Save",
            "For phone change, you may need to verify the new number via OTP (security check).",
            "Note: your login phone number is what you use for OTP login — change it carefully."
        )
    ),

    // TROUBLESHOOTING (2)
    FaqArticle(
        id = "ts_1",
        category = FaqCategory.TROUBLESHOOTING,
        question = "Razorpay shows payment pending but money was debited",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.PARENT),
        steps = listOf(
            "This is normal — Razorpay takes 2-5 minutes to confirm bank transfers.",
            "Wait 5 minutes, then pull-to-refresh in the app.",
            "If still pending after 15 minutes, check your bank app to confirm the deduction.",
            "If your bank shows debited but the app shows pending after 30 minutes, contact us with the Razorpay reference ID (visible on the payment screen).",
            "Failed payments are auto-refunded by Razorpay within 5-7 working days."
        )
    ),
    FaqArticle(
        id = "ts_2",
        category = FaqCategory.TROUBLESHOOTING,
        question = "The app crashes or freezes — what should I do?",
        roles = setOf(FaqRoleFilter.OWNER, FaqRoleFilter.COACH, FaqRoleFilter.PARENT),
        steps = listOf(
            "Close Academy Manager completely (recent apps → swipe it away)",
            "Reopen the app",
            "If still crashing: go to phone Settings → Apps → Academy Manager → Storage → Clear Cache (NOT Clear Data — that logs you out)",
            "If still crashing: uninstall and reinstall Academy Manager. Your data is safe on our servers; nothing is lost.",
            "Report the crash to us at support@academymanager.app — include your phone model and OS version. Add the steps that triggered it."
        )
    ),

    // INTEGRATIONS (2)
    FaqArticle(
        id = "int_1",
        category = FaqCategory.INTEGRATIONS,
        question = "How to create a Razorpay account",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Go to https://razorpay.com and click \"Sign Up\"",
            "Enter your business email and create a password",
            "Verify your email address",
            "Complete KYC: Upload PAN card, Aadhaar, and business documents",
            "Add your bank account details for settlement",
            "Once verified, go to Settings → API Keys → Generate Key",
            "Copy the Key ID and Key Secret",
            "In Academy Manager, go to Settings → Payment Gateway → paste your credentials",
            "Test the connection — you're ready to accept payments!"
        )
    ),
    FaqArticle(
        id = "int_2",
        category = FaqCategory.INTEGRATIONS,
        question = "How to set up WhatsApp Business API (advanced)",
        roles = setOf(FaqRoleFilter.OWNER),
        steps = listOf(
            "Go to https://business.facebook.com and create a Meta Business Account",
            "Navigate to https://developers.facebook.com and create a new App",
            "Select \"Business\" as the app type",
            "Add the \"WhatsApp\" product to your app",
            "Set up a WhatsApp Business Account (WABA) — verify your business",
            "Add a phone number for WhatsApp Business API",
            "Go to API Setup → copy your Phone Number ID and generate a permanent Access Token",
            "Create message templates (e.g., \"fee_reminder\") in WhatsApp Manager → Message Templates",
            "In Academy Manager, go to Settings → WhatsApp Settings → paste Phone Number ID and Access Token",
            "Test the connection — you're ready to send WhatsApp messages!"
        )
    )
)
