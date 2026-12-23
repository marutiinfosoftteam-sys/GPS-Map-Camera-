package com.example.gpsmapcamera.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gpsmapcamera.data.location.MapImage
import com.example.gpsmapcamera.data.location.StaticMapProvider
import com.example.gpsmapcamera.data.media.QrCodeGenerator
import com.example.gpsmapcamera.data.media.StampLayout
import com.example.gpsmapcamera.data.media.StampPicture
import com.example.gpsmapcamera.data.media.StampRenderer
import com.example.gpsmapcamera.data.media.StampRow
import com.example.gpsmapcamera.data.media.StampRowStyle
import com.example.gpsmapcamera.data.media.buildStampRows
import com.example.gpsmapcamera.data.media.logoUri
import com.example.gpsmapcamera.data.media.stampClockTexts
import com.example.gpsmapcamera.data.media.stampPictures
import com.example.gpsmapcamera.data.media.statusTag
import com.example.gpsmapcamera.data.media.usesLargeClock
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.StampBranding
import com.example.gpsmapcamera.data.model.StampFontStyle
import com.example.gpsmapcamera.data.model.StampTemplateConfig
import com.example.gpsmapcamera.ui.localization.stampText
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.LinkBlue
import com.example.gpsmapcamera.ui.theme.MapCanvasBg
import com.example.gpsmapcamera.ui.theme.MapParkTint
import com.example.gpsmapcamera.ui.theme.MapRoadStroke
import com.example.gpsmapcamera.ui.theme.MapRoadTint
import com.example.gpsmapcamera.ui.theme.MapWaterTint
import com.example.gpsmapcamera.ui.theme.isDarkPalette
import kotlin.math.cos
import kotlin.math.sin

/**
 * Modern atmospheric animated cartographic backdrop for Splash & Permission screens.
 */
