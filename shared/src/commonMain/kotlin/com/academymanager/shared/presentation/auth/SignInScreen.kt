package com.academymanager.shared.presentation.auth

import com.academymanager.shared.platform.rememberPlatformActivityRef
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop
import com.academymanager.core.ui.components.SmallThemeModePillButton
import com.academymanager.domain.model.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    onOtpSent: () -> Unit,
    onGetStartedClick: () -> Unit,
    onAuthSuccess: (UserRole) -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val activity = rememberPlatformActivityRef()

    var identifier by remember(selectedTab) { mutableStateOf("") }
    var password by remember(selectedTab) { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var showOtpSheet by remember { mutableStateOf(false) }
    var otpPhone by remember { mutableStateOf("") }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.OtpSent -> {
                showOtpSheet = false
                onOtpSent()
            }
            is AuthUiState.Success -> {
                onAuthSuccess(state.role)
            }
            else -> Unit
        }
    }

    val isLoading = uiState is AuthUiState.SigningIn || uiState is AuthUiState.SendingOtp

    LightGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Editorial Brand Header on Crisp White Canvas
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GlassPalette.IceBlue)
                            .border(
                                1.dp,
                                GlassPalette.ElectricBlue.copy(alpha = 0.25f),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = GlassPalette.ElectricBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ACADEMY MANAGER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = GlassPalette.ElectricBlue
                        )
                    }

                    SmallThemeModePillButton()
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = buildAnnotatedString {
                        append("Sign in to\n")
                        withStyle(SpanStyle(color = GlassPalette.ElectricBlue)) {
                            append("your academy.")
                        }
                    },
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 40.sp,
                    color = GlassPalette.ObsidianBlack
                )

                Spacer(modifier = Modifier.height(8.dp))

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) {
                            if (forward) it / 3 else -it / 3
                        } + fadeIn(tween(260))) togetherWith
                            (slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) {
                                if (forward) -it / 3 else it / 3
                            } + fadeOut(tween(200)))
                    },
                    label = "role_subtitle"
                ) { tab ->
                    val roleSubtitle = when (tab) {
                        LoginRoleTab.COACH_OWNER -> "Manage batches, attendance, and academy growth."
                        LoginRoleTab.STUDENT -> "Track your training schedule and progress."
                        LoginRoleTab.PARENT -> "Stay synced with your child's attendance and fees."
                    }
                    Text(
                        text = roleSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlassPalette.DarkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Horizontal Segmented Pill Switcher with Smooth Sliding Blue Indicator
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassPalette.PureWhite.copy(alpha = 0.78f))
                    .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(16.dp))
                    .padding(4.dp)
            ) {
                val tabWidth = maxWidth / LoginRoleTab.entries.size
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedTab.ordinal,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "sliding_pill"
                )

                // Sliding active pill
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassPalette.ElectricBlue)
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    LoginRoleTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        val pillText by animateColorAsState(
                            targetValue = if (selected) Color.White else GlassPalette.DarkMuted,
                            animationSpec = tween(220),
                            label = "tab_text"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectLoginTab(tab) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = pillText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Clean Frosted White Glass Card with Animated Role Content
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                alpha = 0.78f
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) {
                            if (forward) it / 2 else -it / 2
                        } + fadeIn(tween(280))) togetherWith
                            (slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) {
                                if (forward) -it / 2 else it / 2
                            } + fadeOut(tween(200)))
                    },
                    label = "role_card_content"
                ) { activeTab ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    val (fieldLabel, placeholder, leadingIcon, kbType) = when (activeTab) {
                        LoginRoleTab.COACH_OWNER -> Quad(
                            "EMAIL ADDRESS",
                            "owner@academy.com",
                            Icons.Default.Email,
                            KeyboardType.Email
                        )
                        LoginRoleTab.STUDENT -> Quad(
                            "PHONE OR EMAIL",
                            "Your phone or email",
                            Icons.Default.Person,
                            KeyboardType.Text
                        )
                        LoginRoleTab.PARENT -> Quad(
                            "PHONE NUMBER",
                            "Enter your phone number",
                            Icons.Default.Phone,
                            KeyboardType.Phone
                        )
                    }

                    Text(
                        text = fieldLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LightGlassTextField(
                        value = identifier,
                        onValueChange = {
                            identifier = it
                            viewModel.clearError()
                        },
                        placeholder = placeholder,
                        leadingIcon = leadingIcon,
                        keyboardType = kbType,
                        imeAction = ImeAction.Next
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "PASSWORD",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GlassPalette.DarkMuted,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            viewModel.clearError()
                        },
                        placeholder = { Text("Enter password", color = GlassPalette.MutedSlate) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = GlassPalette.ElectricBlue
                            )
                        },
                        trailingIcon = {
                            TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                Text(
                                    text = if (passwordVisible) "Hide" else "Show",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GlassPalette.ElectricBlue
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GlassPalette.ElectricBlue,
                            unfocusedBorderColor = GlassPalette.Hairline,
                            focusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.90f),
                            unfocusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.65f),
                            focusedTextColor = GlassPalette.ObsidianBlack,
                            unfocusedTextColor = GlassPalette.ObsidianBlack,
                            cursorColor = GlassPalette.ElectricBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState is AuthUiState.Error) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = (uiState as AuthUiState.Error).msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Primary Blue Button
                    Button(
                        onClick = { viewModel.loginWithPassword(identifier, password, selectedTab) },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassPalette.ElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (uiState is AuthUiState.SigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = "Sign In",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = GlassPalette.Hairline)
                        Text(
                            text = "  OR  ",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassPalette.DarkMuted
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = GlassPalette.Hairline)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Secondary White Button with Blue Border & Text
                    OutlinedButton(
                        onClick = { showOtpSheet = true },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, GlassPalette.ElectricBlue.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = GlassPalette.PureWhite,
                            contentColor = GlassPalette.ElectricBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Quick OTP Login",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (activeTab != LoginRoleTab.COACH_OWNER) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = GlassPalette.ElectricBlue,
                                modifier = Modifier
                                    .size(15.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeTab == LoginRoleTab.STUDENT) {
                                    "Your coach sets your password when adding you to the academy."
                                } else {
                                    "Default password is your registered phone number."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = GlassPalette.DarkMuted
                            )
                        }
                    }
                }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bottom Signup Link
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (selectedTab == LoginRoleTab.COACH_OWNER) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                            .border(1.dp, GlassPalette.Hairline, RoundedCornerShape(50))
                            .clickable { onGetStartedClick() }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "New academy? ",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlassPalette.DarkMuted
                        )
                        Text(
                            text = "Create Workspace →",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = GlassPalette.ElectricBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Text(
                    text = "Powered by Academy Manager",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassPalette.DarkMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // Bottom Sheet for OTP Login
    if (showOtpSheet) {
        ModalBottomSheet(
            onDismissRequest = { showOtpSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = GlassPalette.PureWhite,
            contentColor = GlassPalette.ObsidianBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Quick OTP Login",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ObsidianBlack
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enter your 10-digit mobile number to receive a one-time password.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassPalette.DarkMuted
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = otpPhone,
                    onValueChange = { input ->
                        otpPhone = input.filter { it.isDigit() }.take(10)
                    },
                    label = { Text("Mobile Number", color = GlassPalette.DarkMuted) },
                    prefix = { Text("+91 ", color = GlassPalette.ObsidianBlack, fontWeight = FontWeight.SemiBold) },
                    leadingIcon = {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = GlassPalette.ElectricBlue)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (activity != null) {
                            viewModel.sendOtp(otpPhone, activity)
                        }
                    },
                    enabled = otpPhone.length == 10 && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassPalette.ElectricBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (uiState is AuthUiState.SendingOtp) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Send OTP", fontWeight = FontWeight.Bold)
                    }
                }
                if (selectedTab != LoginRoleTab.COACH_OWNER) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            showOtpSheet = false
                            val role = when (selectedTab) {
                                LoginRoleTab.STUDENT -> UserRole.STUDENT
                                LoginRoleTab.PARENT -> UserRole.PARENT
                                LoginRoleTab.COACH_OWNER -> UserRole.OWNER
                            }
                            onAuthSuccess(role)
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Dev Login (Skip OTP)",
                            color = GlassPalette.DarkMuted,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LightGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType,
    imeAction: ImeAction
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = GlassPalette.MutedSlate) },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = GlassPalette.ElectricBlue
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GlassPalette.ElectricBlue,
            unfocusedBorderColor = GlassPalette.Hairline,
            focusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.90f),
            unfocusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.65f),
            focusedTextColor = GlassPalette.ObsidianBlack,
            unfocusedTextColor = GlassPalette.ObsidianBlack,
            cursorColor = GlassPalette.ElectricBlue
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
