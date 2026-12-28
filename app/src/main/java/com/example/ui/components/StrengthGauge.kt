package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.StrengthTier
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKeyGuardColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun strengthColorForTier(tier: StrengthTier) = when (tier) {
    StrengthTier.EMPTY -> LocalKeyGuardColors.current.textMuted
    StrengthTier.CRITICAL -> LocalKeyGuardColors.current.critical
    StrengthTier.WEAK -> LocalKeyGuardColors.current.weak
    StrengthTier.FAIR -> LocalKeyGuardColors.current.fair
    StrengthTier.STRONG -> LocalKeyGuardColors.current.strong
    StrengthTier.FORTIFIED -> LocalKeyGuardColors.current.fortified
}

@Composable
fun StrengthGauge(
    score: Int,
    tier: StrengthTier,
    entropyBits: Double,
    modifier: Modifier = Modifier
) {
    val colors = LocalKeyGuardColors.current
    val targetProgress = (score / 100f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "gauge_progress"
    )
    val activeColor by animateColorAsState(
        targetValue = strengthColorForTier(tier),
        animationSpec = tween(durationMillis = 280),
        label = "gauge_color"
    )
    val trackColor = colors.borderSubtle.copy(alpha = 0.65f)
    val tickColor = colors.textMuted.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .widthIn(max = 290.dp)
            .height(178.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 16.dp.toPx()
            val inset = strokeWidth / 2f + 12.dp.toPx()
            val arcDiameter = minOf(size.width - inset * 2f, (size.height - inset) * 1.48f)
            val topLeft = Offset(
                x = (size.width - arcDiameter) / 2f,
                y = (size.height - arcDiameter * 0.62f) / 2f + 4.dp.toPx()
            )
            val arcSize = Size(arcDiameter, arcDiameter)
            val startAngle = 150f
            val sweepTotal = 240f

            // Subtle ambient glow behind arc when password entered
            if (animatedProgress > 0.02f) {
                drawArc(
                    brush = Brush.radialGradient(
                        colors = listOf(activeColor.copy(alpha = 0.16f), activeColor.copy(alpha = 0f)),
                        center = Offset(
                            topLeft.x + arcDiameter / 2f,
                            topLeft.y + arcDiameter / 2f
                        ),
                        radius = arcDiameter * 0.62f
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true
                )
            }

            // Outer tick marks (every 10%)
            val center = Offset(topLeft.x + arcDiameter / 2f, topLeft.y + arcDiameter / 2f)
            val outerR = arcDiameter / 2f + strokeWidth * 0.85f
            val innerR = arcDiameter / 2f + strokeWidth * 0.56f
            for (i in 0..10) {
                val angleDeg = startAngle + (sweepTotal * (i / 10f))
                val rad = angleDeg * (PI / 180.0)
                val p1 = Offset(
                    center.x + (cos(rad) * innerR).toFloat(),
                    center.y + (sin(rad) * innerR).toFloat()
                )
                val p2 = Offset(
                    center.x + (cos(rad) * outerR).toFloat(),
                    center.y + (sin(rad) * outerR).toFloat()
                )
                drawLine(
                    color = if (i / 10f <= animatedProgress && tier != StrengthTier.EMPTY) {
                        activeColor.copy(alpha = 0.8f)
                    } else {
                        tickColor
                    },
                    start = p1,
                    end = p2,
                    strokeWidth = if (i % 5 == 0) 2.5.dp.toPx() else 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Background track
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Active progress arc
            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to activeColor.copy(alpha = 0.72f),
                        0.6f to activeColor,
                        1.0f to activeColor
                    ),
                    startAngle = startAngle,
                    sweepAngle = sweepTotal * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Bright indicator knob at tip
                val tipRad = (startAngle + sweepTotal * animatedProgress) * (PI / 180.0)
                val radius = arcDiameter / 2f
                val tipCenter = Offset(
                    center.x + (cos(tipRad) * radius).toFloat(),
                    center.y + (sin(tipRad) * radius).toFloat()
                )
                drawCircle(
                    color = activeColor.copy(alpha = 0.35f),
                    radius = 12.dp.toPx(),
                    center = tipCenter
                )
                drawCircle(
                    color = activeColor,
                    radius = 6.dp.toPx(),
                    center = tipCenter
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(top = 18.dp)
        ) {
            Text(
                text = if (tier == StrengthTier.EMPTY) "—" else "${score}",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 46.sp
                ),
                color = if (tier == StrengthTier.EMPTY) colors.textMuted else MaterialTheme.colorScheme.onBackground
            )
            TierPill(tier = tier)
            Text(
                text = if (tier == StrengthTier.EMPTY) {
                    "0 bits entropy"
                } else {
                    "${entropyBits.roundToInt()} bits entropy"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
