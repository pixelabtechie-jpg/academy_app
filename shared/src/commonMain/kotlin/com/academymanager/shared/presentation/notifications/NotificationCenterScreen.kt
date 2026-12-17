package com.academymanager.shared.presentation.notifications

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.GlassPullToRefreshBox
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.StatusBadge
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.core.ui.theme.AcademyBlue
import com.academymanager.core.ui.theme.AcademyGreen
import com.academymanager.core.ui.theme.AcademyOrange
import com.academymanager.core.common.toFormattedDate
import com.academymanager.domain.model.AppNotification
import com.academymanager.domain.model.UserRole

private val roleFilters = listOf(
    "ALL" to "All",
    "PARENT" to "Parents",
    "COACH" to "Coaches",
    "OWNER" to "Owners"
)

@Composable
fun NotificationCenterScreen(
    onBack: () -> Unit,
    viewModel: NotificationViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSendDialog by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteNotification by remember { mutableStateOf<AppNotification?>(null) }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearActionMessage()
        }
    }

    LaunchedEffect(uiState.error) {
        if (uiState.notifications.isNotEmpty()) {
            uiState.error?.let { error ->
                snackbarHostState.showSnackbar(error)
                viewModel.clearError()
            }
        }
    }

    LightGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (uiState.userRole == UserRole.OWNER) {
                    FloatingActionButton(
                        onClick = { showSendDialog = true },
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Send Notification"
                        )
                    }
                }
            }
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
                        .background(Brush.horizontalGradient(listOf(GlassPalette.DeepNavy, GlassPalette.ElectricBlue)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                        Text(
                            text = "Notifications",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.refresh() },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh notifications",
                                tint = Color.White
                            )
                        }
                    }
                }

                if (uiState.userRole == UserRole.OWNER) {
                    RoleFilterRow(
                        selectedFilter = uiState.selectedRoleFilter,
                        onFilterSelected = viewModel::setRoleFilter
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        uiState.isLoading -> LoadingScreen()
                        uiState.error != null && uiState.notifications.isEmpty() -> ErrorScreen(
                            message = uiState.error ?: "Unable to load notifications",
                            onRetry = { viewModel.refresh() }
                        )
                        uiState.filteredNotifications.isEmpty() -> EmptyState(
                            icon = "🔔",
                            title = "No Notifications",
                            subtitle = if (uiState.userRole == UserRole.OWNER) {
                                "Tap + to send an announcement to coaches or parents."
                            } else {
                                "You're all caught up! Academy announcements will appear here."
                            }
                        )
                        else -> GlassPullToRefreshBox(
                            isRefreshing = uiState.isLoading,
                            onRefresh = { viewModel.refresh() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = uiState.filteredNotifications,
                                    key = { it.id.ifBlank { "${it.title}_${it.timestamp}" } }
                                ) { notification ->
                                    NotificationCard(
                                        notification = notification,
                                        canDelete = uiState.userRole == UserRole.OWNER,
                                        onDeleteClick = { pendingDeleteNotification = notification }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSendDialog) {
        SendNotificationDialog(
            isSending = uiState.isSending,
            onDismiss = { showSendDialog = false },
            onSend = { title, body, targetRole ->
                viewModel.sendNotification(
                    title = title,
                    body = body,
                    targetRole = targetRole,
                    onSuccess = { showSendDialog = false }
                )
            }
        )
    }

    pendingDeleteNotification?.let { notif ->
        AlertDialog(
            onDismissRequest = { pendingDeleteNotification = null },
            containerColor = GlassPalette.PureWhite,
            title = { Text("Delete Notification", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
            text = { Text("Are you sure you want to delete \"${notif.title}\"?", color = GlassPalette.DarkMuted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteNotification(notif.id)
                        pendingDeleteNotification = null
                    }
                ) {
                    Text("Delete", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteNotification = null }) {
                    Text("Cancel", color = GlassPalette.DarkMuted)
                }
            }
        )
    }
}

@Composable
private fun RoleFilterRow(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        roleFilters.forEach { (key, label) ->
            val selected = selectedFilter == key
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.85f))
                    .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                    .clickable { onFilterSelected(key) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) Color.White else GlassPalette.ObsidianBlack
                )
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: AppNotification,
    canDelete: Boolean,
    onDeleteClick: () -> Unit
) {
    val badgeColor = roleBadgeColor(notification.targetRole)
    val badgeLabel = roleBadgeLabel(notification.targetRole)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        alpha = 0.88f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title.ifBlank { "Announcement" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.ObsidianBlack,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = badgeLabel, color = badgeColor)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = notification.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlassPalette.ObsidianBlack.copy(alpha = 0.82f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.timestamp.toFormattedDate("dd MMM yyyy, hh:mm a"),
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassPalette.DarkMuted
                    )

                    if (canDelete && notification.id.isNotBlank()) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete notification",
                                tint = Color(0xFFDC2626).copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SendNotificationDialog(
    isSending: Boolean,
    onDismiss: () -> Unit,
    onSend: (title: String, body: String, targetRole: String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var targetRole by rememberSaveable { mutableStateOf("ALL") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSending) onDismiss() },
        containerColor = GlassPalette.PureWhite,
        title = { Text("Send Announcement", fontWeight = FontWeight.Bold, color = GlassPalette.ObsidianBlack) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text("Title") },
                    singleLine = true,
                    enabled = !isSending,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = {
                        body = it
                        validationError = null
                    },
                    label = { Text("Message") },
                    minLines = 3,
                    maxLines = 5,
                    enabled = !isSending,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Target Audience",
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassPalette.DarkMuted
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roleFilters.forEach { (key, label) ->
                        val selected = targetRole == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) GlassPalette.ElectricBlue else GlassPalette.SubtleFill)
                                .border(1.dp, if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline, RoundedCornerShape(50))
                                .clickable(enabled = !isSending) { targetRole = key }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else GlassPalette.ObsidianBlack
                            )
                        }
                    }
                }

                validationError?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDC2626)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        title.isBlank() -> validationError = "Please enter a title"
                        body.isBlank() -> validationError = "Please enter a message"
                        else -> onSend(title, body, targetRole)
                    }
                },
                enabled = !isSending,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White
                )
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSending
            ) {
                Text("Cancel", color = GlassPalette.DarkMuted)
            }
        }
    )
}

private fun roleBadgeColor(targetRole: String): Color = when (targetRole.uppercase()) {
    "PARENT" -> AcademyGreen
    "COACH" -> AcademyOrange
    "OWNER" -> AcademyBlue
    else -> AcademyBlue
}

private fun roleBadgeLabel(targetRole: String): String = when (targetRole.uppercase()) {
    "PARENT" -> "Parents"
    "COACH" -> "Coaches"
    "OWNER" -> "Owners"
    else -> "All"
}
