package com.academymanager.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.text.font.FontWeight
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
import com.academymanager.core.ui.theme.ThemeController
import com.academymanager.core.ui.theme.supportsBlurEffect

/**
 * Brand glass palette. Names describe the light-mode role; each color is theme-aware and
 * switches with [ThemeController.isDarkMode], so screens that read these values get the
 * dark variant with no per-screen changes.
 *
 * Dark mode keeps the brand electric blue and builds its canvas from the existing
 * obsidian/slate/navy tones.
 */
object GlassPalette {
    val isDark: Boolean get() = ThemeController.isDarkMode

    private fun pick(light: Color, dark: Color): Color = if (isDark) dark else light

    // Fixed brand tones (used for hero gradients that look the same in both modes).
    val SlateBlack = Color(0xFF0B1324)
    val DeepNavy = Color(0xFF111C38)
    val DeepBlue = Color(0xFF1D4ED8)
    val SkyGlow = Color(0xFF60A5FA)

    /** Primary text / icons. Near-black on light, near-white on dark. */
    val ObsidianBlack: Color get() = pick(Color(0xFF05070E), Color(0xFFFFFFFF))
    /** Brand accent: buttons, links, selected state. Slightly lifted on dark for contrast. */
    val ElectricBlue: Color get() = pick(Color(0xFF2563EB), Color(0xFF3B82F6))
    /** Soft blue tint behind chips, pills and icon tiles. */
    val IceBlue: Color get() = pick(Color(0xFFEFF6FF), Color(0xFF162447))
    /** Raised surface (cards, buttons that were white). */
    val PureWhite: Color get() = pick(Color(0xFFFFFFFF), Color(0xFF131D33))
    /** Page / drawer canvas. */
    val CoolWhite: Color get() = pick(Color(0xFFF8FAFC), Color(0xFF0B1324))
    /** Tertiary text, placeholders, chevrons. */
    val MutedSlate: Color get() = pick(Color(0xFF94A3B8), Color(0xFF7C8BA1))
    /** Secondary text. */
    val DarkMuted: Color get() = pick(Color(0xFF64748B), Color(0xFFB4C0D3))
    /** Dividers and 1dp borders. */
    val Hairline: Color get() = pick(Color(0xFFE2E8F0), Color(0xFF26324A))

    // Status tints: pastel chip / banner backgrounds on light, deep tinted glass on dark.
    /** Neutral inset fill (was #F1F5F9). */
    val SubtleFill: Color get() = pick(Color(0xFFF1F5F9), Color(0xFF1A2540))
    val SuccessTint: Color get() = pick(Color(0xFFECFDF5), Color(0xFF0E2A22))
    val TealTint: Color get() = pick(Color(0xFFCCFBF1), Color(0xFF0D2B2E))
    val CyanTint: Color get() = pick(Color(0xFFCFFAFE), Color(0xFF0C2A33))
    val SkyTint: Color get() = pick(Color(0xFFE0F2FE), Color(0xFF0F2740))
    val DangerTint: Color get() = pick(Color(0xFFFEF2F2), Color(0xFF2A1218))
    val DangerTintStrong: Color get() = pick(Color(0xFFFEE2E2), Color(0xFF3A161D))
    val DangerBorder: Color get() = pick(Color(0xFFFECACA), Color(0xFF5B1F27))
    val DangerText: Color get() = pick(Color(0xFFB91C1C), Color(0xFFF87171))
    val WarningTint: Color get() = pick(Color(0xFFFEF3C7), Color(0xFF2D2210))
    val WarningTintSoft: Color get() = pick(Color(0xFFFFFBEB), Color(0xFF2A2012))
    val OrangeTint: Color get() = pick(Color(0xFFFFF7ED), Color(0xFF2E1D10))
    val WarningBorder: Color get() = pick(Color(0xFFFDE68A), Color(0xFF5C4314))
    val WarningText: Color get() = pick(Color(0xFF92400E), Color(0xFFFBBF24))
    val PurpleTint: Color get() = pick(Color(0xFFF3E8FF), Color(0xFF23173D))
    val PurpleAccent: Color get() = pick(Color(0xFF7C3AED), Color(0xFF8B5CF6))

    /** Canvas gradient stops for [LightGlassBackdrop]. */
    internal val canvasStops: List<Color>
        get() = if (isDark) {
            listOf(Color(0xFF05070E), SlateBlack, DeepNavy)
        } else {
            listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC), Color(0xFFF1F5F9))
        }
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

    val blurModifier = if (supportsBlurEffect()) {
        Modifier.blur(radius = 44.dp)
    } else {
        Modifier
    }
    // Orbs glow a little brighter against the dark canvas.
    val orbBoost = if (GlassPalette.isDark) 1.5f else 1f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = GlassPalette.canvasStops)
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
                                GlassPalette.ElectricBlue.copy(alpha = 0.28f * orbBoost),
                                GlassPalette.SkyGlow.copy(alpha = 0.12f * orbBoost),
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
                                GlassPalette.SkyGlow.copy(alpha = 0.30f * orbBoost),
                                GlassPalette.ElectricBlue.copy(alpha = 0.08f * orbBoost),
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
                                GlassPalette.ElectricBlue.copy(alpha = 0.20f * orbBoost),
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
    // On dark the specular highlights are dimmed so the bubbles read as glass, not white discs.
    val k = if (GlassPalette.isDark) 0.28f else 1f
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.65f * k),
                        GlassPalette.SkyGlow.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.10f * k)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.90f * k),
                        GlassPalette.SkyGlow.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.25f * k)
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
    val blurModifier = if (supportsBlurEffect()) {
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
                        Color(0xFF05070E),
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
    isDark: Boolean = GlassPalette.isDark,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                // Solid-enough navy glass so form cards read clearly over the dark backdrop.
                Color(0xFF1A2540).copy(alpha = 0.94f),
                Color(0xFF131D33).copy(alpha = 0.88f)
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
    focusedContainerColor = if (GlassPalette.isDark) GlassPalette.PureWhite else Color.White.copy(alpha = 0.94f),
    unfocusedContainerColor = if (GlassPalette.isDark) GlassPalette.PureWhite.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.78f),
    disabledContainerColor = if (GlassPalette.isDark) GlassPalette.PureWhite.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.6f)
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

