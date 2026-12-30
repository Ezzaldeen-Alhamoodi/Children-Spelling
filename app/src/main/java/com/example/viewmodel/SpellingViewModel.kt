package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.DictationAudioController
import com.example.data.model.PracticeItem
import com.example.data.model.PracticeItemType
import com.example.data.model.StageType
import com.example.data.repository.JourneyOverviewUi
import com.example.data.repository.SpellingRepository
import com.example.data.repository.StageCompletionResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeSessionState(
    val title: String,
    val subtitle: String,
    val unitId: String,
    val stageId: String,
    val stageType: StageType,
    val isCustomReviewSession: Boolean,
    val items: List<PracticeItem>,
    val currentIndex: Int = 0,
    val revealedItemIds: Set<String> = emptySet(),
    val slowAudioMode: Boolean = false,
    val encouragementMessage: String = "",
    val completionResult: StageCompletionResult? = null,
    val customReviewCompleted: Boolean = false
) {
    val currentItem: PracticeItem?
        get() = items.getOrNull(currentIndex)

    val isCurrentRevealed: Boolean
        get() = currentItem?.id?.let { it in revealedItemIds } ?: false

    val isLastItem: Boolean
        get() = items.isNotEmpty() && currentIndex == items.lastIndex

    val isCompleted: Boolean
        get() = completionResult != null || customReviewCompleted

    val progressFraction: Float
        get() = if (items.isEmpty()) 0f else (currentIndex + 1).toFloat() / items.size.toFloat()
}

class SpellingViewModel(
    private val repository: SpellingRepository,
    private val audioController: DictationAudioController
) : ViewModel() {

    val journeyState: StateFlow<JourneyOverviewUi> = repository.observeJourneyOverview()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = repository.buildInitialOverview()
        )

    private val _practiceSession = MutableStateFlow<PracticeSessionState?>(null)
    val practiceSession: StateFlow<PracticeSessionState?> = _practiceSession.asStateFlow()

    val audioState: StateFlow<AudioPlaybackState> = audioController.playbackState

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val encouragingMessages = listOf(
        "أحسنت المحاولة! قارن ما كتبته في دفترك بالإجابة الصحيحة.",
        "رائع جداً! واصل التدريب بثقة وهدوء.",
        "عمل جميل! تأمل الحروف والهمزات جيداً لتثبت في ذهنك.",
        "ممتاز يا بطل! كل محاولة تجعلك أمهر في الإملاء العربي.",
        "هيا نراجعها معاً، أنت تتقدم خطوة جديدة كل يوم!"
    )

    fun startStagePractice(unitId: String, stageId: String) {
        audioController.stop()
        viewModelScope.launch {
            val curriculum = repository.getCurriculum()
            val unit = curriculum.units.find { it.id == unitId } ?: return@launch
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
        }
    }

    fun startCustomReviewPractice(filterType: PracticeItemType? = null) {
        audioController.stop()
        viewModelScope.launch {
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
        }
    }

    fun playCurrentItemAudio() {
        val session = _practiceSession.value ?: return
        val item = session.currentItem ?: return
        audioController.play(
            itemId = item.id,
            audioAssetPath = item.audioPath,
            spokenText = item.displayText,
            slowMode = session.slowAudioMode
        )
    }

    fun playPreviewAudio(item: PracticeItem, slowMode: Boolean = false) {
        audioController.play(
            itemId = item.id,
            audioAssetPath = item.audioPath,
            spokenText = item.displayText,
            slowMode = slowMode
        )
    }

    fun toggleSlowAudioMode() {
        _practiceSession.update { session ->
            session?.copy(slowAudioMode = !session.slowAudioMode)
        }
    }

    fun stopAudio() {
        audioController.stop()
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

        viewModelScope.launch {
            repository.markItemPracticed(item)
        }
    }

    fun toggleCurrentItemForReview() {
        val item = _practiceSession.value?.currentItem ?: return
        viewModelScope.launch {
            val added = repository.toggleReviewItem(item)
            _statusBannerMessage.value = if (added) {
                "أُضيفت إلى قائمة المراجعة الخاصة بك"
            } else {
                "أُزيلت من قائمة المراجعة"
            }
        }
    }

    fun removeItemFromReview(itemId: String) {
        viewModelScope.launch {
            repository.removeReviewItem(itemId)
            _statusBannerMessage.value = "أحسنت! تمت إزالة العنصر من قائمة المراجعة"
        }
    }

    fun goToPreviousItem() {
        audioController.stop()
        _practiceSession.update { session ->
            if (session == null || session.currentIndex <= 0) session
            else session.copy(currentIndex = session.currentIndex - 1)
        }
    }

    fun goToNextOrFinish() {
        audioController.stop()
        val session = _practiceSession.value ?: return
        if (!session.isLastItem) {
            _practiceSession.update { current ->
                current?.copy(currentIndex = (current.currentIndex + 1).coerceAtMost(current.items.lastIndex))
            }
        } else {
            if (session.isCustomReviewSession) {
                _practiceSession.update { current ->
                    current?.copy(customReviewCompleted = true)
                }
            } else {
                viewModelScope.launch {
                    val result = repository.completeStage(session.unitId, session.stageId)
                    _practiceSession.update { current ->
                        current?.copy(completionResult = result)
                    }
                }
            }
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
            repository.resetAllProgress()
            _statusBannerMessage.value = "تمت إعادة ضبط التقدم بنجاح، هيا نبدأ رحلة جديدة!"
        }
    }

    fun clearStatusBanner() {
        _statusBannerMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioController.release()
    }

    class Factory(
        private val repository: SpellingRepository,
        private val audioControllerFactory: () -> DictationAudioController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SpellingViewModel::class.java)) {
                return SpellingViewModel(repository, audioControllerFactory()) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
