package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.LevelStatus
import com.example.data.model.UnitStatus
import com.example.data.repository.CustomUnitUi
import com.example.data.repository.JourneyOverviewUi
import com.example.data.repository.LevelProgressUi
import com.example.data.repository.UnitProgressUi
import com.example.ui.components.BundledIllustration
import com.example.ui.components.JourneyProgressStrip
import com.example.ui.components.NumberCircleBadge
import com.example.ui.components.StarCounterBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.UnitAccentPalette
import com.example.ui.components.unitAccentFor
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer

@Composable
fun HomeScreen(
    overview: JourneyOverviewUi,
    onStartOrContinueJourney: (unitId: String, stageId: String) -> Unit,
    onOpenUnit: (unitId: String) -> Unit,
    onOpenLevel: (levelId: String) -> Unit,
    onStartCustomUnit: (unitId: String) -> Unit,
    onViewAllLevels: () -> Unit,
    onOpenParentMode: () -> Unit,
    onOpenAboutApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("home_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Identity Bar: App Name + Star Counter + Info + Parent Mode
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.app_motto),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        StarCounterBadge(
                            starsCount = overview.totalStars,
                            modifier = Modifier.testTag("home_stars_badge")
                        )
                        IconButton(
                            onClick = onOpenAboutApp,
                            modifier = Modifier.testTag("open_about_app_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = stringResource(R.string.cd_about_app_icon),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenParentMode,
                            modifier = Modifier.testTag("open_parent_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = stringResource(R.string.cd_parent_mode_icon),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // Hero Storybook Journey Card
            item {
                HeroJourneyCard(
                    overview = overview,
                    onStartClick = {
                        val (unitId, stageId) = overview.nextRecommendedTarget
                        onStartOrContinueJourney(unitId, stageId)
                    }
                )
            }

            // Overall Progress + Offline Badge Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = stringResource(R.string.home_overall_progress),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MeadowSuccessContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDone,
                                        contentDescription = null,
                                        tint = MeadowSuccess,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.home_offline_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF0A472A)
                                    )
                                }
                            }
                        }

                        JourneyProgressStrip(
                            label = stringResource(
                                R.string.unit_completed_stages_format,
                                ArabicNumberFormatter.format(overview.completedStagesCount),
                                ArabicNumberFormatter.format(overview.totalStagesCount)
                            ),
                            progress = overview.overallProgressFraction
                        )
                    }
                }
            }

            // Current / Last Reached Unit Spotlight
            overview.currentUnit?.let { currentUnit ->
                item {
                    CurrentUnitSpotlightCard(
                        unitProgress = currentUnit,
                        onOpenUnit = { onOpenUnit(currentUnit.unit.id) }
                    )
                }
            }

            // Educational Levels Section Header (clean, organized, scalable to 20+ units)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_levels_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onViewAllLevels,
                        modifier = Modifier.testTag("home_view_all_units_button")
                    ) {
                        Text(
                            text = stringResource(R.string.home_view_all_levels),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Colorful Level Cards
            items(overview.levels, key = { it.level.id }) { levelProgress ->
                HomeLevelCard(
                    levelProgress = levelProgress,
                    onClick = { onOpenLevel(levelProgress.level.id) }
                )
            }

            // Custom Weekly School Units (when created in Parent Mode)
            if (overview.customUnits.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.custom_units_section_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(overview.customUnits, key = { it.unitId }) { customUnit ->
                    HomeCustomUnitMiniCard(
                        customUnit = customUnit,
                        onClick = { onStartCustomUnit(customUnit.unitId) }
                    )
                }
            }

            // Subtle Tappable Developer Credit Footer
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenAboutApp)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("home_developer_footer"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.home_developer_footer),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeLevelCard(
    levelProgress: LevelProgressUi,
    onClick: () -> Unit
) {
    val palette = unitAccentFor(levelProgress.level.accentKey)
    val isLocked = levelProgress.status == LevelStatus.LOCKED

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isLocked) MaterialTheme.colorScheme.outlineVariant else palette.accent.copy(alpha = 0.42f)
        ),
        tonalElevation = if (isLocked) 0.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_level_card_${levelProgress.level.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isLocked) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.softContainer.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    NumberCircleBadge(
                        number = levelProgress.level.order,
                        containerColor = palette.accent,
                        contentColor = Color.White
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = levelProgress.level.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = levelProgress.level.topicSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = stringResource(
                        R.string.level_units_count_format,
                        ArabicNumberFormatter.format(levelProgress.totalUnitsCount)
                    ),
                    containerColor = palette.softContainer,
                    contentColor = palette.onSoftContainer
                )
                LevelStatusChip(status = levelProgress.status, palette = palette)
            }

            JourneyProgressStrip(
                label = stringResource(
                    R.string.level_completed_units_format,
                    ArabicNumberFormatter.format(levelProgress.completedUnitsCount),
                    ArabicNumberFormatter.format(levelProgress.totalUnitsCount)
                ),
                progress = levelProgress.progressFraction,
                accentColor = palette.accent
            )
        }
    }
}

