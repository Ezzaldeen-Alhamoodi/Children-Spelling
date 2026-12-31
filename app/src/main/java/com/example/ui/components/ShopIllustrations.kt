package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ShopCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the student's active cartoon avatar (100% offline Compose Canvas artwork).
 * Supports all 6 characters in «متجر العبقري».
 */
@Composable
fun StudentAvatarIllustration(
    avatarId: String,
    modifier: Modifier = Modifier,
    showLetterBadge: Boolean = false
) {
    if (avatarId == ShopCatalog.DEFAULT_AVATAR_ID) {
        GeniusMascotIllustration(
            modifier = modifier,
            showLetterBadge = showLetterBadge
        )
        return
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (avatarId) {
                "avatar_smart_explorer" -> drawSmartExplorerAvatar()
                "avatar_creative_reader" -> drawCreativeReaderAvatar()
                "avatar_astronaut" -> drawAstronautAvatar()
                "avatar_wise_owl" -> drawWiseOwlAvatar()
                "avatar_brave_lion" -> drawBraveLionAvatar()
                else -> drawSmartExplorerAvatar()
            }
        }

        if (showLetterBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = 2.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFFE57F), Color(0xFFFFB300))
                        )
                    )
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ض",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color(0xFF004D40)
                )
            }
        }
    }
}

private fun DrawScope.drawSmartExplorerAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val r = minOf(w, h) * 0.46f

    // Warm sunlit sky circle backdrop
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF3C4), Color(0xFFC8E6C9)),
            center = Offset(cx, h * 0.5f),
            radius = r
        ),
        radius = r,
        center = Offset(cx, h * 0.5f)
    )
    drawCircle(
        color = Color(0xFF2E7D32).copy(alpha = 0.25f),
        radius = r,
        center = Offset(cx, h * 0.5f),
        style = Stroke(width = r * 0.05f)
    )

    // Explorer vest & khaki collar
    val vest = Path().apply {
        moveTo(cx - w * 0.27f, h * 0.88f)
        quadraticTo(cx - w * 0.24f, h * 0.65f, cx, h * 0.65f)
        quadraticTo(cx + w * 0.24f, h * 0.65f, cx + w * 0.27f, h * 0.88f)
        close()
    }
    drawPath(vest, color = Color(0xFF8D6E63))
    // Green explorer scarf
    drawArc(
        color = Color(0xFF1F9D63),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.12f, h * 0.61f),
        size = Size(w * 0.24f, h * 0.13f),
        style = Stroke(width = minOf(w, h) * 0.055f, cap = StrokeCap.Round)
    )

    // Ears & smiling face
    val headR = minOf(w, h) * 0.20f
    val headY = h * 0.52f
    drawCircle(Color(0xFFF3BA8C), radius = headR * 0.24f, center = Offset(cx - headR * 0.96f, headY))
    drawCircle(Color(0xFFF3BA8C), radius = headR * 0.24f, center = Offset(cx + headR * 0.96f, headY))
    drawCircle(Color(0xFFFFD1A8), radius = headR, center = Offset(cx, headY))

    // Cheeks, sparkling eyes & happy smile
    drawCircle(Color(0x66FF7B7B), radius = headR * 0.19f, center = Offset(cx - headR * 0.52f, headY + headR * 0.22f))
    drawCircle(Color(0x66FF7B7B), radius = headR * 0.19f, center = Offset(cx + headR * 0.52f, headY + headR * 0.22f))
    drawHappyEyesAndSmile(cx = cx, eyeY = headY - headR * 0.04f, headR = headR)

    // Khaki Safari Hat crown + brim + emerald band + golden compass pin
    val hatCrown = Path().apply {
        moveTo(cx - headR * 0.95f, headY - headR * 0.45f)
        quadraticTo(cx - headR * 0.85f, headY - headR * 1.45f, cx, headY - headR * 1.40f)
        quadraticTo(cx + headR * 0.85f, headY - headR * 1.45f, cx + headR * 0.95f, headY - headR * 0.45f)
        close()
    }
    drawPath(hatCrown, color = Color(0xFFD7A86E))
    // Hat band
    drawRoundRect(
        color = Color(0xFF1F9D63),
        topLeft = Offset(cx - headR * 0.92f, headY - headR * 0.68f),
        size = Size(headR * 1.84f, headR * 0.24f),
        cornerRadius = CornerRadius(headR * 0.12f, headR * 0.12f)
    )
    // Hat brim
    drawOval(
        color = Color(0xFFC49257),
        topLeft = Offset(cx - headR * 1.42f, headY - headR * 0.58f),
        size = Size(headR * 2.84f, headR * 0.34f)
    )
    // Golden compass emblem on hat
    drawCircle(Color(0xFFFFCA28), radius = headR * 0.22f, center = Offset(cx, headY - headR * 0.96f))
    drawFourPointStar(Offset(cx, headY - headR * 0.96f), headR * 0.16f, Color(0xFF5D4037))

    // Golden sparkle
    drawFourPointStar(Offset(w * 0.82f, h * 0.22f), minOf(w, h) * 0.07f, Color(0xFFFFB300))
}

