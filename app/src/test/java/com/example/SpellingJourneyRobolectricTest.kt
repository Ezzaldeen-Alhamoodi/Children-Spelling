package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioPlaybackState
import com.example.audio.DictationAudioController
import com.example.data.local.CurriculumLoader
import com.example.data.local.db.SpellingDatabase
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.StageStatus
import com.example.data.model.UnitStatus
import com.example.data.repository.SpellingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SpellingJourneyRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: SpellingDatabase
    private lateinit var repository: SpellingRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, SpellingDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = SpellingRepository(
            curriculumLoader = CurriculumLoader(context),
            progressDao = database.progressDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun curriculumJsonLoadsCleanlyWithUniqueIdsAndGradedUnits() {
        val curriculum = repository.getCurriculum()
        assertEquals(4, curriculum.units.size)
        assertEquals(24, curriculum.words.size)
        assertEquals(44, curriculum.sentences.size)

        // All IDs are unique
        assertEquals(curriculum.words.size, curriculum.words.map { it.id }.toSet().size)
        assertEquals(curriculum.sentences.size, curriculum.sentences.map { it.id }.toSet().size)

        // Every unit has 4 connected stages and at least 5 words in stage 1
        for (unit in curriculum.units) {
            assertEquals(4, unit.stages.size)
            val stage1Words = curriculum.words.filter { it.unitId == unit.id && it.stageId == "${unit.id}_S1" }
            assertTrue("Unit ${unit.id} should have >= 5 words", stage1Words.size >= 5)
            for (word in stage1Words) {
                assertTrue(word.audio.startsWith("audio/words/"))
                assertTrue(word.displayWord.isNotBlank())
                val bytes = context.assets.open(word.audio).use { it.readBytes().size }
                assertTrue("Missing or empty word audio: ${word.audio}", bytes > 500)
            }
        }
        for (sentence in curriculum.sentences) {
            assertTrue(sentence.audio.startsWith("audio/sentences/"))
            val bytes = context.assets.open(sentence.audio).use { it.readBytes().size }
            assertTrue("Missing or empty sentence audio: ${sentence.audio}", bytes > 500)
        }
    }

    @Test
    fun completingStageOneUnlocksStageTwoAndAwardsStar() = runBlocking {
        val initial = repository.observeJourneyOverview().first()
        val unit1Initial = initial.units.first { it.unit.id == "U01" }
        assertEquals(UnitStatus.AVAILABLE, unit1Initial.status)
        assertEquals(StageStatus.AVAILABLE, unit1Initial.stages[0].status)
        assertEquals(StageStatus.LOCKED, unit1Initial.stages[1].status)
        assertEquals(0, initial.totalStars)

        // Practice all words in Unit 1 Stage 1
        val stage1Items = repository.getPracticeItemsForStage("U01", "U01_S1")
        assertEquals(6, stage1Items.size)
        stage1Items.forEach { repository.markItemPracticed(it) }

        val result = repository.completeStage("U01", "U01_S1")
        assertTrue(result.starAwarded)
        assertEquals("U01_S2", result.nextStageId)

        val updated = repository.observeJourneyOverview().first()
        assertEquals(1, updated.totalStars)
        assertEquals(6, updated.practicedWordsCount)
        val unit1Updated = updated.units.first { it.unit.id == "U01" }
        assertEquals(UnitStatus.IN_PROGRESS, unit1Updated.status)
        assertEquals(StageStatus.COMPLETED, unit1Updated.stages[0].status)
        assertEquals(StageStatus.AVAILABLE, unit1Updated.stages[1].status)
    }

    @Test
    fun addingWordToReviewPersistsAndAppearsInStageFourReview() = runBlocking {
        val stage1Items = repository.getPracticeItemsForStage("U01", "U01_S1")
        val targetWord = stage1Items.first { it.id == "W001" }

        val added = repository.toggleReviewItem(targetWord)
        assertTrue(added)

        val overview = repository.observeJourneyOverview().first()
        assertTrue("W001" in overview.reviewItemIds)
        assertEquals(1, overview.reviewEntries.size)

        // Stage 4 review queue should include the flagged word W001
        val stage4Items = repository.getPracticeItemsForStage("U01", "U01_S4")
        assertTrue(stage4Items.any { it.id == "W001" })

        // Marking mastered removes from review list
        repository.removeReviewItem("W001")
        val afterRemove = repository.observeJourneyOverview().first()
        assertFalse("W001" in afterRemove.reviewItemIds)
    }

    @Test
    fun completingAllUnitOneStagesUnlocksUnitTwoAndAchievement() = runBlocking {
        repository.completeStage("U01", "U01_S1")
        repository.completeStage("U01", "U01_S2")
        repository.completeStage("U01", "U01_S3")
        val finalResult = repository.completeStage("U01", "U01_S4")

        assertTrue(finalResult.unitCompleted)
        assertNotNull(finalResult.unlockedAchievementTitle)
        assertEquals("U02", finalResult.nextUnitId)

        val overview = repository.observeJourneyOverview().first()
        assertEquals(1, overview.completedUnitsCount)
        assertEquals(4, overview.totalStars)
        assertEquals(UnitStatus.COMPLETED, overview.units.first { it.unit.id == "U01" }.status)
        assertEquals(UnitStatus.AVAILABLE, overview.units.first { it.unit.id == "U02" }.status)
    }

    @Test
    fun resetProgressClearsAllStoredData() = runBlocking {
        val stage1Items = repository.getPracticeItemsForStage("U01", "U01_S1")
        repository.markItemPracticed(stage1Items.first())
        repository.toggleReviewItem(stage1Items.first())
        repository.completeStage("U01", "U01_S1")

        repository.resetAllProgress()

        val overview = repository.observeJourneyOverview().first()
        assertEquals(0, overview.totalStars)
        assertEquals(0, overview.completedStagesCount)
        assertEquals(0, overview.practicedWordsCount)
        assertTrue(overview.reviewEntries.isEmpty())
    }

    @Test
    fun arabicNumberFormatterFormatsConsistently() {
        assertEquals("٠", ArabicNumberFormatter.format(0))
        assertEquals("١٢٣", ArabicNumberFormatter.format(123))
        assertEquals("٥٠٪", ArabicNumberFormatter.formatPercent(0.5f))
    }

    @Test
    fun appNameResourceMatchesArabicBrand() {
        assertEquals("رحلة الإملاء", context.getString(R.string.app_name))
    }

    @Suppress("unused")
    private class FakeAudioController : DictationAudioController {
        private val _state = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
        override val playbackState: StateFlow<AudioPlaybackState> = _state
        var lastPlayedPath: String? = null
        override fun play(itemId: String, audioAssetPath: String, spokenText: String, slowMode: Boolean) {
            lastPlayedPath = audioAssetPath
            _state.value = AudioPlaybackState.Playing(itemId, slowMode, false)
        }
        override fun stop() {
            _state.value = AudioPlaybackState.Idle
        }
        override fun release() {
            _state.value = AudioPlaybackState.Idle
        }
    }
}