@Composable
fun MapBackdropContainer(
    modifier: Modifier = Modifier,
    showYellowSideBars: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mapBackdropMotion")
    val radarWave by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarWave"
    )
    val beaconFloat by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beaconFloat"
    )
    val routePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "routePhase"
    )

    val dark = isDarkPalette
    val bgBase = MapCanvasBg
    val parkTint = MapParkTint
    val waterTint = MapWaterTint
    val roadCore = MapRoadTint
    val roadCasing = MapRoadStroke
    val gridLineColor = if (dark) Color(0xFF28354E).copy(alpha = 0.45f) else Color(0xFFD6E4F2).copy(alpha = 0.60f)
    val accentGlowTop = if (dark) Color(0xFF1D4ED8).copy(alpha = 0.16f) else Color(0xFFBAE6FD).copy(alpha = 0.34f)
    val accentGlowBottom = if (dark) Color(0xFFF59E0B).copy(alpha = 0.08f) else BrandYellow.copy(alpha = 0.10f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBase)
            .drawWithCache {
                val w = size.width
                val h = size.height

                val riverPath = Path().apply {
                    moveTo(w * 0.98f, h * 0.62f)
                    cubicTo(w * 0.72f, h * 0.69f, w * 0.92f, h * 0.86f, w * 0.95f, h * 1.02f)
                }
                val routePath = Path().apply {
                    moveTo(-w * 0.05f, h * 0.74f)
                    cubicTo(w * 0.25f, h * 0.67f, w * 0.48f, h * 0.49f, w * 0.76f, h * 0.43f)
                    cubicTo(w * 0.88f, h * 0.40f, w * 0.96f, h * 0.28f, w * 1.04f, h * 0.16f)
                }
                val parkBlob1 = Path().apply {
                    moveTo(w * 0.70f, h * 0.10f)
                    cubicTo(w * 0.84f, h * 0.08f, w * 0.95f, h * 0.16f, w * 0.93f, h * 0.25f)
                    cubicTo(w * 0.90f, h * 0.31f, w * 0.73f, h * 0.28f, w * 0.68f, h * 0.20f)
                    close()
                }
                val parkBlob2 = Path().apply {
                    moveTo(w * 0.50f, h * 0.51f)
                    cubicTo(w * 0.67f, h * 0.48f, w * 0.78f, h * 0.60f, w * 0.72f, h * 0.71f)
                    cubicTo(w * 0.64f, h * 0.77f, w * 0.48f, h * 0.70f, w * 0.47f, h * 0.58f)
                    close()
                }
                val waterBlob = Path().apply {
                    moveTo(w * 0.16f, h * 0.37f)
                    cubicTo(w * 0.28f, h * 0.34f, w * 0.44f, h * 0.39f, w * 0.41f, h * 0.46f)
                    cubicTo(w * 0.37f, h * 0.51f, w * 0.19f, h * 0.48f, w * 0.15f, h * 0.42f)
                    close()
                }

                val roadDashEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 18f), 0f)
                val gridStroke = Stroke(width = 1.1.dp.toPx())
                val riverStroke = Stroke(width = 24f, cap = StrokeCap.Round)

                onDrawBehind {
                    // Atmospheric depth washes
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentGlowTop, Color.Transparent),
                            center = Offset(w * 0.85f, h * 0.16f),
                            radius = w * 0.85f
                        ),
                        radius = w * 0.85f,
                        center = Offset(w * 0.85f, h * 0.16f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentGlowBottom, Color.Transparent),
                            center = Offset(w * 0.18f, h * 0.84f),
                            radius = w * 0.75f
                        ),
                        radius = w * 0.75f,
                        center = Offset(w * 0.18f, h * 0.84f)
                    )

                    // Topographic coordinate grid lines
                    val cols = 5
                    for (c in 1 until cols) {
                        val x = w * (c / cols.toFloat())
                        drawLine(gridLineColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }
                    val rows = 8
                    for (r in 1 until rows) {
                        val y = h * (r / rows.toFloat())
                        drawLine(gridLineColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    }

                    // Organic terrain & water regions
                    drawPath(waterBlob, color = waterTint.copy(alpha = 0.62f))
                    drawPath(parkBlob1, color = parkTint.copy(alpha = 0.55f))
                    drawPath(parkBlob2, color = parkTint.copy(alpha = 0.48f))
                    drawPath(riverPath, color = waterTint.copy(alpha = 0.78f), style = riverStroke)

                    // Precision contour rings
                    drawCircle(
                        color = gridLineColor.copy(alpha = 0.5f),
                        radius = w * 0.44f,
                        center = Offset(w * 0.5f, h * 0.45f),
                        style = gridStroke
                    )
                    drawCircle(
                        color = gridLineColor.copy(alpha = 0.35f),
                        radius = w * 0.64f,
                        center = Offset(w * 0.5f, h * 0.45f),
                        style = gridStroke
                    )

                    // Cased cartographic streets
                    fun drawRoad(start: Offset, end: Offset, width: Float) {
                        drawLine(roadCasing, start, end, strokeWidth = width + 4f, cap = StrokeCap.Round)
                        drawLine(roadCore, start, end, strokeWidth = width, cap = StrokeCap.Round)
                    }
                    drawRoad(Offset(0f, h * 0.18f), Offset(w, h * 0.14f), 9f)
                    drawRoad(Offset(0f, h * 0.46f), Offset(w, h * 0.42f), 11f)
                    drawRoad(Offset(0f, h * 0.75f), Offset(w, h * 0.68f), 9f)
                    drawRoad(Offset(w * 0.31f, 0f), Offset(w * 0.26f, h), 9f)
                    drawRoad(Offset(w * 0.73f, 0f), Offset(w * 0.81f, h), 10f)

                    // Animated GPS navigation route shimmer
                    drawPath(
                        path = routePath,
                        color = LinkBlue.copy(alpha = if (dark) 0.22f else 0.14f),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 18f), -routePhase * 42f)
                        )
                    )
                    // Subtle faint route under-dash for texture
                    drawPath(
                        path = routePath,
                        color = BrandYellow.copy(alpha = if (dark) 0.16f else 0.20f),
                        style = Stroke(width = 1.5.dp.toPx(), pathEffect = roadDashEffect)
                    )

                    // Expanding GPS sonar ripple around focal anchor
                    val rippleCenter = Offset(w * 0.76f, h * 0.43f)
                    val r1 = (12f + radarWave * w * 0.14f)
                    val a1 = (1f - radarWave).coerceIn(0f, 1f) * 0.35f
                    drawCircle(
                        color = LinkBlue.copy(alpha = a1),
                        radius = r1,
                        center = rippleCenter,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    val secondWave = (radarWave + 0.5f) % 1f
                    val r2 = (12f + secondWave * w * 0.14f)
                    val a2 = (1f - secondWave).coerceIn(0f, 1f) * 0.26f
                    drawCircle(
                        color = BrandYellow.copy(alpha = a2),
                        radius = r2,
                        center = rippleCenter,
                        style = Stroke(width = 1.6.dp.toPx())
                    )

                    // Animated softly floating map beacons
                    val floatShift = (beaconFloat - 0.5f) * 8f
                    fun drawBeacon(cx: Float, cy: Float, color: Color, phaseOffset: Float) {
                        val pulseAlpha = 0.22f + 0.16f * ((beaconFloat + phaseOffset) % 1f)
                        drawCircle(color.copy(alpha = pulseAlpha), radius = 14f, center = Offset(cx, cy + floatShift))
                        drawCircle(color.copy(alpha = 0.85f), radius = 5.5f, center = Offset(cx, cy + floatShift))
                        drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.2f, center = Offset(cx, cy + floatShift))
                    }
                    drawBeacon(w * 0.16f, h * 0.16f, Color(0xFF22C55E), 0.1f)
                    drawBeacon(w * 0.76f, h * 0.43f, LinkBlue, 0.35f)
                    drawBeacon(w * 0.64f, h * 0.60f, Color(0xFFEF4444), 0.6f)
                    drawBeacon(w * 0.27f, h * 0.71f, Color(0xFFF59E0B), 0.85f)
                }
            }
    ) {
        if (showYellowSideBars) {
            val edgeBrush = Brush.verticalGradient(
                colors = listOf(
                    BrandYellow.copy(alpha = 0.15f),
                    BrandYellow,
                    BrandYellow,
                    BrandYellow.copy(alpha = 0.15f)
                )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .background(edgeBrush)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .background(edgeBrush)
            )
        }

        content()
    }
}

/**
 * Original precision-crafted GPS Map Camera vector emblem:
 * midnight navy card + corner viewfinder reticles + golden GPS pin housing a 6-blade optical shutter iris.
 */