/**
 * Small circle-pill theme toggle button (52.dp x 28.dp).
 * Features a sliding circular thumb containing Sun/Moon glyphs that animates smoothly on tap.
 * Reads and toggles [ThemeController.isDarkMode].
 */
@Composable
fun SmallThemeModePillButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = { ThemeController.setDarkMode(!ThemeController.isDarkMode) }
) {
    val isDark = ThemeController.isDarkMode
    val thumbFraction by animateFloatAsState(
        targetValue = if (isDark) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "smallThemeThumb"
    )
    val pill = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .width(52.dp)
            .height(28.dp)
            .clip(pill)
            .background(if (isDark) GlassPalette.DeepBlue else GlassPalette.IceBlue)
            .border(
                1.dp,
                if (isDark) GlassPalette.ElectricBlue.copy(alpha = 0.5f) else GlassPalette.ElectricBlue.copy(alpha = 0.25f),
                pill
            )
            .clickable(onClick = onClick)
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val maxOffset = 24.dp
        val thumbOffset = maxOffset * thumbFraction

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF38BDF8), GlassPalette.ElectricBlue)
                        } else {
                            listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)
                        }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(12.dp)) {
                if (isDark) {
                    drawMoonGlyph(Color.White)
                } else {
                    drawSunGlyph(Color.White)
                }
            }
        }
    }
}

/** Alias for [SmallThemeModePillButton] */
@Composable
fun ThemeModeCirclePillButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = { ThemeController.setDarkMode(!ThemeController.isDarkMode) }
) = SmallThemeModePillButton(modifier = modifier, onClick = onClick)

/**
 * Pill-shaped Light / Dark segmented toggle with a sliding electric-blue thumb.
 * Reads and writes [ThemeController], so the choice is applied app-wide and persisted.
 */
@Composable
fun ThemeModePillToggle(modifier: Modifier = Modifier) {
    val isDark = ThemeController.isDarkMode
    val thumbFraction by animateFloatAsState(
        targetValue = if (isDark) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "themeThumb"
    )
    val pill = RoundedCornerShape(50)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(pill)
            .background(GlassPalette.IceBlue)
            .border(1.dp, GlassPalette.ElectricBlue.copy(alpha = 0.22f), pill)
            .padding(4.dp)
            .selectableGroup()
    ) {
        val segmentWidth = maxWidth / 2

        // Sliding thumb
        Box(
            modifier = Modifier
                .offset(x = segmentWidth * thumbFraction)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(pill)
                .background(
                    Brush.linearGradient(
                        colors = listOf(GlassPalette.ElectricBlue, GlassPalette.DeepBlue)
                    )
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            ThemeSegment(
                label = "Light",
                selected = !isDark,
                isSun = true,
                modifier = Modifier.weight(1f),
                onClick = { ThemeController.setDarkMode(false) }
            )
            ThemeSegment(
                label = "Dark",
                selected = isDark,
                isSun = false,
                modifier = Modifier.weight(1f),
                onClick = { ThemeController.setDarkMode(true) }
            )
        }
    }
}

@Composable
private fun ThemeSegment(
    label: String,
    selected: Boolean,
    isSun: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else GlassPalette.DarkMuted,
        animationSpec = tween(durationMillis = 220),
        label = "themeSegmentColor"
    )
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            if (isSun) drawSunGlyph(contentColor) else drawMoonGlyph(contentColor)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}

private fun DrawScope.drawSunGlyph(color: Color) {
    val c = center
    val r = size.minDimension * 0.22f
    drawCircle(color = color, radius = r, center = c)
    val inner = size.minDimension * 0.34f
    val outer = size.minDimension * 0.48f
    val stroke = size.minDimension * 0.09f
    for (i in 0 until 8) {
        val a = i * (kotlin.math.PI / 4.0)
        val cos = kotlin.math.cos(a).toFloat()
        val sin = kotlin.math.sin(a).toFloat()
        drawLine(
            color = color,
            start = Offset(c.x + cos * inner, c.y + sin * inner),
            end = Offset(c.x + cos * outer, c.y + sin * outer),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMoonGlyph(color: Color) {
    val r = size.minDimension * 0.44f
    val moon = Path().apply {
        addOval(Rect(center = center, radius = r))
    }
    val cutout = Path().apply {
        addOval(Rect(center = Offset(center.x + r * 0.55f, center.y - r * 0.45f), radius = r * 0.85f))
    }
    drawPath(path = Path.combine(PathOperation.Difference, moon, cutout), color = color)
}

@Composable
fun GlassGradientHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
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
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            actions()
        }
    }
}
