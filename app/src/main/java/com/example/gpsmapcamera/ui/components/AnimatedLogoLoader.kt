package com.example.gpsmapcamera.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.LinkBlue

/**
 * The app's one loading indicator: the logo floats gently while its camera shutter opens in soft
 * turns, GPS waves spread out behind it, and a golden arc that grows and shrinks circles around it.
 * All values are only read while drawing, so the animation stays smooth without recomposing anything.
 */
@Composable
fun AnimatedLogoLoader(modifier: Modifier = Modifier, size: Dp = 60.dp) {
    val transition = rememberInfiniteTransition(label = "logoLoader")
    val orbit = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "orbit"
    )
    val arc = transition.animateFloat(
        initialValue = 40f,
        targetValue = 210f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arc"
    )
    val wave = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "wave"
    )
    // The blades look the same after half a turn, so the restart can't be seen.
    val shutter = transition.animateFloat(
        initialValue = 0f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing)),
        label = "shutter"
    )
    val float = transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float"
    )
    Box(
        modifier = modifier.size(size).semantics { contentDescription = "Loading" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val edge = this.size.minDimension
            val stroke = edge * 0.04f
            val ringRadius = edge / 2f - stroke
            for (offset in listOf(0f, 0.5f)) {
                val progress = (wave.value + offset) % 1f
                drawCircle(LinkBlue.copy(alpha = 0.22f * (1f - progress)), radius = ringRadius * (0.5f + 0.5f * progress))
            }
            drawCircle(BrandYellow.copy(alpha = 0.20f), radius = ringRadius, style = Stroke(stroke))
            drawArc(
                color = BrandYellow,
                startAngle = orbit.value - arc.value / 2f,
                sweepAngle = arc.value,
                useCenter = false,
                topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                size = Size(ringRadius * 2f, ringRadius * 2f),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        GpsAppLogoBadge(
            size = size * 0.54f,
            modifier = Modifier.graphicsLayer {
                translationY = float.value * size.toPx() * 0.018f
                scaleX = 1f + float.value * 0.035f
                scaleY = scaleX
            },
            shutterAngle = { shutter.value }
        )
    }
}
