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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.LevelStatus
import com.example.data.model.StageStatus
import com.example.data.model.StageType
import com.example.data.model.UnitStatus
import com.example.data.repository.CustomUnitUi
import com.example.data.repository.LevelProgressUi
import com.example.data.repository.StageProgressUi
import com.example.data.repository.UnitProgressUi
import com.example.ui.ArabicLabels
import com.example.ui.components.JourneyProgressStrip
import com.example.ui.components.NumberCircleBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.unitAccentFor
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer
import com.example.ui.theme.StarGold

@Composable
fun UnitsScreen(
    levels: List<LevelProgressUi>,
    selectedLevelId: String,
    onSelectLevel: (String) -> Unit,
    customUnits: List<CustomUnitUi>,
    onOpenUnit: (unitId: String, allowFreeExplore: Boolean) -> Unit,
    onStartCustomUnit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLevel = levels.find { it.level.id == selectedLevelId } ?: levels.firstOrNull()
    var freeExploreEnabled by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("units_screen_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.levels_screen_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.levels_screen_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Colorful Level Cards (organized above Units — scales cleanly to 500+ words)
            items(levels, key = { it.level.id }) { levelProgress ->
                val isSelected = levelProgress.level.id == activeLevel?.level?.id
                LevelSelectorCard(
                    levelProgress = levelProgress,
                    isSelected = isSelected,
                    onClick = { onSelectLevel(levelProgress.level.id) }
                )
            }

            // Units belonging to the currently selected Level
            if (activeLevel != null) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.level_selected_units_title_format,
                            activeLevel.level.title
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("selected_level_units_header")
                    )
                }

                // Friendly optional Free Exploration card when browsing a higher level with locked units
                val hasLockedUnitsInHigherLevel = activeLevel.level.order > 1 &&
                    activeLevel.units.any { it.status == UnitStatus.LOCKED }
                if (activeLevel.status == LevelStatus.LOCKED || hasLockedUnitsInHigherLevel) {
                    item {
                        val levelPalette = unitAccentFor(activeLevel.level.accentKey)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = levelPalette.softContainer.copy(alpha = 0.72f),
                            border = BorderStroke(1.2.dp, levelPalette.accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("level_free_explore_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Explore,
                                        contentDescription = null,
                                        tint = levelPalette.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.level_free_explore_banner),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = levelPalette.onSoftContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { freeExploreEnabled = !freeExploreEnabled },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, levelPalette.accent),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (freeExploreEnabled) levelPalette.accent else Color.White.copy(alpha = 0.85f),
                                        contentColor = if (freeExploreEnabled) Color.White else levelPalette.accent
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("free_explore_toggle_button")
                                ) {
                                    Text(
                                        text = if (freeExploreEnabled) {
                                            stringResource(R.string.level_free_explore_active)
                                        } else {
                                            stringResource(R.string.level_free_explore_enable)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                items(activeLevel.units, key = { it.unit.id }) { unitProgress ->
                    val allowFreeOpen = (activeLevel.status == LevelStatus.LOCKED || hasLockedUnitsInHigherLevel) &&
                        freeExploreEnabled
                    UnitFullCard(
                        unitProgress = unitProgress,
                        allowFreeExplore = allowFreeOpen,
                        onOpen = { onOpenUnit(unitProgress.unit.id, allowFreeOpen) }
                    )
                }
            }

            if (customUnits.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.custom_units_section_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(customUnits, key = { it.unitId }) { customUnit ->
                    CustomUnitFullCard(
                        customUnit = customUnit,
                        onStart = { onStartCustomUnit(customUnit.unitId) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LevelSelectorCard(
    levelProgress: LevelProgressUi,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = unitAccentFor(levelProgress.level.accentKey)
    val isLocked = levelProgress.status == LevelStatus.LOCKED

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = when {
            isSelected -> palette.softContainer.copy(alpha = 0.72f)
            isLocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.2.dp,
            color = if (isSelected) palette.accent else palette.accent.copy(alpha = 0.3f)
        ),
        tonalElevation = if (isSelected) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("level_card_${levelProgress.level.id}")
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
                NumberCircleBadge(
                    number = levelProgress.level.order,
                    containerColor = palette.accent,
                    contentColor = Color.White
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = levelProgress.level.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) palette.onSoftContainer else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = levelProgress.level.topicSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) palette.onSoftContainer.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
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
                    containerColor = if (isSelected) Color.White.copy(alpha = 0.85f) else palette.softContainer,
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
private fun CustomUnitFullCard(
    customUnit: CustomUnitUi,
    onStart: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, SkyIndigo.copy(alpha = 0.45f)),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onStart)
            .testTag("custom_unit_card_${customUnit.unitId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SkyIndigo),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = customUnit.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                R.string.custom_unit_words_count_format,
                                ArabicNumberFormatter.format(customUnit.words.size)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusPill(
                    text = stringResource(R.string.custom_unit_badge),
                    containerColor = SkyIndigoContainer,
                    contentColor = SkyIndigo
                )
            }

            if (customUnit.recordedAudioCount > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = MeadowSuccess,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${ArabicNumberFormatter.format(customUnit.recordedAudioCount)} كلمة مسجَّلة بصوت ولي الأمر",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF0A472A)
                    )
                }
            }

            Button(
                onClick = onStart,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SkyIndigo,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("start_custom_unit_button_${customUnit.unitId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.custom_unit_start_practice),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun UnitFullCard(
    unitProgress: UnitProgressUi,
    allowFreeExplore: Boolean,
    onOpen: () -> Unit
) {
    val palette = unitAccentFor(unitProgress.unit.accentKey)
    val isLocked = unitProgress.status == UnitStatus.LOCKED && !allowFreeExplore

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (isLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isLocked) 1.dp else 1.5.dp,
            color = if (isLocked) MaterialTheme.colorScheme.outlineVariant else palette.accent.copy(alpha = 0.4f)
        ),
        tonalElevation = if (isLocked) 0.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(enabled = !isLocked, onClick = onOpen)
            .testTag("unit_card_${unitProgress.unit.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isLocked) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        NumberCircleBadge(
                            number = unitProgress.unit.order,
                            containerColor = palette.accent,
                            contentColor = Color.White
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = unitProgress.unit.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = unitProgress.unit.topic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                UnitStatusChip(status = unitProgress.status, palette = palette)
            }

            Text(
                text = unitProgress.unit.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = ArabicLabels.difficultyWithTitle(
                        unitProgress.unit.difficultyLabel,
                        unitProgress.unit.difficultyLevel
                    ),
                    containerColor = palette.softContainer,
                    contentColor = palette.onSoftContainer
                )
                StatusPill(
                    text = stringResource(
                        R.string.unit_stages_count_format,
                        ArabicNumberFormatter.format(unitProgress.totalStagesCount)
                    ),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            JourneyProgressStrip(
                label = stringResource(
                    R.string.unit_completed_stages_format,
                    ArabicNumberFormatter.format(unitProgress.completedStagesCount),
                    ArabicNumberFormatter.format(unitProgress.totalStagesCount)
                ),
                progress = unitProgress.progressFraction,
                accentColor = if (isLocked) MaterialTheme.colorScheme.outline else palette.accent
            )

            if (isLocked) {
                Text(
                    text = stringResource(R.string.unit_locked_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_unit_button_${unitProgress.unit.id}")
                ) {
                    Text(
                        text = when {
                            allowFreeExplore && unitProgress.status == UnitStatus.LOCKED ->
                                stringResource(R.string.unit_free_practice_button)
                            unitProgress.status == UnitStatus.COMPLETED ->
                                stringResource(R.string.unit_revisit_button)
                            else ->
                                stringResource(R.string.unit_enter_button)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun UnitDetailScreen(
    unitProgress: UnitProgressUi,
    allowFreeExplore: Boolean = false,
    onBack: () -> Unit,
    onStartStage: (stageId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = unitAccentFor(unitProgress.unit.accentKey)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("unit_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.practice_back_description),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unitProgress.unit.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = unitProgress.unit.topic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("unit_detail_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Unit Overview Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = palette.softContainer,
                        border = BorderStroke(1.5.dp, palette.accent.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatusPill(
                                text = ArabicLabels.difficultyWithTitle(
                                    unitProgress.unit.difficultyLabel,
                                    unitProgress.unit.difficultyLevel
                                ),
                                containerColor = Color.White.copy(alpha = 0.85f),
                                contentColor = palette.onSoftContainer
                            )
                            Text(
                                text = unitProgress.unit.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.onSoftContainer
                            )
                            JourneyProgressStrip(
                                label = stringResource(
                                    R.string.unit_completed_stages_format,
                                    ArabicNumberFormatter.format(unitProgress.completedStagesCount),
                                    ArabicNumberFormatter.format(unitProgress.totalStagesCount)
                                ),
                                progress = unitProgress.progressFraction,
                                accentColor = palette.accent
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = stringResource(R.string.unit_path_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                itemsIndexed(unitProgress.stages, key = { _, st -> st.stage.id }) { index, stageProgress ->
                    StagePathCard(
                        stageProgress = stageProgress,
                        allowFreeExplore = allowFreeExplore,
                        accentColor = palette.accent,
                        softColor = palette.softContainer,
                        isLast = index == unitProgress.stages.lastIndex,
                        onStart = { onStartStage(stageProgress.stage.id) }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun StagePathCard(
    stageProgress: StageProgressUi,
    allowFreeExplore: Boolean,
    accentColor: Color,
    softColor: Color,
    isLast: Boolean,
    onStart: () -> Unit
) {
    val effectiveStatus = if (allowFreeExplore && stageProgress.status == StageStatus.LOCKED) {
        StageStatus.AVAILABLE
    } else {
        stageProgress.status
    }
    val isLocked = effectiveStatus == StageStatus.LOCKED
    val isCompleted = effectiveStatus == StageStatus.COMPLETED

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Vertical Path Stepper Indicator
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when (effectiveStatus) {
                            StageStatus.COMPLETED -> MeadowSuccess
                            StageStatus.AVAILABLE -> accentColor
                            StageStatus.LOCKED -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (effectiveStatus) {
                        StageStatus.COMPLETED -> Icons.Rounded.CheckCircle
                        StageStatus.LOCKED -> Icons.Rounded.Lock
                        StageStatus.AVAILABLE -> stageIconFor(stageProgress.stage.stageType)
                    },
                    contentDescription = null,
                    tint = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(92.dp)
                        .background(
                            if (isCompleted) MeadowSuccess.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }

        // Stage Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (isLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = if (effectiveStatus == StageStatus.AVAILABLE) 2.dp else 1.dp,
                color = when (effectiveStatus) {
                    StageStatus.COMPLETED -> MeadowSuccess.copy(alpha = 0.45f)
                    StageStatus.AVAILABLE -> accentColor
                    StageStatus.LOCKED -> MaterialTheme.colorScheme.outlineVariant
                }
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("stage_card_${stageProgress.stage.id}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = when (effectiveStatus) {
                            StageStatus.COMPLETED -> stringResource(R.string.stage_status_completed)
                            StageStatus.AVAILABLE -> stringResource(R.string.stage_status_open)
                            StageStatus.LOCKED -> stringResource(R.string.stage_status_locked)
                        },
                        containerColor = when (effectiveStatus) {
                            StageStatus.COMPLETED -> MeadowSuccessContainer
                            StageStatus.AVAILABLE -> softColor
                            StageStatus.LOCKED -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = when (effectiveStatus) {
                            StageStatus.COMPLETED -> Color(0xFF0A472A)
                            StageStatus.AVAILABLE -> accentColor
                            StageStatus.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = stringResource(R.string.cd_star_icon),
                            tint = StarGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = stageProgress.stage.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = stageProgress.stage.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isLocked) {
                    Text(
                        text = stringResource(R.string.stage_locked_message),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (isCompleted) {
                    OutlinedButton(
                        onClick = onStart,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, accentColor),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_stage_button_${stageProgress.stage.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.stage_retry_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = accentColor
                        )
                    }
                } else {
                    Button(
                        onClick = onStart,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_stage_button_${stageProgress.stage.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.stage_start_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private fun stageIconFor(type: StageType): ImageVector = when (type) {
    StageType.WORDS -> Icons.Rounded.Spellcheck
    StageType.PHRASES -> Icons.Rounded.EditNote
    StageType.APPLIED -> Icons.Rounded.AutoStories
    StageType.REVIEW -> Icons.Rounded.Verified
}
