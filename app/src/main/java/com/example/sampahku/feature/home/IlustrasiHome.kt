package com.example.sampahku.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale

private val DaunTerang = Color(0xFFC7E8A8)
private val DaunSedang = Color(0xFF83BC85)
private val DaunGelap = Color(0xFF478867)
private val LingkarDaun = Color(0xFF316D51)
private val UratDaun = Color(0xFF234F39)

@Composable
internal fun IkonDaunHome(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        scale(size.width / 100f, size.height / 100f, pivot = Offset.Zero) {
            val daun = Path().apply {
                moveTo(19f, 70f)
                cubicTo(7f, 45f, 36f, 19f, 84f, 16f)
                cubicTo(80f, 65f, 58f, 87f, 30f, 78f)
                close()
            }
            drawPath(daun, DaunTerang)
            drawLine(DaunTerang, Offset(15f, 87f), Offset(31f, 71f), 6f, StrokeCap.Round)
            drawLine(UratDaun, Offset(29f, 73f), Offset(66f, 36f), 5f, StrokeCap.Round)
        }
    }
}

@Composable
internal fun IlustrasiDaunHome(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        scale(size.width / 120f, size.height / 120f, pivot = Offset.Zero) {
            val pusat = Offset(62f, 61f)
            drawCircle(LingkarDaun, radius = 43f, center = pusat)
            drawCircle(DaunSedang.copy(alpha = 0.55f), radius = 51f, center = pusat, style = Stroke(0.8f))
            drawCircle(DaunTerang, radius = 3f, center = Offset(24f, 27f))
            drawCircle(DaunTerang, radius = 2f, center = Offset(109f, 82f))
            drawCircle(DaunSedang, radius = 2f, center = Offset(16f, 81f))
            drawLine(DaunTerang, Offset(103f, 13f), Offset(103f, 25f), 1.3f, StrokeCap.Round)
            drawLine(DaunTerang, Offset(97f, 19f), Offset(109f, 19f), 1.3f, StrokeCap.Round)

            val daunKiri = Path().apply {
                moveTo(63f, 82f)
                cubicTo(43f, 83f, 30f, 68f, 30f, 51f)
                cubicTo(51f, 50f, 66f, 63f, 63f, 82f)
                close()
            }
            val daunKanan = Path().apply {
                moveTo(65f, 88f)
                cubicTo(71f, 69f, 86f, 64f, 100f, 68f)
                cubicTo(95f, 85f, 82f, 94f, 65f, 88f)
                close()
            }
            val daunAtas = Path().apply {
                moveTo(63f, 72f)
                cubicTo(50f, 52f, 62f, 31f, 87f, 24f)
                cubicTo(93f, 49f, 83f, 68f, 63f, 72f)
                close()
            }
            drawPath(daunKiri, DaunSedang)
            drawPath(daunKanan, DaunGelap)
            drawPath(daunAtas, DaunTerang)

            val batang = Path().apply {
                moveTo(62f, 100f)
                quadraticTo(58f, 68f, 78f, 40f)
                moveTo(61f, 83f)
                quadraticTo(53f, 70f, 41f, 60f)
                moveTo(61f, 90f)
                quadraticTo(74f, 83f, 88f, 77f)
            }
            drawPath(batang, UratDaun, style = Stroke(width = 2f, cap = StrokeCap.Round))
        }
    }
}
