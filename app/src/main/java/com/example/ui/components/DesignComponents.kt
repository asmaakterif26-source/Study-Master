package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.LocalReduceMotion
import com.example.core.StudentZone
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZoneTokens
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium Zone-Adaptive Card with layered 3D pastel depth (Kids),
 * frosted multi-stop glassmorphism (Junior & Advanced), and executive gold-edged panels (Senior).
 */
@Composable
fun ZoneCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalZoneTokens.current
    val reduceMotion = LocalReduceMotion.current
    val shape = RoundedCornerShape(tokens.cardCornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !reduceMotion) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "card_press_scale"
    )

    val borderBrush = if (borderColor != null) {
        Brush.linearGradient(listOf(borderColor, borderColor.copy(alpha = 0.6f)))
    } else if (isPressed && onClick != null) {
        Brush.linearGradient(listOf(tokens.accentGlow, tokens.secondaryAccent))
    } else {
        when (tokens.zone) {
            StudentZone.KIDS -> Brush.linearGradient(
                listOf(tokens.glassBorder, tokens.secondaryAccent.copy(alpha = 0.55f))
            )
            StudentZone.SENIOR -> Brush.linearGradient(
                listOf(tokens.glassBorder, tokens.secondaryAccent.copy(alpha = 0.35f), tokens.glassBorder.copy(alpha = 0.5f))
            )
            else -> Brush.linearGradient(
                listOf(
                    if (tokens.isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.95f),
                    tokens.glassBorder
                )
            )
        }
    }

    val cardFillBrush = if (containerColor != null) {
        Brush.verticalGradient(listOf(containerColor, containerColor.copy(alpha = (containerColor.alpha * 0.92f).coerceIn(0f, 1f))))
    } else {
        Brush.verticalGradient(listOf(tokens.cardGradientTop, tokens.cardGradientBottom))
    }

    val borderWidth = when {
        isPressed && onClick != null -> 2.dp
        tokens.isPlayful -> 1.6.dp
        tokens.zone == StudentZone.SENIOR -> 1.2.dp
        else -> 1.15.dp
    }

    Surface(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(),
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(borderWidth, borderBrush),
        shadowElevation = when {
            tokens.isPlayful -> 7.dp
            tokens.isDark -> 4.dp
            else -> 5.dp
        }
    ) {
        Box(modifier = Modifier.background(cardFillBrush)) {
            // Subtle top glass specular highlight strip
            if (!tokens.isPlayful) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (tokens.isDark) 0.22f else 0.85f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

/**
 * Premium 3D / Glass Gradient Icon Badge for tools, sections, and feature cards.
 */
@Composable
fun ZoneIconBadge(
    icon: ImageVector,
    gradientStart: Color = LocalZoneTokens.current.heroGradientStart,
    gradientEnd: Color = LocalZoneTokens.current.heroGradientEnd,
    size: Dp = 46.dp,
    iconSize: Dp = 23.dp,
    cornerRadius: Dp = if (LocalZoneTokens.current.isPlayful) 16.dp else 13.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)),
                shape = RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Tactile Zone-Styled Gradient Action Button with spring press scale.
 */
@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    gradientStart: Color = LocalZoneTokens.current.heroGradientStart,
    gradientEnd: Color = LocalZoneTokens.current.heroGradientEnd,
    contentColor: Color = Color.White
) {
    val tokens = LocalZoneTokens.current
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "grad_btn_scale"
    )
    val shape = RoundedCornerShape(if (tokens.isPlayful) 20.dp else 14.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(gradientStart, gradientEnd)))
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape)
            .clickable(interactionSource = interactionSource, indication = ripple(), onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Staggered smooth fade + slide entrance wrapper for dashboard sections.
 */
@Composable
fun StaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var visible by remember { mutableStateOf(reduceMotion) }

    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay((index.coerceAtMost(8) * 42L))
            visible = true
        } else {
            visible = true
        }
    }

    if (reduceMotion) {
        Box(modifier = modifier) { content() }
    } else {
        AnimatedVisibility(
            visible = visible,
            modifier = modifier,
            enter = fadeIn(animationSpec = tween(250)) +
                slideInVertically(
                    initialOffsetY = { it / 7 },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
                )
        ) {
            content()
        }
    }
}

