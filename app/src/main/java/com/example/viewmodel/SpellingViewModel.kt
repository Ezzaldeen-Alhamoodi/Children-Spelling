package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.CustomVoiceRecorder
import com.example.audio.DictationAudioController
import com.example.audio.FeedbackPhraseManager
import com.example.audio.VoiceRecordingState
import com.example.data.backup.BackupRestoreMode
import com.example.data.backup.BackupValidationResult
import com.example.data.backup.ProgressBackupSerializer
import com.example.data.backup.SpellingBackupPayload
import com.example.data.dictation.ArabicDictationComparator
import com.example.data.dictation.SentenceComparisonResult
import com.example.data.dictation.WordComparisonResult
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.PracticeInputMode
import com.example.data.model.PracticeItem
import com.example.data.model.PracticeItemType
import com.example.data.model.SelfAssessmentStatus
import com.example.data.model.ShopEquipResult
import com.example.data.model.ShopPurchaseResult
import com.example.data.model.StageType
import com.example.data.repository.CustomWordDraft
import com.example.data.repository.JourneyOverviewUi
import com.example.data.repository.SpellingRepository
import com.example.data.repository.StageCompletionResult
import com.example.ui.ArabicLabels
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class KeyboardCheckResult {
    data class MatchedWord(
        val typedText: String,
        val comparison: WordComparisonResult
    ) : KeyboardCheckResult()

    data class MismatchedWord(
        val typedText: String,
        val comparison: WordComparisonResult
    ) : KeyboardCheckResult()

    data class MatchedSentence(
        val typedText: String,
        val comparison: SentenceComparisonResult
    ) : KeyboardCheckResult()

    data class MismatchedSentence(
        val typedText: String,
        val comparison: SentenceComparisonResult
    ) : KeyboardCheckResult()

    val isMatch: Boolean
        get() = this is MatchedWord || this is MatchedSentence
}

enum class FeedbackBannerTone {
    PRAISE,
    ENCOURAGE,
    REVIEW
}

enum class CelebrationIntensity {
    CORRECT_ANSWER,
    STAGE_COMPLETE,
    DAILY_GOAL_REACHED
}

data class CelebrationEvent(
    val id: Long,
    val intensity: CelebrationIntensity
)

data class PracticeSessionState(
    val title: String,
    val subtitle: String,
    val unitId: String,
    val stageId: String,
    val stageType: StageType,
    val isCustomReviewSession: Boolean,
    val items: List<PracticeItem>,
    val currentIndex: Int = 0,
    val inputMode: PracticeInputMode = PracticeInputMode.NOTEBOOK,
    val revealedItemIds: Set<String> = emptySet(),
    val slowAudioMode: Boolean = false,
    val showTashkeel: Boolean = true,
    val assessedStatuses: Map<String, SelfAssessmentStatus> = emptyMap(),
    val keyboardInput: String = "",
    val keyboardEmptyReminder: String? = null,
    val keyboardEvaluation: KeyboardCheckResult? = null,
    val retryUsedItemIds: Set<String> = emptySet(),
    val encouragementMessage: String = "",
    val lastFeedbackMessage: String? = null,
    val lastFeedbackTone: FeedbackBannerTone = FeedbackBannerTone.PRAISE,
    val celebrationEvent: CelebrationEvent? = null,
    val completionResult: StageCompletionResult? = null,
    val customReviewCompleted: Boolean = false
) {
    val currentItem: PracticeItem?
        get() = items.getOrNull(currentIndex)

    val isCurrentRevealed: Boolean
        get() = currentItem?.id?.let { it in revealedItemIds } ?: false

    val currentAssessmentStatus: SelfAssessmentStatus?
        get() = currentItem?.id?.let { assessedStatuses[it] }

    val hasUsedRetryForCurrentItem: Boolean
        get() = currentItem?.id?.let { it in retryUsedItemIds } ?: false

    val isLastItem: Boolean
        get() = items.isNotEmpty() && currentIndex == items.lastIndex

    val isCompleted: Boolean
        get() = completionResult != null || customReviewCompleted

    val progressFraction: Float
        get() = if (items.isEmpty()) 0f else (currentIndex + 1).toFloat() / items.size.toFloat()
}