private fun DrawScope.drawCreativeReaderAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val r = minOf(w, h) * 0.46f

    // Soft blossom pink & cream backdrop
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE4EC), Color(0xFFE8DDFF)),
            center = Offset(cx, h * 0.5f),
            radius = r
        ),
        radius = r,
        center = Offset(cx, h * 0.5f)
    )
    drawCircle(
        color = Color(0xFFC93B72).copy(alpha = 0.24f),
        radius = r,
        center = Offset(cx, h * 0.5f),
        style = Stroke(width = r * 0.05f)
    )

    val headR = minOf(w, h) * 0.195f
    val headY = h * 0.47f

    // Cute side braids / pigtails behind ears
    drawCircle(Color(0xFF3E2723), radius = headR * 0.46f, center = Offset(cx - headR * 1.12f, headY + headR * 0.20f))
    drawCircle(Color(0xFF3E2723), radius = headR * 0.46f, center = Offset(cx + headR * 1.12f, headY + headR * 0.20f))
    // Coral hair bows
    drawCircle(Color(0xFFE55B7A), radius = headR * 0.22f, center = Offset(cx - headR * 1.02f, headY - headR * 0.20f))
    drawCircle(Color(0xFFE55B7A), radius = headR * 0.22f, center = Offset(cx + headR * 1.02f, headY - headR * 0.20f))

    // Lavender tunic
    val dress = Path().apply {
        moveTo(cx - w * 0.26f, h * 0.87f)
        quadraticTo(cx - w * 0.22f, h * 0.64f, cx, h * 0.64f)
        quadraticTo(cx + w * 0.22f, h * 0.64f, cx + w * 0.26f, h * 0.87f)
        close()
    }
    drawPath(dress, color = Color(0xFF7B4FD6))

    // Hair crown + smiling face
    drawCircle(Color(0xFF3E2723), radius = headR * 1.12f, center = Offset(cx, headY - headR * 0.14f))
    drawCircle(Color(0xFFFFD5B4), radius = headR, center = Offset(cx, headY))

    // Curved bangs
    val bangs = Path().apply {
        moveTo(cx - headR * 0.96f, headY - headR * 0.22f)
        quadraticTo(cx - headR * 0.15f, headY - headR * 0.72f, cx + headR * 0.96f, headY - headR * 0.22f)
        quadraticTo(cx, headY - headR * 1.12f, cx - headR * 0.96f, headY - headR * 0.22f)
        close()
    }
    drawPath(bangs, color = Color(0xFF3E2723))

    // Rosy cheeks + eyes + cute round teal reading glasses
    drawCircle(Color(0x66FF6F91), radius = headR * 0.19f, center = Offset(cx - headR * 0.52f, headY + headR * 0.24f))
    drawCircle(Color(0x66FF6F91), radius = headR * 0.19f, center = Offset(cx + headR * 0.52f, headY + headR * 0.24f))
    drawHappyEyesAndSmile(cx = cx, eyeY = headY - headR * 0.02f, headR = headR)

    val glassR = headR * 0.30f
    val glassStroke = Stroke(width = headR * 0.09f)
    drawCircle(Color(0xFF0D8A7B), radius = glassR, center = Offset(cx - headR * 0.36f, headY - headR * 0.02f), style = glassStroke)
    drawCircle(Color(0xFF0D8A7B), radius = glassR, center = Offset(cx + headR * 0.36f, headY - headR * 0.02f), style = glassStroke)
    drawLine(
        color = Color(0xFF0D8A7B),
        start = Offset(cx - headR * 0.06f, headY - headR * 0.02f),
        end = Offset(cx + headR * 0.06f, headY - headR * 0.02f),
        strokeWidth = headR * 0.09f
    )

    // Bright golden open book at bottom
    drawRoundRect(
        color = Color(0xFFFFB300),
        topLeft = Offset(cx - w * 0.24f, h * 0.72f),
        size = Size(w * 0.48f, h * 0.16f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    drawRoundRect(
        color = Color(0xFFFFFBF2),
        topLeft = Offset(cx - w * 0.20f, h * 0.74f),
        size = Size(w * 0.40f, h * 0.11f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawFourPointStar(Offset(w * 0.19f, h * 0.22f), minOf(w, h) * 0.065f, Color(0xFFFFB300))
}

private fun DrawScope.drawAstronautAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val r = minOf(w, h) * 0.46f

    // Deep cosmic indigo sky backdrop
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF3A2E8C), Color(0xFF1A1B4B)),
            center = Offset(cx, h * 0.46f),
            radius = r
        ),
        radius = r,
        center = Offset(cx, h * 0.5f)
    )
    // Twinkling space stars
    drawFivePointStar(Offset(w * 0.22f, h * 0.24f), minOf(w, h) * 0.065f, Color(0xFFFFE57F))
    drawFourPointStar(Offset(w * 0.80f, h * 0.22f), minOf(w, h) * 0.06f, Color(0xFF80DEEA))
    drawCircle(Color.White.copy(alpha = 0.85f), radius = minOf(w, h) * 0.018f, center = Offset(w * 0.18f, h * 0.48f))
    drawCircle(Color.White.copy(alpha = 0.85f), radius = minOf(w, h) * 0.018f, center = Offset(w * 0.84f, h * 0.52f))

    // White spacesuit shoulders
    val suit = Path().apply {
        moveTo(cx - w * 0.29f, h * 0.88f)
        quadraticTo(cx - w * 0.26f, h * 0.65f, cx, h * 0.65f)
        quadraticTo(cx + w * 0.26f, h * 0.65f, cx + w * 0.29f, h * 0.88f)
        close()
    }
    drawPath(suit, color = Color(0xFFF5F7FA))
    // Coral & gold mission chest patch
    drawRoundRect(
        color = Color(0xFF0288D1),
        topLeft = Offset(cx - w * 0.11f, h * 0.72f),
        size = Size(w * 0.22f, h * 0.11f),
        cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
    )
    drawFivePointStar(Offset(cx, h * 0.775f), minOf(w, h) * 0.04f, Color(0xFFFFD54F))

    // Space helmet outer ring
    val helmetR = minOf(w, h) * 0.26f
    val headY = h * 0.48f
    drawCircle(Color(0xFFE3F2FD), radius = helmetR, center = Offset(cx, headY))
    drawCircle(
        color = Color(0xFF90CAF9),
        radius = helmetR,
        center = Offset(cx, headY),
        style = Stroke(width = helmetR * 0.14f)
    )

    // Helmet neck collar
    drawRoundRect(
        color = Color(0xFFFF7043),
        topLeft = Offset(cx - helmetR * 0.72f, headY + helmetR * 0.68f),
        size = Size(helmetR * 1.44f, helmetR * 0.26f),
        cornerRadius = CornerRadius(helmetR * 0.12f, helmetR * 0.12f)
    )

    // Smiling face inside visor
    val faceR = helmetR * 0.68f
    drawCircle(Color(0xFF2B221E), radius = faceR * 1.04f, center = Offset(cx, headY - faceR * 0.10f))
    drawCircle(Color(0xFFFFD1A8), radius = faceR, center = Offset(cx, headY + faceR * 0.05f))
    drawCircle(Color(0x66FF7B7B), radius = faceR * 0.19f, center = Offset(cx - faceR * 0.50f, headY + faceR * 0.24f))
    drawCircle(Color(0x66FF7B7B), radius = faceR * 0.19f, center = Offset(cx + faceR * 0.50f, headY + faceR * 0.24f))
    drawHappyEyesAndSmile(cx = cx, eyeY = headY + faceR * 0.02f, headR = faceR)

    // Glossy visor reflection arc
    drawArc(
        color = Color.White.copy(alpha = 0.55f),
        startAngle = 210f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(cx - helmetR * 0.80f, headY - helmetR * 0.80f),
        size = Size(helmetR * 1.60f, helmetR * 1.60f),
        style = Stroke(width = helmetR * 0.10f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawWiseOwlAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val r = minOf(w, h) * 0.46f

    // Soft mint-gold backdrop
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE0F7FA), Color(0xFFB2DFDB)),
            center = Offset(cx, h * 0.5f),
            radius = r
        ),
        radius = r,
        center = Offset(cx, h * 0.5f)
    )

    // Owl plump oval body
    val bodyW = w * 0.52f
    val bodyH = h * 0.56f
    drawOval(
        color = Color(0xFF00796B),
        topLeft = Offset(cx - bodyW * 0.5f, h * 0.30f),
        size = Size(bodyW, bodyH)
    )
    // Cute side wings
    drawOval(
        color = Color(0xFF005B52),
        topLeft = Offset(cx - bodyW * 0.62f, h * 0.46f),
        size = Size(bodyW * 0.26f, bodyH * 0.48f)
    )
    drawOval(
        color = Color(0xFF005B52),
        topLeft = Offset(cx + bodyW * 0.36f, h * 0.46f),
        size = Size(bodyW * 0.26f, bodyH * 0.48f)
    )

    // Warm cream feather belly
    drawOval(
        color = Color(0xFFFFF8E1),
        topLeft = Offset(cx - bodyW * 0.33f, h * 0.53f),
        size = Size(bodyW * 0.66f, bodyH * 0.46f)
    )

    // Big wise eyes + golden scholar spectacles
    val eyeR = minOf(w, h) * 0.115f
    val eyeY = h * 0.47f
    val leftEyeX = cx - eyeR * 0.96f
    val rightEyeX = cx + eyeR * 0.96f

    drawCircle(Color.White, radius = eyeR, center = Offset(leftEyeX, eyeY))
    drawCircle(Color.White, radius = eyeR, center = Offset(rightEyeX, eyeY))
    drawCircle(Color(0xFF263238), radius = eyeR * 0.52f, center = Offset(leftEyeX, eyeY))
    drawCircle(Color(0xFF263238), radius = eyeR * 0.52f, center = Offset(rightEyeX, eyeY))
    drawCircle(Color.White, radius = eyeR * 0.20f, center = Offset(leftEyeX - eyeR * 0.16f, eyeY - eyeR * 0.16f))
    drawCircle(Color.White, radius = eyeR * 0.20f, center = Offset(rightEyeX - eyeR * 0.16f, eyeY - eyeR * 0.16f))

    val specStroke = Stroke(width = eyeR * 0.22f)
    drawCircle(Color(0xFFFFB300), radius = eyeR * 1.04f, center = Offset(leftEyeX, eyeY), style = specStroke)
    drawCircle(Color(0xFFFFB300), radius = eyeR * 1.04f, center = Offset(rightEyeX, eyeY), style = specStroke)

    // Friendly orange triangle beak
    val beak = Path().apply {
        moveTo(cx - eyeR * 0.40f, eyeY + eyeR * 0.65f)
        lineTo(cx + eyeR * 0.40f, eyeY + eyeR * 0.65f)
        lineTo(cx, eyeY + eyeR * 1.32f)
        close()
    }
    drawPath(beak, color = Color(0xFFFF9800))

    // Tiny graduation cap on owl's head
    val capTop = Path().apply {
        moveTo(cx, h * 0.14f)
        lineTo(cx + w * 0.22f, h * 0.23f)
        lineTo(cx, h * 0.31f)
        lineTo(cx - w * 0.22f, h * 0.23f)
        close()
    }
    drawPath(capTop, color = Color(0xFF1F2A44))
    drawLine(
        color = Color(0xFFFFCA28),
        start = Offset(cx + w * 0.18f, h * 0.23f),
        end = Offset(cx + w * 0.22f, h * 0.36f),
        strokeWidth = minOf(w, h) * 0.03f,
        cap = StrokeCap.Round
    )
    drawCircle(Color(0xFFFFCA28), radius = minOf(w, h) * 0.032f, center = Offset(cx + w * 0.22f, h * 0.37f))
}

