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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cheerful smiling «عبقري الإملاء» mascot illustration:
 * a joyful young cartoon child reading an open book beneath a glowing golden «ض» medallion.
 * 100% offline Compose Canvas + crisp Arabic vector typography.
 */
@Composable
fun GeniusMascotIllustration(
    modifier: Modifier = Modifier,
    showLetterBadge: Boolean = true
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f

            // Soft sunlit circular backdrop
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66FFF4CC), Color(0x00FFF4CC)),
                    center = Offset(cx, h * 0.52f),
                    radius = minOf(w, h) * 0.48f
                ),
                radius = minOf(w, h) * 0.48f,
                center = Offset(cx, h * 0.52f)
            )

            // Twinkling background sparkles
            drawFourPointStar(Offset(w * 0.16f, h * 0.24f), minOf(w, h) * 0.055f, Color(0xFFFFD54F))
            drawFourPointStar(Offset(w * 0.84f, h * 0.28f), minOf(w, h) * 0.05f, Color(0xFFFFEE93))
            drawFourPointStar(Offset(w * 0.86f, h * 0.62f), minOf(w, h) * 0.04f, Color(0xFFA7F3D0))

            // Child shoulders / cheerful teal tunic
            val shirtPath = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.86f)
                quadraticTo(cx - w * 0.22f, h * 0.64f, cx, h * 0.64f)
                quadraticTo(cx + w * 0.22f, h * 0.64f, cx + w * 0.24f, h * 0.86f)
                close()
            }
            drawPath(shirtPath, color = Color(0xFF007B6E))

            // Warm coral collar accent
            drawArc(
                color = Color(0xFFFF8A65),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.09f, h * 0.60f),
                size = Size(w * 0.18f, h * 0.10f),
                style = Stroke(width = minOf(w, h) * 0.03f, cap = StrokeCap.Round)
            )

            // Ears
            val earRadius = minOf(w, h) * 0.045f
            drawCircle(Color(0xFFF3BA8C), radius = earRadius, center = Offset(cx - w * 0.155f, h * 0.50f))
            drawCircle(Color(0xFFF3BA8C), radius = earRadius, center = Offset(cx + w * 0.155f, h * 0.50f))

            // Dark fluffy cartoon hair crown
            val headRadius = minOf(w, h) * 0.175f
            val headCenter = Offset(cx, h * 0.49f)
            drawCircle(Color(0xFF2B221E), radius = headRadius * 1.07f, center = Offset(cx, h * 0.445f))
            drawCircle(Color(0xFF2B221E), radius = headRadius * 0.42f, center = Offset(cx - headRadius * 0.72f, h * 0.42f))
            drawCircle(Color(0xFF2B221E), radius = headRadius * 0.42f, center = Offset(cx + headRadius * 0.72f, h * 0.42f))

            // Smiling face
            drawCircle(Color(0xFFFFD1A8), radius = headRadius, center = headCenter)

            // Forehead hair tuft
            val fringePath = Path().apply {
                moveTo(cx - headRadius * 0.92f, h * 0.43f)
                quadraticTo(cx - headRadius * 0.25f, h * 0.34f, cx + headRadius * 0.20f, h * 0.42f)
                quadraticTo(cx + headRadius * 0.62f, h * 0.36f, cx + headRadius * 0.92f, h * 0.43f)
                quadraticTo(cx, h * 0.27f, cx - headRadius * 0.92f, h * 0.43f)
                close()
            }
            drawPath(fringePath, color = Color(0xFF2B221E))

            // Rosy cheeks
            drawCircle(
                color = Color(0x66FF7B7B),
                radius = headRadius * 0.20f,
                center = Offset(cx - headRadius * 0.52f, h * 0.535f)
            )
            drawCircle(
                color = Color(0x66FF7B7B),
                radius = headRadius * 0.20f,
                center = Offset(cx + headRadius * 0.52f, h * 0.535f)
            )

            // Sparkling happy eyes
            val eyeRadius = headRadius * 0.125f
            val leftEye = Offset(cx - headRadius * 0.34f, h * 0.485f)
            val rightEye = Offset(cx + headRadius * 0.34f, h * 0.485f)
            drawCircle(Color(0xFF261E1B), radius = eyeRadius, center = leftEye)
            drawCircle(Color(0xFF261E1B), radius = eyeRadius, center = rightEye)
            drawCircle(Color.White, radius = eyeRadius * 0.38f, center = Offset(leftEye.x - eyeRadius * 0.25f, leftEye.y - eyeRadius * 0.25f))
            drawCircle(Color.White, radius = eyeRadius * 0.38f, center = Offset(rightEye.x - eyeRadius * 0.25f, rightEye.y - eyeRadius * 0.25f))

            // Big warm smile
            drawArc(
                color = Color(0xFF8C3B2B),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - headRadius * 0.34f, h * 0.515f),
                size = Size(headRadius * 0.68f, headRadius * 0.44f),
                style = Stroke(width = headRadius * 0.11f, cap = StrokeCap.Round)
            )

            // Open Storybook Cover (coral red-orange)
            val bookTopY = h * 0.67f
            val bookBottomY = h * 0.89f
            val coverPath = Path().apply {
                moveTo(cx - w * 0.34f, bookTopY + h * 0.03f)
                quadraticTo(cx - w * 0.17f, bookTopY + h * 0.09f, cx, bookTopY + h * 0.07f)
                quadraticTo(cx + w * 0.17f, bookTopY + h * 0.09f, cx + w * 0.34f, bookTopY + h * 0.03f)
                lineTo(cx + w * 0.31f, bookBottomY)
                quadraticTo(cx + w * 0.15f, bookBottomY + h * 0.05f, cx, bookBottomY + h * 0.01f)
                quadraticTo(cx - w * 0.15f, bookBottomY + h * 0.05f, cx - w * 0.31f, bookBottomY)
                close()
            }
            drawPath(coverPath, color = Color(0xFFE05D38))

            // Left Cream Page
            val leftPage = Path().apply {
                moveTo(cx - w * 0.31f, bookTopY)
                quadraticTo(cx - w * 0.15f, bookTopY - h * 0.03f, cx - w * 0.01f, bookTopY + h * 0.05f)
                lineTo(cx - w * 0.01f, bookBottomY - h * 0.02f)
                quadraticTo(cx - w * 0.15f, bookBottomY + h * 0.01f, cx - w * 0.28f, bookBottomY - h * 0.03f)
                close()
            }
            drawPath(leftPage, color = Color(0xFFFFFBF2))

            // Right Cream Page
            val rightPage = Path().apply {
                moveTo(cx + w * 0.31f, bookTopY)
                quadraticTo(cx + w * 0.15f, bookTopY - h * 0.03f, cx + w * 0.01f, bookTopY + h * 0.05f)
                lineTo(cx + w * 0.01f, bookBottomY - h * 0.02f)
                quadraticTo(cx + w * 0.15f, bookBottomY + h * 0.01f, cx + w * 0.28f, bookBottomY - h * 0.03f)
                close()
            }
            drawPath(rightPage, color = Color(0xFFFFF4DC))

            // Page ruled decorative lines
            val lineStroke = minOf(w, h) * 0.014f
            drawLine(
                color = Color(0xFF9AC5BC),
                start = Offset(cx - w * 0.23f, bookTopY + h * 0.06f),
                end = Offset(cx - w * 0.07f, bookTopY + h * 0.08f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF9AC5BC),
                start = Offset(cx - w * 0.22f, bookTopY + h * 0.11f),
                end = Offset(cx - w * 0.08f, bookTopY + h * 0.13f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF9AC5BC),
                start = Offset(cx + w * 0.07f, bookTopY + h * 0.08f),
                end = Offset(cx + w * 0.23f, bookTopY + h * 0.06f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF9AC5BC),
                start = Offset(cx + w * 0.08f, bookTopY + h * 0.13f),
                end = Offset(cx + w * 0.22f, bookTopY + h * 0.11f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )

            // Cute hands holding the open book
            val handRadius = minOf(w, h) * 0.048f
            drawCircle(Color(0xFFFFD1A8), radius = handRadius, center = Offset(cx - w * 0.28f, bookBottomY - h * 0.06f))
            drawCircle(Color(0xFFFFD1A8), radius = handRadius, center = Offset(cx + w * 0.28f, bookBottomY - h * 0.06f))
        }

        // Golden floating «ض» medallion badge at top of mascot
        if (showLetterBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 2.dp)
                    .size(34.dp)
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
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color(0xFF005B52)
                )
            }
        }
    }
}