@Composable
fun LevelStatusChip(
    status: LevelStatus,
    palette: UnitAccentPalette
) {
    when (status) {
        LevelStatus.COMPLETED -> {
            Surface(
                shape = RoundedCornerShape(50),
                color = MeadowSuccessContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MeadowSuccess,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.level_status_completed),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF0A472A)
                    )
                }
            }
        }
        LevelStatus.IN_PROGRESS -> StatusPill(
            text = stringResource(R.string.level_status_in_progress),
            containerColor = palette.softContainer,
            contentColor = palette.onSoftContainer
        )
        LevelStatus.AVAILABLE -> StatusPill(
            text = stringResource(R.string.level_status_available),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        LevelStatus.LOCKED -> StatusPill(
            text = stringResource(R.string.level_status_locked),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HomeCustomUnitMiniCard(
    customUnit: CustomUnitUi,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, SkyIndigo.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("home_custom_unit_card_${customUnit.unitId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SkyIndigoContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = SkyIndigo,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = customUnit.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.custom_unit_words_count_format,
                        ArabicNumberFormatter.format(customUnit.words.size)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                text = stringResource(R.string.custom_unit_badge),
                containerColor = SkyIndigoContainer,
                contentColor = SkyIndigo
            )
        }
    }
}

@Composable
private fun HeroJourneyCard(
    overview: JourneyOverviewUi,
    onStartClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                BundledIllustration(
                    drawableRes = R.drawable.img_hero_journey_1798645063233,
                    contentDescription = stringResource(R.string.cd_hero_illustration),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0x88002E29)
                                )
                            )
                        )
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_hero_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_journey_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (overview.hasStartedJourney) {
                            stringResource(R.string.home_continue_journey)
                        } else {
                            stringResource(R.string.home_start_journey)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentUnitSpotlightCard(
    unitProgress: UnitProgressUi,
    onOpenUnit: () -> Unit
) {
    val palette = unitAccentFor(unitProgress.unit.accentKey)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.softContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.5.dp, palette.accent.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenUnit)
            .testTag("home_current_unit_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_current_unit_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onSoftContainer.copy(alpha = 0.8f)
                )
                Text(
                    text = unitProgress.unit.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.onSoftContainer
                )
                Text(
                    text = stringResource(
                        R.string.unit_completed_stages_format,
                        ArabicNumberFormatter.format(unitProgress.completedStagesCount),
                        ArabicNumberFormatter.format(unitProgress.totalStagesCount)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSoftContainer
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = stringResource(R.string.unit_enter_button),
                tint = palette.accent,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun UnitStatusChip(
    status: UnitStatus,
    palette: UnitAccentPalette
) {
    when (status) {
        UnitStatus.COMPLETED -> {
            Surface(
                shape = RoundedCornerShape(50),
                color = MeadowSuccessContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MeadowSuccess,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.unit_status_completed),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF0A472A)
                    )
                }
            }
        }
        UnitStatus.IN_PROGRESS -> StatusPill(
            text = stringResource(R.string.unit_status_in_progress),
            containerColor = palette.softContainer,
            contentColor = palette.onSoftContainer
        )
        UnitStatus.AVAILABLE -> StatusPill(
            text = stringResource(R.string.unit_status_available),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        UnitStatus.LOCKED -> StatusPill(
            text = stringResource(R.string.unit_status_locked),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