/**
 * Reference 3 Signature Starry Obsidian-Navy + Warm Golden Bokeh Stardust Sky
 * Used directly behind Senior Zone Home ("SILENT STUDY ZONE") and in Senior Dark Mode.
 */
@Composable
fun SeniorStarryNightCanvas(modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "senior_stardust")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(9500, easing = LinearEasing)),
        label = "stardust_phase"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF060A18), Color(0xFF0B132B), Color(0xFF070C1C))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55D99B26), Color(0x22B47818), Color.Transparent),
                    center = Offset(w * 0.58f, h * 0.06f),
                    radius = w * 0.82f
                ),
                radius = w * 0.82f,
                center = Offset(w * 0.58f, h * 0.06f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x383B82F6), Color.Transparent),
                    center = Offset(w * 0.12f, h * 0.45f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.12f, h * 0.45f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x40E5B94E), Color.Transparent),
                    center = Offset(w * 0.10f, h * 0.85f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.10f, h * 0.85f)
            )
            val specks = 34
            for (i in 0 until specks) {
                val drift = if (reduceMotion) 0f else cos(phase + i * 0.55f) * 8f
                val px = ((i * 137 + 19) % 100) / 100f * w + drift
                val py = ((i * 223 + 11) % 100) / 100f * h
                val r = 1.6f + (i % 5) * 1.3f
                val isGold = i % 4 != 0
                drawCircle(
                    color = if (isGold) Color(0xFFFFD670).copy(alpha = 0.22f + (i % 3) * 0.12f)
                    else Color(0xFF93C5FD).copy(alpha = 0.22f),
                    radius = r,
                    center = Offset(px, py)
                )
            }
        }
    }
}

/**
 * Full-Screen Zone Atmospheric Canvas:
 * Renders a signature multi-stop gradient backdrop + soft radial glow orbs + subtle floating particles
 * unique to Kids, Junior, Senior, and Advanced zones, while preserving crisp contrast in both Light & Dark modes.
 */
@Composable
fun ZoneAmbientBackdrop(
    zone: StudentZone,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val tokens = LocalZoneTokens.current

    if (zone == StudentZone.SENIOR && tokens.isDark) {
        SeniorStarryNightCanvas(modifier = modifier)
        return
    }

    val transition = rememberInfiniteTransition(label = "zone_ambient")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(9500, easing = LinearEasing)),
        label = "ambient_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    when {
                        zone == StudentZone.KIDS && !tokens.isDark -> listOf(
                            Color(0xFFF8F7FD),
                            Color(0xFFF5F3FC),
                            Color(0xFFF3F6FE)
                        )
                        else -> listOf(
                            tokens.canvasGradientStart,
                            tokens.canvasGradientMid,
                            tokens.canvasGradientEnd
                        )
                    }
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val topOrbAlpha = when {
                tokens.isDark -> 0.20f
                zone == StudentZone.KIDS -> 0.10f
                else -> 0.14f
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.heroGradientStart.copy(alpha = topOrbAlpha), Color.Transparent),
                    center = Offset(w * 0.12f, h * 0.08f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.12f, h * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.secondaryAccent.copy(alpha = topOrbAlpha * 0.85f), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.34f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.92f, h * 0.34f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.accentGlow.copy(alpha = topOrbAlpha * 0.7f), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.86f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.18f, h * 0.86f)
            )

            if (!reduceMotion) {
                val count = when (zone) {
                    StudentZone.KIDS -> 10
                    StudentZone.JUNIOR -> 10
                    else -> 8
                }
                for (i in 0 until count) {
                    val angle = phase + i * 0.72f
                    val px = ((i * 173 + 29) % 100) / 100f * w + cos(angle) * 12f
                    val py = ((i * 257 + 17) % 100) / 100f * h + sin(angle) * 14f
                    val baseRadius = 5f + (i % 3) * 3.5f
                    val color = if (i % 2 == 0) tokens.accentGlow.copy(alpha = 0.13f) else tokens.secondaryAccent.copy(alpha = 0.12f)
                    drawCircle(color = color, radius = baseRadius, center = Offset(px, py))
                }
            }
        }
    }
}

/**
 * Reference 2 Signature Centerpiece: Luminous Aurora Cosmic Statistic Card
 * Deep midnight-violet/indigo mesh with glowing aurora beam, large headline value,
 * floating glass tooltip badge, and smooth white-cyan spline curve.
 */