/**
 * Playful cartoon illustration for «مسار قواعد الإملاء» (Spelling Rules Track):
 * Ruled notebook + cheerful golden pencil + sparkle.
 */
@Composable
fun TrackSpellingIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = minOf(w, h) * 0.24f

        // Rounded teal gradient tile
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0F9D8E), Color(0xFF00695C))
            ),
            cornerRadius = CornerRadius(r, r),
            size = size
        )

        // Cream notebook page
        drawRoundRect(
            color = Color(0xFFFFFBF2),
            topLeft = Offset(w * 0.19f, h * 0.18f),
            size = Size(w * 0.50f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Ruled lines inside notebook
        val strokeW = minOf(w, h) * 0.035f
        for (i in 0..2) {
            val y = h * (0.34f + i * 0.15f)
            drawLine(
                color = Color(0xFF80CBC4),
                start = Offset(w * 0.27f, y),
                end = Offset(w * 0.60f, y),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }

        // Cheerful tilted golden pencil
        rotate(degrees = -32f, pivot = Offset(w * 0.68f, h * 0.55f)) {
            drawRoundRect(
                color = Color(0xFFFFCA28),
                topLeft = Offset(w * 0.60f, h * 0.22f),
                size = Size(w * 0.16f, h * 0.50f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            // Eraser tip
            drawRoundRect(
                color = Color(0xFFFF7043),
                topLeft = Offset(w * 0.60f, h * 0.18f),
                size = Size(w * 0.16f, h * 0.10f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            // Wooden tip
            val tipPath = Path().apply {
                moveTo(w * 0.60f, h * 0.72f)
                lineTo(w * 0.76f, h * 0.72f)
                lineTo(w * 0.68f, h * 0.86f)
                close()
            }
            drawPath(tipPath, color = Color(0xFFFFE0B2))
            drawCircle(Color(0xFF37474F), radius = w * 0.025f, center = Offset(w * 0.68f, h * 0.83f))
        }

        // Sparkle star
        drawFourPointStar(Offset(w * 0.82f, h * 0.22f), minOf(w, h) * 0.09f, Color(0xFFFFE57F))
    }
}

/**
 * Playful cartoon illustration for «مسار المواد الدراسية» (School Subjects Track):
 * Colorful stacked school books + golden star.
 */
@Composable
fun TrackSubjectsIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = minOf(w, h) * 0.24f

        // Indigo gradient backdrop
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF4F74E8), Color(0xFF2847AD))
            ),
            cornerRadius = CornerRadius(r, r),
            size = size
        )

        // Bottom book (coral)
        drawRoundRect(
            color = Color(0xFFFF7043),
            topLeft = Offset(w * 0.16f, h * 0.62f),
            size = Size(w * 0.68f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawLine(
            color = Color(0xFFFFF8E1),
            start = Offset(w * 0.24f, h * 0.71f),
            end = Offset(w * 0.76f, h * 0.71f),
            strokeWidth = h * 0.045f,
            cap = StrokeCap.Round
        )

        // Middle book (emerald)
        drawRoundRect(
            color = Color(0xFF26A69A),
            topLeft = Offset(w * 0.20f, h * 0.43f),
            size = Size(w * 0.62f, h * 0.17f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawLine(
            color = Color(0xFFFFF8E1),
            start = Offset(w * 0.28f, h * 0.515f),
            end = Offset(w * 0.74f, h * 0.515f),
            strokeWidth = h * 0.04f,
            cap = StrokeCap.Round
        )

        // Top book (marigold gold)
        drawRoundRect(
            color = Color(0xFFFFCA28),
            topLeft = Offset(w * 0.24f, h * 0.25f),
            size = Size(w * 0.52f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawLine(
            color = Color(0xFFFFFBF2),
            start = Offset(w * 0.31f, h * 0.33f),
            end = Offset(w * 0.69f, h * 0.33f),
            strokeWidth = h * 0.038f,
            cap = StrokeCap.Round
        )

        // Floating stars above books
        drawFivePointStar(Offset(w * 0.78f, h * 0.20f), minOf(w, h) * 0.10f, Color(0xFFFFE57F))
        drawFourPointStar(Offset(w * 0.22f, h * 0.20f), minOf(w, h) * 0.07f, Color(0xFFA7F3D0))
    }
}

/**
 * Distinct, joyful cartoon vector badge for each of the 5 School Subjects
 * (`math`, `arabic`, `science`, `islamic`, `social`).
 */
@Composable
fun SubjectIllustrationBadge(
    iconKey: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val corner = minOf(w, h) * 0.28f

            // Vibrant tile background
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.92f),
                        accentColor
                    )
                ),
                cornerRadius = CornerRadius(corner, corner),
                size = size
            )

            // Soft top highlight sheen
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = minOf(w, h) * 0.42f,
                center = Offset(w * 0.24f, h * 0.18f)
            )

            when (iconKey) {
                "math" -> drawMathSubjectArt(w, h)
                "arabic" -> drawArabicSubjectArt(w, h)
                "science" -> drawScienceSubjectArt(w, h)
                "islamic" -> drawIslamicSubjectArt(w, h)
                "social" -> drawSocialSubjectArt(w, h)
                else -> drawFivePointStar(Offset(w * 0.5f, h * 0.5f), minOf(w, h) * 0.28f, Color(0xFFFFE57F))
            }
        }

        if (iconKey == "arabic") {
            Text(
                text = "ض",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color(0xFF005B52),
                modifier = Modifier.offset(y = (-2).dp)
            )
        }
    }
}