class SpellingViewModel(
    private val repository: SpellingRepository,
    private val audioController: DictationAudioController,
    private val voiceRecorder: CustomVoiceRecorder? = null,
    private val feedbackPhraseManager: FeedbackPhraseManager = FeedbackPhraseManager()
) : ViewModel() {

    private var celebrationEventSeq: Long = 0L

    val journeyState: StateFlow<JourneyOverviewUi> = repository.observeJourneyOverview()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = repository.buildInitialOverview()
        )

    private val _practiceSession = MutableStateFlow<PracticeSessionState?>(null)
    val practiceSession: StateFlow<PracticeSessionState?> = _practiceSession.asStateFlow()

    val audioState: StateFlow<AudioPlaybackState> = audioController.playbackState

    private val fallbackRecordingState = MutableStateFlow<VoiceRecordingState>(VoiceRecordingState.Idle)
    val recordingState: StateFlow<VoiceRecordingState> = voiceRecorder?.state ?: fallbackRecordingState.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val encouragingMessages = listOf(
        "أحسنت المحاولة! قارن ما كتبته في دفترك بالإجابة الصحيحة.",
        "رائع جداً! تأمل الجزء المظلّل وقارنه بما كتبته في دفترك.",
        "عمل جميل! راجع الحروف والهمزات بهدوء لتثبت في ذهنك.",
        "ممتاز يا بطل! كل محاولة تجعلك أمهر في الإملاء العربي.",
        "هيا نراجعها معاً، أنت تتقدم خطوة جديدة كل يوم!"
    )

    fun startStagePractice(unitId: String, stageId: String) {
        audioController.stop()
        viewModelScope.launch {
            runCatching {
                val curriculum = repository.getCurriculum()
                val unit = curriculum.allUnits.find { it.id == unitId } ?: return@launch
                val stage = unit.stages.find { it.id == stageId } ?: return@launch
                val items = repository.getPracticeItemsForStage(unitId, stageId)
                if (items.isEmpty()) return@launch

                _practiceSession.value = PracticeSessionState(
                    title = stage.title,
                    subtitle = unit.title,
                    unitId = unit.id,
                    stageId = stage.id,
                    stageType = stage.stageType,
                    isCustomReviewSession = false,
                    items = items
                )
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_LOAD_ERROR
            }
        }
    }

    fun startCustomUnitPractice(unitId: String) {
        audioController.stop()
        viewModelScope.launch {
            runCatching {
                val pair = repository.getPracticeItemsForCustomUnit(unitId) ?: return@launch
                val (unit, items) = pair
                if (items.isEmpty()) {
                    _statusBannerMessage.value = "هذه الوحدة المخصصة لا تحتوي على كلمات بعد."
                    return@launch
                }
                _practiceSession.value = PracticeSessionState(
                    title = unit.title,
                    subtitle = "وحدة مخصصة",
                    unitId = unit.unitId,
                    stageId = "${unit.unitId}_CUSTOM",
                    stageType = StageType.WORDS,
                    isCustomReviewSession = true,
                    items = items
                )
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_LOAD_ERROR
            }
        }
    }

    fun startSkillPractice(skillKey: String) {
        audioController.stop()
        viewModelScope.launch {
            runCatching {
                val pair = repository.getPracticeItemsForSkill(skillKey) ?: return@launch
                val (skillTitle, items) = pair
                if (items.isEmpty()) return@launch

                _practiceSession.value = PracticeSessionState(
                    title = "تدريب مهارة $skillTitle",
                    subtitle = "تدريب موجّه لتقوية المهارة الإملائية",
                    unitId = "SKILL",
                    stageId = "SKILL_$skillKey",
                    stageType = StageType.REVIEW,
                    isCustomReviewSession = true,
                    items = items
                )
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_LOAD_ERROR
            }
        }
    }

    fun startWeakSkillsPractice() {
        audioController.stop()
        viewModelScope.launch {
            runCatching {
                val items = repository.getWeakSkillsPracticeItems()
                if (items.isEmpty()) return@launch

                _practiceSession.value = PracticeSessionState(
                    title = "تقوية المهارات الإملائية",
                    subtitle = "تمارين مختارة لأكثر المهارات حاجةً للتدريب",
                    unitId = "SKILL",
                    stageId = "SKILL_WEAK",
                    stageType = StageType.REVIEW,
                    isCustomReviewSession = true,
                    items = items
                )
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_LOAD_ERROR
            }
        }
    }

    fun startCustomReviewPractice(filterType: PracticeItemType? = null) {
        audioController.stop()
        viewModelScope.launch {
            runCatching {
                val items = repository.getReviewPracticeItems(filterType)
                if (items.isEmpty()) return@launch

                _practiceSession.value = PracticeSessionState(
                    title = "تدريب المراجعة الخاصة",
                    subtitle = "نراجع معاً الكلمات والجمل التي اخترتها",
                    unitId = "REVIEW",
                    stageId = "CUSTOM_REVIEW",
                    stageType = StageType.REVIEW,
                    isCustomReviewSession = true,
                    items = items
                )
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_LOAD_ERROR
            }
        }
    }

    fun playCurrentItemAudio(slowMode: Boolean) {
        val session = _practiceSession.value ?: return
        val item = session.currentItem ?: return
        _practiceSession.update { current ->
            current?.copy(slowAudioMode = slowMode)
        }
        audioController.play(
            itemId = item.id,
            audioAssetPath = item.audioPath,
            spokenText = item.displayText,
            slowMode = slowMode
        )
    }

    fun retryCurrentItemAudio() {
        val session = _practiceSession.value ?: return
        playCurrentItemAudio(slowMode = session.slowAudioMode)
    }

    fun playPreviewAudio(item: PracticeItem, slowMode: Boolean = false) {
        audioController.play(
            itemId = item.id,
            audioAssetPath = item.audioPath,
            spokenText = item.displayText,
            slowMode = slowMode
        )
    }

    fun playCustomAudioPreview(wordId: String, audioPath: String?, spokenText: String) {
        audioController.play(
            itemId = wordId,
            audioAssetPath = audioPath.orEmpty(),
            spokenText = spokenText,
            slowMode = false
        )
    }

    fun startVoiceRecording(wordId: String): Boolean {
        audioController.stop()
        return voiceRecorder?.startRecording(wordId) ?: false
    }

    fun stopVoiceRecording(): String? {
        return voiceRecorder?.stopRecording()
    }

    fun cancelVoiceRecording() {
        voiceRecorder?.cancelRecording()
    }

    fun deleteVoiceFile(path: String?) {
        audioController.stop()
        voiceRecorder?.deleteAudioFile(path)
    }

    fun clearRecordingError() {
        voiceRecorder?.clearError()
    }

    fun saveCustomUnit(
        existingUnitId: String?,
        title: String,
        drafts: List<CustomWordDraft>,
        onSaved: () -> Unit
    ) {
        voiceRecorder?.cancelRecording()
        viewModelScope.launch {
            runCatching {
                repository.saveCustomUnit(existingUnitId, title, drafts)
                _statusBannerMessage.value = "تم حفظ الوحدة المخصصة بنجاح!"
                onSaved()
            }.onFailure { err ->
                _statusBannerMessage.value = err.message ?: ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun deleteCustomUnit(unitId: String) {
        audioController.stop()
        viewModelScope.launch {
            runCatching {
                val audioPaths = repository.deleteCustomUnit(unitId)
                audioPaths.forEach { path -> voiceRecorder?.deleteAudioFile(path) }
                _statusBannerMessage.value = "تم حذف الوحدة المخصصة بنجاح."
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun exportBackupJson(onEncoded: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val payload = repository.exportBackupPayload()
                ProgressBackupSerializer.encode(payload)
            }.onSuccess { json ->
                onEncoded(json)
            }.onFailure {
                _statusBannerMessage.value = "تعذر تجهيز ملف النسخة الاحتياطية حالياً."
            }
        }
    }

    fun validateBackupJson(rawJson: String): BackupValidationResult {
        return ProgressBackupSerializer.parseAndValidate(rawJson)
    }

    fun restoreValidatedBackup(payload: SpellingBackupPayload, mode: BackupRestoreMode) {
        audioController.stop()
        _practiceSession.value = null
        viewModelScope.launch {
            runCatching {
                repository.restoreBackupPayload(payload, mode)
                _statusBannerMessage.value = when (mode) {
                    BackupRestoreMode.OVERWRITE -> "تمت استعادة النسخة الاحتياطية بنجاح!"
                    BackupRestoreMode.MERGE -> "تم دمج النسخة الاحتياطية مع التقدم الحالي بنجاح!"
                }
            }.onFailure {
                _statusBannerMessage.value = "تعذر استعادة النسخة الاحتياطية. لم تتأثر البيانات الحالية."
            }
        }
    }

    fun showStatusMessage(message: String) {
        _statusBannerMessage.value = message
    }

    fun toggleTashkeel() {
        _practiceSession.update { session ->
            session?.copy(showTashkeel = !session.showTashkeel)
        }
    }

    fun stopAudio() {
        audioController.stop()
    }

    fun toggleCelebrationAudio() {
        val nextEnabled = !journeyState.value.celebrationAudioEnabled
        if (!nextEnabled) {
            audioController.stopFeedback()
        }
        viewModelScope.launch {
            runCatching {
                repository.setCelebrationAudioEnabled(nextEnabled)
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun saveStudentName(rawName: String, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            runCatching {
                val cleanName = repository.saveStudentName(rawName)
                _statusBannerMessage.value = "تم حفظ اسمك بنجاح!"
                onSaved(cleanName)
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun purchaseShopItem(
        itemId: String,
        onResult: (ShopPurchaseResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            runCatching {
                val result = repository.purchaseShopItem(itemId)
                when (result) {
                    is ShopPurchaseResult.Success -> {
                        _statusBannerMessage.value = "مبارك! اشتريت «${result.item.title}» بنجاح، يمكنك تفعيله الآن!"
                    }
                    is ShopPurchaseResult.InsufficientCoins -> {
                        val missing = ArabicNumberFormatter.format(result.missingCoins)
                        _statusBannerMessage.value = "تحتاج إلى $missing عملة إضافية! واصل التدريب لتجمعها"
                    }
                    is ShopPurchaseResult.AlreadyOwned -> {
                        _statusBannerMessage.value = "أنت تملك «${result.item.title}» بالفعل!"
                    }
                    ShopPurchaseResult.ItemNotFound -> {
                        _statusBannerMessage.value = ArabicLabels.GENERIC_LOAD_ERROR
                    }
                }
                onResult(result)
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun equipShopItem(
        itemId: String,
        onResult: (ShopEquipResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            runCatching {
                val result = repository.equipShopItem(itemId)
                when (result) {
                    is ShopEquipResult.Success -> {
                        _statusBannerMessage.value = "تم تفعيل «${result.item.title}» بنجاح!"
                    }
                    is ShopEquipResult.NotOwned -> {
                        _statusBannerMessage.value = "اشترِ «${result.item.title}» أولاً لتتمكن من تفعيله."
                    }
                    ShopEquipResult.ItemNotFound -> {
                        _statusBannerMessage.value = ArabicLabels.GENERIC_LOAD_ERROR
                    }
                }
                onResult(result)
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    private fun nextCelebrationEvent(intensity: CelebrationIntensity): CelebrationEvent {
        celebrationEventSeq += 1L
        return CelebrationEvent(id = celebrationEventSeq, intensity = intensity)
    }

    private fun speakEncouragementIfEnabled(phrase: String) {
        if (journeyState.value.celebrationAudioEnabled) {
            audioController.speakFeedback(phrase)
        }
    }

    fun revealCurrentAnswer() {
        val session = _practiceSession.value ?: return
        val item = session.currentItem ?: return
        val message = encouragingMessages[(session.currentIndex + item.id.hashCode().and(0x7FFF)) % encouragingMessages.size]

        _practiceSession.update { current ->
            current?.copy(
                revealedItemIds = current.revealedItemIds + item.id,
                encouragementMessage = message
            )
        }
    }

    fun switchPracticeMode(mode: PracticeInputMode) {
        audioController.stopFeedback()
        _practiceSession.update { current ->
            if (current == null || current.inputMode == mode) current
            else current.copy(
                inputMode = mode,
                keyboardEmptyReminder = null,
                keyboardEvaluation = if (mode == PracticeInputMode.NOTEBOOK) null else current.keyboardEvaluation
            )
        }
    }

    fun onKeyboardInputChanged(text: String) {
        _practiceSession.update { current ->
            current?.copy(
                keyboardInput = text,
                keyboardEmptyReminder = null
            )
        }
    }

    fun checkKeyboardAnswer() {
        val session = _practiceSession.value ?: return
        val item = session.currentItem ?: return

        if (session.keyboardInput.isBlank()) {
            val reminder = if (item.type == PracticeItemType.WORD) {
                "اكتب الكلمة أولاً ثم اضغط للتحقق"
            } else {
                "اكتب الجملة أولاً ثم اضغط للتحقق"
            }
            _practiceSession.update { current ->
                current?.copy(keyboardEmptyReminder = reminder)
            }
            return
        }

        val typedText = session.keyboardInput.trim()
        val evaluation: KeyboardCheckResult = when (item.type) {
            PracticeItemType.WORD -> {
                val comparison = ArabicDictationComparator.compareWord(
                    expectedText = item.plainText,
                    typedText = typedText
                )
                if (comparison.isMatch) {
                    KeyboardCheckResult.MatchedWord(typedText = typedText, comparison = comparison)
                } else {
                    KeyboardCheckResult.MismatchedWord(typedText = typedText, comparison = comparison)
                }
            }

            PracticeItemType.SENTENCE -> {
                val comparison = ArabicDictationComparator.compareSentence(
                    expectedPlainOrDisplay = item.plainText,
                    typedText = typedText,
                    expectedDisplayForLabels = item.displayText
                )
                if (comparison.isMatch) {
                    KeyboardCheckResult.MatchedSentence(typedText = typedText, comparison = comparison)
                } else {
                    KeyboardCheckResult.MismatchedSentence(typedText = typedText, comparison = comparison)
                }
            }
        }

        val currentStudentName = journeyState.value.studentName
        if (evaluation.isMatch) {
            val praisePhrase = feedbackPhraseManager.nextPraise(currentStudentName)
            val celebration = nextCelebrationEvent(CelebrationIntensity.CORRECT_ANSWER)
            _practiceSession.update { current ->
                current?.copy(
                    keyboardEmptyReminder = null,
                    keyboardEvaluation = evaluation,
                    revealedItemIds = current.revealedItemIds + item.id,
                    assessedStatuses = current.assessedStatuses + (item.id to SelfAssessmentStatus.MASTERED),
                    lastFeedbackMessage = praisePhrase,
                    lastFeedbackTone = FeedbackBannerTone.PRAISE,
                    celebrationEvent = celebration
                )
            }
            speakEncouragementIfEnabled(praisePhrase)
            viewModelScope.launch {
                runCatching {
                    repository.recordSelfAssessment(
                        item = item,
                        status = SelfAssessmentStatus.MASTERED,
                        practiceMode = PracticeInputMode.KEYBOARD
                    )
                }.onFailure {
                    _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
                }
            }
        } else {
            val mistakePhrase = feedbackPhraseManager.nextMistake(currentStudentName)
            _practiceSession.update { current ->
                current?.copy(
                    keyboardEmptyReminder = null,
                    keyboardEvaluation = evaluation,
                    lastFeedbackMessage = mistakePhrase,
                    lastFeedbackTone = FeedbackBannerTone.ENCOURAGE
                )
            }
            speakEncouragementIfEnabled(mistakePhrase)
        }
    }

    fun retryKeyboardCurrentItem() {
        audioController.stopFeedback()
        val session = _practiceSession.value ?: return
        val item = session.currentItem ?: return
        _practiceSession.update { current ->
            current?.copy(
                keyboardInput = "",
                keyboardEmptyReminder = null,
                keyboardEvaluation = null,
                retryUsedItemIds = current.retryUsedItemIds + item.id
            )
        }
    }

    fun continueAfterKeyboardMatch() {
        audioController.stop()
        val session = _practiceSession.value ?: return
        val isLastItem = session.isLastItem

        if (!isLastItem) {
            _practiceSession.update { current ->
                current?.copy(
                    currentIndex = (current.currentIndex + 1).coerceAtMost(current.items.lastIndex),
                    showTashkeel = true,
                    keyboardInput = "",
                    keyboardEmptyReminder = null,
                    keyboardEvaluation = null
                )
            }
            return
        }

        viewModelScope.launch {
            runCatching {
                finishCurrentSession(session)
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun addMistakeAndContinueFromKeyboard() {
        audioController.stop()
        val session = _practiceSession.value ?: return
        val item = session.currentItem ?: return
        val isLastItem = session.isLastItem
        val feedbackMessage = session.lastFeedbackMessage?.takeIf { it.isNotBlank() }
            ?: feedbackPhraseManager.nextMistake(journeyState.value.studentName)

        _practiceSession.update { current ->
            if (current == null) return@update null
            current.copy(
                revealedItemIds = current.revealedItemIds + item.id,
                assessedStatuses = current.assessedStatuses + (item.id to SelfAssessmentStatus.MISTAKE),
                lastFeedbackMessage = feedbackMessage,
                lastFeedbackTone = FeedbackBannerTone.ENCOURAGE,
                showTashkeel = if (!isLastItem) true else current.showTashkeel,
                keyboardInput = "",
                keyboardEmptyReminder = null,
                keyboardEvaluation = null,
                currentIndex = if (!isLastItem) {
                    (current.currentIndex + 1).coerceAtMost(current.items.lastIndex)
                } else {
                    current.currentIndex
                }
            )
        }

        viewModelScope.launch {
            runCatching {
                repository.recordSelfAssessment(
                    item = item,
                    status = SelfAssessmentStatus.MISTAKE,
                    practiceMode = PracticeInputMode.KEYBOARD
                )
                if (isLastItem) {
                    finishCurrentSession(session)
                }
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun submitSelfAssessment(status: SelfAssessmentStatus) {
        audioController.stop()
        val session = _practiceSession.value ?: return
        val item = session.currentItem ?: return
        val isLastItem = session.isLastItem

        val currentStudentName = journeyState.value.studentName
        val (feedbackMessage, tone, celebration) = when (status) {
            SelfAssessmentStatus.MASTERED -> Triple(
                feedbackPhraseManager.nextPraise(currentStudentName),
                FeedbackBannerTone.PRAISE,
                nextCelebrationEvent(CelebrationIntensity.CORRECT_ANSWER)
            )
            SelfAssessmentStatus.MISTAKE -> Triple(
                feedbackPhraseManager.nextMistake(currentStudentName),
                FeedbackBannerTone.ENCOURAGE,
                null
            )
            SelfAssessmentStatus.NEEDS_REVIEW -> Triple(
                ArabicLabels.selfAssessmentFeedback(status),
                FeedbackBannerTone.REVIEW,
                null
            )
        }

        _practiceSession.update { current ->
            if (current == null) return@update null
            current.copy(
                revealedItemIds = current.revealedItemIds + item.id,
                assessedStatuses = current.assessedStatuses + (item.id to status),
                lastFeedbackMessage = feedbackMessage,
                lastFeedbackTone = tone,
                celebrationEvent = celebration ?: current.celebrationEvent,
                showTashkeel = if (!isLastItem) true else current.showTashkeel,
                keyboardInput = "",
                keyboardEmptyReminder = null,
                keyboardEvaluation = null,
                currentIndex = if (!isLastItem) {
                    (current.currentIndex + 1).coerceAtMost(current.items.lastIndex)
                } else {
                    current.currentIndex
                }
            )
        }

        if (!isLastItem && (status == SelfAssessmentStatus.MASTERED || status == SelfAssessmentStatus.MISTAKE)) {
            speakEncouragementIfEnabled(feedbackMessage)
        }

        viewModelScope.launch {
            runCatching {
                repository.recordSelfAssessment(
                    item = item,
                    status = status,
                    practiceMode = PracticeInputMode.NOTEBOOK
                )
                if (isLastItem) {
                    finishCurrentSession(session)
                }
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    private suspend fun finishCurrentSession(session: PracticeSessionState) {
        val currentStudentName = journeyState.value.studentName
        if (session.isCustomReviewSession) {
            val praise = feedbackPhraseManager.nextPraise(currentStudentName)
            val celebration = nextCelebrationEvent(CelebrationIntensity.STAGE_COMPLETE)
            _practiceSession.update { current ->
                current?.copy(
                    customReviewCompleted = true,
                    lastFeedbackMessage = praise,
                    lastFeedbackTone = FeedbackBannerTone.PRAISE,
                    celebrationEvent = celebration
                )
            }
            speakEncouragementIfEnabled(praise)
        } else {
            val result = repository.completeStage(session.unitId, session.stageId)
            val intensity = if (result.dailyGoalReachedNow) {
                CelebrationIntensity.DAILY_GOAL_REACHED
            } else {
                CelebrationIntensity.STAGE_COMPLETE
            }
            val spokenCelebration = if (result.dailyGoalReachedNow) {
                feedbackPhraseManager.dailyGoalCelebrationSpeech(currentStudentName)
            } else {
                feedbackPhraseManager.nextPraise(currentStudentName)
            }
            val celebration = nextCelebrationEvent(intensity)
            _practiceSession.update { current ->
                current?.copy(
                    completionResult = result,
                    lastFeedbackMessage = spokenCelebration,
                    lastFeedbackTone = FeedbackBannerTone.PRAISE,
                    celebrationEvent = celebration
                )
            }
            speakEncouragementIfEnabled(spokenCelebration)
        }
    }

    fun removeItemFromReview(itemId: String) {
        viewModelScope.launch {
            runCatching {
                repository.removeReviewItem(itemId)
                _statusBannerMessage.value = "أحسنت! تمت إزالة العنصر من قائمة المراجعة"
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun goToPreviousItem() {
        audioController.stop()
        _practiceSession.update { session ->
            if (session == null || session.currentIndex <= 0) session
            else session.copy(
                currentIndex = session.currentIndex - 1,
                showTashkeel = true,
                keyboardInput = "",
                keyboardEmptyReminder = null,
                keyboardEvaluation = null
            )
        }
    }

    fun closePracticeSession() {
        audioController.stop()
        _practiceSession.value = null
    }

    fun resetAllProgress() {
        audioController.stop()
        _practiceSession.value = null
        viewModelScope.launch {
            runCatching {
                repository.resetAllProgress()
                _statusBannerMessage.value = "تمت إعادة ضبط التقدم بنجاح، هيا نبدأ رحلة جديدة!"
            }.onFailure {
                _statusBannerMessage.value = ArabicLabels.GENERIC_SAVE_ERROR
            }
        }
    }

    fun clearStatusBanner() {
        _statusBannerMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioController.release()
        voiceRecorder?.release()
    }

    class Factory(
        private val repository: SpellingRepository,
        private val audioControllerFactory: () -> DictationAudioController,
        private val voiceRecorderFactory: (() -> CustomVoiceRecorder)? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SpellingViewModel::class.java)) {
                return SpellingViewModel(
                    repository = repository,
                    audioController = audioControllerFactory(),
                    voiceRecorder = voiceRecorderFactory?.invoke()
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
