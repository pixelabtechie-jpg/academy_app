package com.academymanager.app.core.ui.components

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object GlassPalette {
    val ObsidianBlack = Color(0xFF05070E)
    val SlateBlack = Color(0xFF0B1324)
    val DeepNavy = Color(0xFF111C38)
    val ElectricBlue = Color(0xFF2563EB)
    val DeepBlue = Color(0xFF1D4ED8)
    val SkyGlow = Color(0xFF60A5FA)
    val IceBlue = Color(0xFFEFF6FF)
    val PureWhite = Color(0xFFFFFFFF)
    val CoolWhite = Color(0xFFF8FAFC)
    val MutedSlate = Color(0xFF94A3B8)
    val DarkMuted = Color(0xFF64748B)
    val Hairline = Color(0xFFE2E8F0)
}

/**
 * Crisp white canvas with animated floating bubbles and hardware-accelerated blur (API 31+)
 * behind razor-sharp foreground UI.
 */
@Composable
fun LightGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bubble_float")
    val floatY1 by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY1"
    )
    val floatY2 by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = -16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY2"
    )
    val floatX by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatX"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(radius = 44.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFF8FAFC),
                        Color(0xFFF1F5F9)
                    )
                )
            )
    ) {
        // Blurred ambient color bubbles layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            // Large top-right electric blue bubble
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .offset(x = (150 + floatX).dp, y = (-50 + floatY1).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GlassPalette.ElectricBlue.copy(alpha = 0.28f),
                                GlassPalette.SkyGlow.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        )
                    )
            )
            // Mid-left sky blue bubble
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .offset(x = (-80 - floatX).dp, y = (230 + floatY2).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GlassPalette.SkyGlow.copy(alpha = 0.30f),
                                GlassPalette.ElectricBlue.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )
            // Bottom-right soft blue-indigo bubble
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .offset(x = (130 + floatX).dp, y = (540 + floatY1).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GlassPalette.ElectricBlue.copy(alpha = 0.20f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Subtle glossy floating glass bubbles (crisp specular rings)
        GlossyBubble(
            size = 76.dp,
            modifier = Modifier.offset(x = (275 + floatX * 0.6f).dp, y = (88 + floatY2 * 0.6f).dp)
        )
        GlossyBubble(
            size = 44.dp,
            modifier = Modifier.offset(x = (24 - floatX * 0.5f).dp, y = (165 + floatY1 * 0.5f).dp)
        )
        GlossyBubble(
            size = 58.dp,
            modifier = Modifier.offset(x = (290 - floatX * 0.5f).dp, y = (610 + floatY2 * 0.5f).dp)
        )

        content()
    }
}

@Composable
private fun GlossyBubble(
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.65f),
                        GlassPalette.SkyGlow.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.90f),
                        GlassPalette.SkyGlow.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.25f)
                    )
                ),
                shape = CircleShape
            )
    )
}

/**
 * Atmospheric dark obsidian-to-blue backdrop with glowing radial orbs.
 */
@Composable
fun DarkGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(radius = 40.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GlassPalette.ObsidianBlack,
                        GlassPalette.SlateBlack,
                        GlassPalette.DeepNavy
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .offset(x = 140.dp, y = (-70).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GlassPalette.ElectricBlue.copy(alpha = 0.48f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .offset(x = (-100).dp, y = 260.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GlassPalette.SkyGlow.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        content()
    }
}

/**
 * True transparent frosted glass card rendered with Column + specular highlight border
 * (zero Surface shadowElevation artifact).
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    alpha: Float = 0.72f,
    isDark: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.06f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = alpha),
                Color.White.copy(alpha = (alpha - 0.16f).coerceAtLeast(0.35f))
            )
        )
    }
    val borderBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.40f),
                GlassPalette.SkyGlow.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.10f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.98f),
                GlassPalette.SkyGlow.copy(alpha = 0.42f),
                Color.White.copy(alpha = 0.55f)
            )
        )
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.2.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Transparent dark-surface frosted glass container.
 */
@Composable
fun DarkGlassBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    alpha: Float = 0.12f,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = alpha))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.45f),
                        GlassPalette.SkyGlow.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.10f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

@Composable
fun glassTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = GlassPalette.ObsidianBlack,
    unfocusedTextColor = GlassPalette.ObsidianBlack,
    disabledTextColor = GlassPalette.ObsidianBlack,
    cursorColor = GlassPalette.ElectricBlue,
    focusedBorderColor = GlassPalette.ElectricBlue,
    unfocusedBorderColor = GlassPalette.Hairline,
    focusedLabelColor = GlassPalette.ElectricBlue,
    unfocusedLabelColor = GlassPalette.DarkMuted,
    focusedPlaceholderColor = GlassPalette.MutedSlate,
    unfocusedPlaceholderColor = GlassPalette.MutedSlate,
    focusedContainerColor = Color.White.copy(alpha = 0.94f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.78f)
)

/**
 * Material-style Wallet / Payment ImageVector icon (avoids needing material-icons-extended).
 */
val WalletPaymentIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "WalletPayment",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(21f, 18f)
            verticalLineTo(19f)
            curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f)
            horizontalLineTo(5f)
            curveTo(3.89f, 21f, 3f, 20.1f, 3f, 19f)
            verticalLineTo(5f)
            curveTo(3f, 3.9f, 3.89f, 3f, 5f, 3f)
            horizontalLineTo(19f)
            curveTo(20.1f, 3f, 21f, 3.9f, 21f, 5f)
            verticalLineTo(6f)
            horizontalLineTo(12f)
            curveTo(10.89f, 6f, 10f, 6.9f, 10f, 8f)
            verticalLineTo(16f)
            curveTo(10f, 17.1f, 10.89f, 18f, 12f, 18f)
            horizontalLineTo(21f)
            close()
            moveTo(12f, 16f)
            horizontalLineTo(22f)
            verticalLineTo(8f)
            horizontalLineTo(12f)
            verticalLineTo(16f)
            close()
            moveTo(16f, 13.5f)
            curveTo(15.17f, 13.5f, 14.5f, 12.83f, 14.5f, 12f)
            curveTo(14.5f, 11.17f, 15.17f, 10.5f, 16f, 10.5f)
            curveTo(16.83f, 10.5f, 17.5f, 11.17f, 17.5f, 12f)
            curveTo(17.5f, 12.83f, 16.83f, 13.5f, 16f, 13.5f)
            close()
        }
    }.build()
}
