package io.github.masgzy.ncalcplus.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Hand-drawn navigation icons (no extra icon dependency needed). */
object NavIcons {

    val Calculator: ImageVector = ImageVector.Builder(
        name = "NavCalculator",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color(0xFF000000)), pathFillType = PathFillType.EvenOdd) {
        // body
        moveTo(5.5f, 2f)
        lineTo(18.5f, 2f)
        quadTo(20f, 2f, 20f, 3.5f)
        lineTo(20f, 20.5f)
        quadTo(20f, 22f, 18.5f, 22f)
        lineTo(5.5f, 22f)
        quadTo(4f, 22f, 4f, 20.5f)
        lineTo(4f, 3.5f)
        quadTo(4f, 2f, 5.5f, 2f)
        close()
        // display (cut out)
        moveTo(6.75f, 4.75f)
        lineTo(17.25f, 4.75f)
        lineTo(17.25f, 8.5f)
        lineTo(6.75f, 8.5f)
        close()
        // keys (cut out)
        listOf(11.5f, 14.5f, 17.5f).forEach { y ->
            listOf(6.75f, 10.9f, 15.05f).forEach { x ->
                moveTo(x, y)
                lineTo(x + 2.2f, y)
                lineTo(x + 2.2f, y + 2.2f)
                lineTo(x, y + 2.2f)
                close()
            }
        }
    }.build()

    val History: ImageVector = ImageVector.Builder(
        name = "NavHistory",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color(0xFF000000)), pathFillType = PathFillType.EvenOdd) {
        moveTo(12f, 4.6f)
        arcTo(8.4f, 8.4f, 0f, true, false, 12f, 21.4f)
        arcTo(8.4f, 8.4f, 0f, true, false, 12f, 4.6f)
        close()
        moveTo(12f, 6.9f)
        arcTo(5.1f, 5.1f, 0f, true, false, 12f, 17.1f)
        arcTo(5.1f, 5.1f, 0f, true, false, 12f, 6.9f)
        close()
    }.path(fill = SolidColor(Color(0xFF000000))) {
        // clock hands
        moveTo(11.35f, 8.8f)
        lineTo(12.65f, 8.8f)
        lineTo(12.65f, 13.3f)
        lineTo(11.35f, 13.3f)
        close()
        moveTo(12f, 12.05f)
        lineTo(16.1f, 12.05f)
        lineTo(16.1f, 13.3f)
        lineTo(12f, 13.3f)
        close()
    }.build()

    val Convert: ImageVector = ImageVector.Builder(
        name = "NavConvert",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color(0xFF000000))) {
        // arrow to the right
        moveTo(3.5f, 7.5f)
        lineTo(13.5f, 7.5f)
        lineTo(13.5f, 5.2f)
        lineTo(19.8f, 8.9f)
        lineTo(13.5f, 12.6f)
        lineTo(13.5f, 10.3f)
        lineTo(3.5f, 10.3f)
        close()
        // arrow to the left
        moveTo(20.5f, 13.7f)
        lineTo(10.5f, 13.7f)
        lineTo(10.5f, 11.4f)
        lineTo(4.2f, 15.1f)
        lineTo(10.5f, 18.8f)
        lineTo(10.5f, 16.5f)
        lineTo(20.5f, 16.5f)
        close()
    }.build()

    val Settings: ImageVector = ImageVector.Builder(
        name = "NavSettings",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color(0xFF000000))) {
        fun knob(cx: Float, cy: Float, r: Float) {
            moveTo(cx, cy - r)
            arcTo(r, r, 0f, true, false, cx, cy + r)
            arcTo(r, r, 0f, true, false, cx, cy - r)
            close()
        }
        // tracks
        moveTo(3.5f, 4.7f); lineTo(20.5f, 4.7f); lineTo(20.5f, 6.3f); lineTo(3.5f, 6.3f); close()
        moveTo(3.5f, 11.2f); lineTo(20.5f, 11.2f); lineTo(20.5f, 12.8f); lineTo(3.5f, 12.8f); close()
        moveTo(3.5f, 17.7f); lineTo(20.5f, 17.7f); lineTo(20.5f, 19.3f); lineTo(3.5f, 19.3f); close()
        // knobs
        knob(14.5f, 5.5f, 2.3f)
        knob(8f, 12f, 2.3f)
        knob(15.5f, 18.5f, 2.3f)
    }.build()

    val Graph: ImageVector = ImageVector.Builder(
        name = "NavGraph",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color(0xFF000000))) {
        // ascending bars + baseline
        moveTo(4f, 12f); lineTo(8f, 12f); lineTo(8f, 20f); lineTo(4f, 20f); close()
        moveTo(10f, 7f); lineTo(14f, 7f); lineTo(14f, 20f); lineTo(10f, 20f); close()
        moveTo(16f, 3f); lineTo(20f, 3f); lineTo(20f, 20f); lineTo(16f, 20f); close()
        moveTo(3f, 20f); lineTo(21f, 20f); lineTo(21f, 22f); lineTo(3f, 22f); close()
    }.build()

    val Tools: ImageVector = ImageVector.Builder(
        name = "NavTools",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color(0xFF000000))) {
        fun dot(cx: Float, cy: Float, r: Float) {
            moveTo(cx, cy - r)
            arcTo(r, r, 0f, true, false, cx, cy + r)
            arcTo(r, r, 0f, true, false, cx, cy - r)
            close()
        }
        listOf(5f, 12f, 19f).forEach { y ->
            listOf(5f, 12f, 19f).forEach { x -> dot(x, y, 2f) }
        }
    }.build()
}
