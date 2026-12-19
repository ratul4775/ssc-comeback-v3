package com.ssccomeback.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ssccomeback.app.theme.AppColors

@Composable
fun AnimatedExerciseCanvas(animKey: String, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "ex")
    val p by tr.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(if (animKey == "pranayama") 2200 else 950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "motion"
    )
    val isFace = animKey in listOf("mewing", "chin_tuck", "jaw_clench", "cheek_lift", "neck_stretch")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .background(Color.Black, RoundedCornerShape(16.dp))
            .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(174.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            var gx = 18f
            while (gx < size.width - 10f) {
                var gy = 16f
                while (gy < size.height - 10f) {
                    drawCircle(Color(0xFF1A1A1A), radius = 1.4f, center = Offset(gx, gy))
                    gy += 24f
                }
                gx += 24f
            }

            if (isFace) {
                val shiftX = if (animKey == "chin_tuck") -12f * p else 0f
                val shoulders = Path().apply {
                    moveTo(cx - 52f, cy + 72f)
                    cubicTo(cx - 42f, cy + 40f, cx + 42f, cy + 40f, cx + 52f, cy + 72f)
                }
                drawPath(shoulders, Color.White, style = Stroke(3f, cap = StrokeCap.Round))
                drawRect(Color.White, Offset(cx - 13f + shiftX * 0.4f, cy + 18f), Size(26f, 30f), style = Stroke(2.6f))

                if (animKey == "mewing" || animKey == "chin_tuck") {
                    val head = Path().apply {
                        moveTo(cx - 30f + shiftX, cy + 4f)
                        cubicTo(cx - 32f + shiftX, cy - 50f, cx + 26f + shiftX, cy - 54f, cx + 36f + shiftX, cy - 16f)
                        lineTo(cx + 44f + shiftX, cy - 1f)
                        lineTo(cx + 36f + shiftX, cy + 8f)
                        lineTo(cx + 40f + shiftX, cy + 17f)
                        lineTo(cx + 26f + shiftX, cy + 30f)
                        cubicTo(cx + 8f + shiftX, cy + 35f, cx - 16f + shiftX, cy + 30f, cx - 30f + shiftX, cy + 4f)
                    }
                    drawPath(head, Color.Black)
                    drawPath(head, Color.White, style = Stroke(2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    // Highlighted masculine jawline
                    val jaw = Path().apply {
                        moveTo(cx - 14f + shiftX, cy + 16f)
                        lineTo(cx + 12f + shiftX, cy + 28f)
                        lineTo(cx + 32f + shiftX, cy + 22f)
                    }
                    drawPath(jaw, AppColors.Red, style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawCircle(Color.White, 3.2f, Offset(cx + 20f + shiftX, cy - 10f))
                    if (animKey == "mewing") {
                        drawLine(AppColors.Red, Offset(cx + 12f + shiftX, cy + 11f), Offset(cx + 24f + shiftX, cy + 1f - p * 6f), 3.2f, StrokeCap.Round)
                    }
                } else {
                    val head = Path().apply {
                        moveTo(cx - 40f, cy - 14f)
                        cubicTo(cx - 40f, cy - 58f, cx + 40f, cy - 58f, cx + 40f, cy - 14f)
                        lineTo(cx + 34f, cy + 14f)
                        lineTo(cx, cy + 36f)
                        lineTo(cx - 34f, cy + 14f)
                        close()
                    }
                    drawPath(head, Color.Black)
                    drawPath(head, Color.White, style = Stroke(2.8f))
                    val jaw = Path().apply {
                        moveTo(cx - 34f, cy + 14f)
                        lineTo(cx, cy + 36f)
                        lineTo(cx + 34f, cy + 14f)
                    }
                    drawPath(jaw, AppColors.Red, style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawCircle(Color.White, 3.6f, Offset(cx - 15f, cy - 14f))
                    drawCircle(Color.White, 3.6f, Offset(cx + 15f, cy - 14f))
                }
            } else {
                drawRoundRect(AppColors.HairlineStrong, Offset(cx - 88f, cy + 60f), Size(176f, 5f), CornerRadius(3f))
                val shiftY = p * 14f
                when (animKey) {
                    "pushup" -> {
                        drawCircle(Color.White, 13f, Offset(cx + 48f, cy + 14f + shiftY))
                        drawLine(Color.White, Offset(cx + 36f, cy + 22f + shiftY), Offset(cx - 36f, cy + 42f + shiftY * 0.4f), 9f, StrokeCap.Round)
                        drawLine(AppColors.Red, Offset(cx - 36f, cy + 42f + shiftY * 0.4f), Offset(cx - 68f, cy + 58f), 7f, StrokeCap.Round)
                        drawLine(Color.White, Offset(cx + 32f, cy + 26f + shiftY), Offset(cx + 38f, cy + 58f), 6.5f, StrokeCap.Round)
                    }
                    "pranayama" -> {
                        val r = 32f + p * 26f
                        drawCircle(AppColors.Red.copy(alpha = 0.22f), r, Offset(cx, cy))
                        drawCircle(Color.White, r * 0.72f, Offset(cx, cy), style = Stroke(2f))
                        drawCircle(Color.White, 15f, Offset(cx, cy - 22f))
                        val body = Path().apply {
                            moveTo(cx - 30f, cy + 42f)
                            cubicTo(cx - 30f, cy - 4f, cx + 30f, cy - 4f, cx + 30f, cy + 42f)
                            close()
                        }
                        drawPath(body, Color.White, style = Stroke(3f))
                    }
                    else -> {
                        drawCircle(Color.White, 14f, Offset(cx, cy - 40f + shiftY * 0.6f))
                        drawLine(Color.White, Offset(cx, cy - 24f + shiftY * 0.6f), Offset(cx, cy + 18f + shiftY * 0.4f), 10f, StrokeCap.Round)
                        drawLine(AppColors.Red, Offset(cx, cy - 14f), Offset(cx - 36f, cy - 42f + p * 22f), 6.5f, StrokeCap.Round)
                        drawLine(AppColors.Red, Offset(cx, cy - 14f), Offset(cx + 36f, cy - 42f + p * 22f), 6.5f, StrokeCap.Round)
                        drawLine(Color.White, Offset(cx - 4f, cy + 18f), Offset(cx - 26f, cy + 58f), 7.5f, StrokeCap.Round)
                        drawLine(Color.White, Offset(cx + 4f, cy + 18f), Offset(cx + 26f, cy + 58f), 7.5f, StrokeCap.Round)
                    }
                }
            }
        }
    }
}
