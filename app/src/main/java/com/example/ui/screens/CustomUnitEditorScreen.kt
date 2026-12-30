package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.VoiceRecordingState
import com.example.data.model.ArabicNumberFormatter
import com.example.data.repository.CustomUnitUi
import com.example.data.repository.CustomWordDraft
import com.example.ui.components.StatusPill
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.CoralTertiaryContainer
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer

@Composable
fun CustomUnitEditorScreen(
    existingUnit: CustomUnitUi?,
    recordingState: VoiceRecordingState,
    onBack: () -> Unit,
    onStartRecording: (wordId: String) -> Boolean,
    onStopRecording: () -> String?,
    onCancelRecording: () -> Unit,
    onDeleteAudioFile: (String?) -> Unit,
    onPreviewAudio: (wordId: String, audioPath: String?, spokenText: String) -> Unit,
    onSaveUnit: (existingUnitId: String?, title: String, drafts: List<CustomWordDraft>) -> Unit,
    onStatusMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onCancelRecording()
        onBack()
    }

    DisposableEffect(Unit) {
        onDispose { onCancelRecording() }
    }

    val context = LocalContext.current
    var unitTitle by remember(existingUnit?.unitId) {
        mutableStateOf(existingUnit?.title.orEmpty())
    }
    val drafts = remember(existingUnit?.unitId) {
        mutableStateListOf<CustomWordDraft>().apply {
            if (existingUnit != null && existingUnit.words.isNotEmpty()) {
                existingUnit.words.forEach { w ->
                    add(
                        CustomWordDraft(
                            wordId = w.wordId,
                            word = w.word,
                            displayWord = if (w.displayWord == w.word) "" else w.displayWord,
                            ruleHint = w.ruleHint.orEmpty(),
                            highlightPart = w.highlightPart.orEmpty(),
                            customAudioPath = w.customAudioPath
                        )
                    )
                }
            } else {
                add(CustomWordDraft())
            }
        }
    }

    var validationError by remember { mutableStateOf<String?>(null) }
    var pendingRecordIndex by remember { mutableStateOf<Int?>(null) }
    var showMicRationale by remember { mutableStateOf(false) }

    val micDeniedMessage = stringResource(R.string.mic_permission_denied_message)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val idx = pendingRecordIndex
        pendingRecordIndex = null
        if (granted && idx != null && idx in drafts.indices) {
            onStartRecording(drafts[idx].wordId)
        } else {
            onStatusMessage(micDeniedMessage)
        }
    }

    fun requestOrStartRecording(index: Int) {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            onStartRecording(drafts[index].wordId)
        } else {
            pendingRecordIndex = index
            showMicRationale = true
        }
    }

    if (showMicRationale) {
        AlertDialog(
            onDismissRequest = {
                showMicRationale = false
                pendingRecordIndex = null
            },
            title = {
                Text(
                    text = stringResource(R.string.mic_permission_rationale_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.mic_permission_rationale_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMicRationale = false
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                ) {
                    Text(text = stringResource(R.string.mic_permission_allow))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showMicRationale = false
                        pendingRecordIndex = null
                    }
                ) {
                    Text(text = stringResource(R.string.backup_restore_cancel))
                }
            }
        )
    }

    val activeRecordingWordId = (recordingState as? VoiceRecordingState.Recording)?.wordId

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Pinned Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        onCancelRecording()
                        onBack()
                    },
                    modifier = Modifier.testTag("custom_editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.practice_back_description),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = if (existingUnit == null) {
                        stringResource(R.string.custom_editor_title_new)
                    } else {
                        stringResource(R.string.custom_editor_title_edit)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Unit Title Input
                item {
                    OutlinedTextField(
                        value = unitTitle,
                        onValueChange = {
                            unitTitle = it
                            validationError = null
                        },
                        label = { Text(stringResource(R.string.custom_editor_unit_title_label)) },
                        placeholder = { Text(stringResource(R.string.custom_editor_unit_title_hint)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_unit_title_input")
                    )
                }

                if (recordingState is VoiceRecordingState.Error) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CoralTertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = recordingState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5D1606),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                validationError?.let { err ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CoralTertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5D1606),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                itemsIndexed(drafts, key = { _, item -> item.wordId }) { index, draft ->
                    val isRecordingThis = activeRecordingWordId == draft.wordId
                    CustomWordEditorCard(
                        index = index,
                        draft = draft,
                        canRemove = drafts.size > 1,
                        isRecordingThis = isRecordingThis,
                        anyRecordingActive = activeRecordingWordId != null,
                        onChange = { updated ->
                            drafts[index] = updated
                            validationError = null
                        },
                        onRemove = {
                            if (isRecordingThis) onCancelRecording()
                            onDeleteAudioFile(draft.customAudioPath)
                            drafts.removeAt(index)
                        },
                        onStartRecording = { requestOrStartRecording(index) },
                        onStopRecording = {
                            val savedPath = onStopRecording()
                            if (savedPath != null) {
                                onDeleteAudioFile(draft.customAudioPath)
                                drafts[index] = draft.copy(customAudioPath = savedPath)
                            }
                        },
                        onDeleteRecording = {
                            onDeleteAudioFile(draft.customAudioPath)
                            drafts[index] = draft.copy(customAudioPath = null)
                        },
                        onPreviewAudio = {
                            val spoken = draft.displayWord.trim().ifBlank { draft.word.trim() }
                            if (spoken.isNotBlank()) {
                                onPreviewAudio(draft.wordId, draft.customAudioPath, spoken)
                            }
                        }
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { drafts.add(CustomWordDraft()) },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("add_custom_word_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.custom_editor_add_word),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }

            // Pinned Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        if (activeRecordingWordId != null) {
                            onCancelRecording()
                        }
                        val cleanTitle = unitTitle.trim()
                        val validWords = drafts.filter { it.word.trim().isNotEmpty() }
                        when {
                            cleanTitle.isEmpty() ->
                                validationError = "يرجى إدخال عنوان للوحدة المخصصة."
                            validWords.isEmpty() ->
                                validationError = "يرجى إدخال كلمة واحدة على الأقل (الحقل بدون تشكيل مطلوب)."
                            else -> onSaveUnit(existingUnit?.unitId, cleanTitle, validWords)
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("save_custom_unit_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.custom_editor_save_unit),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomWordEditorCard(
    index: Int,
    draft: CustomWordDraft,
    canRemove: Boolean,
    isRecordingThis: Boolean,
    anyRecordingActive: Boolean,
    onChange: (CustomWordDraft) -> Unit,
    onRemove: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onDeleteRecording: () -> Unit,
    onPreviewAudio: () -> Unit
) {
    val hasRecording = !draft.customAudioPath.isNullOrBlank()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "الكلمة ${ArabicNumberFormatter.format(index + 1)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (hasRecording) {
                        StatusPill(
                            text = stringResource(R.string.custom_editor_recorded_badge),
                            containerColor = MeadowSuccessContainer,
                            contentColor = Color(0xFF0A472A)
                        )
                    }
                }
                if (canRemove) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.parent_delete_unit),
                            tint = CoralTertiary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = draft.word,
                onValueChange = { onChange(draft.copy(word = it)) },
                label = { Text(stringResource(R.string.custom_editor_word_plain_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_word_plain_$index")
            )

            OutlinedTextField(
                value = draft.displayWord,
                onValueChange = { onChange(draft.copy(displayWord = it)) },
                label = { Text(stringResource(R.string.custom_editor_word_vocalized_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_word_vocalized_$index")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.highlightPart,
                    onValueChange = { onChange(draft.copy(highlightPart = it)) },
                    label = { Text(stringResource(R.string.custom_editor_highlight_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_word_highlight_$index")
                )
            }

            OutlinedTextField(
                value = draft.ruleHint,
                onValueChange = { onChange(draft.copy(ruleHint = it)) },
                label = { Text(stringResource(R.string.custom_editor_hint_label)) },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_word_hint_$index")
            )

            // Voice Recording Controls (Optional; falls back automatically to Arabic TTS)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isRecordingThis) {
                    Button(
                        onClick = onStopRecording,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralTertiary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("stop_record_word_$index")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.custom_editor_stop_recording))
                    }
                } else {
                    FilledTonalButton(
                        onClick = onStartRecording,
                        enabled = !anyRecordingActive,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = SkyIndigoContainer,
                            contentColor = SkyIndigo
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("record_word_$index")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.custom_editor_record_voice))
                    }
                }

                if (draft.word.isNotBlank() && !isRecordingThis) {
                    IconButton(
                        onClick = onPreviewAudio,
                        modifier = Modifier.testTag("preview_word_audio_$index")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.custom_editor_play_recording),
                            tint = MeadowSuccess
                        )
                    }
                }

                if (hasRecording && !isRecordingThis) {
                    IconButton(
                        onClick = onDeleteRecording,
                        modifier = Modifier.testTag("delete_word_recording_$index")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.custom_editor_delete_recording),
                            tint = CoralTertiary
                        )
                    }
                }
            }

            if (!hasRecording) {
                Text(
                    text = stringResource(R.string.custom_editor_tts_fallback_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
