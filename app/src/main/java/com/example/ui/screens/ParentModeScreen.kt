package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.backup.BackupRestoreMode
import com.example.data.backup.BackupValidationResult
import com.example.data.model.ArabicNumberFormatter
import com.example.data.repository.CustomUnitUi
import com.example.data.repository.JourneyOverviewUi
import com.example.data.repository.SkillMasteryUi
import com.example.ui.components.JourneyProgressStrip
import com.example.ui.components.StatusPill
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.CoralTertiaryContainer
import com.example.ui.theme.MarigoldSecondary
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.SkyIndigoContainer
import com.example.ui.theme.StarGoldSoft
import java.nio.charset.StandardCharsets

@Composable
fun ParentModeScreen(
    overview: JourneyOverviewUi,
    onBack: () -> Unit,
    onPracticeWeakSkills: () -> Unit,
    onPracticeSingleSkill: (skillKey: String) -> Unit,
    onCreateCustomUnit: () -> Unit,
    onEditCustomUnit: (unitId: String) -> Unit,
    onPracticeCustomUnit: (unitId: String) -> Unit,
    onDeleteCustomUnit: (unitId: String) -> Unit,
    onRequestBackupJson: (onEncoded: (String) -> Unit) -> Unit,
    onValidateBackupJson: (String) -> BackupValidationResult,
    onConfirmRestore: (BackupValidationResult.Valid, BackupRestoreMode) -> Unit,
    onStatusMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var pendingRestoreValid by remember { mutableStateOf<BackupValidationResult.Valid?>(null) }
    var restoreErrorMessage by remember { mutableStateOf<String?>(null) }
    var pendingDeleteUnit by remember { mutableStateOf<CustomUnitUi?>(null) }

    // SAF Create Document launcher for exporting JSON backup (zero storage permissions needed)
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        pendingExportJson = null
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(json.toByteArray(StandardCharsets.UTF_8))
                    stream.flush()
                } ?: error("stream_unavailable")
            }.onSuccess {
                onStatusMessage("تم حفظ النسخة الاحتياطية بنجاح على جهازك!")
            }.onFailure {
                onStatusMessage("تعذر حفظ ملف النسخة الاحتياطية. يرجى المحاولة مرة أخرى.")
            }
        }
    }

    // SAF Open Document launcher for importing JSON backup (zero storage permissions needed)
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val rawJson = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(StandardCharsets.UTF_8).readText()
                }
            }.getOrNull()

            if (rawJson == null) {
                restoreErrorMessage = "تعذر قراءة الملف المختار. لم يتم تغيير أي بيانات."
            } else {
                when (val result = onValidateBackupJson(rawJson)) {
                    is BackupValidationResult.Valid -> pendingRestoreValid = result
                    is BackupValidationResult.Invalid -> restoreErrorMessage = result.arabicMessage
                }
            }
        }
    }

    // Restore Confirmation Dialog (Overwrite vs Merge)
    pendingRestoreValid?.let { valid ->
        val s = valid.summary
        AlertDialog(
            onDismissRequest = { pendingRestoreValid = null },
            modifier = Modifier.testTag("backup_restore_confirm_dialog"),
            title = {
                Text(
                    text = stringResource(R.string.backup_restore_confirm_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "تم التحقق من سلامة النسخة الاحتياطية بنجاح. تحتوي النسخة على:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "• النجوم: ${ArabicNumberFormatter.format(s.totalStars)}\n" +
                            "• المراحل المكتملة: ${ArabicNumberFormatter.format(s.completedStagesCount)}\n" +
                            "• قائمة المراجعة: ${ArabicNumberFormatter.format(s.reviewItemsCount)}\n" +
                            "• الوحدات المخصصة: ${ArabicNumberFormatter.format(s.customUnitsCount)} (${ArabicNumberFormatter.format(s.customWordsCount)} كلمة)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "اختر «دمج» لإضافة بيانات النسخة دون فقدان تقدمك الحالي، أو «استبدال» لاستبدال جميع البيانات الحالية بمحتوى النسخة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            pendingRestoreValid = null
                            onConfirmRestore(valid, BackupRestoreMode.MERGE)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("backup_restore_merge_button")
                    ) {
                        Text(text = stringResource(R.string.backup_restore_merge))
                    }
                    OutlinedButton(
                        onClick = {
                            pendingRestoreValid = null
                            onConfirmRestore(valid, BackupRestoreMode.OVERWRITE)
                        },
                        border = BorderStroke(1.dp, CoralTertiary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralTertiary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("backup_restore_overwrite_button")
                    ) {
                        Text(text = stringResource(R.string.backup_restore_overwrite))
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingRestoreValid = null },
                    modifier = Modifier.testTag("backup_restore_cancel_button")
                ) {
                    Text(text = stringResource(R.string.backup_restore_cancel))
                }
            }
        )
    }

    // Invalid Backup Error Dialog
    restoreErrorMessage?.let { errorMsg ->
        AlertDialog(
            onDismissRequest = { restoreErrorMessage = null },
            title = { Text(text = "ملف النسخة الاحتياطية غير صالح", fontWeight = FontWeight.Bold) },
            text = { Text(text = errorMsg, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(onClick = { restoreErrorMessage = null }) {
                    Text(text = "حسناً")
                }
            }
        )
    }

    // Delete Custom Unit Confirmation Dialog
    pendingDeleteUnit?.let { unitToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteUnit = null },
            title = { Text(text = stringResource(R.string.parent_delete_unit_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(text = "${stringResource(R.string.parent_delete_unit_confirm_message)}\n(${unitToDelete.title})") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteUnit = null
                        onDeleteCustomUnit(unitToDelete.unitId)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.parent_delete_unit),
                        color = CoralTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteUnit = null }) {
                    Text(text = stringResource(R.string.backup_restore_cancel))
                }
            }
        )
    }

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
                    onClick = onBack,
                    modifier = Modifier.testTag("parent_mode_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.practice_back_description),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.parent_mode_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.parent_mode_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("parent_mode_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // SECTION 1: Skill Mastery Report
                item {
                    SectionHeaderCard(
                        icon = Icons.Rounded.Insights,
                        title = stringResource(R.string.parent_skills_title),
                        subtitle = stringResource(R.string.parent_skills_subtitle),
                        accent = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    Button(
                        onClick = onPracticeWeakSkills,
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("practice_weak_skills_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.parent_practice_weak_skills),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                items(overview.skillMasteries, key = { it.skillKey }) { skill ->
                    SkillMasteryCard(
                        skill = skill,
                        onPracticeSkill = { onPracticeSingleSkill(skill.skillKey) }
                    )
                }

                // SECTION 2: Custom Weekly School Units
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    SectionHeaderCard(
                        icon = Icons.Rounded.School,
                        title = stringResource(R.string.parent_custom_units_title),
                        subtitle = stringResource(R.string.parent_custom_units_subtitle),
                        accent = SkyIndigo
                    )
                }

                item {
                    Button(
                        onClick = onCreateCustomUnit,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SkyIndigo,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("create_custom_unit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.parent_create_custom_unit),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (overview.customUnits.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.parent_custom_units_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(overview.customUnits, key = { it.unitId }) { customUnit ->
                        ParentCustomUnitCard(
                            customUnit = customUnit,
                            onPractice = { onPracticeCustomUnit(customUnit.unitId) },
                            onEdit = { onEditCustomUnit(customUnit.unitId) },
                            onDelete = { pendingDeleteUnit = customUnit }
                        )
                    }
                }

                // SECTION 3: Offline SAF Backup & Restore
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    SectionHeaderCard(
                        icon = Icons.Rounded.Backup,
                        title = stringResource(R.string.parent_backup_title),
                        subtitle = stringResource(R.string.parent_backup_subtitle),
                        accent = MarigoldSecondary
                    )
                }

                item {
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
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    onRequestBackupJson { json ->
                                        pendingExportJson = json
                                        createDocumentLauncher.launch("نسخة_رحلة_الإملاء.json")
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("export_backup_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Backup,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.parent_export_backup),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    openDocumentLauncher.launch(
                                        arrayOf("application/json", "text/plain", "*/*")
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("import_backup_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restore,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.parent_import_backup),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SectionHeaderCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(26.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SkillMasteryCard(
    skill: SkillMasteryUi,
    onPracticeSkill: () -> Unit
) {
    val accent = when {
        skill.practicedCount == 0 -> MaterialTheme.colorScheme.primary
        skill.isWeak -> MarigoldSecondary
        else -> MeadowSuccess
    }
    val pillBg = when {
        skill.practicedCount == 0 -> MaterialTheme.colorScheme.surfaceVariant
        skill.isWeak -> StarGoldSoft
        else -> MeadowSuccessContainer
    }
    val pillFg = when {
        skill.practicedCount == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
        skill.isWeak -> Color(0xFF7A4100)
        else -> Color(0xFF0A472A)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("skill_mastery_card_${skill.skillKey}")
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
                Text(
                    text = skill.arabicTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusPill(
                    text = ArabicNumberFormatter.formatPercent(skill.masteryFraction),
                    containerColor = pillBg,
                    contentColor = pillFg
                )
            }

            JourneyProgressStrip(
                label = stringResource(
                    R.string.parent_skill_counts_format,
                    ArabicNumberFormatter.format(skill.masteredCount),
                    ArabicNumberFormatter.format(skill.practicedCount),
                    ArabicNumberFormatter.format(skill.totalItemsCount)
                ),
                progress = skill.masteryFraction,
                accentColor = accent
            )

            Text(
                text = skill.supportiveMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (skill.practiceItemIds.isNotEmpty()) {
                FilledTonalButton(
                    onClick = onPracticeSkill,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("practice_skill_button_${skill.skillKey}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.parent_practice_single_skill),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentCustomUnitCard(
    customUnit: CustomUnitUi,
    onPractice: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, SkyIndigo.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("parent_custom_unit_card_${customUnit.unitId}")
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    StatusPill(
                        text = stringResource(R.string.custom_unit_badge),
                        containerColor = SkyIndigoContainer,
                        contentColor = SkyIndigo
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = customUnit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_custom_unit_${customUnit.unitId}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.parent_edit_unit),
                            tint = SkyIndigo
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_custom_unit_${customUnit.unitId}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.parent_delete_unit),
                            tint = CoralTertiary
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = stringResource(
                        R.string.custom_unit_words_count_format,
                        ArabicNumberFormatter.format(customUnit.words.size)
                    ),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (customUnit.recordedAudioCount > 0) {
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
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = MeadowSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${ArabicNumberFormatter.format(customUnit.recordedAudioCount)} تسجيل صوتي",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0A472A)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onPractice,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("practice_custom_unit_${customUnit.unitId}")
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
