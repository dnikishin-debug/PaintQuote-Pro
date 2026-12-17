package com.paintquote.pro

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** Lightweight custom icons for Home shortcuts and bottom navigation.
 * No external icon library, no change to app data or screen destinations.
 * Names must match the existing navigation labels.
 */
@Composable
fun PaintQuoteIconV4(
    name: String,
    modifier: Modifier = Modifier.size(24.dp),
    color: Color = Color(0xFFE32935)
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        fun p(x: Float, y: Float) = Offset(x * s, y * s)
        val stroke = Stroke(width = 1.8f*s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(x1: Float,y1: Float,x2: Float,y2: Float) =
            drawLine(color, p(x1,y1), p(x2,y2), strokeWidth=1.8f*s, cap=StrokeCap.Round)
        when (name.lowercase()) {
            "home" -> {
                val roof = Path().apply { moveTo(3*s,11*s); lineTo(12*s,3*s); lineTo(21*s,11*s) }
                drawPath(roof,color,style=stroke)
                val house = Path().apply { moveTo(5*s,10*s); lineTo(5*s,21*s); lineTo(19*s,21*s); lineTo(19*s,10*s) }
                drawPath(house,color,style=stroke)
                line(10f,21f,10f,15f); line(14f,15f,14f,21f); line(10f,15f,14f,15f)
            }
            "jobs" -> {
                drawRoundRect(color, topLeft=p(5f,4f), size=androidx.compose.ui.geometry.Size(14*s,17*s), cornerRadius=CornerRadius(2*s), style=stroke)
                line(9f,3f,15f,3f); line(9f,10f,10.5f,11.5f); line(10.5f,11.5f,13f,8.5f)
                line(9f,16f,15f,16f)
            }
            "materials" -> {
                val can=Path().apply { moveTo(5*s,8*s);lineTo(19*s,8*s);lineTo(17*s,20*s);lineTo(7*s,20*s);close() }
                drawPath(can,color,style=stroke)
                line(4f,7f,20f,7f); line(9f,4f,15f,4f)
                val drop=Path().apply { moveTo(12*s,11*s);cubicTo(10*s,14*s,10*s,15*s,12*s,16*s);cubicTo(14*s,15*s,14*s,14*s,12*s,11*s);close() }
                drawPath(drop,color,style=stroke)
            }
            "customers" -> {
                drawCircle(color, radius=3*s, center=p(12f,8f), style=stroke)
                val shoulders=Path().apply { moveTo(5*s,21*s);lineTo(5*s,19*s);cubicTo(5*s,13*s,19*s,13*s,19*s,19*s);lineTo(19*s,21*s) }
                drawPath(shoulders,color,style=stroke)
                drawCircle(color,radius=2*s,center=p(4f,10f),style=stroke)
                drawCircle(color,radius=2*s,center=p(20f,10f),style=stroke)
            }
            "estimate" -> {
                val sheet=Path().apply { moveTo(5*s,3*s);lineTo(16*s,3*s);lineTo(20*s,7*s);lineTo(20*s,21*s);lineTo(5*s,21*s);close() }
                drawPath(sheet,color,style=stroke)
                line(8f,10f,16f,10f);line(8f,14f,16f,14f);line(8f,18f,13f,18f)
            }
            "more" -> {
                drawCircle(color,radius=5*s,center=p(12f,12f),style=stroke)
                drawCircle(color,radius=1.6f*s,center=p(12f,12f),style=stroke)
                for (i in 0..7) {
                    val a=i*Math.PI/4
                    line((12+7*cos(a)).toFloat(),(12+7*sin(a)).toFloat(),
                        (12+10*cos(a)).toFloat(),(12+10*sin(a)).toFloat())
                }
            }
            else -> drawCircle(color, radius=3*s, center=p(12f,12f))
        }
    }
}