private fun DrawScope.drawBraveLionAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val r = minOf(w, h) * 0.46f

    // Warm golden sunrise backdrop
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF8E1), Color(0xFFFFE0B2)),
            center = Offset(cx, h * 0.5f),
            radius = r
        ),
        radius = r,
        center = Offset(cx, h * 0.5f)
    )

    // Fluffy scalloped lion mane (12 soft orange puffs around head)
    val maneOrbit = minOf(w, h) * 0.26f
    val puffR = minOf(w, h) * 0.12f
    for (i in 0 until 12) {
        val angle = (i * 30.0) * PI / 180.0
        val px = cx + (cos(angle) * maneOrbit).toFloat()
        val py = cy + (sin(angle) * maneOrbit).toFloat()
        drawCircle(
            color = if (i % 2 == 0) Color(0xFFE65100) else Color(0xFFF57C00),
            radius = puffR,
            center = Offset(px, py)
        )
    }

    val faceR = minOf(w, h) * 0.23f
    // Rounded lion ears
    drawCircle(Color(0xFFFFB74D), radius = faceR * 0.34f, center = Offset(cx - faceR * 0.78f, cy - faceR * 0.72f))
    drawCircle(Color(0xFFFFB74D), radius = faceR * 0.34f, center = Offset(cx + faceR * 0.78f, cy - faceR * 0.72f))
    drawCircle(Color(0xFFFFE0B2), radius = faceR * 0.18f, center = Offset(cx - faceR * 0.78f, cy - faceR * 0.72f))
    drawCircle(Color(0xFFFFE0B2), radius = faceR * 0.18f, center = Offset(cx + faceR * 0.78f, cy - faceR * 0.72f))

    // Golden lion face
    drawCircle(Color(0xFFFFCA28), radius = faceR, center = Offset(cx, cy))
    // Soft muzzle
    drawOval(
        color = Color(0xFFFFF3D6),
        topLeft = Offset(cx - faceR * 0.45f, cy + faceR * 0.02f),
        size = Size(faceR * 0.90f, faceR * 0.56f)
    )

    // Sparkling eyes
    val eyeR = faceR * 0.135f
    val leftEye = Offset(cx - faceR * 0.36f, cy - faceR * 0.12f)
    val rightEye = Offset(cx + faceR * 0.36f, cy - faceR * 0.12f)
    drawCircle(Color(0xFF2B1E14), radius = eyeR, center = leftEye)
    drawCircle(Color(0xFF2B1E14), radius = eyeR, center = rightEye)
    drawCircle(Color.White, radius = eyeR * 0.38f, center = Offset(leftEye.x - eyeR * 0.25f, leftEye.y - eyeR * 0.25f))
    drawCircle(Color.White, radius = eyeR * 0.38f, center = Offset(rightEye.x - eyeR * 0.25f, rightEye.y - eyeR * 0.25f))

    // Cute heart-triangle nose + cheerful smile
    val nose = Path().apply {
        moveTo(cx - faceR * 0.18f, cy + faceR * 0.08f)
        lineTo(cx + faceR * 0.18f, cy + faceR * 0.08f)
        lineTo(cx, cy + faceR * 0.26f)
        close()
    }
    drawPath(nose, color = Color(0xFF6D4C41))
    drawArc(
        color = Color(0xFF6D4C41),
        startAngle = 10f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx - faceR * 0.24f, cy + faceR * 0.18f),
        size = Size(faceR * 0.48f, faceR * 0.30f),
        style = Stroke(width = faceR * 0.09f, cap = StrokeCap.Round)
    )

    // Shining courage star above mane
    drawFivePointStar(Offset(cx, h * 0.14f), minOf(w, h) * 0.08f, Color(0xFFFFB300))
}