@Composable
fun GpsAppLogoBadge(
    size: Dp = 68.dp,
    modifier: Modifier = Modifier,
    /** Turns the shutter blades, in degrees; only used by the loading animation. */
    shutterAngle: () -> Float = { 0f }
) {
    val frameRadiusRatio = 0.24f
    Canvas(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * frameRadiusRatio))
    ) {
        val w = this.size.width
        val h = this.size.height

        // Midnight navy card base matching adaptive icon
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0E1B3A), Color(0xFF152852), Color(0xFF081126)),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
        // Radial ambient blue optical glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x452563EB), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.46f),
                radius = w * 0.56f
            ),
            radius = w * 0.56f,
            center = Offset(w * 0.5f, h * 0.46f)
        )

        // Subtle cartographic meridian arc
        drawCircle(
            color = Color(0xFF60A5FA).copy(alpha = 0.16f),
            radius = w * 0.44f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = (w * 0.012f).coerceAtLeast(0.8f))
        )

        // Corner viewfinder reticles
        val pad = w * 0.115f
        val arm = w * 0.13f
        val reticleStroke = Stroke(
            width = (w * 0.036f).coerceAtLeast(1.2f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val bracketPath = Path().apply {
            moveTo(pad, pad + arm); lineTo(pad, pad); lineTo(pad + arm, pad)
            moveTo(w - pad - arm, pad); lineTo(w - pad, pad); lineTo(w - pad, pad + arm)
            moveTo(pad, h - pad - arm); lineTo(pad, h - pad); lineTo(pad + arm, h - pad)
            moveTo(w - pad - arm, h - pad); lineTo(w - pad, h - pad); lineTo(w - pad, h - pad - arm)
        }
        drawPath(bracketPath, color = Color(0xFFE0F2FE).copy(alpha = 0.88f), style = reticleStroke)

        // GPS ground lock pulse ring + beacon dot below pin tip
        val tipY = h * 0.80f
        drawOval(
            color = Color(0xFF38BDF8).copy(alpha = 0.25f),
            topLeft = Offset(w * 0.34f, tipY - h * 0.035f),
            size = Size(w * 0.32f, h * 0.095f)
        )
        drawOval(
            color = Color(0xFF38BDF8).copy(alpha = 0.72f),
            topLeft = Offset(w * 0.34f, tipY - h * 0.035f),
            size = Size(w * 0.32f, h * 0.095f),
            style = Stroke(width = (w * 0.014f).coerceAtLeast(0.8f))
        )
        drawCircle(
            color = Color(0xFF38BDF8),
            radius = (w * 0.026f).coerceAtLeast(1.1f),
            center = Offset(w * 0.50f, tipY + h * 0.01f)
        )

        // Geometric Golden GPS Pin silhouette (exact tangent bowl + tapered point)
        val cx = w * 0.50f
        val cy = h * 0.42f
        val pinRadius = w * 0.255f
        val d = tipY - cy
        val sinA = (pinRadius / d).coerceIn(0f, 0.99f)
        val thetaFromDownDeg = Math.toDegrees(kotlin.math.acos(sinA.toDouble())).toFloat()
        val startDeg = 90f + thetaFromDownDeg
        val sweepDeg = 360f - 2f * thetaFromDownDeg

        val shadowPin = Path().apply {
            arcTo(
                rect = Rect(cx - pinRadius, cy + h * 0.022f - pinRadius, cx + pinRadius, cy + h * 0.022f + pinRadius),
                startAngleDegrees = startDeg,
                sweepAngleDegrees = sweepDeg,
                forceMoveTo = true
            )
            lineTo(cx, tipY + h * 0.024f)
            close()
        }
        drawPath(shadowPin, color = Color(0x55040814))

        val pinPath = Path().apply {
            arcTo(
                rect = Rect(cx - pinRadius, cy - pinRadius, cx + pinRadius, cy + pinRadius),
                startAngleDegrees = startDeg,
                sweepAngleDegrees = sweepDeg,
                forceMoveTo = true
            )
            lineTo(cx + w * 0.018f, tipY - h * 0.022f)
            quadraticTo(cx, tipY + h * 0.004f, cx - w * 0.018f, tipY - h * 0.022f)
            close()
        }
        drawPath(
            path = pinPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFE135), BrandYellow, Color(0xFFE5A400)),
                start = Offset(cx - pinRadius, cy - pinRadius),
                end = Offset(cx + pinRadius, tipY)
            )
        )

        // Camera optical barrel & dark cavity
        drawCircle(color = Color(0xFF16213A), radius = pinRadius * 0.72f, center = Offset(cx, cy))
        drawCircle(
            color = Color(0xFF64748B).copy(alpha = 0.55f),
            radius = pinRadius * 0.67f,
            center = Offset(cx, cy),
            style = Stroke(width = (w * 0.014f).coerceAtLeast(0.7f))
        )
        val wellRadius = pinRadius * 0.56f
        drawCircle(color = Color(0xFF080E1E), radius = wellRadius, center = Offset(cx, cy))

        // Six shutter iris blades clipped inside optical cavity
        val wellClip = Path().apply {
            addOval(Rect(cx - wellRadius, cy - wellRadius, cx + wellRadius, cy + wellRadius))
        }
        val innerHexR = pinRadius * 0.27f
        val bladeColors = listOf(
            Color(0xFF1E3A63), Color(0xFF274A7C), Color(0xFF172F54),
            Color(0xFF1E3A63), Color(0xFF274A7C), Color(0xFF172F54)
        )
        val turn = shutterAngle().toDouble()
        clipPath(wellClip) {
            for (i in 0 until 6) {
                val a0 = Math.toRadians((i * 60.0) - 90.0 + turn)
                val a1 = Math.toRadians(((i + 1) * 60.0) - 90.0 + turn)
                val aOuter = Math.toRadians((i * 60.0) - 60.0 + turn)
                val p0 = Offset(cx + (innerHexR * cos(a0)).toFloat(), cy + (innerHexR * sin(a0)).toFloat())
                val p1 = Offset(cx + (innerHexR * cos(a1)).toFloat(), cy + (innerHexR * sin(a1)).toFloat())
                val pEdge = Offset(cx + (wellRadius * 1.15f * cos(aOuter)).toFloat(), cy + (wellRadius * 1.15f * sin(aOuter)).toFloat())
                val pPrevEdge = Offset(
                    cx + (wellRadius * 1.15f * cos(aOuter - Math.toRadians(60.0))).toFloat(),
                    cy + (wellRadius * 1.15f * sin(aOuter - Math.toRadians(60.0))).toFloat()
                )
                val blade = Path().apply {
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(pEdge.x, pEdge.y)
                    lineTo(pPrevEdge.x, pPrevEdge.y)
                    close()
                }
                drawPath(blade, color = bladeColors[i])
            }
        }

        // Luminous sapphire glass core + pupil + specular highlight
        val glassRadius = pinRadius * 0.27f
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)),
                start = Offset(cx - glassRadius, cy - glassRadius),
                end = Offset(cx + glassRadius, cy + glassRadius)
            ),
            radius = glassRadius,
            center = Offset(cx, cy)
        )
        drawCircle(color = Color(0xFF061026), radius = pinRadius * 0.115f, center = Offset(cx, cy))
        drawCircle(
            color = Color.White.copy(alpha = 0.92f),
            radius = (pinRadius * 0.075f).coerceAtLeast(0.8f),
            center = Offset(cx - glassRadius * 0.42f, cy - glassRadius * 0.42f)
        )
        drawCircle(
            color = Color(0xFFBAE6FD).copy(alpha = 0.65f),
            radius = (pinRadius * 0.04f).coerceAtLeast(0.5f),
            center = Offset(cx + glassRadius * 0.42f, cy + glassRadius * 0.40f)
        )
    }
}

