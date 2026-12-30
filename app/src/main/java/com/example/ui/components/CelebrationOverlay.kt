package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.viewmodel.CelebrationEvent
import com.example.viewmodel.CelebrationIntensity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class FireworkSpec(
    val xFraction: Float,
    val yFraction: Float,
    val startProgress: Float,
    val rayCount: Int,
    val maxRadiusFraction: Float,
    val primaryColor: Color,
    val secondaryColor: Color
)

private data class FlowerSpec(
    val xFraction: Float,
    val startYFraction: Float,
    val driftXFraction: Float,
    val riseFraction: Float,
    val delayProgress: Float,
    val petalRadiusDp: Float,
    val petalColor: Color,
    val centerColor: Color,
    val rotationSpeed: Float
)

private data class SparkleStarSpec(
    val xFraction: Float,
    val startYFraction: Float,
    val riseFraction: Float,
    val delayProgress: Float,
    val radiusDp: Float,
    val color: Color,
    val isFivePoint: Boolean
)

private data class CelebrationScene(
    val durationMs: Int,
    val fireworks: List<FireworkSpec>,
    val flowers: List<FlowerSpec>,
    val stars: List<SparkleStarSpec>
)

private val CelebrationPalette = listOf(
    Color(0xFFFFB300), // Marigold Gold
    Color(0xFFFF6D59), // Coral
    Color(0xFF1A9E62), // Meadow Green
    Color(0xFF26A69A), // Teal
    Color(0xFF5C6BC0), // Sky Indigo
    Color(0xFFEC407A), // Blossom Pink
    Color(0xFFAB47BC), // Berry Purple
    Color(0xFFFFD54F)  // Sunlit Yellow
)

/**
 * Lightweight, non-blocking Compose Canvas celebration animation:
 * rising colorful fireworks, blooming flowers/petals, and sparkling stars.
 * Runs ~1.55s on correct answers and ~2.0–2.2s on stage completion or Daily Goal reached.
 * Never intercepts touch input so the child can continue seamlessly.
 */
@Composable
fun CelebrationOverlay(
    event: CelebrationEvent?,
    modifier: Modifier = Modifier
) {
    if (event == null) return

    val scene = remember(event.id, event.intensity) { buildCelebrationScene(event) }
    val progress = remember(event.id) { Animatable(0f) }

    LaunchedEffect(event.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = scene.durationMs,
                easing = LinearEasing
            )
        )
    }

    val p = progress.value
    if (p <= 0f || p >= 1f) return

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("celebration_overlay")
    ) {
        val w = size.width
        val h = size.height
        val minDim = minOf(w, h)
        if (minDim <= 0f) return@Canvas

        // 1. Rising & bursting colorful fireworks
        for (fw in scene.fireworks) {
            val localP = ((p - fw.startProgress) / (1f - fw.startProgress).coerceAtLeast(0.25f)).coerceIn(0f, 1f)
            if (localP <= 0f) continue
            drawFireworkBurst(
                center = Offset(w * fw.xFraction, h * fw.yFraction),
                localProgress = localP,
                maxRadius = minDim * fw.maxRadiusFraction,
                rayCount = fw.rayCount,
                primaryColor = fw.primaryColor,
                secondaryColor = fw.secondaryColor
            )
        }

        // 2. Blooming 5-petal cartoon flowers drifting upward
        for (fl in scene.flowers) {
            val localP = ((p - fl.delayProgress) / (1f - fl.delayProgress).coerceAtLeast(0.25f)).coerceIn(0f, 1f)
            if (localP <= 0f) continue
            val easeOut = 1f - (1f - localP) * (1f - localP)
            val alpha = when {
                localP < 0.18f -> localP / 0.18f
                localP > 0.72f -> ((1f - localP) / 0.28f).coerceIn(0f, 1f)
                else -> 1f
            }
            val bloomScale = (0.35f + easeOut * 0.75f).coerceAtMost(1.05f)
            val cx = w * (fl.xFraction + fl.driftXFraction * sin(localP * PI * 2.0).toFloat())
            val cy = h * (fl.startYFraction - fl.riseFraction * easeOut)
            val petalRadiusPx = fl.petalRadiusDp.dp.toPx() * bloomScale
            drawBloomingFlower(
                center = Offset(cx, cy),
                petalRadius = petalRadiusPx,
                rotationAngleRad = localP * fl.rotationSpeed,
                petalColor = fl.petalColor.copy(alpha = alpha * 0.92f),
                centerColor = fl.centerColor.copy(alpha = alpha)
            )
        }

        // 3. Sparkling rising stars
        for (star in scene.stars) {
            val localP = ((p - star.delayProgress) / (1f - star.delayProgress).coerceAtLeast(0.25f)).coerceIn(0f, 1f)
            if (localP <= 0f) continue
            val easeOut = 1f - (1f - localP) * (1f - localP)
            val twinkle = 0.72f + 0.28f * sin(localP * PI * 5.0).toFloat()
            val alpha = if (localP > 0.70f) ((1f - localP) / 0.30f).coerceIn(0f, 1f) else 1f
            val center = Offset(
                x = w * star.xFraction,
                y = h * (star.startYFraction - star.riseFraction * easeOut)
            )
            val radiusPx = star.radiusDp.dp.toPx() * twinkle
            val tinted = star.color.copy(alpha = alpha * 0.95f)
            if (star.isFivePoint) {
                drawFivePointStar(center, radiusPx, tinted)
            } else {
                drawFourPointStar(center, radiusPx, tinted)
            }
        }
    }
}

