package net.k1lllagt.numerology.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.k1lllagt.numerology.ui.theme.CormorantGaramond
import net.k1lllagt.numerology.ui.theme.Gold200
import net.k1lllagt.numerology.ui.theme.Gold300
import net.k1lllagt.numerology.ui.theme.NumerisTheme
import net.k1lllagt.numerology.ui.theme.rememberReduceMotion

/**
 * Hero number card — the centrepiece of any reading screen.
 *
 * Displays [number] inside an animated gold ring. When [reduceMotion] is false:
 *  - The ring arc sweeps from 0° to 300° over 900 ms on first composition.
 *  - A subtle ambient shimmer pulses around the ring indefinitely.
 * Both animations are disabled when the system animator scale is 0.
 *
 * Accessibility: the whole card is described as "[label]: [number]".
 */
@Composable
fun NumberCard(
    number: Int,
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    karmicDebt: Int? = null,
    isMaster: Boolean = false,
    ringSize: Dp = 180.dp,
    strokeWidth: Dp = 4.dp,
) {
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current

    // Ring sweep animation: 0° → 300°
    val sweep = remember { Animatable(if (reduceMotion) 300f else 0f) }
    LaunchedEffect(number, reduceMotion) {
        if (!reduceMotion) {
            sweep.snapTo(0f)
            sweep.animateTo(
                targetValue = 300f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            )
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    // Ambient shimmer: very slow angular rotation on the highlight dot
    val shimmerAngle by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableStateOf(-90f) }
    } else {
        rememberInfiniteTransition(label = "shimmer").animateFloat(
            initialValue = -90f,
            targetValue  = 270f,
            animationSpec = infiniteRepeatable(
                animation    = tween(6000, easing = LinearEasing),
                repeatMode   = RepeatMode.Restart,
            ),
            label = "shimmerAngle",
        )
    }

    val primary = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    val a11yDesc = buildString {
        append(label)
        append(": ")
        append(number)
        if (isMaster) append(", master number")
        if (karmicDebt != null) append(", karmic debt $karmicDebt")
    }

    Column(
        modifier            = modifier.semantics { contentDescription = a11yDesc },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Ring canvas
            Canvas(modifier = Modifier.size(ringSize)) {
                val strokePx  = strokeWidth.toPx()
                val inset     = strokePx / 2f
                val arcRect   = Size(size.width - strokePx, size.height - strokePx)
                val arcOffset = Offset(inset, inset)

                // Track ring (dim)
                drawArc(
                    color       = surfaceVariant,
                    startAngle  = -90f,
                    sweepAngle  = 360f,
                    useCenter   = false,
                    topLeft     = arcOffset,
                    size        = arcRect,
                    style       = Stroke(strokePx, cap = StrokeCap.Round),
                )

                // Gold arc sweep
                drawArc(
                    brush = Brush.sweepGradient(
                        0f   to Color.Transparent,
                        0.4f to primary.copy(alpha = 0.6f),
                        1f   to primary,
                        center = center,
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep.value,
                    useCenter  = false,
                    topLeft    = arcOffset,
                    size       = arcRect,
                    style      = Stroke(strokePx, cap = StrokeCap.Round),
                )

                // Ambient shimmer dot on the ring
                if (!reduceMotion && sweep.value >= 290f) {
                    val r       = (size.minDimension - strokePx) / 2f
                    val cx      = center.x + r * kotlin.math.cos(Math.toRadians(shimmerAngle.toDouble())).toFloat()
                    val cy      = center.y + r * kotlin.math.sin(Math.toRadians(shimmerAngle.toDouble())).toFloat()
                    drawCircle(
                        color  = Gold200.copy(alpha = 0.5f),
                        radius = strokePx * 1.4f,
                        center = Offset(cx, cy),
                    )
                }
            }

            // Number and badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text  = number.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily  = CormorantGaramond,
                        fontWeight  = if (isMaster) FontWeight.Bold else FontWeight.Normal,
                        color       = primary,
                        fontSize    = when {
                            number >= 100 -> 64.sp
                            number >= 10  -> 80.sp
                            else          -> 96.sp
                        },
                    ),
                )
                if (karmicDebt != null) {
                    Text(
                        text  = "KD $karmicDebt",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                if (isMaster) {
                    Text(
                        text  = "Master",
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold300,
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Role label
        Text(
            text  = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 2.sp,
        )

        // Essence subtitle (Cormorant italic)
        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text  = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily  = CormorantGaramond,
                    fontStyle   = FontStyle.Italic,
                    color       = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                ),
                modifier = Modifier.padding(horizontal = 32.dp),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E0E16)
@Composable
private fun NumberCardPreview() {
    NumerisTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            NumberCard(
                number   = 8,
                label    = "Life Path",
                subtitle = "Mastery, authority, and the wisdom to use power in service of something larger.",
                modifier = Modifier.padding(32.dp),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E0E16)
@Composable
private fun MasterNumberCardPreview() {
    NumerisTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            NumberCard(
                number   = 11,
                label    = "Expression",
                subtitle = "Inspired vision, heightened sensitivity.",
                isMaster = true,
                modifier = Modifier.padding(32.dp),
            )
        }
    }
}