/**
 * Crisp Canvas-drawn country flags for all languages shown in Language Selector screenshots.
 */
@Composable
fun CountryFlagIcon(
    languageCode: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(4.dp)
    Canvas(
        modifier = modifier
            .size(width = 38.dp, height = 26.dp)
            .clip(shape)
            .border(0.6.dp, Color(0x22000000), shape)
    ) {
        val w = size.width
        val h = size.height
        when (languageCode) {
            "en" -> { // USA
                drawRect(Color.White)
                val stripeH = h / 13f
                for (i in 0 until 13 step 2) {
                    drawRect(Color(0xFFB22234), Offset(0f, i * stripeH), Size(w, stripeH))
                }
                drawRect(Color(0xFF3C3B6E), Offset.Zero, Size(w * 0.44f, stripeH * 7f))
                for (r in 1..3) {
                    for (c in 1..4) {
                        drawCircle(
                            Color.White,
                            radius = w * 0.018f,
                            center = Offset(c * w * 0.088f, r * stripeH * 1.7f)
                        )
                    }
                }
            }
            "indian" -> { // India
                drawRect(Color(0xFFFF9933), Offset.Zero, Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFF138808), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
                drawCircle(
                    color = Color(0xFF000080),
                    radius = h * 0.13f,
                    center = Offset(w / 2f, h / 2f),
                    style = Stroke(width = 2.2f)
                )
                drawCircle(Color(0xFF000080), radius = h * 0.03f, center = Offset(w / 2f, h / 2f))
            }
            "id" -> { // Indonesia
                drawRect(Color(0xFFCE1126), Offset.Zero, Size(w, h / 2f))
                drawRect(Color.White, Offset(0f, h / 2f), Size(w, h / 2f))
            }
            "es" -> { // Spain
                drawRect(Color(0xFFAA151B), Offset.Zero, Size(w, h * 0.25f))
                drawRect(Color(0xFFF1BF00), Offset(0f, h * 0.25f), Size(w, h * 0.50f))
                drawRect(Color(0xFFAA151B), Offset(0f, h * 0.75f), Size(w, h * 0.25f))
                drawCircle(Color(0xFFAA151B), radius = h * 0.12f, center = Offset(w * 0.28f, h * 0.5f))
            }
            "vi" -> { // Vietnam
                drawRect(Color(0xFFDA251D))
                drawStar(Offset(w * 0.5f, h * 0.5f), h * 0.28f, Color(0xFFFFFF00))
            }
            "th" -> { // Thailand
                drawRect(Color(0xFFA51931), Offset.Zero, Size(w, h / 6f))
                drawRect(Color.White, Offset(0f, h / 6f), Size(w, h / 6f))
                drawRect(Color(0xFF2D2A4A), Offset(0f, h * 2f / 6f), Size(w, h * 2f / 6f))
                drawRect(Color.White, Offset(0f, h * 4f / 6f), Size(w, h / 6f))
                drawRect(Color(0xFFA51931), Offset(0f, h * 5f / 6f), Size(w, h / 6f))
            }
            "pt" -> { // Portugal
                drawRect(Color(0xFF006600), Offset.Zero, Size(w * 0.4f, h))
                drawRect(Color(0xFFFF0000), Offset(w * 0.4f, 0f), Size(w * 0.6f, h))
                drawCircle(Color(0xFFFFCC00), radius = h * 0.19f, center = Offset(w * 0.4f, h * 0.5f))
                drawCircle(Color(0xFF003399), radius = h * 0.10f, center = Offset(w * 0.4f, h * 0.5f))
            }
            "ru" -> { // Russia
                drawRect(Color.White, Offset.Zero, Size(w, h / 3f))
                drawRect(Color(0xFF0039A6), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFD52B1E), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
            }
            "fr" -> { // France
                drawRect(Color(0xFF0055A4), Offset.Zero, Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFEF4135), Offset(w * 2f / 3f, 0f), Size(w / 3f, h))
            }
            "ko" -> { // South Korea
                drawRect(Color.White)
                drawCircle(Color(0xFFCD2E3A), radius = h * 0.24f, center = Offset(w * 0.5f, h * 0.5f))
                drawArc(
                    color = Color(0xFF0047A0),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.5f - h * 0.24f, h * 0.26f),
                    size = Size(h * 0.48f, h * 0.48f)
                )
                // Four corner trigrams
                val trigram = Color(0xFF111111)
                drawLine(trigram, Offset(w * 0.16f, h * 0.22f), Offset(w * 0.26f, h * 0.15f), strokeWidth = 2.5f)
                drawLine(trigram, Offset(w * 0.74f, h * 0.15f), Offset(w * 0.84f, h * 0.22f), strokeWidth = 2.5f)
                drawLine(trigram, Offset(w * 0.16f, h * 0.78f), Offset(w * 0.26f, h * 0.85f), strokeWidth = 2.5f)
                drawLine(trigram, Offset(w * 0.74f, h * 0.85f), Offset(w * 0.84f, h * 0.78f), strokeWidth = 2.5f)
            }
            "de" -> { // Germany
                drawRect(Color(0xFF111111), Offset.Zero, Size(w, h / 3f))
                drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFFFCE00), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
            }
            "it" -> { // Italy
                drawRect(Color(0xFF009246), Offset.Zero, Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFCE2B37), Offset(w * 2f / 3f, 0f), Size(w / 3f, h))
            }
            "zh" -> { // China
                drawRect(Color(0xFFDE2910))
                drawStar(Offset(w * 0.22f, h * 0.32f), h * 0.16f, Color(0xFFFFDE00))
                drawStar(Offset(w * 0.36f, h * 0.18f), h * 0.06f, Color(0xFFFFDE00))
                drawStar(Offset(w * 0.40f, h * 0.30f), h * 0.06f, Color(0xFFFFDE00))
                drawStar(Offset(w * 0.36f, h * 0.42f), h * 0.06f, Color(0xFFFFDE00))
            }
            "ms" -> { // Malaysia
                drawRect(Color.White)
                val sH = h / 14f
                for (i in 0 until 14 step 2) {
                    drawRect(Color(0xFFCC0001), Offset(0f, i * sH), Size(w, sH))
                }
                drawRect(Color(0xFF010066), Offset.Zero, Size(w * 0.48f, sH * 8f))
                drawCircle(Color(0xFFFFCC00), radius = h * 0.18f, center = Offset(w * 0.20f, sH * 4f))
                drawCircle(Color(0xFF010066), radius = h * 0.15f, center = Offset(w * 0.23f, sH * 4f))
                drawStar(Offset(w * 0.33f, sH * 4f), h * 0.11f, Color(0xFFFFCC00))
            }
            "ar" -> { // Saudi Arabia: the Shahada above a sword on green
                val green = Color(0xFF006C35)
                drawRect(green)
                flagText("لا إله إلا الله محمد رسول الله", w / 2f, h * 0.48f, h * 0.24f, w * 0.78f, android.graphics.Color.WHITE)
                drawLine(Color.White, Offset(w * 0.22f, h * 0.70f), Offset(w * 0.72f, h * 0.70f), strokeWidth = h * 0.045f)
                drawLine(Color.White, Offset(w * 0.66f, h * 0.62f), Offset(w * 0.66f, h * 0.78f), strokeWidth = h * 0.04f)
                drawLine(Color.White, Offset(w * 0.72f, h * 0.70f), Offset(w * 0.78f, h * 0.70f), strokeWidth = h * 0.07f)
            }
            "ur" -> { // Pakistan
                val green = Color(0xFF01411C)
                drawRect(Color.White)
                drawRect(green, Offset(w * 0.25f, 0f), Size(w * 0.75f, h))
                drawCircle(Color.White, radius = h * 0.30f, center = Offset(w * 0.60f, h * 0.53f))
                drawCircle(green, radius = h * 0.26f, center = Offset(w * 0.645f, h * 0.465f))
                drawStar(Offset(w * 0.715f, h * 0.36f), h * 0.11f, Color.White)
            }
            "fa" -> { // Iran: green, white and red with the emblem and the Takbir edging
                drawRect(Color(0xFF239F40), Offset.Zero, Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFDA0000), Offset(0f, h * 2f / 3f), Size(w, h / 3f))
                val dashW = w / 24f
                for (i in 0 until 11) {
                    val x = dashW * (1.5f + i * 2f)
                    drawRect(Color.White, Offset(x, h / 3f - h * 0.05f), Size(dashW, h * 0.03f))
                    drawRect(Color.White, Offset(x, h * 2f / 3f + h * 0.02f), Size(dashW, h * 0.03f))
                }
                flagText("\u262B", w / 2f, h * 0.61f, h * 0.30f, w, android.graphics.Color.rgb(0xDA, 0, 0))
            }
            "tr" -> { // Türkiye
                val red = Color(0xFFE30A17)
                drawRect(red)
                drawCircle(Color.White, radius = h * 0.25f, center = Offset(w * 0.36f, h / 2f))
                drawCircle(red, radius = h * 0.20f, center = Offset(w * 0.40f, h / 2f))
                drawStar(Offset(w * 0.55f, h / 2f), h * 0.125f, Color.White)
            }
            "ja" -> { // Japan
                drawRect(Color.White)
                drawCircle(Color(0xFFBC002D), radius = h * 0.30f, center = Offset(w / 2f, h / 2f))
            }
            else -> drawRect(Color(0xFFE2E8F0))
        }
    }
}

