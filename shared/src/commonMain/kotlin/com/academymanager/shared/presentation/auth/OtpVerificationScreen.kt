package com.academymanager.shared.presentation.auth

import com.academymanager.shared.platform.rememberPlatformActivityRef
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.domain.model.UserRole
import kotlinx.coroutines.delay

@Composable
fun OtpVerificationScreen(
    onBack: () -> Unit,
    onAuthSuccess: (UserRole) -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val activity = rememberPlatformActivityRef()
    val focusManager = LocalFocusManager.current

    var otpCode by rememberSaveable { mutableStateOf("") }
    var secondsRemaining by rememberSaveable { mutableIntStateOf(60) }
    var timerTrigger by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(timerTrigger) {
        secondsRemaining = 60
        while (secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining -= 1
        }
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.Success -> onAuthSuccess(state.role)
            else -> Unit
        }
    }

    val isVerifying = uiState is AuthUiState.VerifyingOtp || uiState is AuthUiState.SendingOtp
    val errorMsg = (uiState as? AuthUiState.Error)?.msg
    val phoneDisplay = viewModel.getLastPhoneNumber().ifBlank { "+91 ••••••••••" }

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
                            onClick = {
                                viewModel.resetToPhoneEntry()
                                onBack()
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Verify OTP",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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
                            Text(
                                text = "Enter Verification Code",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlassPalette.ObsidianBlack
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "We sent a 6-digit OTP to $phoneDisplay",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GlassPalette.DarkMuted,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            BasicTextField(
                                value = otpCode,
                                onValueChange = { input ->
                                    val filtered = input.filter { it.isDigit() }.take(6)
                                    otpCode = filtered
                                    if (errorMsg != null) {
                                        viewModel.clearError()
                                    }
                                },
                                enabled = !isVerifying,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        if (otpCode.length == 6) {
                                            viewModel.verifyOtp(otpCode)
                                        }
                                    }
                                ),
                                decorationBox = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                    ) {
                                        repeat(6) { index ->
                                            val char = otpCode.getOrNull(index)?.toString() ?: ""
                                            val isFocused = otpCode.length == index
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 42.dp, height = 52.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                                                    .border(
                                                        width = if (isFocused) 2.dp else 1.dp,
                                                        color = when {
                                                            errorMsg != null -> Color(0xFFDC2626)
                                                            isFocused -> GlassPalette.ElectricBlue
                                                            char.isNotEmpty() -> GlassPalette.ElectricBlue.copy(alpha = 0.65f)
                                                            else -> GlassPalette.Hairline
                                                        },
                                                        shape = RoundedCornerShape(12.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = char,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GlassPalette.ObsidianBlack
                                                )
                                            }
                                        }
                                    }
                                }
                            )

                            if (errorMsg != null) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    color = Color(0xFFDC2626).copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = errorMsg,
                                        color = Color(0xFFDC2626),
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.verifyOtp(otpCode)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                enabled = !isVerifying && otpCode.length == 6,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GlassPalette.ElectricBlue,
                                    contentColor = Color.White
                                )
                            ) {
                                if (isVerifying) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.5.dp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Verifying...")
                                } else {
                                    Text(
                                        text = "Verify",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (secondsRemaining > 0) {
                                Text(
                                    text = "Resend OTP in ${secondsRemaining}s",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GlassPalette.DarkMuted
                                )
                            } else {
                                TextButton(
                                    onClick = {
                                        if (activity != null) {
                                            otpCode = ""
                                            viewModel.resendOtp(activity)
                                            timerTrigger += 1
                                        }
                                    },
                                    enabled = !isVerifying && activity != null
                                ) {
                                    Text(
                                        text = "Resend OTP",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = GlassPalette.ElectricBlue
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
