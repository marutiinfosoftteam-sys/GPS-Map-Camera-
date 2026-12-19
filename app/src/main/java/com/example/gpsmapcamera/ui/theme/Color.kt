package com.example.gpsmapcamera.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** Set by GpsMapCameraTheme; every colour below that depends on it updates the screens using it. */
internal var isDarkPalette by mutableStateOf(false)

private fun themed(light: Color, dark: Color): Color = if (isDarkPalette) dark else light

// Brand & Screenshot Palette
val BrandYellow = Color(0xFFFFD000)
val BrandYellowDark = Color(0xFFF2C200)
val BrandYellowSoft = Color(0xFFFFF5CC)

val BrandNavy: Color get() = themed(Color(0xFF0F1A38), Color(0xFFE8ECF5))
/** Text and icons on yellow, which stays yellow in both themes. */
val OnBrandYellow = Color(0xFF0F1A38)
val BrandNavySecondary = Color(0xFF1A2547)
val TextPrimary: Color get() = themed(Color(0xFF0F1A38), Color(0xFFE8ECF5))
val TextSecondary: Color get() = themed(Color(0xFF5B6478), Color(0xFFA9B3C6))
val TextMuted = Color(0xFF8C94A4)

val MapCanvasBg: Color get() = themed(Color(0xFFF7FAFD), Color(0xFF0E131E))
val MapParkTint: Color get() = themed(Color(0xFFD9F0DB), Color(0xFF16291F))
val MapWaterTint: Color get() = themed(Color(0xFFDCEEF8), Color(0xFF182A3A))
val MapRoadTint: Color get() = themed(Color(0xFFFFFFFF), Color(0xFF232C3F))
val MapRoadStroke: Color get() = themed(Color(0xFFE7EEF6), Color(0xFF2A3448))

val SurfaceLight: Color get() = themed(Color(0xFFFFFFFF), Color(0xFF151C2B))
val SurfaceSubtle: Color get() = themed(Color(0xFFF3F5F8), Color(0xFF1E273B))
val DividerLight: Color get() = themed(Color(0xFFE6EAF0), Color(0xFF2E384D))

val CameraBg = Color(0xFF000000)
val StampOverlayBg = Color(0x9E000000)
val StampOverlaySolid = Color(0xCC0D111A)

val SuccessGreen = Color(0xFF22C55E)
val WarningAmber = Color(0xFFF59E0B)
val DestructiveRed = Color(0xFFE5534B)
val DestructiveBorder = Color(0xFFF5B7B1)
val BadgeRed = Color(0xFFEF4444)
val LinkBlue = Color(0xFF2563EB)

val SocialBlueTop = Color(0xFF1958CE)
val SocialBlueBottom = Color(0xFF64ADFA)
val GeofenceGreen = Color(0xFF22C55E)
val GeofenceFill = Color(0x4022C55E)
