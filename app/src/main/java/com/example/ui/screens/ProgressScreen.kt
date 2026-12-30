package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.repository.AchievementUi
import com.example.data.repository.JourneyOverviewUi
import com.example.ui.components.GoldCoinVectorIcon
import com.example.ui.components.JourneyProgressStrip
import com.example.ui.components.unitAccentFor
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.CoralTertiaryContainer
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryContainer

@Composable
fun ProgressScreen(
    overview: JourneyOverviewUi,
    onOpenParentMode: () -> Unit,
    onOpenAboutApp: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.progress_reset_dialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.progress_reset_dialog_message),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    modifier = Modifier.testTag("confirm_reset_progress_button")
                ) {
                    Text(
                        text = stringResource(R.string.progress_reset_confirm),
                        color = CoralTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_progress_button")
                ) {
                    Text(text = stringResource(R.string.progress_reset_cancel))
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("progress_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.progress_screen_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.progress_screen_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Key Stats including Stars & Gold Coins
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatTile(
                            title = stringResource(R.string.progress_stat_stars),
                            value = ArabicNumberFormatter.format(overview.totalStars),
                            icon = Icons.Rounded.Star,
                            accent = StarGold,
                            container = StarGoldSoft,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("progress_stat_stars")
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("progress_stat_gold_coins"),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, StarGold.copy(alpha = 0.45f)),
                            tonalElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(StarGoldSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GoldCoinVectorIcon(modifier = Modifier.size(26.dp))
                                }
                                Text(
                                    text = ArabicNumberFormatter.format(overview.goldCoins),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.progress_stat_gold_coins),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatTile(
                            title = stringResource(R.string.progress_stat_units),
                            value = "${ArabicNumberFormatter.format(overview.completedUnitsCount)} / ${ArabicNumberFormatter.format(overview.totalUnitsCount)}",
                            icon = Icons.Rounded.CheckCircle,
                            accent = MeadowSuccess,
                            container = MeadowSuccessContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("progress_stat_units")
                        )
                        StatTile(
                            title = stringResource(R.string.progress_stat_stages),
                            value = "${ArabicNumberFormatter.format(overview.completedStagesCount)} / ${ArabicNumberFormatter.format(overview.totalStagesCount)}",
                            icon = Icons.Rounded.Flag,
                            accent = TealPrimary,
                            container = TealPrimaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("progress_stat_stages")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatTile(
                            title = stringResource(R.string.progress_stat_words),
                            value = "${ArabicNumberFormatter.format(overview.practicedWordsCount)} / ${ArabicNumberFormatter.format(overview.totalWordsCount)}",
                            icon = Icons.Rounded.Spellcheck,
                            accent = SkyIndigo,
                            container = SkyIndigoContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("progress_stat_words")
                        )
                        StatTile(
                            title = stringResource(R.string.progress_stat_sentences),
                            value = "${ArabicNumberFormatter.format(overview.practicedSentencesCount)} / ${ArabicNumberFormatter.format(overview.totalSentencesCount)}",
                            icon = Icons.Rounded.AutoStories,
                            accent = TealPrimary,
                            container = TealPrimaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("progress_stat_sentences")
                        )
                    }

                    StatTile(
                        title = stringResource(R.string.progress_stat_review),
                        value = ArabicNumberFormatter.format(overview.reviewEntries.size),
                        icon = Icons.Rounded.Bookmark,
                        accent = CoralTertiary,
                        container = CoralTertiaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("progress_stat_review")
                    )
                }
            }

            // Achievements Section
            item {
                Text(
                    text = stringResource(R.string.progress_achievements_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(overview.achievements, key = { it.id }) { achievement ->
                AchievementRowCard(achievement = achievement)
            }

            // Per-Level Breakdown
            if (overview.levels.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.progress_levels_breakdown_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            overview.levels.forEach { levelProgress ->
                                val palette = unitAccentFor(levelProgress.level.accentKey)
                                JourneyProgressStrip(
                                    label = levelProgress.level.title,
                                    progress = levelProgress.progressFraction,
                                    accentColor = palette.accent,
                                    modifier = Modifier.testTag("progress_level_strip_${levelProgress.level.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Per-Subject Breakdown
            if (overview.subjects.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.progress_subjects_breakdown_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            overview.subjects.forEach { subjectProgress ->
                                val palette = unitAccentFor(subjectProgress.subject.accentKey)
                                JourneyProgressStrip(
                                    label = subjectProgress.subject.title,
                                    progress = subjectProgress.progressFraction,
                                    accentColor = palette.accent,
                                    modifier = Modifier.testTag("progress_subject_strip_${subjectProgress.subject.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Per-Unit Breakdown
            item {
                Text(
                    text = stringResource(R.string.progress_units_breakdown_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        overview.allUnits.forEach { unitProgress ->
                            val palette = unitAccentFor(unitProgress.unit.accentKey)
                            JourneyProgressStrip(
                                label = unitProgress.unit.title,
                                progress = unitProgress.progressFraction,
                                accentColor = palette.accent
                            )
                        }
                    }
                }
            }

            // Discreet Parent / Teacher Mode Entry
            item {
                OutlinedButton(
                    onClick = onOpenParentMode,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, SkyIndigo.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SkyIndigo),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("progress_parent_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.parent_mode_button),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // About App Button
            item {
                OutlinedButton(
                    onClick = onOpenAboutApp,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("progress_about_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.about_app_button),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Reset Progress Button
            item {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, CoralTertiary.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralTertiary),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_progress_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.progress_reset_button),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AchievementRowCard(achievement: AchievementUi) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (achievement.unlocked) StarGoldSoft.copy(alpha = 0.8f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            width = 1.dp,
            color = if (achievement.unlocked) StarGold.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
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
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (achievement.unlocked) StarGold
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (achievement.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (achievement.unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (achievement.unlocked) Color(0xFF5C3A00)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (achievement.unlocked) Color(0xFF7A4F00)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
