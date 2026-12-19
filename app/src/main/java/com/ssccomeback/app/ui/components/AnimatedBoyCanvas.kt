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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType

@Composable
fun AnimatedBoyCanvas(animKey: String, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "boy")
    val bob by tr.animateFloat(0f, 8f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val pen by tr.animateFloat(-12f, 12f, infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pen")
    val pulse by tr.animateFloat(0.92f, 1.08f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")

    val caption = when (animKey) {
        "blurting" -> "খাতায় না দেখে লেখো"
        "spaced_rep" -> "1 • 3 • 7 • 14 • 30 Days"
        "kaizen" -> "+1% Daily Growth"
        "pomodoro" -> "25:00 Deep Focus"
        "feynman" -> "সহজ ভাষায় শেখাও"
        "three_pass" -> "3-Pass Reading"
        "active_recall" -> "Recall First"
        "ikigai" -> "Clear Purpose"
        "shokunin" -> "Single-Task Mastery"
        "leitner" -> "Box 1 → 2 → 3"
        "cornell" -> "3-Section Note"
        else -> "Mixed Practice"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black, RoundedCornerShape(16.dp))
            .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
            Canvas(modifier = Modifier.fillMaxWidth().height(176.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Subtle dot texture
                var gx = 20f
                while (gx < size.width - 12f) {
                    var gy = 18f
                    while (gy < size.height - 12f) {
                        drawCircle(Color(0xFF1A1A1A), radius = 1.4f, center = Offset(gx, gy))
                        gy += 24f
                    }
                    gx += 24f
                }

                // Soft focal halo
                drawCircle(AppColors.Red.copy(alpha = 0.12f), radius = 64f * pulse, center = Offset(cx, cy - 8f))

                // Prop top-right
                if (animKey == "pomodoro") {
                    drawCircle(AppColors.Red, radius = 18f, center = Offset(cx + 82f, cy - 48f))
                    drawLine(Color.White, Offset(cx + 82f, cy - 48f), Offset(cx + 82f, cy - 58f), 2.8f, StrokeCap.Round)
                    drawLine(Color.White, Offset(cx + 82f, cy - 48f), Offset(cx + 90f, cy - 48f), 2.8f, StrokeCap.Round)
                } else {
                    drawCircle(Color.White, radius = 16f, center = Offset(cx + 82f, cy - 48f), style = Stroke(2f))
                    drawCircle(AppColors.Red, radius = 6f * pulse, center = Offset(cx + 82f, cy - 48f))
                }

                // Desk
                drawRoundRect(AppColors.HairlineStrong, Offset(cx - 82f, cy + 52f), Size(164f, 8f), CornerRadius(4f))

                // Boy Body
                val by = cy + 12f - bob * 0.55f
                val torso = Path().apply {
                    moveTo(cx - 40f, cy + 52f)
                    cubicTo(cx - 40f, by, cx + 40f, by, cx + 40f, cy + 52f)
                    close()
                }
                drawPath(torso, color = AppColors.CardElevated)
                drawPath(torso, color = Color.White, style = Stroke(2.8f))

                // Head
                val hc = Offset(cx, by - 36f)
                drawCircle(Color.Black, 28f, hc)
                drawCircle(Color.White, 28f, hc, style = Stroke(2.8f))

                val hair = Path().apply {
                    moveTo(hc.x - 27f, hc.y - 3f)
                    cubicTo(hc.x - 24f, hc.y - 36f, hc.x + 24f, hc.y - 36f, hc.x + 27f, hc.y - 3f)
                }
                drawPath(hair, color = Color.White, style = Stroke(5.5f, cap = StrokeCap.Round))

                // Eyes
                drawCircle(Color.White, 3.4f, Offset(hc.x - 10f, hc.y + 1f))
                drawCircle(Color.White, 3.4f, Offset(hc.x + 10f, hc.y + 1f))

                // Calm smile
                val smile = Path().apply {
                    moveTo(hc.x - 8f, hc.y + 13f)
                    quadraticTo(hc.x, hc.y + 20f, hc.x + 8f, hc.y + 13f)
                }
                drawPath(smile, Color.White, style = Stroke(2.4f, cap = StrokeCap.Round))

                // Notebook & animated red pen
                drawRoundRect(Color.White, Offset(cx - 34f, cy + 42f), Size(68f, 9f), CornerRadius(3f))
                val px = cx + 10f + pen
                drawLine(AppColors.Red, Offset(px, cy + 40f), Offset(px + 20f, cy + 16f), 4.5f, StrokeCap.Round)
                drawCircle(Color.White, 6f, Offset(px + 10f, cy + 28f))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = caption,
            color = AppColors.TextSecondary,
            fontFamily = AppType.Mono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
