package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.PracticeItem
import com.example.data.model.PracticeItemType
import com.example.data.repository.ReviewEntryUi
import com.example.ui.ArabicLabels
import com.example.ui.components.ReviewMascotIllustration
import com.example.ui.components.StatusPill
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer

private enum class ReviewFilter {
    ALL, WORDS, SENTENCES
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReviewScreen(
    reviewEntries: List<ReviewEntryUi>,
    onStartReviewPractice: (PracticeItemType?) -> Unit,
    onListenItem: (PracticeItem) -> Unit,
    onMarkMastered: (String) -> Unit,
    onExploreUnits: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by rememberSaveable { mutableStateOf(ReviewFilter.ALL) }

    val filteredEntries = when (selectedFilter) {
        ReviewFilter.ALL -> reviewEntries
        ReviewFilter.WORDS -> reviewEntries.filter { it.item.type == PracticeItemType.WORD }
        ReviewFilter.SENTENCES -> reviewEntries.filter { it.item.type == PracticeItemType.SENTENCE }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReviewMascotIllustration(
                        modifier = Modifier.size(56.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.review_screen_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.review_screen_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (reviewEntries.isEmpty()) {
                item {
                    EmptyReviewCard(onExploreUnits = onExploreUnits)
                }
            } else {
                // Filter Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == ReviewFilter.ALL,
                            onClick = { selectedFilter = ReviewFilter.ALL },
                            label = {
                                Text(
                                    text = "${stringResource(R.string.review_filter_all)} (${ArabicNumberFormatter.format(reviewEntries.size)})",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.testTag("review_filter_all")
                        )
                        FilterChip(
                            selected = selectedFilter == ReviewFilter.WORDS,
                            onClick = { selectedFilter = ReviewFilter.WORDS },
                            label = {
                                Text(
                                    text = stringResource(R.string.review_filter_words),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.testTag("review_filter_words")
                        )
                        FilterChip(
                            selected = selectedFilter == ReviewFilter.SENTENCES,
                            onClick = { selectedFilter = ReviewFilter.SENTENCES },
                            label = {
                                Text(
                                    text = stringResource(R.string.review_filter_sentences),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.testTag("review_filter_sentences")
                        )
                    }
                }

                // Start Review Practice Button
                if (filteredEntries.isNotEmpty()) {
                    item {
                        Button(
                            onClick = {
                                val filterType = when (selectedFilter) {
                                    ReviewFilter.ALL -> null
                                    ReviewFilter.WORDS -> PracticeItemType.WORD
                                    ReviewFilter.SENTENCES -> PracticeItemType.SENTENCE
                                }
                                onStartReviewPractice(filterType)
                            },
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("review_start_practice_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.review_start_practice),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                items(filteredEntries, key = { it.item.id }) { entry ->
                    ReviewItemCard(
                        item = entry.item,
                        onListen = { onListenItem(entry.item) },
                        onMastered = { onMarkMastered(entry.item.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewItemCard(
    item: PracticeItem,
    onListen: () -> Unit,
    onMastered: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("review_item_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = ArabicLabels.reviewItemShortType(item.type),
                    containerColor = if (item.type == PracticeItemType.WORD) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        SkyIndigoContainer
                    },
                    contentColor = if (item.type == PracticeItemType.WORD) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        SkyIndigo
                    }
                )
                IconButton(
                    onClick = onListen,
                    modifier = Modifier.testTag("review_listen_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.review_listen_description),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = item.displayText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (item.spellingSkills.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.spellingSkills.forEach { skill ->
                        StatusPill(
                            text = skill,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onMastered,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MeadowSuccess.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MeadowSuccess),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("review_mastered_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.review_mastered_button),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun EmptyReviewCard(onExploreUnits: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("review_empty_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ReviewMascotIllustration(
                modifier = Modifier.size(140.dp)
            )
            Text(
                text = stringResource(R.string.review_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.review_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onExploreUnits,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier.testTag("review_explore_units_button")
            ) {
                Text(
                    text = stringResource(R.string.review_go_to_units),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
