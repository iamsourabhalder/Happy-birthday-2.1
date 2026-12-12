package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CelebrationPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ConfettiShape {
    RIBBON,
    CIRCLE,
    DIAMOND,
    STAR,
}

private data class ConfettiParticle(
    var xNorm: Float,
    var yNorm: Float,
    var vx: Float,
    var vy: Float,
    val sizeDp: Float,
    val color: Color,
    val shape: ConfettiShape,
    var rotationDeg: Float,
    val rotationSpeed: Float,
    val swayAmplitude: Float,
    val swayFreq: Float,
    val phaseOffset: Float,
    var ageSec: Float,
    val lifeSec: Float,
)

@Composable
fun ConfettiOverlay(
    burstId: Int,
    originYFraction: Float = 0.54f,
    modifier: Modifier = Modifier,
) {
    val particles = remember { mutableStateListOf<ConfettiParticle>() }
    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(burstId) {
        if (burstId <= 0) return@LaunchedEffect

        val random = Random(burstId * 7919L + System.nanoTime())
        val colors = CelebrationPalette.ConfettiColors
        val shapes = ConfettiShape.entries

        repeat(82) { index ->
            val spreadAngle = (random.nextFloat() - 0.5f) * 1.15f // Fan upward
            val upwardSpeed = 0.42f + random.nextFloat() * 0.55f
            particles.add(
                ConfettiParticle(
                    xNorm = 0.5f + (random.nextFloat() - 0.5f) * 0.14f,
                    yNorm = originYFraction + (random.nextFloat() - 0.5f) * 0.04f,
                    vx = sin(spreadAngle) * (0.28f + random.nextFloat() * 0.34f),
                    vy = -upwardSpeed, // Negative Y = floating upward!
                    sizeDp = 7f + random.nextFloat() * 8f,
                    color = colors[index % colors.size],
                    shape = shapes[index % shapes.size],
                    rotationDeg = random.nextFloat() * 360f,
                    rotationSpeed = (random.nextFloat() - 0.5f) * 320f,
                    swayAmplitude = 0.06f + random.nextFloat() * 0.09f,
                    swayFreq = 2.2f + random.nextFloat() * 2.8f,
                    phaseOffset = random.nextFloat() * (2f * PI.toFloat()),
                    ageSec = -(index % 8) * 0.025f, // Slight stagger so stream looks lush
                    lifeSec = 2.4f + random.nextFloat() * 1.3f,
                ),
            )
        }
    }

    LaunchedEffect(particles.size > 0) {
        if (particles.isEmpty()) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (particles.isNotEmpty()) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now

            val iterator = particles.listIterator()
            while (iterator.hasNext()) {
                val p = iterator.next()
                p.ageSec += dt
                if (p.ageSec >= p.lifeSec || p.yNorm < -0.12f) {
                    iterator.remove()
                } else if (p.ageSec >= 0f) {
                    // Gentle upward float with soft air drag and sinusoidal breeze
                    val sway = cos(p.ageSec * p.swayFreq + p.phaseOffset) * p.swayAmplitude
                    p.xNorm += (p.vx + sway) * dt
                    p.yNorm += p.vy * dt
                    p.vx *= (1f - 1.4f * dt).coerceAtLeast(0.5f)
                    // Slow down slightly then keep drifting gently upward
                    p.vy = (p.vy * (1f - 0.35f * dt)).coerceAtMost(-0.18f)
                    p.rotationDeg += p.rotationSpeed * dt
                }
            }
            frameTick = now
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Read frameTick so Canvas invalidates smoothly at 60fps
        @Suppress("UNUSED_EXPRESSION")
        frameTick

        particles.forEach { p ->
            if (p.ageSec < 0f) return@forEach

            val progress = (p.ageSec / p.lifeSec).coerceIn(0f, 1f)
            val fadeIn = (p.ageSec / 0.12f).coerceIn(0f, 1f)
            val fadeOut = (1f - ((progress - 0.65f) / 0.35f)).coerceIn(0f, 1f)
            val alpha = (fadeIn * fadeOut).coerceIn(0f, 1f)

            val cx = p.xNorm * size.width
            val cy = p.yNorm * size.height
            val pxSize = p.sizeDp.dp.toPx()
            val tumbleScale = (0.35f + 0.65f * kotlin.math.abs(cos(p.ageSec * 5f + p.phaseOffset)))

            rotate(degrees = p.rotationDeg, pivot = Offset(cx, cy)) {
                val tinted = p.color.copy(alpha = alpha)
                when (p.shape) {
                    ConfettiShape.RIBBON -> {
                        drawRect(
                            color = tinted,
                            topLeft = Offset(cx - pxSize * 0.55f, cy - pxSize * 0.25f * tumbleScale),
                            size = Size(pxSize * 1.1f, pxSize * 0.5f * tumbleScale),
                        )
                    }

                    ConfettiShape.CIRCLE -> {
                        drawCircle(
                            color = tinted,
                            radius = pxSize * 0.38f,
                            center = Offset(cx, cy),
                        )
                    }

                    ConfettiShape.DIAMOND -> {
                        drawDiamond(
                            center = Offset(cx, cy),
                            radius = pxSize * 0.48f,
                            color = tinted,
                        )
                    }

                    ConfettiShape.STAR -> {
                        drawFourPointStar(
                            center = Offset(cx, cy),
                            outerRadius = pxSize * 0.52f,
                            innerRadius = pxSize * 0.22f,
                            color = tinted,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawDiamond(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.72f, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.72f, center.y)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
) {
    val path = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (i * PI / 4.0) - PI / 2.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
