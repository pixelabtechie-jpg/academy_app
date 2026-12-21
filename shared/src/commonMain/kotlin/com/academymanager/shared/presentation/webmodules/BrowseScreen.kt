package com.academymanager.shared.presentation.webmodules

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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text
import org.koin.compose.koinInject

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrowseScreen(
    onBack: () -> Unit,
    onOpenStudent: (String) -> Unit = {},
    onOpenBatch: (String) -> Unit = {}
) {
    val ops: OperationsRepository = koinInject()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("ALL") }
    var results by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }

    val categories = remember {
        listOf(
            "ALL" to "All",
            "BRANCH" to "Locations",
            "STUDENT" to "Students",
            "COACH" to "Coaches",
            "COURSE" to "Courses",
            "BATCH" to "Batches"
        )
    }

    LaunchedEffect(query, category) {
        val qParam = if (query.isNotBlank()) "&search=${query.trim().replace(" ", "%20")}" else ""
        ops.getPath("/api/v1/browse?category=$category&size=50$qParam").onSuccess { res ->
            results = res.rows("items").ifEmpty { res.rows("content") }.ifEmpty { res.rows("data") }
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Column(modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(innerPadding)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                        Spacer(Modifier.width(10.dp))
                        Text("Global Browse", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search branches, students, coaches, courses, batches...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = GlassPalette.DarkMuted) },
                    singleLine = true,
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { (key, label) ->
                        val selected = category == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.85f))
                                .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                                .clickable { category = key }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else GlassPalette.DarkMuted)
                        }
                    }
                }

                if (results.isEmpty()) {
                    EmptyState("🔎", "No Matches", "Try a different keyword or category.", modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results) { item ->
                            val id = item.text("id")
                            val type = item.text("category").ifBlank { item.text("entityType") }.uppercase()
                            val title = item.text("title").ifBlank { item.text("name") }
                            val subtitle = item.text("subtitle").ifBlank { item.text("secondary") }.ifBlank { item.text("status") }

                            GlassCard(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    when (type) {
                                        "STUDENT" -> if (id.isNotBlank()) onOpenStudent(id)
                                        "BATCH" -> if (id.isNotBlank()) onOpenBatch(id)
                                    }
                                },
                                cornerRadius = 16.dp,
                                alpha = 0.90f
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GlassPalette.ObsidianBlack)
                                        if (subtitle.isNotBlank()) {
                                            Text(subtitle, fontSize = 12.sp, color = GlassPalette.DarkMuted)
                                        }
                                    }
                                    if (type.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(GlassPalette.IceBlue)
                                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                        ) {
                                            Text(type, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlassPalette.ElectricBlue)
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