/** Centred text on a flag, shrunk to [maxWidth] when needed; [baseline] is the text baseline. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.flagText(
    text: String,
    centerX: Float,
    baseline: Float,
    textSize: Float,
    maxWidth: Float,
    color: Int
) {
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        this.textSize = textSize
        textAlign = android.graphics.Paint.Align.CENTER
    }
    val width = paint.measureText(text)
    if (width > maxWidth) paint.textScaleX = maxWidth / width
    drawContext.canvas.nativeCanvas.drawText(text, centerX, baseline, paint)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val innerRadius = outerRadius * 0.4f
    val path = Path()
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36.0) - 90.0)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * kotlin.math.cos(angle)).toFloat()
        val y = center.y + (r * kotlin.math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

/** Map pictures for thumbnails; null (the default) keeps the drawn map. */
val LocalStaticMaps = staticCompositionLocalOf<StaticMapProvider?> { null }

/**
 * Mini square map thumbnail used inside live GPS stamp card, Edit Address card, and Templates.
 */
@Composable
fun MiniMapThumbnail(
    mapStyle: MapStyleType,
    modifier: Modifier = Modifier,
    showGoogleLabel: Boolean = false,
    location: LocationData? = null
) {
    val maps = LocalStaticMaps.current
    val image by produceState<MapImage?>(
        initialValue = location?.let { maps?.cached(it, mapStyle) },
        maps, mapStyle, location?.latitude, location?.longitude
    ) {
        value = location?.let { maps?.load(it, mapStyle) }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
    ) {
        image?.let {
            Image(
                bitmap = it.bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (image == null) {
                val bg = when (mapStyle) {
                    MapStyleType.SATELLITE, MapStyleType.HYBRID -> Color(0xFF2B4A38)
                    MapStyleType.TERRAIN -> Color(0xFFDCE8D2)
                    MapStyleType.NORMAL -> Color(0xFFF3F4EF)
                }
                drawRect(bg)
                // Park block
                drawRoundRect(
                    color = when (mapStyle) {
                        MapStyleType.SATELLITE, MapStyleType.HYBRID -> Color(0xFF1F382A)
                        else -> Color(0xFFCDEAC9)
                    },
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.36f, h * 0.32f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Roads
                val roadColor = when (mapStyle) {
                    MapStyleType.SATELLITE -> Color(0xFF546E5C)
                    MapStyleType.HYBRID -> Color(0xFFF5C842)
                    else -> Color.White
                }
                drawLine(roadColor, Offset(0f, h * 0.34f), Offset(w, h * 0.56f), strokeWidth = 5f)
                drawLine(roadColor, Offset(w * 0.42f, 0f), Offset(w * 0.65f, h), strokeWidth = 6f)
                drawLine(roadColor.copy(alpha = 0.7f), Offset(0f, h * 0.75f), Offset(w, h * 0.68f), strokeWidth = 3f)

            }

            // Red pin
            val cx = w * (image?.pinX ?: 0.5f)
            val cy = h * (image?.pinY ?: 0.48f)
            val pinR = minOf(minOf(w, h) * 0.085f, 9.dp.toPx())
            drawCircle(Color(0xFFE53935), radius = pinR, center = Offset(cx, cy - pinR * 0.35f))
            val pinTail = Path().apply {
                moveTo(cx - pinR * 0.72f, cy + pinR * 0.15f)
                lineTo(cx, cy + pinR * 1.4f)
                lineTo(cx + pinR * 0.72f, cy + pinR * 0.15f)
                close()
            }
            drawPath(pinTail, Color(0xFFE53935))
            drawCircle(Color.White, radius = pinR * 0.36f, center = Offset(cx, cy - pinR * 0.35f))
        }

        image?.credit?.let { credit ->
            Text(
                text = credit,
                color = Color.White,
                fontSize = 5.5.sp,
                lineHeight = 7.sp,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(Color(0x80000000))
                    .padding(horizontal = 2.dp)
            )
        }
        if (showGoogleLabel) {
            Text(
                text = "Google",
                color = Color(0xFF334155),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 5.dp, bottom = 3.dp)
            )
        }
    }
}

/** Live stamp on the camera and in the template list; [StampRenderer] draws the same on saved pictures. */
@Composable
fun LiveGpsStampOverlay(
    location: LocationData,
    sensors: SensorData,
    template: StampTemplateConfig,
    note: String,
    timestampMs: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showBadgeOverride: Boolean? = null,
    showCameraIndicator: Boolean = false,
    isFrontCamera: Boolean = false,
    branding: StampBranding = StampBranding(),
    pictureWidth: Dp = LocalConfiguration.current.screenWidthDp.dp
) {
    // The stamp is part of the picture: like in the saved photo it scales with the picture's size,
    // and the phone's text size setting doesn't change it.
    val density = LocalDensity.current
    val pictureScale = (pictureWidth.value / StampLayout.DESIGN_WIDTH).coerceIn(0.5f, 1.4f) *
        template.stampSize.scale * (if (compact) 0.85f else 1f)
    val fontFamily = when (template.fontStyle) {
        StampFontStyle.MONOSPACE -> FontFamily.Monospace
        StampFontStyle.SERIF -> FontFamily.Serif
        else -> FontFamily.SansSerif
    }
    val tag = template.statusTag
    val showBadge = showBadgeOverride ?: template.showAppBadge
    val pictures = stampPictures(template, location)
    val pictureSize = StampLayout.pictureSize(template, pictures.isPair).dp
    val textFactor = StampLayout.textFactor(template, pictures.isPair)
    val stripe = if (template.showAccentStripe) StampLayout.STRIPE else 0f

    CompositionLocalProvider(LocalDensity provides Density(density.density * pictureScale, fontScale = 1f)) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(StampLayout.CORNER.dp))
                .background(Color(0xFF0A0E16).copy(alpha = template.overlayOpacity.coerceIn(0.35f, 0.95f)))
                .accentStripe(template)
                .padding(
                    start = (StampLayout.PADDING_H + stripe).dp,
                    end = StampLayout.PADDING_H.dp,
                    top = StampLayout.PADDING_V.dp,
                    bottom = StampLayout.PADDING_V.dp
                ),
            verticalArrangement = Arrangement.spacedBy(StampLayout.HEADER_GAP.dp)
        ) {
            if (tag != null || showBadge || showCameraIndicator) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(StampLayout.HEADER_HEIGHT.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (tag != null) StampStatusTag(tag, Color(template.accentHex), fontFamily)
                    Spacer(Modifier.weight(1f))
                    if (showBadge || showCameraIndicator) StampBadge(showBadge, showCameraIndicator, isFrontCamera, fontFamily)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StampLayout.GAP.dp)
            ) {
                pictures.left?.let { StampPictureBox(it, location, sensors, template, pictureSize) }
                Column(modifier = Modifier.weight(1f)) {
                    if (template.showDateTime && template.usesLargeClock) StampClock(timestampMs, fontFamily, textFactor)
                    val rows = remember(location, sensors, template, note, branding, timestampMs) {
                        buildStampRows(location, sensors, template, note, branding, timestampMs)
                    }
                    rows.forEach { StampRowText(it, fontFamily, textFactor) }
                }
                template.logoUri(branding)?.let { logo ->
                    AsyncImage(
                        model = logo,
                        contentDescription = "Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(StampLayout.COMPANY_LOGO.dp)
                    )
                }
                pictures.right?.let { StampPictureBox(it, location, sensors, template, pictureSize) }
            }
        }
    }
}

