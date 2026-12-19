package com.example.gpsmapcamera.ui.screens

import com.example.gpsmapcamera.ui.components.AnimatedLogoLoader
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.BuildConfig
import com.example.gpsmapcamera.ui.components.GpsAppLogoBadge
import com.example.gpsmapcamera.ui.components.MapBackdropContainer
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.LinkBlue
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.TextSecondary
import com.example.gpsmapcamera.ui.theme.isDarkPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val strings = appStrings()
    val context = LocalContext.current
    val density = LocalDensity.current

    // Fully visible from the first frame: a slow first draw must never leave a pale, almost white screen.
    val cardAlpha = remember { Animatable(1f) }
    val logoScale = remember { Animatable(0.80f) }
    val headerSlideY = remember { Animatable(14f) }
    val heroReveal = remember { Animatable(1f) }
    val footerAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Wait until Compose renders its first Splash frame before warming CameraX or counting down
        withFrameNanos { }

        launch { cardAlpha.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing)) }
        launch {
            logoScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch { headerSlideY.animateTo(0f, animationSpec = tween(420, easing = FastOutSlowInEasing)) }
        launch {
            delay(90L)
            heroReveal.animateTo(1f, animationSpec = tween(440, easing = FastOutSlowInEasing))
        }
        launch {
            delay(140L)
            footerAlpha.animateTo(1f, animationSpec = tween(360, easing = FastOutSlowInEasing))
        }

        // Defer CameraX provider lookup until after initial Splash frames swap cleanly
        delay(200L)
        ProcessCameraProvider.getInstance(context)

        delay(950L)
        onSplashFinished()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splashAmbient")
    val haloPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloPulse"
    )

    val shiftPx = with(density) { headerSlideY.value.dp.toPx() }
    val heroShiftPx = with(density) { ((1f - heroReveal.value) * 16f).dp.toPx() }
    val dark = isDarkPalette

    MapBackdropContainer(showYellowSideBars = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                // Elevated frosted showcase card keeping the iconic Splash layout modernized
                Surface(
                    color = SurfaceLight.copy(alpha = if (dark) 0.86f else 0.90f),
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .graphicsLayer {
                            alpha = cardAlpha.value
                            translationY = shiftPx
                        }
                        .border(
                            width = 1.dp,
                            color = if (dark) Color(0xFF2D3A54) else Color(0xFFE2E8F0),
                            shape = RoundedCornerShape(28.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(84.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(82.dp)
                                        .graphicsLayer {
                                            val s = 0.96f + haloPulse * 0.14f
                                            scaleX = s
                                            scaleY = s
                                            alpha = 0.35f - haloPulse * 0.18f
                                        }
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    LinkBlue.copy(alpha = 0.45f),
                                                    BrandYellow.copy(alpha = 0.25f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = logoScale.value
                                        scaleY = logoScale.value
                                    }
                                ) {
                                    GpsAppLogoBadge(size = 72.dp)
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.appTitle,
                                    color = BrandNavy,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.3).sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = strings.splashSubtitle,
                                    color = if (dark) TextSecondary else Color(0xFF3B4863),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.5.dp)
                                .graphicsLayer { scaleX = heroReveal.value }
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(BrandYellow, BrandYellow.copy(alpha = 0.3f), Color.Transparent)
                                    )
                                )
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .graphicsLayer {
                                    alpha = heroReveal.value
                                    translationY = heroShiftPx
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(BrandYellow, Color(0xFFF59E0B))
                                        )
                                    )
                            )
                            Text(
                                text = "${strings.splashHero1}\n${strings.splashHero2}\n${strings.splashHero3}",
                                color = BrandNavy,
                                // Single word per line in all 19 languages without wrapping mid-word
                                autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = 31.sp, stepSize = 0.5.sp),
                                softWrap = false,
                                maxLines = 3,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 1.24.em,
                                letterSpacing = (-0.5).sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Animated logo as the loading indicator + frosted version capsule
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(footerAlpha.value)
            ) {
                AnimatedLogoLoader()

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = SurfaceLight.copy(alpha = if (dark) 0.75f else 0.82f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.border(1.dp, DividerLight.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                ) {
                    Text(
                        text = "${strings.appVersionPrefix} ${BuildConfig.VERSION_NAME}",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
