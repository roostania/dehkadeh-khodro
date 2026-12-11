package ir.hamrahkhodro.carservice.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette

/**
 * Adapted Dehkadeh (Jam Mechatronics Dehkadeh) geometric brand mark for Dehkadeh Khodro:
 * Preserves the outer chamfered dual L-brackets and inner square + diagonal bar,
 * accented as an automotive cockpit gauge emblem.
 */
@Composable
fun DehkadehKhodroLogo(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val primaryFrameColor = palette.textPrimary
    val accentColor = palette.accentCyan
    val hubColor = palette.statusOk

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = minOf(w, h)
        val ox = (w - s) / 2f
        val oy = (h - s) / 2f

        val outerStroke = s * 0.085f
        val pad = s * 0.06f
        val left = ox + pad
        val top = oy + pad
        val right = ox + s - pad
        val bottom = oy + s - pad

        // Top-left chamfered L-bracket (matching Dehkadeh logo)
        val topLeftPath = Path().apply {
            moveTo(left, top)
            lineTo(right - s * 0.04f, top)
            lineTo(right - s * 0.04f - outerStroke, top + outerStroke)
            lineTo(left + outerStroke, top + outerStroke)
            lineTo(left + outerStroke, bottom - s * 0.14f - outerStroke)
            lineTo(left, bottom - s * 0.14f)
            close()
        }
        drawPath(path = topLeftPath, color = primaryFrameColor)

        // Bottom-right chamfered L-bracket (automotive cyan accent)
        val bottomRightPath = Path().apply {
            moveTo(right, top + s * 0.14f)
            lineTo(right, bottom)
            lineTo(left + s * 0.14f, bottom)
            lineTo(left + s * 0.14f + outerStroke, bottom - outerStroke)
            lineTo(right - outerStroke, bottom - outerStroke)
            lineTo(right - outerStroke, top + s * 0.14f + outerStroke)
            close()
        }
        drawPath(path = bottomRightPath, color = accentColor)

        // Inner square frame
        val innerPad = s * 0.27f
        val innerSize = s - innerPad * 2f
        val innerStroke = s * 0.08f
        drawRect(
            color = primaryFrameColor,
            topLeft = Offset(ox + innerPad, oy + innerPad),
            size = Size(innerSize, innerSize),
            style = Stroke(width = innerStroke)
        )

        // Diagonal automotive needle / bar from bottom-left to top-right
        drawLine(
            color = accentColor,
            start = Offset(ox + innerPad + innerStroke * 0.25f, oy + s - innerPad - innerStroke * 0.25f),
            end = Offset(ox + s - innerPad - innerStroke * 0.25f, oy + innerPad + innerStroke * 0.25f),
            strokeWidth = innerStroke * 1.05f
        )

        // Subtle center hub dot (automotive gauge adaptation)
        drawCircle(
            color = hubColor,
            radius = s * 0.055f,
            center = Offset(ox + s / 2f, oy + s / 2f)
        )
    }
}