/** Small coloured label such as "Check In", "Progress" or "Safety". */
@Composable
private fun StampStatusTag(text: String, color: Color, fontFamily: FontFamily) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(StampLayout.TAG_CORNER.dp))
            .background(color)
            .padding(horizontal = StampLayout.TAG_PADDING.dp),
        contentAlignment = Alignment.Center
    ) {
        StampHeaderText(text, Color.White, fontFamily)
    }
}

/** App name with logo, and which camera took the picture, at the top right inside the box. */
@Composable
private fun StampBadge(showName: Boolean, showCameraIndicator: Boolean, isFrontCamera: Boolean, fontFamily: FontFamily) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (showName) {
            GpsAppLogoBadge(size = StampLayout.BADGE_LOGO.dp)
            StampHeaderText("GPS Map Camera", Color.White, fontFamily)
        }
        if (showCameraIndicator) StampHeaderText(if (isFrontCamera) "• Front Cam" else "• Rear Cam", BrandYellow, fontFamily)
    }
}

@Composable
private fun StampHeaderText(text: String, color: Color, fontFamily: FontFamily) {
    Text(
        text = text,
        color = color,
        fontSize = StampLayout.HEADER_TEXT.sp,
        lineHeight = (StampLayout.HEADER_TEXT * 1.2f).sp,
        letterSpacing = 0.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = fontFamily,
        maxLines = 1
    )
}

