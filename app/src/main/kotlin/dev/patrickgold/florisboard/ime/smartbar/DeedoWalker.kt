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
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing)), label = "walk",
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
        val facingRight = trip < 1f
        val frac = if (facingRight) trip else 2f - trip
        val x = frac * (size.width - 7f * u) + 3.5f * u
        val ang = (walk * 2f * PI).toFloat()
        val bob = abs(sin(ang)) * 0.15f * u

        val skin = Color(0xFFD0D0D0)
        val tee = Color(0xFFA8A8A8)
        val teeDark = Color(0xFF858585)
        val pants = Color(0xFF555555)
        val pantsBack = Color(0xFF3C3C3C)
        val hair = Color(0xFF1F1F1F)
        val shoe = Color(0xFFF5F5F5)

        translate(left = x, top = bob) {
            scale(scaleX = if (facingRight) 1f else -1f, scaleY = 1f, pivot = Offset.Zero) {
                // legs (baggy pants, white sneakers)
                val hipY = 7.0f * u
                val legLen = 2.7f * u
                for (back in listOf(true, false)) {
                    val a = sin(ang + if (back) PI.toFloat() else 0f) * 0.55f
                    val fx = sin(a) * legLen
                    val fy = hipY + cos(a) * legLen
                    drawLine(
                        if (back) pantsBack else pants, Offset(0f, hipY), Offset(fx, fy),
                        strokeWidth = 1.7f * u, cap = StrokeCap.Round,
                    )
                    drawRoundRect(
                        shoe, Offset(fx - 0.5f * u, fy - 0.3f * u), Size(1.9f * u, 0.9f * u),
                        CornerRadius(0.4f * u),
                    )
                }
                // back arm swings
                val sa = sin(ang) * 0.6f
                drawLine(
                    teeDark, Offset(-0.2f * u, 4.2f * u),
                    Offset(-0.2f * u + sin(sa) * 2.4f * u, 4.2f * u + cos(sa) * 2.4f * u),
                    strokeWidth = 1.1f * u, cap = StrokeCap.Round,
                )
                // oversized tee
                drawRoundRect(
                    tee, Offset(-1.7f * u, 3.7f * u), Size(3.4f * u, 3.6f * u), CornerRadius(0.7f * u),
                )
                // big head, face in profile
                drawCircle(skin, 1.6f * u, Offset(0.4f * u, 2.3f * u))
                drawCircle(skin, 0.4f * u, Offset(1.95f * u, 2.5f * u))
                drawCircle(hair, 0.18f * u, Offset(1.35f * u, 2.1f * u))
                // curly hair on top, taper fade at the back
                drawCircle(hair, 0.8f * u, Offset(-0.5f * u, 1.3f * u))
                drawCircle(hair, 0.85f * u, Offset(0.3f * u, 0.9f * u))
                drawCircle(hair, 0.85f * u, Offset(1.1f * u, 0.95f * u))
                drawCircle(hair, 0.7f * u, Offset(1.7f * u, 1.45f * u))
                drawCircle(hair, 0.65f * u, Offset(-0.9f * u, 2.1f * u))
                // front arm raised to the mouth
                val sh = Offset(0.3f * u, 4.2f * u)
                val el = Offset(1.4f * u, 5.4f * u)
                val hand = Offset(2.0f * u, 3.5f * u)
                drawLine(tee, sh, el, strokeWidth = 1.2f * u, cap = StrokeCap.Round)
                drawLine(skin, el, hand, strokeWidth = 0.9f * u, cap = StrokeCap.Round)
                // clear cigarette with glowing tip
                val mouth = Offset(1.9f * u, 3.05f * u)
                val tip = Offset(3.9f * u, 2.75f * u)
                drawLine(Color.White, mouth, tip, strokeWidth = 0.45f * u, cap = StrokeCap.Round)
                val glow = 0.65f + 0.35f * sin(puff * 4f * PI.toFloat())
                drawCircle(Color(0xFFFF2A2A).copy(alpha = 0.45f * glow), 0.8f * u, tip)
                drawCircle(Color(0xFFFF4B3A).copy(alpha = glow), 0.35f * u, tip)
                // smoke curling up
                for (i in 0..3) {
                    val ph = (puff + i / 4f) % 1f
                    val c = Offset(tip.x + ph * 2.0f * u + sin(ph * 8f) * 0.4f * u, tip.y - ph * 2.6f * u)
                    drawCircle(Color.White.copy(alpha = (1f - ph) * 0.6f), (0.25f + 0.5f * ph) * u, c)
                }
            }
        }
    }
}
