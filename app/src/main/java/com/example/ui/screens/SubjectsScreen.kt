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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.UnitStatus
import com.example.data.repository.SubjectProgressUi
import com.example.data.repository.SubjectTierProgressUi
import com.example.data.repository.UnitProgressUi
import com.example.ui.components.JourneyProgressStrip
import com.example.ui.components.NumberCircleBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.SubjectIllustrationBadge
import com.example.ui.components.unitAccentFor
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer

@Composable
fun SubjectsHubScreen(
    subjects: List<SubjectProgressUi>,
    onOpenSubject: (subjectId: String) -> Unit,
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
                .testTag("subjects_hub_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.subjects_screen_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.subjects_screen_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Open-Entry Welcome Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MeadowSuccessContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.2.dp, MeadowSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subjects_open_entry_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MeadowSuccess),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.subjects_open_entry_banner),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF0A472A),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (subjects.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.subjects_empty_message),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(subjects, key = { it.subject.id }) { subjectProgress ->
                    SubjectHubCard(
                        subjectProgress = subjectProgress,
                        onOpen = { onOpenSubject(subjectProgress.subject.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SubjectHubCard(
    subjectProgress: SubjectProgressUi,
    onOpen: () -> Unit
) {
    val palette = unitAccentFor(subjectProgress.subject.accentKey)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.6.dp, palette.accent.copy(alpha = 0.45f)),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onOpen)
            .testTag("subject_card_${subjectProgress.subject.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SubjectIllustrationBadge(
                    iconKey = subjectProgress.subject.iconKey,
                    accentColor = palette.accent,
                    modifier = Modifier.size(60.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = subjectProgress.subject.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusPill(
                            text = stringResource(R.string.home_track_open_all_grades_badge),
                            containerColor = MeadowSuccessContainer,
                            contentColor = Color(0xFF0A472A)
                        )
                    }
                    Text(
                        text = subjectProgress.subject.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            StatusPill(
                text = stringResource(
                    R.string.subject_tiers_units_summary_format,
                    ArabicNumberFormatter.format(subjectProgress.tiers.size),
                    ArabicNumberFormatter.format(subjectProgress.totalUnitsCount),
                    ArabicNumberFormatter.format(subjectProgress.totalWordsCount)
                ),
                containerColor = palette.softContainer,
                contentColor = palette.onSoftContainer
            )

            JourneyProgressStrip(
                label = stringResource(
                    R.string.unit_completed_stages_format,
                    ArabicNumberFormatter.format(subjectProgress.completedStagesCount),
                    ArabicNumberFormatter.format(subjectProgress.totalStagesCount)
                ),
                progress = subjectProgress.progressFraction,
                accentColor = palette.accent
            )

            Button(
                onClick = onOpen,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 13.dp, horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("open_subject_button_${subjectProgress.subject.id}")
            ) {
                Text(
                    text = stringResource(R.string.subject_open_button),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SubjectDetailScreen(
    subjectProgress: SubjectProgressUi,
    onBack: () -> Unit,
    onOpenUnit: (unitId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val subjectPalette = unitAccentFor(subjectProgress.subject.accentKey)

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
                    modifier = Modifier.testTag("subject_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.practice_back_description),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subjectProgress.subject.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.subjects_screen_title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("subject_detail_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Subject Summary Card
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = subjectPalette.softContainer,
                        border = BorderStroke(1.4.dp, subjectPalette.accent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SubjectIllustrationBadge(
                                    iconKey = subjectProgress.subject.iconKey,
                                    accentColor = subjectPalette.accent,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = subjectProgress.subject.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = subjectPalette.onSoftContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            JourneyProgressStrip(
                                label = stringResource(
                                    R.string.unit_completed_stages_format,
                                    ArabicNumberFormatter.format(subjectProgress.completedStagesCount),
                                    ArabicNumberFormatter.format(subjectProgress.totalStagesCount)
                                ),
                                progress = subjectProgress.progressFraction,
                                accentColor = subjectPalette.accent
                            )
                        }
                    }
                }

                // Three Educational Tiers (الابتدائي، الإعدادي، الثانوي) — First unit of EVERY tier is unlocked immediately!
                subjectProgress.tiers.forEach { tierProgress ->
                    item(key = "tier_header_${tierProgress.tier.id}") {
                        SubjectTierHeader(tierProgress = tierProgress)
                    }

                    items(tierProgress.units, key = { it.unit.id }) { unitProgress ->
                        SubjectTierUnitCard(
                            unitProgress = unitProgress,
                            onOpen = { onOpenUnit(unitProgress.unit.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SubjectTierHeader(tierProgress: SubjectTierProgressUi) {
    val palette = unitAccentFor(tierProgress.tier.accentKey)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.softContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.2.dp, palette.accent.copy(alpha = 0.38f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .testTag("tier_header_${tierProgress.tier.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tierProgress.tier.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.onSoftContainer
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(
                    text = stringResource(R.string.subject_tier_open_badge),
                    containerColor = Color.White.copy(alpha = 0.9f),
                    contentColor = palette.accent
                )
            }
            Text(
                text = tierProgress.tier.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.onSoftContainer.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun SubjectTierUnitCard(
    unitProgress: UnitProgressUi,
    onOpen: () -> Unit
) {
    val palette = unitAccentFor(unitProgress.unit.accentKey)
    val isLocked = unitProgress.status == UnitStatus.LOCKED

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isLocked) 1.dp else 1.5.dp,
            color = if (isLocked) MaterialTheme.colorScheme.outlineVariant else palette.accent.copy(alpha = 0.42f)
        ),
        tonalElevation = if (isLocked) 0.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(enabled = !isLocked, onClick = onOpen)
            .testTag("subject_unit_card_${unitProgress.unit.id}")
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
                            number = unitProgress.unit.tierOrder,
                            containerColor = palette.accent,
                            contentColor = Color.White
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(
                                R.string.subject_unit_number_format,
                                ArabicNumberFormatter.format(unitProgress.unit.tierOrder)
                            ) + ": " + unitProgress.unit.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = unitProgress.unit.topic,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                UnitStatusChip(status = unitProgress.status, palette = palette)
            }

            Text(
                text = unitProgress.unit.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
                    text = stringResource(R.string.subject_unit_locked_tier_hint),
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
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("open_subject_unit_button_${unitProgress.unit.id}")
                ) {
                    Text(
                        text = if (unitProgress.status == UnitStatus.COMPLETED) {
                            stringResource(R.string.unit_revisit_button)
                        } else {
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

fun subjectIconFor(iconKey: String): ImageVector = when (iconKey) {
    "math" -> Icons.Rounded.Calculate
    "science" -> Icons.Rounded.Science
    "arabic" -> Icons.AutoMirrored.Rounded.MenuBook
    else -> Icons.Rounded.School
}