@Composable
fun AuroraStatisticCard(
    title: String,
    periodLabel: String,
    todayLabel: String,
    mainValue: String,
    mainUnit: String,
    bottomLeftDate: String,
    bottomLeftValue: String,
    tooltipTitle: String,
    tooltipValue: String,
    series: List<Pair<String, Int>>,
    auroraWarmAccent: Color = Color(0xFFE879F9),
    auroraBaseStart: Color = Color(0xFF170B3B),
    auroraBaseEnd: Color = Color(0xFF4C1D95),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    var played by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(series, reduceMotion) { played = true }
    val growth by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(750, easing = FastOutSlowInEasing),
        label = "aurora_curve"
    )
    val maxVal = (series.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(auroraBaseStart, auroraBaseEnd, Color(0xFF1D0E4F))))
            .border(1.2.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
    ) {
        // Luminous aurora light beam inside the card (signature look of Reference 2)
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auroraWarmAccent.copy(alpha = 0.58f), Color(0x44A855F7), Color.Transparent),
                    center = Offset(size.width * 0.56f, size.height * 0.16f),
                    radius = size.width * 0.56f
                ),
                radius = size.width * 0.56f,
                center = Offset(size.width * 0.56f, size.height * 0.16f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x5522D3EE), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.88f),
                    radius = size.width * 0.45f
                ),
                radius = size.width * 0.45f,
                center = Offset(size.width * 0.12f, size.height * 0.88f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: "Statistic" & "Weekly"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFDE047)
                )
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = periodLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Middle Row: Big metric on left + Floating Glass Tooltip & Spline Curve on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(0.95f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = todayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = mainValue,
                            fontSize = 40.sp,
                            lineHeight = 42.sp,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = mainUnit,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Column {
                        Text(bottomLeftDate, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                        Text(bottomLeftValue, style = MaterialTheme.typography.labelLarge, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = Color(0xFF67E8F9))
                    }
                }

                Column(
                    modifier = Modifier.weight(1.25f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    // Floating translucent glass tooltip card
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                            Text(tooltipTitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                            Text(tooltipValue, style = MaterialTheme.typography.titleSmall, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    }

                    // Crisp white-cyan smooth spline curve
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        if (series.size < 2) return@Canvas
                        val w = size.width
                        val h = size.height
                        val stepX = w / (series.size - 1)
                        val pts = series.mapIndexed { idx, (_, v) ->
                            val x = idx * stepX
                            val norm = if (maxVal <= 1 && v == 0) 0.25f + (idx % 3) * 0.14f else (v.toFloat() / maxVal).coerceIn(0.08f, 1f)
                            val y = h - (norm * growth * (h * 0.82f)) - (h * 0.08f)
                            Offset(x, y)
                        }
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 0 until pts.lastIndex) {
                                val p0 = pts[i]
                                val p1 = pts[i + 1]
                                val cx = (p0.x + p1.x) / 2f
                                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                            }
                        }
                        val fill = Path().apply {
                            addPath(path)
                            lineTo(pts.last().x, h)
                            lineTo(pts.first().x, h)
                            close()
                        }
                        drawPath(
                            fill,
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.26f), Color.Transparent))
                        )
                        drawPath(path, Color.White.copy(alpha = 0.92f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                        val peakIdx = pts.indices.minByOrNull { pts[it].y } ?: pts.lastIndex
                        drawCircle(Color.White.copy(alpha = 0.35f), radius = 10f, center = pts[peakIdx])
                        drawCircle(Color.White, radius = 4.8f, center = pts[peakIdx])
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        series.forEach { (lbl, _) ->
                            Text(lbl.take(2), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reference 3 Signature Multi-Color Vertical Bar Chart (Teal -> Mint -> Gold -> Blue -> Violet)
 * for Senior Zone Focus Analytics.
 */
@Composable
fun MultiColorFocusBarChart(
    series: List<Pair<String, Int>>,
    modifier: Modifier = Modifier.fillMaxWidth().height(112.dp)
) {
    val reduceMotion = LocalReduceMotion.current
    var played by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(series, reduceMotion) { played = true }
    val growth by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(650, easing = FastOutSlowInEasing),
        label = "multi_bar"
    )
    val palette = remember {
        listOf(
            Color(0xFF14B8A6),
            Color(0xFF34D399),
            Color(0xFFFACC15),
            Color(0xFFF59E0B),
            Color(0xFF60A5FA),
            Color(0xFF818CF8),
            Color(0xFFA78BFA)
        )
    }
    val maxVal = (series.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)

    Column(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 4.dp, vertical = 4.dp)) {
            if (series.isEmpty()) return@Canvas
            val count = series.size
            val slotW = size.width / count
            val barW = (slotW * 0.56f).coerceAtLeast(10f)
            series.forEachIndexed { idx, (_, value) ->
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.08f),
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                val barColor = palette[idx % palette.size]
                val ratio = if (value > 0) (value.toFloat() / maxVal).coerceIn(0.14f, 1f) else 0.08f
                val barH = size.height * ratio * growth
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(barColor, barColor.copy(alpha = 0.45f)),
                        startY = size.height - barH,
                        endY = size.height
                    ),
                    topLeft = Offset(x, size.height - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            series.forEach { (lbl, _) ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Animated numeric counter for KPI metrics.
 */
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    suffix: String = "",
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineSmall,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val animated by animateIntAsState(
        targetValue = targetValue,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "counter_anim"
    )
    Text(
        text = "$animated$suffix",
        style = style,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.ExtraBold,
        color = color,
        modifier = modifier
    )
}

/**
 * Smooth animated circular progress ring with gradient sweep and subtle glow halo.
 */
@Composable
fun AnimatedProgressRing(
    progress: Float,
    size: Dp = 76.dp,
    strokeWidth: Dp = 8.dp,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = LocalZoneTokens.current.secondaryAccent,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    centerText: String? = null,
    centerTextColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val clamped = progress.coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = clamped * 360f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "ring_sweep"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 2f
            val arcSize = Size(this.size.width - strokePx - 4f, this.size.height - strokePx - 4f)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Soft outer glow arc
            if (animatedSweep > 2f) {
                drawArc(
                    color = activeColor.copy(alpha = 0.24f),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx * 1.65f, cap = StrokeCap.Round)
                )
            }
            drawArc(
                brush = Brush.sweepGradient(listOf(activeColor, secondaryColor, activeColor)),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = centerText ?: "${(clamped * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.ExtraBold,
            color = centerTextColor
        )
    }
}

/**
 * Premium Glowing Spline Area Chart (inspired by References 2 & 3).
 * Smooth cubic Bezier curve, luminous translucent gradient fill, subtle grid lines, and glowing nodes.
 */
@Composable
fun GlowingSplineChart(
    series: List<Pair<String, Int>>,
    lineColor: Color = LocalZoneTokens.current.accentGlow,
    secondaryLineColor: Color = LocalZoneTokens.current.secondaryAccent,
    valueSuffix: String = "m",
    modifier: Modifier = Modifier.fillMaxWidth().height(150.dp)
) {
    val reduceMotion = LocalReduceMotion.current
    val tokens = LocalZoneTokens.current
    var played by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(series, reduceMotion) { played = true }
    val growth by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "spline_growth"
    )
    val maxVal = (series.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = if (tokens.isDark) 0.22f else 0.32f)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            if (series.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            // Horizontal reference lines
            for (g in 0..2) {
                val gy = h * (g / 2f)
                drawLine(color = gridColor, start = Offset(0f, gy), end = Offset(w, gy), strokeWidth = 1f)
            }

            val count = series.size
            val stepX = if (count > 1) w / (count - 1) else w / 2f
            val points = series.mapIndexed { idx, (_, value) ->
                val x = if (count > 1) idx * stepX else w / 2f
                val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * growth
                val y = h - (ratio * (h * 0.86f)) - (h * 0.06f)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val strokePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.lastIndex) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val cx = (p0.x + p1.x) / 2f
                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(points.last().x, h)
                    lineTo(points.first().x, h)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(
                            lineColor.copy(alpha = 0.36f),
                            secondaryLineColor.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )

                // Soft glowing aura stroke behind curve
                drawPath(
                    path = strokePath,
                    color = lineColor.copy(alpha = 0.28f),
                    style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                // Crisp gradient foreground curve
                drawPath(
                    path = strokePath,
                    brush = Brush.horizontalGradient(listOf(secondaryLineColor, lineColor)),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Glowing data point nodes
            points.forEachIndexed { idx, pt ->
                val isPeak = series[idx].second == maxVal && maxVal > 0
                drawCircle(
                    color = lineColor.copy(alpha = if (isPeak) 0.35f else 0.18f),
                    radius = if (isPeak) 11f else 7.5f,
                    center = pt
                )
                drawCircle(
                    color = if (isPeak) lineColor else secondaryLineColor,
                    radius = if (isPeak) 5.5f else 4f,
                    center = pt
                )
                drawCircle(
                    color = Color.White,
                    radius = if (isPeak) 2.5f else 1.8f,
                    center = pt
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            series.forEach { (label, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (value > 0) "$value$valueSuffix" else "0",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = if (value > 0) lineColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Zone-Themed Frosted Glass / Gradient Top Bar — elevates EVERY single one of the 56 individual screens!
 */
@Composable
fun ToolTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val tokens = LocalZoneTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(
                        tokens.heroGradientStart.copy(alpha = if (tokens.isDark) 0.94f else 0.96f),
                        tokens.heroGradientEnd.copy(alpha = if (tokens.isDark) 0.88f else 0.92f)
                    )
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .testTag("tool_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.accentGlow.copy(alpha = 0.95f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                actions()
            }
        }
        // Glowing accent hairline at bottom of header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(tokens.accentGlow, tokens.secondaryAccent, Color.Transparent)
                    )
                )
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZoneTokens.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.verticalGradient(listOf(tokens.heroGradientStart, tokens.accentGlow)))
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (actionText != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(actionText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileAvatar(
    name: String,
    avatarUri: String?,
    avatarEmoji: String,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZoneTokens.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(tokens.heroGradientStart, tokens.heroGradientEnd)
                )
            )
            .border(2.2.dp, tokens.accentGlow.copy(alpha = 0.9f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(avatarUri),
                contentDescription = "$name profile picture",
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = avatarEmoji.ifBlank { name.take(1).uppercase() },
                fontSize = (size.value * 0.44f).sp
            )
        }
    }
}

@Composable
fun EmptyStateBanner(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalZoneTokens.current
    ZoneCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ZoneIconBadge(
                icon = icon,
                gradientStart = tokens.heroGradientStart,
                gradientEnd = tokens.heroGradientEnd,
                size = 48.dp,
                iconSize = 24.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Animated vertical gradient bar chart using DrawScope sizing + smooth growth animation.
 */
@Composable
fun MiniBarChart(
    series: List<Pair<String, Int>>,
    barColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    valueSuffix: String = "m",
    modifier: Modifier = Modifier.fillMaxWidth().height(126.dp)
) {
    val tokens = LocalZoneTokens.current
    val reduceMotion = LocalReduceMotion.current
    var played by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(series, reduceMotion) { played = true }
    val growth by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "bar_growth"
    )

    val maxVal = (series.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            if (series.isEmpty()) return@Canvas
            val count = series.size
            val slotW = size.width / count
            val barW = (slotW * 0.50f).coerceAtLeast(10f)
            series.forEachIndexed { i, (_, value) ->
                val x = i * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
                val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * growth
                val barH = if (value > 0) (size.height * ratio).coerceAtLeast(10f * growth) else 0f
                if (barH > 0f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(barColor, tokens.secondaryAccent.copy(alpha = 0.85f)),
                            startY = size.height - barH,
                            endY = size.height
                        ),
                        topLeft = Offset(x, size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            series.forEach { (label, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (value > 0) "$value$valueSuffix" else "0",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Tactile press-scale animated key/button for calculators and interactive tool controls.
 * Never delays the calculation action; animates smoothly in parallel.
 */
@Composable
fun AnimatedPressKey(
    label: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 58.dp
) {
    val tokens = LocalZoneTokens.current
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "calc_key_scale"
    )
    val corner = if (tokens.isPlayful) 18.dp else 14.dp
    Surface(
        modifier = modifier
            .height(height)
            .scale(scale)
            .clip(RoundedCornerShape(corner))
            .clickable(interactionSource = interactionSource, indication = ripple(), onClick = onClick),
        shape = RoundedCornerShape(corner),
        color = containerColor,
        border = BorderStroke(1.dp, tokens.glassBorder.copy(alpha = 0.35f)),
        tonalElevation = 2.dp,
        shadowElevation = if (isPressed) 0.dp else 3.dp
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
