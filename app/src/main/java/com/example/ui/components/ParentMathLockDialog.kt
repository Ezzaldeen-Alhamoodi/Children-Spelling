package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArabicNumberFormatter
import com.example.ui.theme.CoralTertiary
import kotlin.random.Random

data class MathLockChallenge(
    val left: Int,
    val right: Int
) {
    val answer: Int get() = left * right

    fun formattedQuestion(): String {
        return "${ArabicNumberFormatter.format(left)} × ${ArabicNumberFormatter.format(right)} = ؟"
    }

    companion object {
        fun generate(random: Random = Random.Default): MathLockChallenge {
            return MathLockChallenge(
                left = random.nextInt(3, 10),
                right = random.nextInt(3, 10)
            )
        }

        /**
         * يقبل الأرقام العربية الهندية (٠-٩) والأرقام العادية (0-9) لسهولة الكتابة على جميع لوحات المفاتيح.
         */
        fun parseArabicOrWesternInt(raw: String): Int? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return null
            val normalized = buildString(trimmed.length) {
                for (ch in trimmed) {
                    when (ch) {
                        in '0'..'9' -> append(ch)
                        in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                        in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                        else -> return null
                    }
                }
            }
            return normalized.toIntOrNull()
        }
    }
}

@Composable
fun ParentMathLockDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit,
    initialChallenge: MathLockChallenge = remember { MathLockChallenge.generate() }
) {
    var challenge by remember(initialChallenge) { mutableStateOf(initialChallenge) }
    var answerInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("parent_math_lock_dialog"),
        title = {
            Text(
                text = stringResource(R.string.parent_lock_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.parent_lock_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = challenge.formattedQuestion(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 12.dp)
                            .testTag("parent_lock_question_text")
                    )
                }

                OutlinedTextField(
                    value = answerInput,
                    onValueChange = {
                        answerInput = it
                        showError = false
                    },
                    label = { Text(stringResource(R.string.parent_lock_answer_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_lock_answer_input")
                )

                if (showError) {
                    Text(
                        text = stringResource(R.string.parent_lock_wrong_answer),
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralTertiary,
                        modifier = Modifier.testTag("parent_lock_error_text")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            challenge = MathLockChallenge.generate()
                            answerInput = ""
                            showError = false
                        },
                        modifier = Modifier.testTag("parent_lock_refresh_button")
                    ) {
                        Text(text = stringResource(R.string.parent_lock_new_question))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = MathLockChallenge.parseArabicOrWesternInt(answerInput)
                    if (parsed == challenge.answer) {
                        onUnlocked()
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier.testTag("parent_lock_confirm_button")
            ) {
                Text(text = stringResource(R.string.parent_lock_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("parent_lock_cancel_button")
            ) {
                Text(text = stringResource(R.string.parent_lock_cancel))
            }
        }
    )
}
