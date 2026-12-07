package com.academymanager.app.presentation.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.academymanager.core.ui.components.GlassCard
import com.academymanager.core.ui.components.GlassPalette
import com.academymanager.core.ui.components.LightGlassBackdrop

private val AllSportsOptions = listOf(
    "Badminton", "Tennis", "Cricket", "Football", "Basketball",
    "Swimming", "Table Tennis", "Squash", "Pickleball", "Skating",
    "Taekwondo", "Shooting", "Fitness", "Combat", "Kabaddi"
)

private val StudentCountTiers = listOf(
    "Up to 20" to "Starter",
    "21–35" to "Growth",
    "36–50" to "Pro",
    "50+" to "Enterprise"
)

private val ReferralOptions = listOf("Google", "Social Media", "Friend / Referral", "Other")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GetStartedScreen(
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val enquiryState by viewModel.enquiryState.collectAsState()

    var currentStep by remember { mutableIntStateOf(1) }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var academyName by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var selectedSports by remember { mutableStateOf(setOf<String>()) }
    var selectedTier by remember { mutableStateOf("Up to 20") }
    var selectedReferral by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    if (enquiryState is EnquiryUiState.Submitted) {
        AlertDialog(
            onDismissRequest = {
                viewModel.resetEnquiryState()
                onBack()
            },
            containerColor = GlassPalette.PureWhite,
            titleContentColor = GlassPalette.ObsidianBlack,
            textContentColor = GlassPalette.DarkMuted,
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = GlassPalette.ElectricBlue,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("Workspace Request Sent!", fontWeight = FontWeight.Bold) },
            text = {
                Text("Thank you, $fullName! We'll help set up $academyName shortly.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetEnquiryState()
                        onBack()
                    }
                ) {
                    Text("Back to Sign In", color = GlassPalette.ElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    LightGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Minimal Wizard Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (currentStep > 1) {
                            currentStep--
                            localValidationError = null
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GlassPalette.PureWhite.copy(alpha = 0.85f))
                        .border(1.dp, GlassPalette.Hairline, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GlassPalette.ObsidianBlack
                    )
                }

                Text(
                    text = "STEP $currentStep OF 3",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = GlassPalette.ElectricBlue
                )

                Text(
                    text = "Sign in",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = GlassPalette.ElectricBlue,
                    modifier = Modifier.clickable { onBack() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3-Segment Step Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (step in 1..3) {
                    val segColor by animateColorAsState(
                        targetValue = if (step <= currentStep) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                        label = "step_seg_$step"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(segColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            val (stepTitle, stepSubtitle) = when (currentStep) {
                1 -> "Create your\nfounder profile." to "Tell us who will manage the academy."
                2 -> "Configure\nyour academy." to "Add your academy name, city, and sports."
                else -> "Choose scale\n& launch." to "Select your expected student tier."
            }

            Text(
                text = stepTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 34.sp,
                color = GlassPalette.ObsidianBlack
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stepSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = GlassPalette.DarkMuted
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Wizard Step Content inside Clean Frosted White Glass Card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    alpha = 0.78f
                ) {
                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = {
                            val forward = targetState > initialState
                            (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) {
                                if (forward) it / 2 else -it / 2
                            } + fadeIn(tween(260))) togetherWith
                                (slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) {
                                    if (forward) -it / 2 else it / 2
                                } + fadeOut(tween(200)))
                        },
                        label = "wizard_step"
                    ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (step) {
                            1 -> {
                                WizardLabel("FULL NAME *")
                                WizardTextField(
                                    value = fullName,
                                    onValueChange = {
                                        fullName = it
                                        localValidationError = null
                                    },
                                    placeholder = "Your full name",
                                    leadingIcon = Icons.Default.Person
                                )
                                WizardLabel("PHONE NUMBER *")
                                WizardTextField(
                                    value = phone,
                                    onValueChange = {
                                        phone = it.filter { c -> c.isDigit() }.take(10)
                                        localValidationError = null
                                    },
                                    placeholder = "10-digit mobile number",
                                    leadingIcon = Icons.Default.Phone,
                                    keyboardType = KeyboardType.Phone
                                )
                                WizardLabel("EMAIL (OPTIONAL)")
                                WizardTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    placeholder = "you@academy.com",
                                    leadingIcon = Icons.Default.Email,
                                    keyboardType = KeyboardType.Email
                                )
                            }

                            2 -> {
                                WizardLabel("ACADEMY NAME *")
                                WizardTextField(
                                    value = academyName,
                                    onValueChange = {
                                        academyName = it
                                        localValidationError = null
                                    },
                                    placeholder = "e.g. Apex Sports Academy",
                                    leadingIcon = Icons.Default.Home
                                )
                                WizardLabel("CITY")
                                WizardTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    placeholder = "e.g. Bengaluru",
                                    leadingIcon = Icons.Default.LocationOn
                                )
                                WizardLabel("SPORTS OFFERED")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AllSportsOptions.forEach { sport ->
                                        LightPillChip(
                                            label = sport,
                                            selected = selectedSports.contains(sport),
                                            onClick = {
                                                selectedSports = if (selectedSports.contains(sport)) {
                                                    selectedSports - sport
                                                } else {
                                                    selectedSports + sport
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            else -> {
                                WizardLabel("EXPECTED STUDENT COUNT")
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StudentCountTiers.forEach { (range, tierName) ->
                                        val selected = selectedTier == range
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    if (selected) GlassPalette.IceBlue
                                                    else GlassPalette.PureWhite.copy(alpha = 0.70f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .clickable { selectedTier = range }
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = range,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.ObsidianBlack
                                            )
                                            Text(
                                                text = tierName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (selected) GlassPalette.ElectricBlue else GlassPalette.DarkMuted
                                            )
                                        }
                                    }
                                }

                                WizardLabel("HOW DID YOU HEAR ABOUT US?")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ReferralOptions.forEach { option ->
                                        LightPillChip(
                                            label = option,
                                            selected = selectedReferral == option,
                                            onClick = { selectedReferral = option }
                                        )
                                    }
                                }

                                WizardLabel("NOTES (OPTIONAL)")
                                OutlinedTextField(
                                    value = message,
                                    onValueChange = { message = it },
                                    placeholder = {
                                        Text("Any specific requirements...", color = GlassPalette.MutedSlate)
                                    },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GlassPalette.ElectricBlue,
                                        unfocusedBorderColor = GlassPalette.Hairline,
                                        focusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.90f),
                                        unfocusedContainerColor = GlassPalette.PureWhite.copy(alpha = 0.65f),
                                        focusedTextColor = GlassPalette.ObsidianBlack,
                                        unfocusedTextColor = GlassPalette.ObsidianBlack
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    }
                }

                val errorText = localValidationError ?: (enquiryState as? EnquiryUiState.Error)?.msg
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Blue CTA Button
            Button(
                onClick = {
                    when (currentStep) {
                        1 -> {
                            when {
                                fullName.isBlank() -> localValidationError = "Please enter your full name."
                                phone.length < 10 -> localValidationError = "Please enter a valid 10-digit phone number."
                                else -> {
                                    localValidationError = null
                                    currentStep = 2
                                }
                            }
                        }
                        2 -> {
                            if (academyName.isBlank()) {
                                localValidationError = "Please enter your academy name."
                            } else {
                                localValidationError = null
                                currentStep = 3
                            }
                        }
                        else -> {
                            viewModel.submitAcademyEnquiry(
                                fullName = fullName,
                                phone = phone,
                                email = email,
                                academyName = academyName,
                                city = city,
                                sports = selectedSports,
                                studentCountTier = selectedTier,
                                referralSource = selectedReferral,
                                message = message
                            )
                        }
                    }
                },
                enabled = enquiryState !is EnquiryUiState.Submitting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlassPalette.ElectricBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (enquiryState is EnquiryUiState.Submitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (currentStep < 3) "Continue" else "Launch Workspace",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (currentStep < 3) Icons.AutoMirrored.Filled.ArrowForward else Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = GlassPalette.DarkMuted,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun WizardTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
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
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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

@Composable
private fun LightPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) GlassPalette.ElectricBlue else GlassPalette.PureWhite.copy(alpha = 0.85f)
            )
            .border(
                1.dp,
                if (selected) GlassPalette.ElectricBlue else GlassPalette.Hairline,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else GlassPalette.ObsidianBlack
        )
    }
}
