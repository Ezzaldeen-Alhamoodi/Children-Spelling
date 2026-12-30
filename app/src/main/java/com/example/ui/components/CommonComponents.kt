package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ArabicNumberFormatter
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleContainer
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.CoralTertiaryContainer
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.NotebookLineColor
import com.example.ui.theme.NotebookMarginColor
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryContainer

data class UnitAccentPalette(
    val accent: Color,
    val softContainer: Color,
    val onSoftContainer: Color
)

fun unitAccentFor(key: String): UnitAccentPalette = when (key) {
    "meadow" -> UnitAccentPalette(
        accent = MeadowSuccess,
        softContainer = MeadowSuccessContainer,
        onSoftContainer = Color(0xFF0A472A)
    )
    "indigo" -> UnitAccentPalette(
        accent = SkyIndigo,
        softContainer = SkyIndigoContainer,
        onSoftContainer = Color(0xFF132E73)
    )
    "coral" -> UnitAccentPalette(
        accent = CoralTertiary,
        softContainer = CoralTertiaryContainer,
        onSoftContainer = Color(0xFF5D1606)
    )
    "purple" -> UnitAccentPalette(
        accent = BerryPurple,
        softContainer = BerryPurpleContainer,
        onSoftContainer = Color(0xFF36196E)
    )
    else -> UnitAccentPalette(
        accent = TealPrimary,
        softContainer = TealPrimaryContainer,
        onSoftContainer = Color(0xFF003B34)
    )
}

@Composable
fun BundledIllustration(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun StarCounterBadge(
    starsCount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = StarGoldSoft,
        border = BorderStroke(1.5.dp, StarGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = stringResource(R.string.cd_star_icon),
                tint = StarGold,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = ArabicNumberFormatter.format(starsCount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5C3A00)
            )
            Text(
                text = stringResource(R.string.home_stars_label),
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF7A4F00)
            )
        }
    }
}

@Composable
fun GoldCoinsCounterBadge(
    coinsCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color(0xFFFFF3C4),
        border = BorderStroke(1.5.dp, Color(0xFFE69100).copy(alpha = 0.55f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GoldCoinVectorIcon(modifier = Modifier.size(24.dp))
            Text(
                text = ArabicNumberFormatter.format(coinsCount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF6B4200)
            )
            Text(
                text = stringResource(R.string.home_gold_coins_label),
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF8C5300)
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun JourneyProgressStrip(
    label: String,
    progress: Float,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = ArabicNumberFormatter.formatPercent(progress),
                style = MaterialTheme.typography.labelLarge,
                color = accentColor
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = accentColor,
            trackColor = accentColor.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round
        )
    }
}

fun Modifier.notebookPaperBackground(
    lineColor: Color = NotebookLineColor,
    marginColor: Color = NotebookMarginColor
): Modifier = this.drawBehind {
    val lineSpacing = 34.dp.toPx()
    var y = lineSpacing
    while (y < size.height) {
        drawLine(
            color = lineColor.copy(alpha = 0.55f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
        y += lineSpacing
    }
    // Right-side notebook margin line for authentic Arabic RTL school notebook feel
    val marginX = size.width - 28.dp.toPx()
    drawLine(
        color = marginColor.copy(alpha = 0.55f),
        start = Offset(marginX, 0f),
        end = Offset(marginX, size.height),
        strokeWidth = 1.5.dp.toPx()
    )
}

@Composable
fun NumberCircleBadge(
    number: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = ArabicNumberFormatter.format(number),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}
