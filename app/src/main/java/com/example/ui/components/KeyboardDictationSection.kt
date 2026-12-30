package com.example.ui.components

import android.text.InputType
import android.view.inputmethod.EditorInfo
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.dictation.SentenceComparisonResult
import com.example.data.dictation.SentenceTokenStatus
import com.example.data.dictation.WordComparisonResult
import com.example.data.model.PracticeItem
import com.example.data.model.PracticeItemType
import com.example.ui.ArabicLabels
import com.example.ui.theme.MarigoldSecondary
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft

@Composable
fun KeyboardDictationSection(
    item: PracticeItem,
    typedText: String,
    emptyReminder: String?,
    evaluation: com.example.viewmodel.KeyboardCheckResult?,
    hasUsedRetry: Boolean,
    showTashkeel: Boolean,
    isLastItem: Boolean,
    onInputChanged: (String) -> Unit,
    onCheckAnswer: () -> Unit,
    onToggleTashkeel: () -> Unit,
    onRetry: () -> Unit,
    onContinueAfterMatch: () -> Unit,
    onAddMistakeAndContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("keyboard_dictation_section"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (evaluation) {
            null -> {
                KeyboardInputPanel(
                    item = item,
                    typedText = typedText,
                    emptyReminder = emptyReminder,
                    onInputChanged = onInputChanged,
                    onCheckAnswer = onCheckAnswer
                )
            }

            is com.example.viewmodel.KeyboardCheckResult.MatchedWord,
            is com.example.viewmodel.KeyboardCheckResult.MatchedSentence -> {
                KeyboardMatchedResultPanel(
                    item = item,
                    showTashkeel = showTashkeel,
                    isLastItem = isLastItem,
                    onToggleTashkeel = onToggleTashkeel,
                    onContinue = onContinueAfterMatch
                )
            }

            is com.example.viewmodel.KeyboardCheckResult.MismatchedWord -> {
                KeyboardMismatchedWordPanel(
                    item = item,
                    typedText = evaluation.typedText,
                    comparison = evaluation.comparison,
                    showTashkeel = showTashkeel,
                    hasUsedRetry = hasUsedRetry,
                    onToggleTashkeel = onToggleTashkeel,
                    onRetry = onRetry,
                    onAddMistakeAndContinue = onAddMistakeAndContinue
                )
            }

            is com.example.viewmodel.KeyboardCheckResult.MismatchedSentence -> {
                KeyboardMismatchedSentencePanel(
                    item = item,
                    comparison = evaluation.comparison,
                    showTashkeel = showTashkeel,
                    hasUsedRetry = hasUsedRetry,
                    onToggleTashkeel = onToggleTashkeel,
                    onRetry = onRetry,
                    onAddMistakeAndContinue = onAddMistakeAndContinue
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun KeyboardInputPanel(
    item: PracticeItem,
    typedText: String,
    emptyReminder: String?,
    onInputChanged: (String) -> Unit,
    onCheckAnswer: () -> Unit
) {
    val isWord = item.type == PracticeItemType.WORD

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SkyIndigoContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EditNote,
                contentDescription = null,
                tint = SkyIndigo,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = if (isWord) {
                    stringResource(R.string.practice_keyboard_word_hint)
                } else {
                    stringResource(R.string.practice_keyboard_sentence_hint)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SkyIndigo
            )
        }
    }

    // Strongly suppress auto-correction and keyboard predictions without breaking Arabic input or RTL
    InterceptPlatformTextInput(
        interceptor = { request, nextHandler ->
            val wrappedRequest = PlatformTextInputMethodRequest { outAttributes ->
                val connection = request.createInputConnection(outAttributes)
                outAttributes.inputType = (
                    outAttributes.inputType and InputType.TYPE_TEXT_FLAG_AUTO_CORRECT.inv()
                    ) or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                outAttributes.imeOptions =
                    outAttributes.imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                connection
            }
            nextHandler.startInputMethod(wrappedRequest)
        }
    ) {
        OutlinedTextField(
            value = typedText,
            onValueChange = onInputChanged,
            singleLine = isWord,
            minLines = if (isWord) 1 else 3,
            maxLines = if (isWord) 1 else 5,
            textStyle = (if (isWord) {
                MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, lineHeight = 40.sp)
            } else {
                MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 34.sp)
            }).copy(
                textAlign = if (isWord) TextAlign.Center else TextAlign.Start,
                textDirection = TextDirection.Rtl,
                fontWeight = FontWeight.Bold
            ),
            placeholder = {
                Text(
                    text = if (isWord) {
                        stringResource(R.string.practice_keyboard_word_placeholder)
                    } else {
                        stringResource(R.string.practice_keyboard_sentence_placeholder)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        textAlign = if (isWord) TextAlign.Center else TextAlign.Start,
                        textDirection = TextDirection.Rtl
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Text,
                imeAction = if (isWord) ImeAction.Done else ImeAction.Default
            ),
            keyboardActions = KeyboardActions(
                onDone = { onCheckAnswer() }
            ),
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("keyboard_dictation_input")
        )
    }

    if (!emptyReminder.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StarGoldSoft,
            border = BorderStroke(1.dp, StarGold.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("keyboard_empty_reminder")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = Color(0xFF8A4B00),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = emptyReminder,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6B3900)
                )
            }
        }
    }

    Button(
        onClick = onCheckAnswer,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        ),
        contentPadding = PaddingValues(vertical = 15.dp, horizontal = 24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .testTag("keyboard_check_button")
    ) {
        Icon(
            imageVector = Icons.Rounded.TaskAlt,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.practice_keyboard_check_button),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun KeyboardMatchedResultPanel(
    item: PracticeItem,
    showTashkeel: Boolean,
    isLastItem: Boolean,
    onToggleTashkeel: () -> Unit,
    onContinue: () -> Unit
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

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MeadowSuccessContainer.copy(alpha = 0.78f),
        border = BorderStroke(2.dp, MeadowSuccess.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("keyboard_match_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MeadowSuccess,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = stringResource(R.string.practice_keyboard_match_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A472A)
                )
            }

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

            TashkeelToggleChip(
                showTashkeel = showTashkeel,
                onToggleTashkeel = onToggleTashkeel
            )
        }
    }

    RuleHintCard(ruleHint = item.ruleHint)

    Button(
        onClick = onContinue,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MeadowSuccess,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(vertical = 15.dp, horizontal = 24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .testTag("keyboard_next_button")
    ) {
        Text(
            text = if (isLastItem) {
                stringResource(R.string.practice_keyboard_finish_stage_button)
            } else {
                stringResource(R.string.practice_keyboard_next_button)
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun KeyboardMismatchedWordPanel(
    item: PracticeItem,
    typedText: String,
    comparison: WordComparisonResult,
    showTashkeel: Boolean,
    hasUsedRetry: Boolean,
    onToggleTashkeel: () -> Unit,
    onRetry: () -> Unit,
    onAddMistakeAndContinue: () -> Unit
) {
    val activeCorrect = if (showTashkeel) item.displayText else item.plainText
    val highlightedTyped = remember(typedText, comparison.typedDiffBaseRange) {
        buildDiffHighlightedArabicText(
            text = typedText,
            diffBaseRange = comparison.typedDiffBaseRange,
            highlightColor = Color(0xFFB34700),
            highlightBackground = Color(0xFFFFD8B0)
        )
    }
    val highlightedCorrect = remember(activeCorrect, comparison.expectedDiffBaseRange, item.highlightPart) {
        if (comparison.expectedDiffBaseRange != null) {
            buildDiffHighlightedArabicText(
                text = activeCorrect,
                diffBaseRange = comparison.expectedDiffBaseRange,
                highlightColor = Color(0xFFC84B00),
                highlightBackground = Color(0xFFFFE0B2)
            )
        } else {
            buildHighlightedArabicText(
                text = activeCorrect,
                highlightPart = item.highlightPart,
                highlightColor = Color(0xFFC84B00),
                highlightBackground = Color(0xFFFFE0B2)
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = StarGoldSoft,
        border = BorderStroke(1.5.dp, MarigoldSecondary.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("keyboard_mismatch_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.practice_keyboard_mismatch_word_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7A4100),
                textAlign = TextAlign.Center
            )

            // Child's typed word comparison
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MarigoldSecondary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.practice_keyboard_typed_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF8A4B00)
                    )
                    Text(
                        text = highlightedTyped,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 46.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("keyboard_typed_comparison")
                    )
                }
            }

            // Correct word with diff highlight & tashkeel toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MeadowSuccessContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.2.dp, MeadowSuccess.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.practice_keyboard_correct_label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A472A)
                    )
                    Text(
                        text = highlightedCorrect,
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp, lineHeight = 52.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A3D24),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("revealed_answer_text")
                    )
                    TashkeelToggleChip(
                        showTashkeel = showTashkeel,
                        onToggleTashkeel = onToggleTashkeel
                    )
                }
            }
        }
    }

    RuleHintCard(ruleHint = item.ruleHint)

    KeyboardMismatchActionButtons(
        hasUsedRetry = hasUsedRetry,
        onRetry = onRetry,
        onAddMistakeAndContinue = onAddMistakeAndContinue
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeyboardMismatchedSentencePanel(
    item: PracticeItem,
    comparison: SentenceComparisonResult,
    showTashkeel: Boolean,
    hasUsedRetry: Boolean,
    onToggleTashkeel: () -> Unit,
    onRetry: () -> Unit,
    onAddMistakeAndContinue: () -> Unit
) {
    val activeCorrect = if (showTashkeel) item.displayText else item.plainText

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = StarGoldSoft,
        border = BorderStroke(1.5.dp, MarigoldSecondary.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("keyboard_mismatch_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.practice_keyboard_mismatch_sentence_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7A4100),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.practice_keyboard_word_by_word_label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6B3900)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("keyboard_sentence_diff_tokens")
            ) {
                comparison.tokens.forEach { token ->
                    when (token.status) {
                        SentenceTokenStatus.CORRECT -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MeadowSuccessContainer,
                                border = BorderStroke(1.dp, MeadowSuccess.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MeadowSuccess,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (showTashkeel) {
                                            token.expectedWord.orEmpty()
                                        } else {
                                            token.expectedPlainWord.orEmpty()
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0A472A)
                                    )
                                }
                            }
                        }

                        SentenceTokenStatus.MISMATCHED -> {
                            val expectedDisplay = if (showTashkeel) {
                                token.expectedWord.orEmpty()
                            } else {
                                token.expectedPlainWord.orEmpty()
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFE0B2),
                                border = BorderStroke(1.2.dp, Color(0xFFD96B00))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = token.typedWord.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF9A3400)
                                    )
                                    Text(
                                        text = expectedDisplay,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0A472A)
                                    )
                                }
                            }
                        }

                        SentenceTokenStatus.MISSING -> {
                            val expectedDisplay = if (showTashkeel) {
                                token.expectedWord.orEmpty()
                            } else {
                                token.expectedPlainWord.orEmpty()
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFE0B2),
                                border = BorderStroke(1.2.dp, Color(0xFFD96B00))
                            ) {
                                Text(
                                    text = "${stringResource(R.string.practice_keyboard_missing_word_prefix)} $expectedDisplay",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7A3800),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        SentenceTokenStatus.EXTRA -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFE0B2),
                                border = BorderStroke(1.dp, Color(0xFFD96B00))
                            ) {
                                Text(
                                    text = "${stringResource(R.string.practice_keyboard_extra_word_prefix)} ${token.typedWord.orEmpty()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF7A3800),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Full correct sentence card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MeadowSuccessContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.2.dp, MeadowSuccess.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.practice_keyboard_correct_label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A472A)
                    )
                    Text(
                        text = activeCorrect,
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp, lineHeight = 38.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A3D24),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("revealed_answer_text")
                    )
                    TashkeelToggleChip(
                        showTashkeel = showTashkeel,
                        onToggleTashkeel = onToggleTashkeel
                    )
                }
            }
        }
    }

    RuleHintCard(ruleHint = item.ruleHint)

    KeyboardMismatchActionButtons(
        hasUsedRetry = hasUsedRetry,
        onRetry = onRetry,
        onAddMistakeAndContinue = onAddMistakeAndContinue
    )
}

@Composable
private fun KeyboardMismatchActionButtons(
    hasUsedRetry: Boolean,
    onRetry: () -> Unit,
    onAddMistakeAndContinue: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!hasUsedRetry) {
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("keyboard_retry_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.practice_keyboard_retry_button),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        FilledTonalButton(
            onClick = onAddMistakeAndContinue,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = SkyIndigoContainer,
                contentColor = SkyIndigo
            ),
            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("keyboard_review_continue_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.BookmarkAdd,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.practice_keyboard_review_continue_button),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TashkeelToggleChip(
    showTashkeel: Boolean,
    onToggleTashkeel: () -> Unit
) {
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
}

@Composable
private fun RuleHintCard(ruleHint: String?) {
    ruleHint?.takeIf { it.isNotBlank() }?.let { hint ->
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
}