@Composable
private fun StampPictureBox(
    picture: StampPicture,
    location: LocationData,
    sensors: SensorData,
    template: StampTemplateConfig,
    size: Dp
) {
    when (picture) {
        StampPicture.MAP -> MiniMapThumbnail(location = location, mapStyle = template.mapType, modifier = Modifier.size(size))
        StampPicture.QR_CODE -> QrCodeStampBox(payload = StampRenderer.mapLink(location), modifier = Modifier.size(size))
        StampPicture.COMPASS -> Column(Modifier.size(size), horizontalAlignment = Alignment.CenterHorizontally) {
            val showLabel = template.showOrientationLabel
            CompassDialWidget(
                azimuthDegrees = sensors.azimuthDegrees,
                cardinal = sensors.cardinalDirection,
                diameter = if (showLabel) size - StampLayout.COMPASS_LABEL_HEIGHT.dp else size
            )
            if (showLabel) {
                Box(Modifier.fillMaxWidth().height(StampLayout.COMPASS_LABEL_HEIGHT.dp), contentAlignment = Alignment.BottomCenter) {
                    Text(
                        text = stampText(sensors.orientationLabel),
                        color = Color.White,
                        autoSize = TextAutoSize.StepBased(minFontSize = 5.sp, maxFontSize = StampLayout.COMPASS_LABEL.sp, stepSize = 0.25.sp),
                        lineHeight = (StampLayout.COMPASS_LABEL * 1.2f).sp,
                        letterSpacing = 0.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** Large time with the date and weekday beside it. */
@Composable
private fun StampClock(timestampMs: Long, fontFamily: FontFamily, textFactor: Float) {
    val (time, date, day) = remember(timestampMs) { stampClockTexts(timestampMs) }
    Row(
        modifier = Modifier.height((StampLayout.CLOCK_HEIGHT * textFactor).dp).padding(bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = time,
            color = Color.White,
            fontSize = (StampLayout.CLOCK_TEXT * textFactor).sp,
            lineHeight = (StampLayout.CLOCK_TEXT * textFactor * 1.15f).sp,
            letterSpacing = 0.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            maxLines = 1
        )
        Box(Modifier.width(2.dp).fillMaxHeight(0.85f).background(BrandYellow))
        Column(Modifier.weight(1f, fill = false)) {
            listOf(date, day).forEach { line ->
                Text(
                    text = line,
                    color = Color.White,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 6.sp,
                        maxFontSize = (StampLayout.CLOCK_DATE_TEXT * textFactor).sp,
                        stepSize = 0.25.sp
                    ),
                    lineHeight = (StampLayout.CLOCK_DATE_TEXT * textFactor * 1.15f).sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
            }
        }
    }
}

private fun Modifier.accentStripe(template: StampTemplateConfig): Modifier =
    if (!template.showAccentStripe) this else drawBehind {
        drawRect(Color(template.accentHex), size = Size(StampLayout.STRIPE.dp.toPx(), size.height))
    }

@Composable
private fun StampRowText(row: StampRow, fontFamily: FontFamily, textFactor: Float) {
    val maxFont = textFactor * when (row.style) {
        StampRowStyle.TITLE, StampRowStyle.PROJECT -> StampLayout.TITLE_TEXT
        StampRowStyle.COMPANY -> StampLayout.COMPANY_TEXT
        else -> StampLayout.BODY_TEXT
    }
    // Same as the saved photo: an optional bold, coloured part and an optional coloured badge.
    val text = buildAnnotatedString {
        append(row.text)
        val part = row.highlight
        if (!part.isNullOrBlank() && row.text.contains(part)) {
            val start = row.text.lastIndexOf(part)
            addStyle(
                SpanStyle(color = row.highlightColor?.let { Color(it) } ?: Color.Unspecified, fontWeight = FontWeight.Bold),
                start,
                start + part.length
            )
        }
    }
    val badge = row.badgeColor
    Text(
        text = text,
        modifier = if (badge == null) Modifier else Modifier
            .padding(top = (maxFont * 0.1f).dp, bottom = (maxFont * 0.15f).dp)
            .clip(RoundedCornerShape((maxFont * 0.3f).dp))
            .background(Color(badge))
            .padding(horizontal = (maxFont * 0.45f).dp, vertical = (maxFont * 0.18f).dp),
        color = if (badge != null) Color.White else when (row.style) {
            StampRowStyle.TITLE, StampRowStyle.META, StampRowStyle.PROJECT -> Color.White
            StampRowStyle.COMPANY, StampRowStyle.NUMBER -> BrandYellow
            StampRowStyle.BODY -> Color(0xFFE6EAF0)
            StampRowStyle.PROGRESS -> Color(android.graphics.Color.parseColor(StampLayout.PROGRESS_GREEN))
        },
        autoSize = TextAutoSize.StepBased(minFontSize = (maxFont * 0.62f).sp, maxFontSize = maxFont.sp, stepSize = 0.25.sp),
        lineHeight = (maxFont * 1.25f).sp,
        letterSpacing = 0.sp,
        fontWeight = when (row.style) {
            StampRowStyle.BODY -> FontWeight.Normal
            StampRowStyle.TITLE -> FontWeight.Medium
            else -> FontWeight.Bold
        },
        fontFamily = fontFamily,
        maxLines = row.maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

/** Ring with degree marks, a yellow marker where the phone points, and the heading in the middle. */
@Composable
private fun CompassDialWidget(azimuthDegrees: Float, cardinal: String, diameter: Dp) {
    Box(modifier = Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = center
            fun at(degrees: Double, distance: Float): Offset {
                val rad = Math.toRadians(degrees - 90.0)
                return Offset(c.x + (distance * cos(rad)).toFloat(), c.y + (distance * sin(rad)).toFloat())
            }
            drawCircle(Color.White.copy(alpha = 0.45f), radius = r - 0.5.dp.toPx(), center = c, style = Stroke(width = 1.dp.toPx()))
            for (deg in 0 until 360 step 15) {
                drawLine(
                    color = if (deg == 0) Color(0xFFEF4444) else Color.White.copy(alpha = 0.78f),
                    start = at(deg.toDouble(), r * (if (deg % 45 == 0) 0.80f else 0.87f)),
                    end = at(deg.toDouble(), r * 0.95f),
                    strokeWidth = (if (deg % 90 == 0) 1.6f else 0.8f).dp.toPx()
                )
            }
            val marker = Path().apply {
                val tip = at(azimuthDegrees.toDouble(), r * 0.78f)
                val left = at(azimuthDegrees - 14.0, r * 0.57f)
                val right = at(azimuthDegrees + 14.0, r * 0.57f)
                moveTo(tip.x, tip.y)
                lineTo(left.x, left.y)
                lineTo(right.x, right.y)
                close()
            }
            drawPath(marker, BrandYellow)
        }
        val heading = diameter.value * 0.155f
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${azimuthDegrees.toInt()}°",
                color = Color.White,
                fontSize = heading.sp,
                lineHeight = (heading * 1.1f).sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = cardinal,
                color = Color.White,
                fontSize = (heading * 0.8f).sp,
                lineHeight = (heading * 0.95f).sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun QrCodeStampBox(payload: String, modifier: Modifier = Modifier) {
    val matrix = remember(payload) { QrCodeGenerator.generateMatrix(payload) }
    Canvas(modifier.clip(RoundedCornerShape(StampLayout.PICTURE_CORNER.dp)).background(Color.White)) {
        // Scanners need a clear border of a few modules around the code.
        val cell = size.width / (matrix.size + 6f)
        for (y in matrix.indices) {
            for (x in matrix[y].indices) {
                if (matrix[y][x]) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset((x + 3) * cell, (y + 3) * cell),
                        size = Size(cell + 0.5f, cell + 0.5f)
                    )
                }
            }
        }
    }
}
