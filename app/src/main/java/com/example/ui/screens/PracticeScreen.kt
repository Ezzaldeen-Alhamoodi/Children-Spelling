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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFormat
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import com.example.data.model.PracticeInputMode
import com.example.data.model.PracticeItem
import com.example.data.model.PracticeItemType
import com.example.data.model.SelfAssessmentStatus
import com.example.ui.ArabicLabels
import com.example.ui.components.BundledIllustration
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.DailyGoalIllustration
import com.example.ui.components.GoldCoinVectorIcon
import com.example.ui.components.KeyboardDictationSection
import com.example.ui.components.StatusPill
import com.example.ui.components.buildHighlightedArabicText
import com.example.ui.components.notebookPaperBackground
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.CoralTertiaryContainer
import com.example.ui.theme.MarigoldSecondary
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft
import com.example.viewmodel.FeedbackBannerTone
import com.example.viewmodel.PracticeSessionState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    session: PracticeSessionState,
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
    onPlayNormalAudio: () -> Unit,
    onPlaySlowAudio: () -> Unit,
    onRetryAudio: () -> Unit,
    onRevealAnswer: () -> Unit,
    onToggleTashkeel: () -> Unit,
    onSubmitSelfAssessment: (SelfAssessmentStatus) -> Unit,
    onSwitchPracticeMode: (PracticeInputMode) -> Unit,
    onKeyboardInputChanged: (String) -> Unit,
    onCheckKeyboardAnswer: () -> Unit,
    onRetryKeyboardItem: () -> Unit,
    onContinueAfterKeyboardMatch: () -> Unit,
    onAddMistakeAndContinueFromKeyboard: () -> Unit,
    onPrevious: () -> Unit,
    onGoToNextStage: (unitId: String, stageId: String) -> Unit,
    celebrationAudioEnabled: Boolean = true,
    onToggleCelebrationAudio: () -> Unit = {},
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
    val isKeyboardMode = session.inputMode == PracticeInputMode.KEYBOARD
    val isRevealed = session.isCurrentRevealed
    val playingState = (audioState as? AudioPlaybackState.Playing)?.takeIf { it.itemId == item.id }
    val isPlayingNormal = playingState != null && !playingState.isSlowMode
    val isPlayingSlow = playingState != null && playingState.isSlowMode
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
    LaunchedEffect(session.currentIndex, session.inputMode) {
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
                IconButton(
                    onClick = onToggleCelebrationAudio,
                    modifier = Modifier.testTag("practice_sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (celebrationAudioEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(
                            if (celebrationAudioEnabled) {
                                R.string.cd_sound_on_icon
                            } else {
                                R.string.cd_sound_off_icon
                            }
                        ),
                        tint = if (celebrationAudioEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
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

            // Non-blocking Animated Spoken + Written Encouragement Banner
            AnimatedVisibility(
                visible = !session.lastFeedbackMessage.isNullOrBlank(),
                enter = fadeIn() + expandVertically()
            ) {
                val bannerContainer = when (session.lastFeedbackTone) {
                    FeedbackBannerTone.PRAISE -> MeadowSuccessContainer
                    FeedbackBannerTone.ENCOURAGE -> StarGoldSoft
                    FeedbackBannerTone.REVIEW -> SkyIndigoContainer
                }
                val bannerBorder = when (session.lastFeedbackTone) {
                    FeedbackBannerTone.PRAISE -> MeadowSuccess.copy(alpha = 0.45f)
                    FeedbackBannerTone.ENCOURAGE -> MarigoldSecondary.copy(alpha = 0.55f)
                    FeedbackBannerTone.REVIEW -> SkyIndigo.copy(alpha = 0.45f)
                }
                val bannerTextColor = when (session.lastFeedbackTone) {
                    FeedbackBannerTone.PRAISE -> Color(0xFF0A472A)
                    FeedbackBannerTone.ENCOURAGE -> Color(0xFF6B4200)
                    FeedbackBannerTone.REVIEW -> Color(0xFF1A347A)
                }
                val bannerIcon = when (session.lastFeedbackTone) {
                    FeedbackBannerTone.PRAISE -> Icons.Rounded.Star
                    FeedbackBannerTone.ENCOURAGE -> Icons.Rounded.AutoFixHigh
                    FeedbackBannerTone.REVIEW -> Icons.Rounded.BookmarkAdd
                }
                val bannerIconTint = when (session.lastFeedbackTone) {
                    FeedbackBannerTone.PRAISE -> StarGold
                    FeedbackBannerTone.ENCOURAGE -> MarigoldSecondary
                    FeedbackBannerTone.REVIEW -> SkyIndigo
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bannerContainer,
                    border = BorderStroke(1.2.dp, bannerBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("self_assessment_feedback_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = bannerIcon,
                            contentDescription = null,
                            tint = bannerIconTint,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = session.lastFeedbackMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = bannerTextColor
                        )
                    }
                }
            }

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
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Item Type / Difficulty / Recycled Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = ArabicLabels.practiceItemBadge(item.type),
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
                                    text = ArabicLabels.difficultyWithTitle(item.difficultyLabel),
                                    containerColor = StarGoldSoft,
                                    contentColor = Color(0xFF6B4200)
                                )
                            } else if (item.isRecycledReview) {
                                StatusPill(
                                    text = ArabicLabels.RECYCLED_REVIEW_BADGE,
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
                            if (!isKeyboardMode && !isRevealed) {
                                BundledIllustration(
                                    drawableRes = R.drawable.img_notebook_practice_1798645068381,
                                    contentDescription = stringResource(R.string.cd_notebook_illustration),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 7.5f)
                                        .clip(RoundedCornerShape(20.dp))
                                )
                            }

                            // Two Clear Arabic Audio Buttons: «استمع» (1.0x) and «نطق بطيء» (0.75x)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = onPlayNormalAudio,
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isPlayingNormal) CoralTertiary else MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 54.dp)
                                        .testTag("practice_play_normal_button")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingNormal) {
                                            Icons.Rounded.GraphicEq
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        },
                                        contentDescription = stringResource(R.string.cd_audio_icon),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPlayingNormal) {
                                            stringResource(R.string.practice_audio_playing_normal)
                                        } else {
                                            stringResource(R.string.practice_listen_normal)
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                FilledTonalButton(
                                    onClick = onPlaySlowAudio,
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = if (isPlayingSlow) CoralTertiary else SkyIndigoContainer,
                                        contentColor = if (isPlayingSlow) Color.White else SkyIndigo
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 54.dp)
                                        .testTag("practice_play_slow_button")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingSlow) {
                                            Icons.Rounded.GraphicEq
                                        } else {
                                            Icons.Rounded.SlowMotionVideo
                                        },
                                        contentDescription = stringResource(R.string.cd_slow_audio_icon),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPlayingSlow) {
                                            stringResource(R.string.practice_audio_playing_slow)
                                        } else {
                                            stringResource(R.string.practice_listen_slow)
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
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
                                            onClick = onRetryAudio,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, CoralTertiary),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("practice_audio_retry_button")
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

                        // Subtle Secondary Mode Switcher (Notebook Mode stays the primary default)
                        if (!isKeyboardMode) {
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
                                        .defaultMinSize(minHeight = 54.dp)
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

                                // Subtle secondary button to switch to optional Keyboard Dictation Mode
                                TextButton(
                                    onClick = { onSwitchPracticeMode(PracticeInputMode.KEYBOARD) },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("switch_to_keyboard_mode_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Keyboard,
                                        contentDescription = null,
                                        tint = SkyIndigo,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.practice_switch_to_keyboard),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SkyIndigo
                                    )
                                }
                            }

                            // After Reveal: Smart Highlighted Answer + Tashkeel Toggle + Rule Hint + 3-Option Self-Assessment
                            AnimatedVisibility(
                                visible = isRevealed,
                                enter = fadeIn() + expandVertically(
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                )
                            ) {
                                RevealedAnswerSection(
                                    item = item,
                                    showTashkeel = session.showTashkeel,
                                    previousAssessment = session.currentAssessmentStatus,
                                    encouragementMessage = session.encouragementMessage,
                                    onToggleTashkeel = onToggleTashkeel,
                                    onSubmitSelfAssessment = onSubmitSelfAssessment
                                )
                            }
                        } else {
                            // Optional Keyboard Dictation Mode
                            KeyboardDictationSection(
                                item = item,
                                typedText = session.keyboardInput,
                                emptyReminder = session.keyboardEmptyReminder,
                                evaluation = session.keyboardEvaluation,
                                hasUsedRetry = session.hasUsedRetryForCurrentItem,
                                showTashkeel = session.showTashkeel,
                                isLastItem = session.isLastItem,
                                onInputChanged = onKeyboardInputChanged,
                                onCheckAnswer = onCheckKeyboardAnswer,
                                onToggleTashkeel = onToggleTashkeel,
                                onRetry = onRetryKeyboardItem,
                                onContinueAfterMatch = onContinueAfterKeyboardMatch,
                                onAddMistakeAndContinue = onAddMistakeAndContinueFromKeyboard
                            )

                            // Clean subtle button to return to default Notebook Mode
                            TextButton(
                                onClick = { onSwitchPracticeMode(PracticeInputMode.NOTEBOOK) },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("switch_to_notebook_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.practice_switch_to_notebook),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Pinned Bottom Navigation Bar: Previous + Contextual Arabic Guidance
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = session.currentIndex > 0,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 18.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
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

                Text(
                    text = when {
                        isKeyboardMode && session.keyboardEvaluation != null ->
                            stringResource(R.string.practice_bottom_hint_keyboard_checked)
                        isKeyboardMode ->
                            stringResource(R.string.practice_bottom_hint_keyboard_input)
                        isRevealed ->
                            stringResource(R.string.practice_bottom_hint_after_reveal)
                        else ->
                            stringResource(R.string.practice_bottom_hint_before_reveal)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Non-blocking Fireworks, Flowers & Sparkle Stars Celebration Overlay
        CelebrationOverlay(
            event = session.celebrationEvent,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RevealedAnswerSection(
    item: PracticeItem,
    showTashkeel: Boolean,
    previousAssessment: SelfAssessmentStatus?,
    encouragementMessage: String,
    onToggleTashkeel: () -> Unit,
    onSubmitSelfAssessment: (SelfAssessmentStatus) -> Unit
) {
    val activeText = if (showTashkeel) item.displayText else item.plainText
    val highlightedAnswer = remember(activeText, item.highlightPart) {
        buildHighlightedArabicText(
            text = activeText,
            highlightPart = item.highlightPart,
            highlightColor = Color(0xFFC84B00),
            highlightBackground = Color(0xFFFFE0B2)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("revealed_answer_section"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Large Clear Arabic Answer Box with Highlighted Spelling Part + Tashkeel Toggle
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MeadowSuccessContainer.copy(alpha = 0.65f),
            border = BorderStroke(2.dp, MeadowSuccess.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = highlightedAnswer,
                    style = if (item.type == PracticeItemType.WORD) {
                        MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp, lineHeight = 56.sp)
                    } else {
                        MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, lineHeight = 40.sp)
                    },
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A3D24),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("revealed_answer_text")
                )

                // Toggle between vocalized (displayWord) and unvocalized (word)
                OutlinedButton(
                    onClick = onToggleTashkeel,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, MeadowSuccess.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White.copy(alpha = 0.85f),
                        contentColor = Color(0xFF0D5232)
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("tashkeel_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TextFormat,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showTashkeel) {
                            stringResource(R.string.practice_hide_tashkeel)
                        } else {
                            stringResource(R.string.practice_show_tashkeel)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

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

        // Arabic Rule Hint Tip Box directly below the revealed word
        item.ruleHint?.takeIf { it.isNotBlank() }?.let { hint ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StarGoldSoft,
                border = BorderStroke(1.2.dp, StarGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rule_hint_box")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFE0B2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = stringResource(R.string.cd_rule_hint_icon),
                            tint = Color(0xFFC84B00),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = ArabicLabels.RULE_HINT_TITLE,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7A4100)
                        )
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4A2B00)
                        )
                    }
                }
            }
        }

        // Category Badge & Spelling Skills Chips
        if (item.category.isNotBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                StatusPill(
                    text = ArabicLabels.categoryWithTitle(item.category),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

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

        // Non-Punitive 3-Option Self-Assessment (Notebook Workflow)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("self_assessment_section")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ArabicLabels.SELF_ASSESSMENT_PROMPT,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (previousAssessment != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPill(
                            text = ArabicLabels.selfAssessmentBadge(previousAssessment),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Option 1: «كتبتها صحيحة»
                Button(
                    onClick = { onSubmitSelfAssessment(SelfAssessmentStatus.MASTERED) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MeadowSuccess,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("assess_mastered_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.practice_assess_mastered),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Option 2: «أخطأت فيها» (warm encouraging amber, never punitive)
                OutlinedButton(
                    onClick = { onSubmitSelfAssessment(SelfAssessmentStatus.MISTAKE) },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, MarigoldSecondary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = StarGoldSoft,
                        contentColor = Color(0xFF7A4100)
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("assess_mistake_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        tint = MarigoldSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.practice_assess_mistake),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Option 3: «أحتاج مراجعتها لاحقاً»
                FilledTonalButton(
                    onClick = { onSubmitSelfAssessment(SelfAssessmentStatus.NEEDS_REVIEW) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = SkyIndigoContainer,
                        contentColor = SkyIndigo
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("assess_review_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.practice_assess_review),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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
    val earnedNewStar = result?.starAwarded == true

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
                        text = when {
                            session.isCustomReviewSession -> ArabicLabels.CUSTOM_REVIEW_COMPLETED_BADGE
                            earnedNewStar -> stringResource(R.string.completion_star_awarded)
                            else -> stringResource(R.string.completion_stage_replayed_badge)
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
                text = when {
                    session.isCustomReviewSession -> ArabicLabels.CUSTOM_REVIEW_COMPLETED_SUBTITLE
                    earnedNewStar -> stringResource(R.string.completion_stage_subtitle)
                    else -> stringResource(R.string.completion_stage_replay_subtitle)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (result != null && result.stageBonusCoins > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFF3C4),
                    border = BorderStroke(1.5.dp, Color(0xFFE69100).copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("completion_coins_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldCoinVectorIcon(modifier = Modifier.size(24.dp))
                        Text(
                            text = stringResource(
                                R.string.completion_coins_earned_format,
                                ArabicNumberFormatter.format(result.stageBonusCoins)
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF6B4200)
                        )
                    }
                }
            }

            if (result?.dailyGoalReachedNow == true) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StarGoldSoft,
                    border = BorderStroke(1.8.dp, StarGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("completion_daily_goal_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DailyGoalIllustration(
                            completed = true,
                            modifier = Modifier.size(52.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.completion_daily_goal_reached_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF6B4200)
                            )
                            if (result.dailyGoalBonusCoins > 0) {
                                Text(
                                    text = stringResource(
                                        R.string.completion_daily_goal_bonus_format,
                                        ArabicNumberFormatter.format(result.dailyGoalBonusCoins)
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8C5300)
                                )
                            }
                        }
                    }
                }
            }

            session.lastFeedbackMessage?.takeIf { it.isNotBlank() }?.let { feedback ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StarGoldSoft,
                    border = BorderStroke(1.dp, StarGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("completion_feedback_banner")
                ) {
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B4200),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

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
                                text = "${ArabicLabels.NEW_BADGE_PREFIX} ${result.unlockedAchievementTitle}",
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
                        .defaultMinSize(minHeight = 52.dp)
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
                        .defaultMinSize(minHeight = 52.dp)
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
                    .defaultMinSize(minHeight = 52.dp)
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

        // Festive non-blocking celebration overlay on stage completion & daily goal
        CelebrationOverlay(
            event = session.celebrationEvent,
            modifier = Modifier.fillMaxSize()
        )
    }
}
