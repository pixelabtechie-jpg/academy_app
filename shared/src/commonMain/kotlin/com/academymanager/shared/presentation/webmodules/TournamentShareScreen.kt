package com.academymanager.shared.presentation.webmodules

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.data.remote.defaultApiBaseUrl
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.shared.platform.rememberPlatformNavigator
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun TournamentShareScreen(
    onBack: () -> Unit,
    operationsRepository: OperationsRepository = koinInject()
) {
    var tournaments by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var shareLinks by remember { mutableStateOf<Map<String, Map<String, Any?>>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val platformNavigator = rememberPlatformNavigator()

    fun loadLink(id: String) {
        scope.launch {
            operationsRepository.getPath("/api/v1/tournament-management/$id/share-link").onSuccess { res ->
                val data = (res["data"] as? Map<*, *>)?.let { m -> m.entries.associate { it.key.toString() to it.value } } ?: res
                shareLinks = shareLinks + (id to data)
            }
        }
    }

    LaunchedEffect(Unit) {
        scope.launch {
            isLoading = true
            operationsRepository.getPath("/api/v1/tournaments?size=50").onSuccess { res ->
                tournaments = extractRows(res)
                tournaments.forEach { t ->
                    val id = (t["id"] as? String).orEmpty()
                    if (id.isNotBlank()) loadLink(id)
                }
            }.onFailure { snackbar.showSnackbar(it.message ?: "Failed to load tournaments") }
            isLoading = false
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).navigationBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Tournament Share Links", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        Text("Manage public registration links", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (isLoading) {
                    LoadingScreen(modifier = Modifier.weight(1f))
                } else if (tournaments.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        EmptyState(icon = "🏆", title = "No tournaments yet", subtitle = "Create a tournament first to share its registration link")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(tournaments) { t ->
                            val id = (t["id"] as? String).orEmpty()
                            val name = (t["name"] as? String ?: t["title"] as? String).orEmpty().ifBlank { "Tournament" }
                            val link = shareLinks[id]
                            val active = (link?.get("active") as? Boolean) ?: false
                            val token = (link?.get("token") as? String).orEmpty()
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, alpha = 0.92f) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(name, fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (active) Color(0xFFDCFCE7) else GlassPalette.SubtleFill)
                                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                if (active) "ACTIVE" else "INACTIVE",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (active) Color(0xFF15803D) else GlassPalette.DarkMuted
                                            )
                                        }
                                    }
                                    if (token.isNotBlank()) {
                                        Text(
                                            "${defaultApiBaseUrl().substringBefore("/api")}/public/tournament/$token",
                                            fontSize = 11.sp,
                                            color = GlassPalette.ElectricBlue,
                                            modifier = Modifier.clickable {
                                                platformNavigator.openUrl("${defaultApiBaseUrl().substringBefore("/api")}/public/tournament/$token")
                                            }
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    operationsRepository.postPath("/api/v1/tournament-management/$id/share-link?regenerate=${if (active) "true" else "false"}", emptyMap())
                                                        .onSuccess {
                                                            snackbar.showSnackbar(if (active) "Link regenerated" else "Share link activated")
                                                            loadLink(id)
                                                        }.onFailure { snackbar.showSnackbar(it.message ?: "Action failed") }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = GlassPalette.ElectricBlue),
                                            modifier = Modifier.weight(1f)
                                        ) { Text(if (active) "Regenerate" else "Activate", color = Color.White, fontWeight = FontWeight.Bold) }
                                        if (active) {
                                            OutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        operationsRepository.deletePath("/api/v1/tournament-management/$id/share-link")
                                                            .onSuccess {
                                                                snackbar.showSnackbar("Link deactivated")
                                                                loadLink(id)
                                                            }
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Deactivate", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    operationsRepository.postPath("/api/v1/tournament-management/$id/notify", emptyMap())
                                                        .onSuccess { snackbar.showSnackbar("Users notified") }
                                                        .onFailure { snackbar.showSnackbar(it.message ?: "Notify failed") }
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Notify Users", color = GlassPalette.ElectricBlue, fontSize = 12.sp) }
                                        OutlinedButton(
                                            onClick = {
                                                platformNavigator.openUrl("${defaultApiBaseUrl()}/api/v1/tournament-management/$id/registrations/export")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Export CSV", color = GlassPalette.ElectricBlue, fontSize = 12.sp) }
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
