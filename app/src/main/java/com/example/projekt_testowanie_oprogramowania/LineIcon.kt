package com.example.projekt_testowanie_oprogramowania

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

internal enum class Mark { Book, Add, List, Delete, Back, Forward, Calendar, Person }

@Composable
internal fun IconTile(mark: Mark, destructive: Boolean = false, compact: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.size(if (compact) 34.dp else 43.dp),
        shape = RoundedCornerShape(if (compact) 10.dp else 13.dp),
        color = if (destructive) colors.errorContainer else colors.primaryContainer,
        contentColor = if (destructive) colors.onErrorContainer else colors.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) { LineIcon(mark) }
    }
}

@Composable
internal fun LineIcon(mark: Mark, label: String? = null, color: Color = LocalContentColor.current) {
    val modifier = Modifier.size(24.dp)
    Canvas(if (label == null) modifier else modifier.semantics { contentDescription = label }) {
        val unit = size.width / 24f
        val width = 1.65f * unit
        val stroke = Stroke(width = width, cap = StrokeCap.Round)

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(
                color, Offset(x1 * unit, y1 * unit), Offset(x2 * unit, y2 * unit),
                strokeWidth = width, cap = StrokeCap.Round,
            )
        }

        fun box(x: Float, y: Float, w: Float, h: Float) {
            drawRoundRect(
                color, Offset(x * unit, y * unit), Size(w * unit, h * unit),
                CornerRadius(2f * unit), style = stroke,
            )
        }

        fun circle(x: Float, y: Float, radius: Float, filled: Boolean = false) {
            val center = Offset(x * unit, y * unit)
            if (filled) drawCircle(color, radius * unit, center)
            else drawCircle(color, radius * unit, center, style = stroke)
        }

        fun person(x: Float) {
            circle(x, 8.3f, 3f)
            drawArc(
                color, 180f, 180f, false,
                topLeft = Offset((x - 5.4f) * unit, 13f * unit),
                size = Size(10.8f * unit, 9.5f * unit), style = stroke,
            )
        }

        when (mark) {
            Mark.Book -> {
                box(4f, 4f, 16f, 16f)
                line(8f, 4f, 8f, 20f)
                line(11f, 9f, 16.5f, 9f)
                line(11f, 13f, 16.5f, 13f)
            }
            Mark.Add -> {
                person(9f)
                line(16f, 10.5f, 22f, 10.5f)
                line(19f, 7.5f, 19f, 13.5f)
            }
            Mark.List -> {
                for (y in listOf(6.5f, 12f, 17.5f)) {
                    circle(5f, y, 0.9f, filled = true)
                    line(9f, y, 20f, y)
                }
            }
            Mark.Delete -> {
                line(4f, 7f, 20f, 7f)
                line(9f, 4f, 15f, 4f)
                line(9f, 4f, 8f, 7f)
                line(15f, 4f, 16f, 7f)
                line(6f, 7f, 7.3f, 20f)
                line(18f, 7f, 16.7f, 20f)
                line(7.3f, 20f, 16.7f, 20f)
                line(10.3f, 10f, 10.8f, 16.5f)
                line(13.7f, 10f, 13.2f, 16.5f)
            }
            Mark.Back -> {
                line(19f, 12f, 5f, 12f)
                line(5f, 12f, 11f, 6f)
                line(5f, 12f, 11f, 18f)
            }
            Mark.Forward -> {
                line(9f, 6.5f, 14.5f, 12f)
                line(14.5f, 12f, 9f, 17.5f)
            }
            Mark.Calendar -> {
                box(4f, 5.5f, 16f, 14.5f)
                line(4f, 10f, 20f, 10f)
                line(8f, 4f, 8f, 7f)
                line(16f, 4f, 16f, 7f)
                circle(12f, 15f, 1.2f, filled = true)
            }
            Mark.Person -> person(12f)
        }
    }
}