private fun DrawScope.drawMathSubjectArt(w: Float, h: Float) {
    val stroke = minOf(w, h) * 0.08f
    // Yellow geometric triangle ruler
    val tri = Path().apply {
        moveTo(w * 0.22f, h * 0.78f)
        lineTo(w * 0.78f, h * 0.78f)
        lineTo(w * 0.22f, h * 0.24f)
        close()
    }
    drawPath(tri, color = Color(0xFFFFD54F))
    val innerTri = Path().apply {
        moveTo(w * 0.33f, h * 0.67f)
        lineTo(w * 0.54f, h * 0.67f)
        lineTo(w * 0.33f, h * 0.46f)
        close()
    }
    drawPath(innerTri, color = Color(0xFF3155C9))

    // Crisp white '+' sign at top-right
    drawLine(Color.White, Offset(w * 0.66f, h * 0.24f), Offset(w * 0.66f, h * 0.46f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.55f, h * 0.35f), Offset(w * 0.77f, h * 0.35f), strokeWidth = stroke, cap = StrokeCap.Round)

    // Tiny sparkle
    drawFourPointStar(Offset(w * 0.80f, h * 0.56f), minOf(w, h) * 0.07f, Color(0xFFA7F3D0))
}

private fun DrawScope.drawArabicSubjectArt(w: Float, h: Float) {
    // Open cream parchment medallion for the letter «ض»
    drawRoundRect(
        color = Color(0xFFFFFBF2),
        topLeft = Offset(w * 0.16f, h * 0.18f),
        size = Size(w * 0.68f, h * 0.64f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
    )
    drawRoundRect(
        color = Color(0xFFFFCA28),
        topLeft = Offset(w * 0.16f, h * 0.18f),
        size = Size(w * 0.68f, h * 0.64f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
        style = Stroke(width = minOf(w, h) * 0.055f)
    )
    drawFourPointStar(Offset(w * 0.82f, h * 0.20f), minOf(w, h) * 0.09f, Color(0xFFFFE57F))
}

private fun DrawScope.drawScienceSubjectArt(w: Float, h: Float) {
    // Chemistry Erlenmeyer flask
    val flaskBody = Path().apply {
        moveTo(w * 0.41f, h * 0.22f)
        lineTo(w * 0.59f, h * 0.22f)
        lineTo(w * 0.59f, h * 0.40f)
        lineTo(w * 0.78f, h * 0.74f)
        quadraticTo(w * 0.81f, h * 0.82f, w * 0.72f, h * 0.82f)
        lineTo(w * 0.28f, h * 0.82f)
        quadraticTo(w * 0.19f, h * 0.82f, w * 0.22f, h * 0.74f)
        lineTo(w * 0.41f, h * 0.40f)
        close()
    }
    drawPath(flaskBody, color = Color(0xFFE8F5E9))

    // Glowing golden-cyan potion inside flask
    val liquid = Path().apply {
        moveTo(w * 0.34f, h * 0.57f)
        lineTo(w * 0.66f, h * 0.57f)
        lineTo(w * 0.75f, h * 0.75f)
        quadraticTo(w * 0.76f, h * 0.79f, w * 0.70f, h * 0.79f)
        lineTo(w * 0.30f, h * 0.79f)
        quadraticTo(w * 0.24f, h * 0.79f, w * 0.25f, h * 0.75f)
        close()
    }
    drawPath(liquid, color = Color(0xFFFFCA28))

    // Flask rim
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.36f, h * 0.17f),
        size = Size(w * 0.28f, h * 0.08f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )

    // Rising playful bubbles
    drawCircle(Color.White.copy(alpha = 0.9f), radius = w * 0.055f, center = Offset(w * 0.46f, h * 0.68f))
    drawCircle(Color.White.copy(alpha = 0.9f), radius = w * 0.04f, center = Offset(w * 0.56f, h * 0.63f))
    drawCircle(Color(0xFFFFF59D), radius = w * 0.045f, center = Offset(w * 0.68f, h * 0.26f))
    drawFourPointStar(Offset(w * 0.25f, h * 0.30f), minOf(w, h) * 0.08f, Color(0xFFFFE57F))
}

private fun DrawScope.drawIslamicSubjectArt(w: Float, h: Float) {
    // Stylized peaceful dome arch base
    val domePath = Path().apply {
        moveTo(w * 0.20f, h * 0.82f)
        lineTo(w * 0.20f, h * 0.58f)
        quadraticTo(w * 0.50f, h * 0.26f, w * 0.80f, h * 0.58f)
        lineTo(w * 0.80f, h * 0.82f)
        close()
    }
    drawPath(domePath, color = Color(0xFFFFF8E1))

    // Inner teal-gold arch doorway
    val archDoor = Path().apply {
        moveTo(w * 0.38f, h * 0.82f)
        lineTo(w * 0.38f, h * 0.66f)
        quadraticTo(w * 0.50f, h * 0.52f, w * 0.62f, h * 0.66f)
        lineTo(w * 0.62f, h * 0.82f)
        close()
    }
    drawPath(archDoor, color = Color(0xFF00897B))

    // Golden crescent moon above dome
    val moonCenter = Offset(w * 0.50f, h * 0.27f)
    val moonR = minOf(w, h) * 0.13f
    drawCircle(Color(0xFFFFD54F), radius = moonR, center = moonCenter)
    drawCircle(Color(0xFFE05D38), radius = moonR * 0.82f, center = Offset(moonCenter.x - moonR * 0.38f, moonCenter.y - moonR * 0.12f))

    // Twinkling star beside crescent
    drawFivePointStar(Offset(w * 0.72f, h * 0.26f), minOf(w, h) * 0.09f, Color(0xFFFFF176))
}

private fun DrawScope.drawSocialSubjectArt(w: Float, h: Float) {
    val cx = w * 0.50f
    val cy = h * 0.50f
    val globeR = minOf(w, h) * 0.31f

    // Ocean circle
    drawCircle(Color(0xFF29B6F6), radius = globeR, center = Offset(cx, cy))

    // Friendly green continents
    drawOval(
        color = Color(0xFF66BB6A),
        topLeft = Offset(cx - globeR * 0.68f, cy - globeR * 0.52f),
        size = Size(globeR * 0.82f, globeR * 0.58f)
    )
    drawOval(
        color = Color(0xFF81C784),
        topLeft = Offset(cx + globeR * 0.05f, cy - globeR * 0.10f),
        size = Size(globeR * 0.72f, globeR * 0.66f)
    )

    // Subtle white globe ring & rim
    drawCircle(
        color = Color.White,
        radius = globeR,
        center = Offset(cx, cy),
        style = Stroke(width = minOf(w, h) * 0.05f)
    )
    // Compass star in corner
    drawFourPointStar(Offset(w * 0.80f, h * 0.22f), minOf(w, h) * 0.10f, Color(0xFFFFE57F))
}

/**
 * Cheerful Daily Goal badge illustration:
 * shows a golden target/ribbon with checkmark/sparkles when daily goal is reached.
 */
@Composable
fun DailyGoalIllustration(
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val outerR = minOf(w, h) * 0.44f

        // Warm outer halo
        drawCircle(
            color = if (completed) Color(0xFFFFE082) else Color(0xFFE0F2F1),
            radius = outerR,
            center = Offset(cx, cy)
        )
        // Middle ring
        drawCircle(
            color = if (completed) Color(0xFFFFB300) else Color(0xFF00897B),
            radius = outerR * 0.78f,
            center = Offset(cx, cy)
        )
        // Inner face
        drawCircle(
            color = if (completed) Color(0xFFFFF8E1) else Color(0xFFFFFFFF),
            radius = outerR * 0.54f,
            center = Offset(cx, cy)
        )

        if (completed) {
            // Proud golden star + sparkles
            drawFivePointStar(Offset(cx, cy), outerR * 0.40f, Color(0xFFFF9800))
            drawFourPointStar(Offset(w * 0.16f, h * 0.20f), outerR * 0.18f, Color(0xFFFFB300))
            drawFourPointStar(Offset(w * 0.85f, h * 0.22f), outerR * 0.16f, Color(0xFF26A69A))
        } else {
            // Target bullseye dot + bright sparkle
            drawCircle(Color(0xFFFF7043), radius = outerR * 0.24f, center = Offset(cx, cy))
            drawFourPointStar(Offset(w * 0.84f, h * 0.20f), outerR * 0.18f, Color(0xFFFFB300))
        }
    }
}

