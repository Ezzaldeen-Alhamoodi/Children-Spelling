package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.PracticeItem
import com.example.data.model.PracticeItemType
import com.example.ui.components.BundledIllustration
import com.example.ui.components.StatusPill
import com.example.ui.components.notebookPaperBackground
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.CoralTertiaryContainer
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft
import com.example.viewmodel.PracticeSessionState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    session: PracticeSessionState,
    audioState: AudioPlaybackState,
    reviewItemIds: Set<String>,
    onBack: () -> Unit,
    onPlayAudio: () -> Unit,
    onToggleSlowMode: () -> Unit,
    onRevealAnswer: () -> Unit,
    onToggleReview: () -> Unit,
    onPrevious: () -> Unit,
    onNextOrFinish: () -> Unit,
    onGoToNextStage: (unitId: String, stageId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    if (session.isCompleted) {
        StageCompletionView(
            session = session,
            onBack = onBack,
            onGoToNextStage = onGoToNextStage,
            modifier = modifier
        )
        return
    }

    val item = session.currentItem ?: return
    val isRevealed = session.isCurrentRevealed
    val isFlaggedForReview = item.id in reviewItemIds
    val isPlayingCurrent = (audioState as? AudioPlaybackState.Playing)?.itemId == item.id
    val audioError = (audioState as? AudioPlaybackState.Error)?.takeIf { it.itemId == item.id }

    val counterText = when (item.type) {
        PracticeItemType.WORD -> stringResource(
            R.string.practice_word_counter_format,
            ArabicNumberFormatter.format(session.currentIndex + 1),
            ArabicNumberFormatter.format(session.items.size)
        )
        PracticeItemType.SENTENCE -> stringResource(
            R.string.practice_sentence_counter_format,
            ArabicNumberFormatter.format(session.currentIndex + 1),
            ArabicNumberFormatter.format(session.items.size)
        )
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(session.currentIndex) {
        scrollState.scrollTo(0)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pinned Top Practice Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("practice_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.practice_back_description),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = session.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = counterText,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.testTag("practice_counter_pill")
                )
            }

            // Pinned Stage Progress Bar
            LinearProgressIndicator(
                progress = { session.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round
            )

            // Scrollable Dictation Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Main Notebook Dictation Card
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .notebookPaperBackground()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Item Type / Recycled Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (item.type == PracticeItemType.WORD) "كلمة للإملاء" else "جملة للإملاء",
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
                        if (item.difficultyLabel.isNotBlank()) {
                            StatusPill(
                                text = item.difficultyLabel,
                                containerColor = StarGoldSoft,
                                contentColor = Color(0xFF6B4200)
                            )
                        } else if (item.isRecycledReview) {
                            StatusPill(
                                text = "مراجعة وتثبيت",
                                containerColor = CoralTertiaryContainer,
                                contentColor = CoralTertiary
                            )
                        }
                    }

                    // Audio Hero Area
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (!isRevealed) {
                            BundledIllustration(
                                drawableRes = R.drawable.img_notebook_practice_1798645068381,
                                contentDescription = stringResource(R.string.cd_notebook_illustration),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 7.5f)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                        }

                        // Primary Audio Listen Button
                        Button(
                            onClick = onPlayAudio,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlayingCurrent) CoralTertiary else MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("practice_play_audio_button")
                        ) {
                            Icon(
                                imageVector = if (isPlayingCurrent) {
                                    Icons.Rounded.GraphicEq
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = stringResource(R.string.cd_audio_icon),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = when {
                                    isPlayingCurrent -> stringResource(R.string.practice_audio_playing)
                                    isRevealed -> stringResource(R.string.practice_replay_button)
                                    else -> stringResource(R.string.practice_listen_button)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Speed Toggle Row (Normal vs Slow)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            FilledTonalButton(
                                onClick = onToggleSlowMode,
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("practice_speed_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (session.slowAudioMode) {
                                        Icons.Rounded.SlowMotionVideo
                                    } else {
                                        Icons.Rounded.Speed
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (session.slowAudioMode) {
                                        stringResource(R.string.practice_slow_mode)
                                    } else {
                                        stringResource(R.string.practice_normal_mode)
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        // Clear Arabic Audio Error Card with Retry
                        if (audioError != null) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = CoralTertiaryContainer,
                                border = BorderStroke(1.dp, CoralTertiary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("practice_audio_error_banner")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = CoralTertiary
                                        )
                                        Text(
                                            text = stringResource(R.string.practice_audio_error_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF5D1606)
                                        )
                                    }
                                    Text(
                                        text = audioError.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF5D1606)
                                    )
                                    OutlinedButton(
                                        onClick = onPlayAudio,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, CoralTertiary),
                                        modifier = Modifier.testTag("practice_audio_retry_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Replay,
                                            contentDescription = null,
                                            tint = CoralTertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.practice_audio_error_retry),
                                            color = CoralTertiary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Before Reveal: Hidden Prompt + Reveal Button
                    if (!isRevealed) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("practice_hidden_prompt")
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Hearing,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = if (item.type == PracticeItemType.WORD) {
                                        stringResource(R.string.practice_hide_hint)
                                    } else {
                                        stringResource(R.string.practice_sentence_hint)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = onRevealAnswer,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            contentPadding = PaddingValues(vertical = 15.dp, horizontal = 24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reveal_answer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.practice_reveal_answer),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // After Reveal: Smooth Animated Answer + Skills + Encouragement + Flag for Review
                    AnimatedVisibility(
                        visible = isRevealed,
                        enter = fadeIn() + expandVertically(
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        )
                    ) {
                        RevealedAnswerSection(
                            item = item,
                            encouragementMessage = session.encouragementMessage,
                            isFlaggedForReview = isFlaggedForReview,
                            onToggleReview = onToggleReview
                        )
                    }
                }
            }

            }

            // Pinned Bottom Navigation Controls: Previous & Next/Finish
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = session.currentIndex > 0,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("practice_previous_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.practice_previous),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onNextOrFinish,
                    enabled = isRevealed,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (session.isLastItem) MeadowSuccess else MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("practice_next_button")
                ) {
                    Text(
                        text = when {
                            !session.isLastItem -> stringResource(R.string.practice_next)
                            session.isCustomReviewSession -> stringResource(R.string.practice_finish_review)
                            else -> stringResource(R.string.practice_finish_stage)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (session.isLastItem) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.AutoMirrored.Rounded.ArrowForward
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RevealedAnswerSection(
    item: PracticeItem,
    encouragementMessage: String,
    isFlaggedForReview: Boolean,
    onToggleReview: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("revealed_answer_section"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Large Clear Diacritized Arabic Answer Box
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MeadowSuccessContainer.copy(alpha = 0.65f),
            border = BorderStroke(2.dp, MeadowSuccess.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.displayText,
                    style = if (item.type == PracticeItemType.WORD) {
                        MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp, lineHeight = 54.sp)
                    } else {
                        MaterialTheme.typography.headlineMedium.copy(fontSize = 25.sp, lineHeight = 40.sp)
                    },
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A3D24),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("revealed_answer_text")
                )

                if (encouragementMessage.isNotBlank()) {
                    Text(
                        text = encouragementMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF145937),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Spelling Skills Chips
        if (item.spellingSkills.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.practice_spelling_skills_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item.spellingSkills.forEach { skill ->
                        StatusPill(
                            text = skill,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // New Words Introduced in Sentence
        if (item.newWords.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.practice_new_words_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item.newWords.forEach { word ->
                        StatusPill(
                            text = word,
                            containerColor = StarGoldSoft,
                            contentColor = Color(0xFF6B4200)
                        )
                    }
                }
            }
        }

        // Optional Review Flag Button ("أحتاج إلى مراجعة هذه الكلمة / الجملة")
        OutlinedButton(
            onClick = onToggleReview,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (isFlaggedForReview) CoralTertiary else MaterialTheme.colorScheme.outline
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isFlaggedForReview) CoralTertiaryContainer else Color.Transparent,
                contentColor = if (isFlaggedForReview) CoralTertiary else MaterialTheme.colorScheme.onSurface
            ),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toggle_review_button")
        ) {
            Icon(
                imageVector = if (isFlaggedForReview) {
                    Icons.Rounded.BookmarkAdded
                } else {
                    Icons.Rounded.BookmarkAdd
                },
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isFlaggedForReview -> stringResource(R.string.practice_added_to_review)
                    item.type == PracticeItemType.WORD -> stringResource(R.string.practice_need_review_word)
                    else -> stringResource(R.string.practice_need_review_sentence)
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun StageCompletionView(
    session: PracticeSessionState,
    onBack: () -> Unit,
    onGoToNextStage: (unitId: String, stageId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val result = session.completionResult

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            BundledIllustration(
                drawableRes = R.drawable.img_review_trophy_1798645089666,
                contentDescription = stringResource(R.string.cd_trophy_illustration),
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(28.dp))
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = StarGoldSoft,
                border = BorderStroke(1.5.dp, StarGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = stringResource(R.string.cd_star_icon),
                        tint = StarGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = if (session.isCustomReviewSession) {
                            "مراجعة رائعة!"
                        } else {
                            stringResource(R.string.completion_star_awarded)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B4200)
                    )
                }
            }

            Text(
                text = stringResource(R.string.completion_stage_title),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("stage_completion_title")
            )

            Text(
                text = if (session.isCustomReviewSession) {
                    "أكملت مراجعة قائمتك الخاصة بنجاح! واصل التدريب لتثبت مهاراتك."
                } else {
                    stringResource(R.string.completion_stage_subtitle)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (result?.unlockedAchievementTitle != null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MeadowSuccessContainer,
                    border = BorderStroke(1.5.dp, MeadowSuccess.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MeadowSuccess,
                            modifier = Modifier.size(32.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "وسام جديد: ${result.unlockedAchievementTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0A472A)
                            )
                            Text(
                                text = stringResource(R.string.completion_unit_badge_unlocked),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF145937)
                            )
                        }
                    }
                }
            }

            // Next Stage or Next Unit Action
            if (result?.nextStageId != null) {
                Button(
                    onClick = { onGoToNextStage(result.unitId, result.nextStageId) },
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(vertical = 15.dp, horizontal = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("completion_next_stage_button")
                ) {
                    Text(
                        text = stringResource(R.string.completion_next_stage_button),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null
                    )
                }
            } else if (result?.nextUnitId != null) {
                Button(
                    onClick = { onGoToNextStage(result.nextUnitId, "${result.nextUnitId}_S1") },
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(vertical = 15.dp, horizontal = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("completion_next_unit_button")
                ) {
                    Text(
                        text = stringResource(R.string.completion_next_unit_button),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null
                    )
                }
            }

            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("completion_back_button")
            ) {
                Text(
                    text = if (session.isCustomReviewSession) {
                        stringResource(R.string.completion_back_to_review)
                    } else {
                        stringResource(R.string.completion_back_to_unit)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