private fun DrawScope.drawFireworkBurst(
    center: Offset,
    localProgress: Float,
    maxRadius: Float,
    rayCount: Int,
    primaryColor: Color,
    secondaryColor: Color
) {
    // Brief rising trail in the first 20% of the burst, then radiant radial explosion
    if (localProgress < 0.20f) {
        val riseP = localProgress / 0.20f
        val startY = center.y + maxRadius * 1.1f * (1f - riseP)
        val tailY = startY + maxRadius * 0.26f
        drawLine(
            color = primaryColor.copy(alpha = 0.85f),
            start = Offset(center.x, tailY),
            end = Offset(center.x, startY),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = 3.5.dp.toPx(),
            center = Offset(center.x, startY)
        )
        return
    }

    val burstP = ((localProgress - 0.20f) / 0.80f).coerceIn(0f, 1f)
    val easeOut = 1f - (1f - burstP) * (1f - burstP) * (1f - burstP)
    val fade = (1f - burstP).coerceIn(0f, 1f)
    val outerR = maxRadius * easeOut
    val innerR = maxRadius * (easeOut * 0.52f)
    val gravityDrop = maxRadius * 0.22f * burstP * burstP

    // Center flash ring
    if (burstP < 0.4f) {
        val flashAlpha = (1f - burstP / 0.4f) * 0.65f
        drawCircle(
            color = Color(0xFFFFF59D).copy(alpha = flashAlpha),
            radius = outerR * 0.35f,
            center = center
        )
    }

    val rayStroke = (3.4f * (1f - burstP * 0.45f)).dp.toPx()
    for (i in 0 until rayCount) {
        val angle = (2.0 * PI * i) / rayCount
        val cosA = cos(angle).toFloat()
        val sinA = sin(angle).toFloat()
        val start = Offset(center.x + cosA * innerR, center.y + sinA * innerR + gravityDrop * 0.5f)
        val end = Offset(center.x + cosA * outerR, center.y + sinA * outerR + gravityDrop)
        val rayColor = if (i % 2 == 0) primaryColor else secondaryColor
        drawLine(
            color = rayColor.copy(alpha = fade * 0.95f),
            start = start,
            end = end,
            strokeWidth = rayStroke,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White.copy(alpha = fade * 0.9f),
            radius = 2.6.dp.toPx() * (1f - burstP * 0.4f),
            center = end
        )
    }
}

