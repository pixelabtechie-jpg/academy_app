package com.academymanager.shared.presentation.fees

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.ErrorScreen
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.LoadingScreen
import com.academymanager.core.ui.components.StatusBadge
import com.academymanager.core.ui.components.glassTextFieldColors
import com.academymanager.core.ui.theme.AcademyGreen
import com.academymanager.shared.util.toColor
import com.academymanager.core.common.toFormattedDate
import com.academymanager.shared.util.toLabel
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.model.Student

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeeDetailScreen(
    feeId: String,
    onBack: () -> Unit,
    viewModel: FeeViewModel = koinViewModel()
) {
    val uiState by viewModel.detailUiState.collectAsState()
    var showPaymentSheet by remember { mutableStateOf(false) }

    LaunchedEffect(feeId) {
        viewModel.loadFeeDetail(feeId)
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
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Invoice Details",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (val state = uiState) {
                        is FeeDetailUiState.Loading -> LoadingScreen()
                        is FeeDetailUiState.Error -> ErrorScreen(
                            message = state.message,
                            onRetry = { viewModel.loadFeeDetail(feeId) }
                        )
                        is FeeDetailUiState.Loaded -> {
                            FeeDetailContent(
                                invoice = state.invoice,
                                student = state.student,
                                canPay = state.canPay,
                                onPayClick = {
                                    viewModel.resetPaymentState()
                                    showPaymentSheet = true
                                }
                            )

                            if (showPaymentSheet && state.canPay) {
                                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                                ModalBottomSheet(
                                    onDismissRequest = {
                                        if (state.paymentState !is PaymentState.Processing) {
                                            showPaymentSheet = false
                                            viewModel.resetPaymentState()
                                        }
                                    },
                                    sheetState = sheetState,
                                    containerColor = GlassPalette.PureWhite
                                ) {
                                    RecordPaymentSheetContent(
                                        amount = state.invoice.amount,
                                        paymentState = state.paymentState,
                                        onConfirmPay = { method, reference ->
                                            viewModel.recordPayment(state.invoice.id, method, reference)
                                        },
                                        onRetry = {
                                            viewModel.resetPaymentState()
                                        },
                                        onDone = {
                                            showPaymentSheet = false
                                            viewModel.resetPaymentState()
                                        }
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

@Composable
private fun FeeDetailContent(
    invoice: FeeInvoice,
    student: Student?,
    canPay: Boolean,
    onPayClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Amount & Status Hero Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            alpha = 0.90f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StatusBadge(
                    status = invoice.status.toLabel(),
                    color = invoice.status.toColor()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = formatInr(invoice.amount),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlassPalette.ObsidianBlack
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Invoice #${invoice.id.take(8).uppercase()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassPalette.DarkMuted
                )
            }
        }

        // Invoice Breakdown Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            alpha = 0.88f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Invoice Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack
                )
                HorizontalDivider(color = GlassPalette.Hairline)
                DetailRow(label = "Due Date", value = invoice.dueDate.toFormattedDate())
                DetailRow(label = "Status", value = invoice.status.toLabel())
                invoice.paidAt?.let { paidAtMillis ->
                    DetailRow(
                        label = "Paid On",
                        value = paidAtMillis.toFormattedDate("dd MMM yyyy, hh:mm a")
                    )
                }
            }
        }

        // Student Details Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            alpha = 0.88f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Student Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack
                )
                HorizontalDivider(color = GlassPalette.Hairline)
                DetailRow(
                    label = "Name",
                    value = student?.name ?: "Student (${invoice.studentId.take(8)})"
                )
                if (!student?.phone.isNullOrBlank()) {
                    DetailRow(label = "Phone", value = student!!.phone)
                }
                if (!student?.emergencyContact.isNullOrBlank()) {
                    DetailRow(label = "Emergency Contact", value = student!!.emergencyContact)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Action area
        if (invoice.status == FeeStatus.PAID) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AcademyGreen.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = AcademyGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "This invoice has been paid in full",
                        style = MaterialTheme.typography.titleSmall,
                        color = AcademyGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else if (canPay) {
            Button(
                onClick = onPayClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Pay ${formatInr(invoice.amount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                alpha = 0.85f
            ) {
                Text(
                    text = "Pending payment from parent",
                    style = MaterialTheme.typography.titleSmall,
                    color = GlassPalette.DarkMuted,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = GlassPalette.DarkMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = GlassPalette.ObsidianBlack
        )
    }
}

@Composable
private fun RecordPaymentSheetContent(
    amount: Double,
    paymentState: PaymentState,
    onConfirmPay: (PaymentMethod, reference: String) -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI) }
    var referenceNote by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        AnimatedContent(
            targetState = paymentState,
            label = "payment_sheet_state"
        ) { state ->
            when (state) {
                is PaymentState.Idle -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Select Payment Method",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.ObsidianBlack
                        )
                        Text(
                            text = "Amount payable: ${formatInr(amount)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GlassPalette.ElectricBlue,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        PaymentMethod.entries.forEach { method ->
                            val isSelected = selectedMethod == method
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedMethod = method },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) GlassPalette.ElectricBlue else GlassPalette.Hairline
                                ),
                                color = if (isSelected) GlassPalette.IceBlue else GlassPalette.PureWhite
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = method.icon,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = method.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = GlassPalette.ObsidianBlack
                                        )
                                        Text(
                                            text = method.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GlassPalette.DarkMuted
                                        )
                                    }
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedMethod = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = GlassPalette.ElectricBlue)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = referenceNote,
                            onValueChange = { referenceNote = it },
                            label = {
                                Text(
                                    when (selectedMethod) {
                                        PaymentMethod.UPI -> "UPI ID (optional)"
                                        PaymentMethod.CARD -> "Last 4 digits (optional)"
                                        PaymentMethod.CASH -> "Receipt note (optional)"
                                        PaymentMethod.CHEQUE -> "Cheque number (optional)"
                                    }
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = { onConfirmPay(selectedMethod, referenceNote.trim()) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassPalette.ElectricBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = "Confirm & Pay ${formatInr(amount)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                is PaymentState.Processing -> {
                    val pulseTransition = rememberInfiniteTransition(label = "pulse")
                    val scale by pulseTransition.animateFloat(
                        initialValue = 0.92f,
                        targetValue = 1.08f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulse_scale"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(64.dp)
                                .scale(scale),
                            strokeWidth = 5.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Processing ${state.method.label} Payment...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Please wait while we confirm your ${formatInr(amount)} payment",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is PaymentState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Payment Successful",
                            tint = AcademyGreen,
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            text = "Payment Successful!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = AcademyGreen
                        )
                        Text(
                            text = "${formatInr(amount)} paid via ${state.method.label}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onDone,
                            colors = ButtonDefaults.buttonColors(containerColor = AcademyGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Done", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                is PaymentState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Payment Failed",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Payment Failed",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDone,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = onRetry,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Try Again")
                            }
                        }
                    }
                }
            }
        }
    }
}
