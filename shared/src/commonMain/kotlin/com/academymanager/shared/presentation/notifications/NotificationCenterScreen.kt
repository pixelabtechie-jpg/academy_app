package com.academymanager.shared.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.AcademyTopBar
import com.academymanager.core.ui.components.EmptyState
import com.academymanager.core.ui.components.GlassPullToRefreshBox
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.StatusBadge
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

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = "Notifications",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh notifications"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (uiState.userRole == UserRole.OWNER) {
                FloatingActionButton(
                    onClick = { showSendDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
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
                .padding(innerPadding)
        ) {
            if (uiState.userRole == UserRole.OWNER) {
                RoleFilterRow(
                    selectedFilter = uiState.selectedRoleFilter,
                    onFilterSelected = viewModel::setRoleFilter
                )
            }

            when {
                uiState.isLoading -> {
                    LoadingScreen()
                }

                uiState.error != null && uiState.notifications.isEmpty() -> {
                    ErrorScreen(
                        message = uiState.error ?: "Unable to load notifications",
                        onRetry = { viewModel.refresh() }
                    )
                }

                uiState.filteredNotifications.isEmpty() -> {
                    EmptyState(
                        icon = "🔔",
                        title = "No Notifications",
                        subtitle = if (uiState.userRole == UserRole.OWNER) {
                            "Tap + to send an announcement to coaches or parents."
                        } else {
                            "You're all caught up! Academy announcements will appear here."
                        }
                    )
                }

                else -> {
                    GlassPullToRefreshBox(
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
            title = { Text("Delete Notification") },
            text = { Text("Are you sure you want to delete \"${notif.title}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteNotification(notif.id)
                        pendingDeleteNotification = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteNotification = null }) {
                    Text("Cancel")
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        roleFilters.forEach { (key, label) ->
            FilterChip(
                selected = selectedFilter == key,
                onClick = { onFilterSelected(key) },
                label = { Text(label) }
            )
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = badgeLabel, color = badgeColor)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = notification.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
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
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )

                    if (canDelete && notification.id.isNotBlank()) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete notification",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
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
        title = { Text("Send Announcement") },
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
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Target Audience",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roleFilters.forEach { (key, label) ->
                        FilterChip(
                            selected = targetRole == key,
                            onClick = { if (!isSending) targetRole = key },
                            label = { Text(label) }
                        )
                    }
                }

                validationError?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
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
                enabled = !isSending
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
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
                Text("Cancel")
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