private fun DrawScope.drawBloomingFlower(
    center: Offset,
    petalRadius: Float,
    rotationAngleRad: Float,
    petalColor: Color,
    centerColor: Color
) {
    val petalCount = 5
    val offsetDist = petalRadius * 0.95f
    for (i in 0 until petalCount) {
        val angle = rotationAngleRad + (2.0 * PI * i / petalCount).toFloat()
        val px = center.x + cos(angle) * offsetDist
        val py = center.y + sin(angle) * offsetDist
        drawCircle(
            color = petalColor,
            radius = petalRadius * 0.68f,
            center = Offset(px, py)
        )
    }
    drawCircle(
        color = centerColor,
        radius = petalRadius * 0.54f,
        center = center
    )
}

private fun buildCelebrationScene(event: CelebrationEvent): CelebrationScene {
    val rng = Random(event.id * 31L + event.intensity.ordinal * 997L)
    val isBig = event.intensity != CelebrationIntensity.CORRECT_ANSWER
    val isDailyGoal = event.intensity == CelebrationIntensity.DAILY_GOAL_REACHED

    val durationMs = when (event.intensity) {
        CelebrationIntensity.CORRECT_ANSWER -> 1600
        CelebrationIntensity.STAGE_COMPLETE -> 2000
        CelebrationIntensity.DAILY_GOAL_REACHED -> 2200
    }

    val fireworkCount = when (event.intensity) {
        CelebrationIntensity.CORRECT_ANSWER -> 3
        CelebrationIntensity.STAGE_COMPLETE -> 5
        CelebrationIntensity.DAILY_GOAL_REACHED -> 6
    }
    val flowerCount = if (isDailyGoal) 14 else if (isBig) 11 else 7
    val starCount = if (isDailyGoal) 20 else if (isBig) 16 else 10

    val fireworks = List(fireworkCount) { idx ->
        val baseX = when (idx % 3) {
            0 -> 0.24f + rng.nextFloat() * 0.12f
            1 -> 0.64f + rng.nextFloat() * 0.14f
            else -> 0.42f + rng.nextFloat() * 0.16f
        }
        val baseY = 0.18f + rng.nextFloat() * 0.26f
        FireworkSpec(
            xFraction = baseX,
            yFraction = baseY,
            startProgress = (idx * 0.08f).coerceAtMost(0.32f),
            rayCount = if (isBig) 12 else 10,
            maxRadiusFraction = if (isBig) 0.22f + rng.nextFloat() * 0.06f else 0.17f + rng.nextFloat() * 0.05f,
            primaryColor = CelebrationPalette[idx % CelebrationPalette.size],
            secondaryColor = CelebrationPalette[(idx + 3) % CelebrationPalette.size]
        )
    }

    val flowers = List(flowerCount) { idx ->
        FlowerSpec(
            xFraction = 0.10f + rng.nextFloat() * 0.80f,
            startYFraction = 0.62f + rng.nextFloat() * 0.30f,
            driftXFraction = (rng.nextFloat() - 0.5f) * 0.08f,
            riseFraction = 0.26f + rng.nextFloat() * 0.24f,
            delayProgress = rng.nextFloat() * 0.22f,
            petalRadiusDp = (8f + rng.nextFloat() * 6f),
            petalColor = CelebrationPalette[(idx + 1) % CelebrationPalette.size],
            centerColor = Color(0xFFFFE57F),
            rotationSpeed = (if (idx % 2 == 0) 1f else -1f) * (1.8f + rng.nextFloat() * 1.6f)
        )
    }

    val stars = List(starCount) { idx ->
        SparkleStarSpec(
            xFraction = 0.08f + rng.nextFloat() * 0.84f,
            startYFraction = 0.35f + rng.nextFloat() * 0.52f,
            riseFraction = 0.20f + rng.nextFloat() * 0.28f,
            delayProgress = rng.nextFloat() * 0.25f,
            radiusDp = (7f + rng.nextFloat() * 7f),
            color = CelebrationPalette[(idx + 2) % CelebrationPalette.size],
            isFivePoint = idx % 2 == 0
        )
    }

    return CelebrationScene(
        durationMs = durationMs,
        fireworks = fireworks,
        flowers = flowers,
        stars = stars
    )
}