private fun DrawScope.drawHappyEyesAndSmile(
    cx: Float,
    eyeY: Float,
    headR: Float
) {
    val eyeR = headR * 0.13f
    val leftEye = Offset(cx - headR * 0.35f, eyeY)
    val rightEye = Offset(cx + headR * 0.35f, eyeY)
    drawCircle(Color(0xFF261E1B), radius = eyeR, center = leftEye)
    drawCircle(Color(0xFF261E1B), radius = eyeR, center = rightEye)
    drawCircle(Color.White, radius = eyeR * 0.38f, center = Offset(leftEye.x - eyeR * 0.25f, leftEye.y - eyeR * 0.25f))
    drawCircle(Color.White, radius = eyeR * 0.38f, center = Offset(rightEye.x - eyeR * 0.25f, rightEye.y - eyeR * 0.25f))
    drawArc(
        color = Color(0xFF8C3B2B),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - headR * 0.32f, eyeY + headR * 0.14f),
        size = Size(headR * 0.64f, headR * 0.40f),
        style = Stroke(width = headR * 0.11f, cap = StrokeCap.Round)
    )
}

/**
 * 3-tone storybook palette preview swatch for each of the 5 Shop Themes.
 */
@Composable
fun ThemeSwatchIllustration(
    themeId: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, primaryColor, accentColor) = when (themeId) {
        "theme_spring_garden" -> Triple(Color(0xFFEAF7EE), Color(0xFF1B8A5A), Color(0xFFD84A7F))
        "theme_coral_sea" -> Triple(Color(0xFFE6F4FC), Color(0xFF0277BD), Color(0xFFE55B3C))
        "theme_golden_desert" -> Triple(Color(0xFFFFF3DC), Color(0xFFAE6200), Color(0xFF0D8A7B))
        "theme_space_sky" -> Triple(Color(0xFFEDEAFE), Color(0xFF523EC4), Color(0xFFD98800))
        else -> Triple(Color(0xFFFFF8E7), Color(0xFF0D8A7B), Color(0xFFE08A00))
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = minOf(w, h) * 0.28f

        // Base warm paper card
        drawRoundRect(
            color = bgColor,
            cornerRadius = CornerRadius(corner, corner),
            size = size
        )
        // Diagonal primary banner wave
        val banner = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.48f)
            quadraticTo(w * 0.5f, h * 0.66f, 0f, h * 0.42f)
            close()
        }
        drawPath(banner, color = primaryColor)

        // Accent color dot + mini white highlight
        drawCircle(color = accentColor, radius = minOf(w, h) * 0.20f, center = Offset(w * 0.70f, h * 0.70f))
        drawCircle(color = Color.White, radius = minOf(w, h) * 0.08f, center = Offset(w * 0.70f, h * 0.70f))

        // Twinkling star on banner
        drawFivePointStar(Offset(w * 0.30f, h * 0.26f), minOf(w, h) * 0.13f, Color(0xFFFFE57F))

        // Crisp border frame
        drawRoundRect(
            color = primaryColor.copy(alpha = 0.45f),
            cornerRadius = CornerRadius(corner, corner),
            size = size,
            style = Stroke(width = minOf(w, h) * 0.055f)
        )
    }
}

