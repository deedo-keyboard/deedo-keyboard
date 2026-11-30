package dev.patrickgold.florisboard.ime.smartbar

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * DEEDO: a small gray figure (original vector art, drawn in code) that walks along the smart bar
 * with a cigarette. Hair, build and outfit shape are modeled on the owner's reference photos:
 * curly top with a taper fade, slim build, oversized tee, baggy cargo pants, white sneakers.
 * It only draws; it never takes touches.
 */
@Composable
fun DeedoWalker(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "deedo")
    val walk by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(850, easing = LinearEasing)), label = "walk",
    )
    val trip by t.animateFloat(
        initialValue = 0f, targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)), label = "trip",
    )
    val puff by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "puff",
    )
    Canvas(modifier = modifier) {
        val u = size.height / 10f
        val figW = 5f * u
        val facingRight = trip < 1f
        val frac = if (facingRight) trip else 2f - trip
        val x = frac * (size.width - figW) + figW / 2f
        val ang = (walk * 2f * PI).toFloat()
        val bob = abs(sin(ang)) * 0.12f * u

        val skin = Color(0xFFB8B8B8)
        val tee = Color(0xFF9C9C9C)
        val teeDark = Color(0xFF7E7E7E)
        val pants = Color(0xFF4A4A4A)
        val pantsBack = Color(0xFF3A3A3A)
        val hair = Color(0xFF2B2B2B)
        val shoe = Color(0xFFEDEDED)

        translate(left = x, top = bob) {
            scale(scaleX = if (facingRight) 1f else -1f, scaleY = 1f, pivot = Offset.Zero) {
                // legs
                val hipY = 6.0f * u
                val legLen = 3.6f * u
                for (back in listOf(true, false)) {
                    val a = sin(ang + if (back) PI.toFloat() else 0f) * 0.5f
                    val fx = sin(a) * legLen
                    val fy = hipY + cos(a) * legLen
                    drawLine(
                        if (back) pantsBack else pants, Offset(0f, hipY), Offset(fx, fy),
                        strokeWidth = 1.5f * u, cap = StrokeCap.Round,
                    )
                    drawRoundRect(
                        shoe, Offset(fx - 0.5f * u, fy - 0.2f * u), Size(1.6f * u, 0.7f * u),
                        CornerRadius(0.3f * u),
                    )
                }
                // back arm
                val sa = sin(ang) * 0.6f
                drawLine(
                    teeDark, Offset(-0.1f * u, 3.1f * u),
                    Offset(-0.1f * u + sin(sa) * 2.6f * u, 3.1f * u + cos(sa) * 2.6f * u),
                    strokeWidth = 0.9f * u, cap = StrokeCap.Round,
                )
                // oversized tee
                drawRoundRect(
                    tee, Offset(-1.5f * u, 2.6f * u), Size(3.0f * u, 3.9f * u), CornerRadius(0.6f * u),
                )
                // neck + head
                drawLine(skin, Offset(0.3f * u, 2.3f * u), Offset(0.3f * u, 2.8f * u), strokeWidth = 0.6f * u)
                drawCircle(skin, 0.95f * u, Offset(0.5f * u, 1.6f * u))
                // nose
                drawCircle(skin, 0.22f * u, Offset(1.45f * u, 1.65f * u))
                // curly hair, taper fade at the back of the head
                drawCircle(hair, 0.55f * u, Offset(-0.1f * u, 0.95f * u))
                drawCircle(hair, 0.6f * u, Offset(0.35f * u, 0.55f * u))
                drawCircle(hair, 0.6f * u, Offset(0.9f * u, 0.55f * u))
                drawCircle(hair, 0.5f * u, Offset(1.2f * u, 0.85f * u))
                drawCircle(hair, 0.45f * u, Offset(-0.35f * u, 1.45f * u))
                // front arm: shoulder, elbow, hand at mouth
                val sh = Offset(0.2f * u, 3.1f * u)
                val el = Offset(1.1f * u, 4.3f * u)
                val hand = Offset(1.35f * u, 2.45f * u)
                drawLine(tee, sh, el, strokeWidth = 1.0f * u, cap = StrokeCap.Round)
                drawLine(skin, el, hand, strokeWidth = 0.7f * u, cap = StrokeCap.Round)
                // cigarette + glowing tip
                val mouth = Offset(1.45f * u, 2.0f * u)
                val tip = Offset(2.3f * u, 1.85f * u)
                drawLine(Color(0xFFF0F0F0), mouth, tip, strokeWidth = 0.28f * u, cap = StrokeCap.Round)
                val glow = 0.6f + 0.4f * sin(puff * 2f * PI.toFloat() * 2f)
                drawCircle(Color(0xFFB00020).copy(alpha = 0.35f * glow), 0.5f * u, tip)
                drawCircle(Color(0xFFFF3B30).copy(alpha = glow), 0.2f * u, tip)
                // smoke
                for (i in 0..2) {
                    val ph = (puff + i / 3f) % 1f
                    val c = Offset(tip.x + ph * 1.0f * u + sin(ph * 9f) * 0.2f * u, tip.y - ph * 1.8f * u)
                    drawCircle(Color.White.copy(alpha = (1f - ph) * 0.4f), (0.15f + 0.3f * ph) * u, c)
                }
            }
        }
    }
}
