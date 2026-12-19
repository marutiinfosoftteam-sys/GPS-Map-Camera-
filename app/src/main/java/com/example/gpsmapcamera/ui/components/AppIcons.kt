package com.example.gpsmapcamera.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight custom ImageVectors replacing material-icons-extended to keep APK size minimal
 * while matching the screenshot icons faithfully.
 */
object AppIcons {

    private fun outline(name: String, pathData: String, width: Float = 1.8f): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
            .addPath(
                addPathNodes(pathData),
                stroke = SolidColor(Color.White),
                strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
            .build()

    val BackArrow: ImageVector by lazy {
        ImageVector.Builder("BackArrow", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 5f)
                lineTo(8f, 12f)
                lineTo(15f, 19f)
            }
        }.build()
    }

    val ForwardArrow: ImageVector by lazy {
        ImageVector.Builder("ForwardArrow", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
                moveTo(13f, 6f)
                lineTo(19f, 12f)
                lineTo(13f, 18f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 13f)
                lineTo(9.5f, 17.5f)
                lineTo(19f, 7f)
            }
        }.build()
    }

    val ChevronDown: ImageVector by lazy {
        ImageVector.Builder("ChevronDown", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }.build()
    }

    val Plus: ImageVector by lazy {
        ImageVector.Builder("Plus", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.3f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }.build()
    }

    val MoreVert: ImageVector by lazy {
        ImageVector.Builder("MoreVert", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 6f); arcTo(1.7f, 1.7f, 0f, true, true, 11.99f, 6f); close()
                moveTo(12f, 12f); arcTo(1.7f, 1.7f, 0f, true, true, 11.99f, 12f); close()
                moveTo(12f, 18f); arcTo(1.7f, 1.7f, 0f, true, true, 11.99f, 18f); close()
            }
        }.build()
    }

    val Aperture: ImageVector by lazy {
        ImageVector.Builder("Aperture", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 2.5f)
                arcTo(9.5f, 9.5f, 0f, true, true, 11.99f, 2.5f)
                close()
                moveTo(14.3f, 8f); lineTo(20f, 17.9f)
                moveTo(9.7f, 8f); lineTo(21.1f, 8f)
                moveTo(7.4f, 12f); lineTo(13.1f, 2.1f)
                moveTo(9.7f, 16f); lineTo(4f, 6.1f)
                moveTo(14.3f, 16f); lineTo(2.9f, 16f)
                moveTo(16.6f, 12f); lineTo(10.9f, 21.9f)
            }
        }.build()
    }

    val FlashOff: ImageVector by lazy {
        ImageVector.Builder("FlashOff", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13f, 3f); lineTo(6f, 13f); lineTo(12f, 13f); lineTo(11f, 21f); lineTo(18f, 11f); lineTo(12f, 11f); close()
                moveTo(4f, 4f); lineTo(20f, 20f)
            }
        }.build()
    }

    val FlashOn: ImageVector by lazy {
        ImageVector.Builder("FlashOn", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13f, 2f); lineTo(5f, 13f); lineTo(12f, 13f); lineTo(11f, 22f); lineTo(19f, 11f); lineTo(12f, 11f); close()
            }
        }.build()
    }

    // Rounded outline, in the style of the reference app.
    val NoteAdd: ImageVector by lazy { outline("NoteAdd", "M12 21H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h6.5L19 8.5V13 M13.5 3v3.5a2 2 0 0 0 2 2H19 M8.5 12h6 M8.5 15.5h3.5 M18 16v6 M15 19h6") }

    val FileNameDoc: ImageVector get() = NoteAdd

    /** Card-style map with pin and fold creases matching the Image on Map top bar icon. */
    val ImageOnMap: ImageVector by lazy {
        ImageVector.Builder("ImageOnMap", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Rounded card border
                moveTo(6.5f, 3.5f); lineTo(17.5f, 3.5f)
                quadTo(20.5f, 3.5f, 20.5f, 6.5f); lineTo(20.5f, 17.5f)
                quadTo(20.5f, 20.5f, 17.5f, 20.5f); lineTo(6.5f, 20.5f)
                quadTo(3.5f, 20.5f, 3.5f, 17.5f); lineTo(3.5f, 6.5f)
                quadTo(3.5f, 3.5f, 6.5f, 3.5f); close()
                // Diagonal map fold lines
                moveTo(4.5f, 19.2f); lineTo(19.2f, 4.5f)
                moveTo(13.5f, 10.5f); lineTo(19.6f, 16.6f)
                // Teardrop pin inside top-left quadrant
                moveTo(9.2f, 12.2f)
                curveTo(9.2f, 12.2f, 6.7f, 9.8f, 6.7f, 8.1f)
                arcTo(2.5f, 2.5f, 0f, true, true, 11.7f, 8.1f)
                curveTo(11.7f, 9.8f, 9.2f, 12.2f, 9.2f, 12.2f); close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(9.2f, 7.6f); arcTo(0.8f, 0.8f, 0f, true, true, 9.19f, 7.6f); close()
            }
        }.build()
    }

    /** Cloud with upward upload arrow matching Cloud Storage top bar icon. */
    val CloudStorage: ImageVector by lazy {
        ImageVector.Builder("CloudStorage", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 17.5f)
                lineTo(6.8f, 17.5f)
                arcTo(4f, 4f, 0f, false, true, 6.4f, 9.6f)
                arcTo(5.3f, 5.3f, 0f, false, true, 16.8f, 8.8f)
                arcTo(3.8f, 3.8f, 0f, false, true, 17.4f, 17.5f)
                lineTo(16.5f, 17.5f)
                // Upload arrow
                moveTo(12f, 19.5f); lineTo(12f, 11.5f)
                moveTo(9.3f, 14.2f); lineTo(12f, 11.5f); lineTo(14.7f, 14.2f)
            }
        }.build()
    }

    /** Two horizontal slider tracks with round thumbs matching top-right Settings icon. */
    val SlidersSettings: ImageVector by lazy {
        ImageVector.Builder("SlidersSettings", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 8f); lineTo(12f, 8f)
                moveTo(17f, 8f); lineTo(20.5f, 8f)
                moveTo(14.5f, 5.6f); arcTo(2.4f, 2.4f, 0f, true, true, 14.49f, 5.6f); close()
                moveTo(3.5f, 16f); lineTo(7f, 16f)
                moveTo(12f, 16f); lineTo(20.5f, 16f)
                moveTo(9.5f, 13.6f); arcTo(2.4f, 2.4f, 0f, true, true, 9.49f, 13.6f); close()
            }
        }.build()
    }

    // Rounded outline, in the style of the reference app.
    val StampToggle: ImageVector by lazy { outline("StampToggle", "M7 3h10a4 4 0 0 1 4 4v10a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V7a4 4 0 0 1 4-4z M3.8 20.2L20.2 3.8 M9 12c0 0-2.6-2.4-2.6-4.2a2.6 2.6 0 0 1 5.2 0c0 1.8-2.6 4.2-2.6 4.2z") }

    // Rounded outline, in the style of the reference app.
    val FlipCamera: ImageVector by lazy { outline("FlipCamera", "M12 8.5a3.5 3.5 0 1 1 0 7a3.5 3.5 0 1 1 0-7z M4.5 10.5A7.7 7.7 0 0 1 17.5 5.2 M19.5 13.5A7.7 7.7 0 0 1 6.5 18.8 M17.8 2.3l-.3 2.9-2.9-.3 M6.2 21.7l.3-2.9 2.9.3") }

    val SettingsGear: ImageVector by lazy {
        ImageVector.Builder("SettingsGear", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 8.5f); arcTo(3.5f, 3.5f, 0f, true, true, 11.99f, 8.5f); close()
                moveTo(19.4f, 15f)
                lineTo(21f, 13.5f); lineTo(21f, 10.5f); lineTo(19.4f, 9f)
                lineTo(18.5f, 6.8f); lineTo(19.5f, 5f); lineTo(17.5f, 3f); lineTo(15.7f, 4f)
                lineTo(13.5f, 3.1f); lineTo(13f, 1.5f); lineTo(11f, 1.5f); lineTo(10.5f, 3.1f)
                lineTo(8.3f, 4f); lineTo(6.5f, 3f); lineTo(4.5f, 5f); lineTo(5.5f, 6.8f)
                lineTo(4.6f, 9f); lineTo(3f, 10.5f); lineTo(3f, 13.5f); lineTo(4.6f, 15f)
                lineTo(5.5f, 17.2f); lineTo(4.5f, 19f); lineTo(6.5f, 21f); lineTo(8.3f, 20f)
                lineTo(10.5f, 20.9f); lineTo(11f, 22.5f); lineTo(13f, 22.5f); lineTo(13.5f, 20.9f)
                lineTo(15.7f, 20f); lineTo(17.5f, 21f); lineTo(19.5f, 19f); lineTo(18.5f, 17.2f)
                close()
            }
        }.build()
    }

    val LocationPinMap: ImageVector by lazy {
        ImageVector.Builder("LocationPinMap", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                arcTo(4.5f, 4.5f, 0f, false, true, 16.5f, 7.5f)
                curveTo(16.5f, 11f, 12f, 16f, 12f, 16f)
                curveTo(12f, 16f, 7.5f, 11f, 7.5f, 7.5f)
                arcTo(4.5f, 4.5f, 0f, false, true, 12f, 3f)
                close()
                moveTo(12f, 7.5f); arcTo(1.2f, 1.2f, 0f, true, true, 11.99f, 7.5f)
                moveTo(5f, 17f); lineTo(9f, 15.5f)
                moveTo(15f, 15.5f); lineTo(19f, 17f)
                lineTo(17f, 21f); lineTo(7f, 21f); close()
            }
        }.build()
    }

    // Rounded outline, in the style of the reference app.
    val FolderOutline: ImageVector by lazy { outline("FolderOutline", "M3 7.5a2.5 2.5 0 0 1 2.5-2.5h3.6l2.4 2.4h7a2.5 2.5 0 0 1 2.5 2.5v7.6a2.5 2.5 0 0 1-2.5 2.5h-13A2.5 2.5 0 0 1 3 17.5z") }

    // Rounded outline, in the style of the reference app.
    val TemplateGrid: ImageVector by lazy { outline("TemplateGrid", "M5.5 3.5h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2h-3a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2z M15.5 3.5h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2h-3a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2z M5.5 13.5h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2h-3a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2z M15.5 13.5h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2h-3a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2z") }

    val PreviewImage: ImageVector by lazy {
        ImageVector.Builder("PreviewImage", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 19f); lineTo(4f, 19f); close()
                moveTo(5f, 16f); lineTo(9.5f, 11.5f); lineTo(13.5f, 15.5f); lineTo(16f, 13f); lineTo(19f, 16f)
                moveTo(15.5f, 9f); arcTo(1.2f, 1.2f, 0f, true, true, 15.49f, 9f)
            }
        }.build()
    }

    val ImportIcon: ImageVector by lazy {
        ImageVector.Builder("ImportIcon", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f); lineTo(12f, 15f)
                moveTo(8f, 11f); lineTo(12f, 15f); lineTo(16f, 11f)
                moveTo(4f, 15f); lineTo(4f, 19f); lineTo(20f, 19f); lineTo(20f, 15f)
            }
        }.build()
    }

    val ExportIcon: ImageVector by lazy {
        ImageVector.Builder("ExportIcon", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15f); lineTo(12f, 3f)
                moveTo(8f, 7f); lineTo(12f, 3f); lineTo(16f, 7f)
                moveTo(4f, 15f); lineTo(4f, 19f); lineTo(20f, 19f); lineTo(20f, 15f)
            }
        }.build()
    }

    val Layers: ImageVector by lazy {
        ImageVector.Builder("Layers", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f); lineTo(21f, 8f); lineTo(12f, 13f); lineTo(3f, 8f); close()
                moveTo(3f, 12.5f); lineTo(12f, 17.5f); lineTo(21f, 12.5f)
                moveTo(3f, 16.5f); lineTo(12f, 21.5f); lineTo(21f, 16.5f)
            }
        }.build()
    }

    val MyLocation: ImageVector by lazy {
        ImageVector.Builder("MyLocation", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 6f); arcTo(6f, 6f, 0f, true, true, 11.99f, 6f); close()
                moveTo(12f, 2f); lineTo(12f, 4f)
                moveTo(12f, 20f); lineTo(12f, 22f)
                moveTo(2f, 12f); lineTo(4f, 12f)
                moveTo(20f, 12f); lineTo(22f, 12f)
                moveTo(12f, 10.5f); arcTo(1.5f, 1.5f, 0f, true, true, 11.99f, 10.5f)
            }
        }.build()
    }

    val FullscreenCorners: ImageVector by lazy {
        ImageVector.Builder("FullscreenCorners", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 9f); lineTo(4f, 4f); lineTo(9f, 4f)
                moveTo(15f, 4f); lineTo(20f, 4f); lineTo(20f, 9f)
                moveTo(4f, 15f); lineTo(4f, 20f); lineTo(9f, 20f)
                moveTo(15f, 20f); lineTo(20f, 20f); lineTo(20f, 15f)
            }
        }.build()
    }

    val ShareIcon: ImageVector by lazy {
        ImageVector.Builder("ShareIcon", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 5f); arcTo(2.5f, 2.5f, 0f, true, true, 17.99f, 5f)
                moveTo(6f, 12f); arcTo(2.5f, 2.5f, 0f, true, true, 5.99f, 12f)
                moveTo(18f, 19f); arcTo(2.5f, 2.5f, 0f, true, true, 17.99f, 19f)
                moveTo(8.2f, 10.9f); lineTo(15.8f, 6.4f)
                moveTo(8.2f, 13.1f); lineTo(15.8f, 17.6f)
            }
        }.build()
    }

    val DeleteTrash: ImageVector by lazy {
        ImageVector.Builder("DeleteTrash", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f); lineTo(20f, 6f)
                moveTo(9f, 6f); lineTo(9f, 3.5f); lineTo(15f, 3.5f); lineTo(15f, 6f)
                moveTo(6f, 6f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 6f)
                moveTo(10f, 10f); lineTo(10f, 16.5f)
                moveTo(14f, 10f); lineTo(14f, 16.5f)
            }
        }.build()
    }

    val EditPencil: ImageVector by lazy {
        ImageVector.Builder("EditPencil", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 20f); lineTo(5.2f, 15.2f); lineTo(16.5f, 4f); lineTo(20f, 7.5f); lineTo(8.8f, 18.8f); close()
                moveTo(14f, 6.5f); lineTo(17.5f, 10f)
            }
        }.build()
    }
}
