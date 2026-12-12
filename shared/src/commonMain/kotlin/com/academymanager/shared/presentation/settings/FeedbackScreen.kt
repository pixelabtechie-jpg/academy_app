package com.academymanager.shared.presentation.settings

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.randomUuid
import com.academymanager.core.common.toFormattedDate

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.domain.repository.OperationsRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private data class SubmittedFeedbackItem(
    val id: String,
    val type: String,
    val rating: Int,
    val subject: String,
    val message: String,
    val date: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedbackScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = New Feedback, 1 = My Feedbacks
    var selectedType by remember { mutableStateOf("General") }
    var rating by remember { mutableIntStateOf(0) }
    var subject by remember { mutableStateOf("") }
    var feedbackText by remember { mutableStateOf("") }
    val submitted = remember { mutableStateListOf<SubmittedFeedbackItem>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val operationsRepository: OperationsRepository = koinInject()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        operationsRepository.getCollectionItems("default_academy", "feedback").onSuccess { items ->
            submitted.clear()
            items.forEach { m ->
                submitted.add(
                    SubmittedFeedbackItem(
                        id = (m["id"] as? String).orEmpty().ifBlank { randomUuid() },
                        type = (m["category"] as? String).orEmpty().ifBlank { "General" },
                        rating = (m["rating"] as? Number)?.toInt() ?: 0,
                        subject = (m["subject"] as? String).orEmpty(),
                        message = (m["message"] as? String).orEmpty(),
                        date = (m["createdAt"] as? String)?.take(10).orEmpty()
                    )
                )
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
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
                        Text("Give Feedback", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }

                // 2-Tab Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassPalette.PureWhite.copy(alpha = 0.9f))
                        .border(0.5.dp, GlassPalette.Hairline)
                ) {
                    listOf("+ New Feedback", "My Feedbacks").forEachIndexed { idx, label ->
                        val selected = selectedTab == idx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = idx },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(vertical = 13.dp),
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .background(if (selected) GlassPalette.ElectricBlue else Color.Transparent)
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, alpha = 0.90f) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("TYPE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("General", "Feature", "Improvement", "Bug Report").forEach { t ->
                                        val selected = selectedType == t
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (selected) GlassPalette.IceBlue else GlassPalette.CoolWhite)
                                                .border(
                                                    1.dp,
                                                    if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable { selectedType = t }
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = t,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                                            )
                                        }
                                    }
                                }

                                Text("RATE YOUR EXPERIENCE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    (1..5).forEach { star ->
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Rate $star",
                                            tint = if (star <= rating) Color(0xFFF59E0B) else GlassPalette.Hairline,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clickable { rating = star }
                                        )
                                    }
                                }

                                Text("SUBJECT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                OutlinedTextField(
                                    value = subject,
                                    onValueChange = { subject = it },
                                    placeholder = { Text("Brief title for your feedback") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text("YOUR FEEDBACK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassPalette.DarkMuted)
                                OutlinedTextField(
                                    value = feedbackText,
                                    onValueChange = { feedbackText = it },
                                    placeholder = { Text("Tell us what's on your mind... suggestions, issues, or ideas for improvement") },
                                    minLines = 4,
                                    maxLines = 6,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val resolvedSubject = subject.trim().ifBlank { selectedType }.let {
                                    if (it.length < 3) it.padEnd(3, '.') else it
                                }
                                val resolvedMsg = feedbackText.trim().let {
                                    if (it.length < 10) it.padEnd(10, '.') else it
                                }
                                val category = when {
                                    selectedType.contains("Bug", ignoreCase = true) -> "BUG"
                                    selectedType.contains("Feature", ignoreCase = true) -> "FEATURE_REQUEST"
                                    else -> "GENERAL"
                                }
                                val payload = buildMap<String, Any> {
                                    put("category", category)
                                    if (rating in 1..5) put("rating", rating)
                                    put("subject", resolvedSubject)
                                    put("message", resolvedMsg)
                                }
                                scope.launch {
                                    operationsRepository.addCollectionItem("default_academy", "feedback", payload).fold(
                                        onSuccess = { newId ->
                                            val today = currentTimeMillis().toFormattedDate("dd MMM yyyy")
                                            submitted.add(
                                                0,
                                                SubmittedFeedbackItem(
                                                    id = newId.ifBlank { randomUuid() },
                                                    type = selectedType,
                                                    rating = rating,
                                                    subject = resolvedSubject,
                                                    message = resolvedMsg,
                                                    date = today
                                                )
                                            )
                                            subject = ""
                                            feedbackText = ""
                                            rating = 0
                                            selectedTab = 1
                                            snackbarHostState.showSnackbar("Thank you for your feedback!")
                                        },
                                        onFailure = { e ->
                                            snackbarHostState.showSnackbar(e.message ?: "Failed to submit feedback")
                                        }
                                    )
                                }
                            },
                            enabled = feedbackText.isNotBlank() || subject.isNotBlank(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                            modifier = Modifier.fillMaxWidth().height(54.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submit Feedback", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                } else {
                    if (submitted.isEmpty()) {
                        EmptyState(
                            icon = "💬",
                            title = "No Feedback Yet",
                            subtitle = "Your submitted feedback will appear here.",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(submitted, key = { it.id }) { item ->
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.88f) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(GlassPalette.IceBlue)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(item.type, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
                                            }
                                            Text(item.date, fontSize = 11.sp, color = GlassPalette.DarkMuted)
                                        }
                                        Text(item.subject, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack)
                                        if (item.message.isNotBlank()) {
                                            Text(item.message, fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                        }
                                        if (item.rating > 0) {
                                            Text("★".repeat(item.rating), color = Color(0xFFF59E0B), fontSize = 14.sp)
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
