package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.LevelUpEvent
import com.example.data.repository.WorkoutCompletionSummary
import com.example.domain.HunterAttributes
import com.example.domain.HunterRank
import com.example.ui.theme.HunterTheme
import kotlin.math.max

@Composable
fun HunterHudCard(
    modifier: Modifier = Modifier,
    highlightGlow: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = HunterTheme.extended
    val borderColor = if (highlightGlow) ext.accentGlow.copy(alpha = 0.7f) else ext.cardBorder
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )

    Surface(
        modifier = baseModifier,
        shape = MaterialTheme.shapes.medium,
        color = ext.panelSurface,
        border = BorderStroke(if (highlightGlow) 1.4.dp else 1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun HunterRankBadge(
    rank: HunterRank,
    modifier: Modifier = Modifier
) {
    val ext = HunterTheme.extended
    val rankColor = ext.rankColors.getOrElse(rank.ordinal) { ext.accentGlow }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = rankColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, rankColor.copy(alpha = 0.75f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rank.badgeCode,
                style = MaterialTheme.typography.labelMedium,
                color = rankColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = rank.title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = rankColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun XpProgressBar(
    level: Int,
    xpIntoLevel: Int,
    xpRequired: Int,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val ext = HunterTheme.extended
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "xp_progress"
    )
    val pulseTransition = rememberInfiniteTransition(label = "xp_glow")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "xp_glow_alpha"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LVL $level",
                style = MaterialTheme.typography.labelMedium,
                color = ext.accentGlow
            )
            Text(
                text = "$xpIntoLevel / $xpRequired XP",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(11.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(0.75.dp, ext.accentGlow.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                    .height(11.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ext.xpBarStart.copy(alpha = glowAlpha),
                                ext.xpBarEnd,
                                ext.accentGlow.copy(alpha = glowAlpha)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun CalorieRingChart(
    consumed: Int,
    target: Int,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp
) {
    val ext = HunterTheme.extended
    val ratio = if (target > 0) (consumed.toFloat() / target.toFloat()).coerceIn(0f, 1.25f) else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceAtMost(1f),
        animationSpec = tween(durationMillis = 550),
        label = "calorie_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val ringColor = if (consumed > target + 150) ext.warningColor else ext.accentGlow

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val strokeWidth = 11.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(ringColor, ext.secondaryGlow, ringColor)),
                startAngle = -90f,
                sweepAngle = 360f * animatedRatio,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$consumed",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "/ $target kcal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    current: Double,
    target: Double,
    unit: String,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val fraction = if (target > 0) (current / target).toFloat().coerceIn(0f, 1f) else 0f
    val animated by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(450),
        label = "macro_$label"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${current.toInt()}/${target.toInt()}$unit",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated.coerceAtLeast(if (current > 0) 0.03f else 0f))
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun SimpleBarChart(
    values: List<Pair<String, Float>>,
    barColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 150.dp
) {
    val maxVal = max(values.maxOfOrNull { it.second } ?: 1f, 1f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier = modifier.fillMaxWidth()) {
        if (values.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(height),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Log entries to visualize chart",
                    style = MaterialTheme.typography.bodySmall,
                    color = labelColor
                )
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .padding(top = 8.dp, bottom = 4.dp)
            ) {
                val count = values.size
                val slotWidth = size.width / count.coerceAtLeast(1)
                val barW = (slotWidth * 0.52f).coerceAtMost(28.dp.toPx())
                values.forEachIndexed { index, (_, v) ->
                    val ratio = (v / maxVal).coerceIn(0f, 1f)
                    val barH = (size.height * ratio).coerceAtLeast(if (v > 0f) 4.dp.toPx() else 2.dp.toPx())
                    val left = index * slotWidth + (slotWidth - barW) / 2f
                    val top = size.height - barH
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val labelIndices = if (values.size <= 7) {
                    values.indices.toList()
                } else {
                    listOf(0, values.size / 3, (values.size * 2) / 3, values.lastIndex).distinct()
                }
                labelIndices.forEach { idx ->
                    Text(
                        text = values[idx].first,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SimpleLineChart(
    points: List<Pair<String, Float>>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 150.dp
) {
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier = modifier.fillMaxWidth()) {
        if (points.size < 2) {
            Box(
                modifier = Modifier.fillMaxWidth().height(height),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Need 2+ records to plot progression curve",
                    style = MaterialTheme.typography.bodySmall,
                    color = labelColor
                )
            }
        } else {
            val minV = points.minOf { it.second }
            val maxV = points.maxOf { it.second }
            val span = max(maxV - minV, 1f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                val coords = points.mapIndexed { idx, (_, value) ->
                    val x = idx * stepX
                    val normY = (value - minV) / span
                    val y = size.height - (normY * size.height)
                    Offset(x, y)
                }
                val path = Path().apply {
                    coords.forEachIndexed { idx, offset ->
                        if (idx == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                    }
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                coords.forEach { pt ->
                    drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = pt)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = points.first().first,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
                Text(
                    text = points.last().first,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }
        }
    }
}

@Composable
fun AiPlaceholderNoticeBanner(
    modifier: Modifier = Modifier
) {
    val ext = HunterTheme.extended
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = ext.secondaryGlow.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, ext.secondaryGlow.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "AI Notice",
                tint = ext.secondaryGlow,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.ai_placeholder_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun DemoModeBanner(
    onExitDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = HunterTheme.extended
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = ext.warningColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, ext.warningColor.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = "Demo mode active",
                    tint = ext.warningColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Demo Mode Active (isolated from your logs)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            TextButton(
                onClick = onExitDemo,
                modifier = Modifier.testTag("exit_demo_button")
            ) {
                Text("Exit Demo")
            }
        }
    }
}

@Composable
fun LevelUpCelebrationDialog(
    event: LevelUpEvent,
    onDismiss: () -> Unit
) {
    val ext = HunterTheme.extended
    val rankChanged = event.previousRank != event.newRank
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(event) { revealed = true }
    val crestScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.72f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "crest_scale"
    )
    val haloTransition = rememberInfiniteTransition(label = "level_halo")
    val haloPulse by haloTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "halo_pulse"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .scale(crestScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    (if (rankChanged) ext.secondaryGlow else ext.accentGlow).copy(alpha = haloPulse),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(2.dp, if (rankChanged) ext.secondaryGlow else ext.accentGlow, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (rankChanged) Icons.Default.EmojiEvents else Icons.Default.AutoAwesome,
                        contentDescription = "Level Up",
                        tint = if (rankChanged) ext.secondaryGlow else ext.accentGlow,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (rankChanged) "RANK PROMOTION!" else "SYSTEM LEVEL UP!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (rankChanged) ext.secondaryGlow else ext.accentGlow,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Level ${event.previousLevel} → Level ${event.newLevel}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (rankChanged) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.secondaryGlow.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ext.secondaryGlow.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "${event.previousRank} → ${event.newRank}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.secondaryGlow,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "+${event.xpGained} XP • ${event.reason}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_level_up_button")
            ) {
                Text("Accept Power")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HunterTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun StatusSnackbarBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = HunterTheme.extended
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, ext.accentGlow.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss message", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun HunterAttributesCard(
    attributes: HunterAttributes,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = HunterTheme.extended
    val items = listOf(
        Triple("STR", "Strength (Workouts & Volume)", attributes.strength to ext.accentGlow),
        Triple("STA", "Stamina (Cardio & Steps)", attributes.stamina to ext.warningColor),
        Triple("VIT", "Vitality (Protein & Water)", attributes.vitality to ext.proteinColor),
        Triple("DIS", "Discipline (Quests & XP)", attributes.discipline to ext.secondaryGlow),
        Triple("CON", "Consistency (Streaks)", attributes.consistency to ext.successColor)
    )
    HunterHudCard(modifier = modifier) {
        Text(
            text = if (compact) "Hunter Attributes" else "Hunter RPG Stat Matrix (Earned from Real Logs)",
            style = MaterialTheme.typography.titleMedium,
            color = ext.accentGlow
        )
        Spacer(Modifier.height(8.dp))
        if (compact) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                items.forEach { (code, _, pair) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(code, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${pair.first}", style = MaterialTheme.typography.titleMedium, color = pair.second, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { (code, fullLabel, pair) ->
                    MacroProgressBar(
                        label = "$code • $fullLabel",
                        current = pair.first.toDouble(),
                        target = 100.0,
                        unit = "",
                        barColor = pair.second
                    )
                }
            }
        }
    }
}

@Composable
fun WorkoutSummaryDialog(
    summary: WorkoutCompletionSummary,
    onDismiss: () -> Unit
) {
    val ext = HunterTheme.extended
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = ext.accentGlow)
                Spacer(Modifier.width(8.dp))
                Text("Dungeon Cleared!", style = MaterialTheme.typography.headlineSmall, color = ext.accentGlow)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(summary.routineName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${summary.durationMinutes} min • ${summary.totalSetsCompleted} sets • ${summary.totalVolumeKg.toInt()} kg volume • ~${summary.estimatedCaloriesBurned} kcal est.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (summary.prsBrokenCount > 0) {
                    Text(
                        text = "${summary.prsBrokenCount} New Personal Record(s)!",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.warningColor
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text("Recovery Guidance", style = MaterialTheme.typography.titleSmall, color = ext.secondaryGlow)
                summary.recoveryRecommendations.forEach { rec ->
                    Text("• $rec", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_workout_summary_button")
            ) {
                Text("Continue")
            }
        }
    )
}

@Composable
fun AiErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = "AI Error",
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss error", modifier = Modifier.size(16.dp))
            }
        }
    }
}