/**
 * Colorful award rosette ribbon badge for each of the 5 Shop Titles.
 */
@Composable
fun TitleRibbonIllustration(
    titleId: String,
    modifier: Modifier = Modifier
) {
    val (outerColor, innerColor, ribbonColor) = when (titleId) {
        "title_dad_knight" -> Triple(Color(0xFF0D8A7B), Color(0xFFC5F2EA), Color(0xFF00695C))
        "title_rules_star" -> Triple(Color(0xFF3A6AE8), Color(0xFFDDE7FF), Color(0xFF2847AD))
        "title_word_genius" -> Triple(Color(0xFF7B4FD6), Color(0xFFECE2FF), Color(0xFF5631A3))
        "title_spelling_legend" -> Triple(Color(0xFFE08A00), Color(0xFFFFF3C4), Color(0xFFC65D00))
        else -> Triple(Color(0xFF1F9D63), Color(0xFFD4F5E3), Color(0xFF147246))
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val medalY = h * 0.42f
        val medalR = minOf(w, h) * 0.33f

        // Twin award ribbons
        val leftRibbon = Path().apply {
            moveTo(cx - medalR * 0.55f, medalY + medalR * 0.55f)
            lineTo(cx - medalR * 0.90f, h * 0.92f)
            lineTo(cx - medalR * 0.42f, h * 0.82f)
            lineTo(cx - medalR * 0.10f, h * 0.92f)
            lineTo(cx - medalR * 0.05f, medalY + medalR * 0.65f)
            close()
        }
        val rightRibbon = Path().apply {
            moveTo(cx + medalR * 0.55f, medalY + medalR * 0.55f)
            lineTo(cx + medalR * 0.90f, h * 0.92f)
            lineTo(cx + medalR * 0.42f, h * 0.82f)
            lineTo(cx + medalR * 0.10f, h * 0.92f)
            lineTo(cx + medalR * 0.05f, medalY + medalR * 0.65f)
            close()
        }
        drawPath(leftRibbon, color = ribbonColor)
        drawPath(rightRibbon, color = ribbonColor)

        // Outer medal ring
        drawCircle(color = outerColor, radius = medalR, center = Offset(cx, medalY))
        drawCircle(color = innerColor, radius = medalR * 0.74f, center = Offset(cx, medalY))
        drawCircle(
            color = Color(0xFFFFCA28),
            radius = medalR * 0.74f,
            center = Offset(cx, medalY),
            style = Stroke(width = medalR * 0.14f, join = StrokeJoin.Round)
        )
        // Golden center star
        drawFivePointStar(Offset(cx, medalY), medalR * 0.46f, Color(0xFFF5A623))
    }
}