/**
 * Shiny cartoon Gold Coin icon with embossed 5-point star («العملات الذهبية»).
 */
@Composable
fun GoldCoinVectorIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = minOf(size.width, size.height) * 0.46f

        // Outer bronze-gold rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFE082), Color(0xFFE69100))
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        // Inner bright gold face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFF59E0B)),
                center = Offset(cx - r * 0.2f, cy - r * 0.2f),
                radius = r * 1.1f
            ),
            radius = r * 0.80f,
            center = Offset(cx, cy)
        )
        // Inner bevel ring
        drawCircle(
            color = Color(0xFFD97706).copy(alpha = 0.45f),
            radius = r * 0.72f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.08f)
        )
        // Embossed center star
        drawFivePointStar(Offset(cx, cy), r * 0.42f, Color(0xFF92400E).copy(alpha = 0.75f))
        drawFivePointStar(Offset(cx - r * 0.03f, cy - r * 0.03f), r * 0.36f, Color(0xFFFFFDE7))
    }
}

/**
 * Friendly cartoon Review Notebook mascot with bookmarks & sparkling stars.
 */
@Composable
fun ReviewMascotIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft circular sky backdrop
        drawCircle(
            color = Color(0xFFE3ECFF),
            radius = minOf(w, h) * 0.45f,
            center = Offset(w * 0.5f, h * 0.52f)
        )

        // Bookmark ribbons sticking out the top
        drawRoundRect(
            color = Color(0xFFFF7043),
            topLeft = Offset(w * 0.34f, h * 0.14f),
            size = Size(w * 0.11f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = Color(0xFFFFCA28),
            topLeft = Offset(w * 0.52f, h * 0.12f),
            size = Size(w * 0.11f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )

        // Open notebook card
        drawRoundRect(
            color = Color(0xFF3961D6),
            topLeft = Offset(w * 0.20f, h * 0.26f),
            size = Size(w * 0.60f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFFFFFBF2),
            topLeft = Offset(w * 0.25f, h * 0.31f),
            size = Size(w * 0.50f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )

        // Friendly checkmark circle inside page
        drawCircle(Color(0xFF1A9E62), radius = minOf(w, h) * 0.13f, center = Offset(w * 0.50f, h * 0.55f))
        val check = Path().apply {
            moveTo(w * 0.43f, h * 0.55f)
            lineTo(w * 0.485f, h * 0.61f)
            lineTo(w * 0.58f, h * 0.49f)
        }
        drawPath(
            path = check,
            color = Color.White,
            style = Stroke(
                width = minOf(w, h) * 0.055f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        drawFivePointStar(Offset(w * 0.82f, h * 0.26f), minOf(w, h) * 0.09f, Color(0xFFFFCA28))
        drawFourPointStar(Offset(w * 0.16f, h * 0.32f), minOf(w, h) * 0.07f, Color(0xFF26A69A))
    }
}

internal fun DrawScope.drawFivePointStar(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val innerRadius = outerRadius * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val angleRad = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angleRad) * r).toFloat()
        val y = center.y + (sin(angleRad) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

internal fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color = color)
}
