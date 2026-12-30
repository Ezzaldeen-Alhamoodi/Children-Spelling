package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AndroidDictationAudioPlayer
import com.example.audio.AudioPlaybackState
import com.example.audio.DictationAudioController
import com.example.data.backup.BackupRestoreMode
import com.example.data.backup.BackupValidationResult
import com.example.data.backup.ProgressBackupSerializer
import com.example.data.local.CurriculumLoader
import com.example.data.local.db.JourneyMetaEntity
import com.example.data.local.db.SpellingDatabase
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.PracticeInputMode
import com.example.data.model.SelfAssessmentStatus
import com.example.data.model.StageStatus
import com.example.data.model.UnitStatus
import com.example.data.repository.CustomWordDraft
import com.example.data.repository.SpellingRepository
import com.example.ui.ArabicLabels
import com.example.ui.components.MathLockChallenge
import com.example.ui.components.buildHighlightedArabicText
import com.example.ui.components.findArabicHighlightRange
import com.example.viewmodel.KeyboardCheckResult
import com.example.viewmodel.SpellingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
    fun allWordsHavePureArabicHighlightPartAndRuleHintAndHighlightCleanly() {
        val latinRegex = Regex("[A-Za-z]")
        val curriculum = repository.getCurriculum()
        assertEquals(24, curriculum.words.size)

        for (word in curriculum.words) {
            val highlightPart = word.highlightPart
            val ruleHint = word.ruleHint
            assertFalse("Word ${word.id} missing highlightPart", highlightPart.isNullOrBlank())
            assertFalse("Word ${word.id} missing ruleHint", ruleHint.isNullOrBlank())
            assertFalse("Word ${word.id} highlightPart contains Latin", latinRegex.containsMatchIn(highlightPart!!))
            assertFalse("Word ${word.id} ruleHint contains Latin", latinRegex.containsMatchIn(ruleHint!!))

            // Must highlight cleanly on both vocalized displayWord and unvocalized word
            val displayRange = findArabicHighlightRange(word.displayWord, highlightPart)
            assertNotNull("highlightPart '$highlightPart' did not match displayWord '${word.displayWord}' (${word.id})", displayRange)

            val plainRange = findArabicHighlightRange(word.word, highlightPart)
            assertNotNull("highlightPart '$highlightPart' did not match plain word '${word.word}' (${word.id})", plainRange)

            val styledDisplay = buildHighlightedArabicText(word.displayWord, highlightPart)
            assertEquals(word.displayWord, styledDisplay.text)
            assertEquals(1, styledDisplay.spanStyles.size)
            // Must NOT set fontWeight/fontFamily on highlight span so HarfBuzz keeps Arabic ligatures connected
            assertNull(styledDisplay.spanStyles.first().item.fontWeight)
            assertNull(styledDisplay.spanStyles.first().item.fontFamily)

            val styledPlain = buildHighlightedArabicText(word.word, highlightPart)
            assertEquals(word.word, styledPlain.text)
            assertEquals(1, styledPlain.spanStyles.size)
            assertNull(styledPlain.spanStyles.first().item.fontWeight)
            assertNull(styledPlain.spanStyles.first().item.fontFamily)
        }

        // Graceful handling of null, blank, or non-matching highlightPart without crashing
        assertNull(findArabicHighlightRange("مَدْرَسَة", null))
        assertNull(findArabicHighlightRange("مَدْرَسَة", "   "))
        assertNull(findArabicHighlightRange("مَدْرَسَة", "غيرموجود"))

        val fallbackNull = buildHighlightedArabicText("مَدْرَسَة", null)
        assertEquals("مَدْرَسَة", fallbackNull.text)
        assertTrue(fallbackNull.spanStyles.isEmpty())

        val fallbackMissing = buildHighlightedArabicText("مَدْرَسَة", "ظظظ")
        assertEquals("مَدْرَسَة", fallbackMissing.text)
        assertTrue(fallbackMissing.spanStyles.isEmpty())
    }

    @Test
    fun audioSpeedConstantsAndRapidReplayDoNotCrashOrOverlap() {
        assertEquals(1.0f, AndroidDictationAudioPlayer.speedForMode(slowMode = false), 0.001f)
        assertEquals(0.75f, AndroidDictationAudioPlayer.speedForMode(slowMode = true), 0.001f)

        val player = AndroidDictationAudioPlayer(context)
        try {
            player.play("W001", "audio/words/W001.mp3", "أَكَلَ", slowMode = false)
            player.play("W001", "audio/words/W001.mp3", "أَكَلَ", slowMode = true)
            player.play("S001", "audio/sentences/S001.mp3", "أَكَلَ أَحْمَدُ تُفَّاحَةً.", slowMode = false)
            player.play("S001", "audio/sentences/S001.mp3", "أَكَلَ أَحْمَدُ تُفَّاحَةً.", slowMode = true)
            player.stop()
            assertEquals(AudioPlaybackState.Idle, player.playbackState.value)
        } finally {
            player.release()
        }
    }

    @Test
    fun threeOptionSelfAssessmentWorkflowPersistsStatusAndIsNonPunitive() = runBlocking {
        val stage1Items = repository.getPracticeItemsForStage("U01", "U01_S1")
        assertTrue(stage1Items.size >= 3)

        // Complete stage once to earn 1 star
        val firstCompletion = repository.completeStage("U01", "U01_S1")
        assertTrue(firstCompletion.starAwarded)
        assertEquals(1, repository.observeJourneyOverview().first().totalStars)

        // 1) MASTERED: saves status MASTERED, does not add to review, does not duplicate stars on replay
        val wordMastered = stage1Items[0]
        repository.recordSelfAssessment(wordMastered, SelfAssessmentStatus.MASTERED)
        val replayCompletion = repository.completeStage("U01", "U01_S1")
        assertFalse("Replaying completed stage must not duplicate stars", replayCompletion.starAwarded)
        assertEquals(1, repository.observeJourneyOverview().first().totalStars)
        assertFalse(wordMastered.id in repository.observeJourneyOverview().first().reviewItemIds)

        // 2) MISTAKE: marks practiced as MISTAKE, auto-adds to review, deducts ZERO stars
        val wordMistake = stage1Items[1]
        repository.recordSelfAssessment(wordMistake, SelfAssessmentStatus.MISTAKE)
        val afterMistake = repository.observeJourneyOverview().first()
        assertEquals(1, afterMistake.totalStars)
        assertTrue("Mistake item must be auto-added to review", wordMistake.id in afterMistake.reviewItemIds)

        // 3) NEEDS_REVIEW: marks practiced as NEEDS_REVIEW, auto-adds to review, deducts ZERO stars
        val wordReview = stage1Items[2]
        repository.recordSelfAssessment(wordReview, SelfAssessmentStatus.NEEDS_REVIEW)
        val afterNeedsReview = repository.observeJourneyOverview().first()
        assertEquals(1, afterNeedsReview.totalStars)
        assertTrue("Needs-review item must be added to review", wordReview.id in afterNeedsReview.reviewItemIds)

        // Verify persisted assessmentStatus values in Room DB
        val practicedById = database.progressDao().observePracticedItems().first().associateBy { it.itemId }
        assertEquals(SelfAssessmentStatus.MASTERED.name, practicedById[wordMastered.id]?.assessmentStatus)
        assertEquals(SelfAssessmentStatus.MISTAKE.name, practicedById[wordMistake.id]?.assessmentStatus)
        assertEquals(SelfAssessmentStatus.NEEDS_REVIEW.name, practicedById[wordReview.id]?.assessmentStatus)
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

    @Test
    fun allUserFacingCurriculumAndLabelMappingsArePureArabic() {
        val latinRegex = Regex("[A-Za-z]")
        val curriculum = repository.getCurriculum()
        for (unit in curriculum.units) {
            assertFalse(latinRegex.containsMatchIn(unit.title))
            assertFalse(latinRegex.containsMatchIn(unit.topic))
            assertFalse(latinRegex.containsMatchIn(unit.description))
            assertFalse(latinRegex.containsMatchIn(unit.difficultyLabel))
            assertFalse(latinRegex.containsMatchIn(unit.achievementTitle))
            assertFalse(latinRegex.containsMatchIn(unit.achievementDescription))
            for (stage in unit.stages) {
                assertFalse(latinRegex.containsMatchIn(stage.title))
                assertFalse(latinRegex.containsMatchIn(stage.subtitle))
                assertFalse(latinRegex.containsMatchIn(stage.description))
            }
        }
        for (word in curriculum.words) {
            assertFalse(latinRegex.containsMatchIn(word.displayWord))
            assertFalse(latinRegex.containsMatchIn(word.difficultyLabel))
            assertFalse(latinRegex.containsMatchIn(word.category))
            word.spellingSkills.forEach { assertFalse(latinRegex.containsMatchIn(it)) }
            word.highlightPart?.let { assertFalse(latinRegex.containsMatchIn(it)) }
            word.ruleHint?.let { assertFalse(latinRegex.containsMatchIn(it)) }
        }
        for (sentence in curriculum.sentences) {
            assertFalse(latinRegex.containsMatchIn(sentence.displaySentence))
            sentence.spellingSkills.forEach { assertFalse(latinRegex.containsMatchIn(it)) }
        }

        // Verify ArabicLabels mapper outputs pure Arabic for every enum/level
        listOf(1, 2, 3).forEach {
            assertFalse(latinRegex.containsMatchIn(ArabicLabels.difficultyLevelLabel(it)))
        }
        com.example.data.model.StageType.entries.forEach {
            assertFalse(latinRegex.containsMatchIn(ArabicLabels.stageTypeLabel(it)))
        }
        UnitStatus.entries.forEach {
            assertFalse(latinRegex.containsMatchIn(ArabicLabels.unitStatusLabel(it)))
        }
        StageStatus.entries.forEach {
            assertFalse(latinRegex.containsMatchIn(ArabicLabels.stageStatusLabel(it)))
        }
        com.example.data.model.PracticeItemType.entries.forEach {
            assertFalse(latinRegex.containsMatchIn(ArabicLabels.practiceItemBadge(it)))
        }
        SelfAssessmentStatus.entries.forEach {
            assertFalse(latinRegex.containsMatchIn(ArabicLabels.selfAssessmentFeedback(it)))
            assertFalse(latinRegex.containsMatchIn(ArabicLabels.selfAssessmentBadge(it)))
        }
    }

    @Test
    fun roomMigrationFromV2ToV3PreservesAllExistingProgress() {
        runBlocking {
            val dbName = "test_migration_v2_to_v3_db"
            context.deleteDatabase(dbName)
            val dbFile = context.getDatabasePath(dbName)
            dbFile.parentFile?.mkdirs()

            // Create a real SQLite v2 database matching the previous app version schema
            val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `journey_meta` (
                    `id` INTEGER NOT NULL,
                    `schemaVersion` INTEGER NOT NULL,
                    `lastUnitId` TEXT NOT NULL,
                    `lastStageId` TEXT NOT NULL,
                    `totalStars` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `completed_stages` (
                    `stageId` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `completedAt` INTEGER NOT NULL,
                    `starsAwarded` INTEGER NOT NULL,
                    PRIMARY KEY(`stageId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `practiced_items` (
                    `itemId` TEXT NOT NULL,
                    `itemType` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `stageId` TEXT NOT NULL,
                    `practicedCount` INTEGER NOT NULL,
                    `lastPracticedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`itemId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `review_items` (
                    `itemId` TEXT NOT NULL,
                    `itemType` TEXT NOT NULL,
                    `addedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`itemId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `achievements` (
                    `achievementId` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `unlockedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`achievementId`)
                )
                """.trimIndent()
            )

            // Seed existing child progress from v2
            rawDb.execSQL(
                "INSERT INTO journey_meta (id, schemaVersion, lastUnitId, lastStageId, totalStars, updatedAt) VALUES (1, 1, 'U01', 'U01_S2', 3, 1700000000000)"
            )
            rawDb.execSQL(
                "INSERT INTO completed_stages (stageId, unitId, completedAt, starsAwarded) VALUES ('U01_S1', 'U01', 1700000000000, 1)"
            )
            rawDb.execSQL(
                "INSERT INTO practiced_items (itemId, itemType, unitId, stageId, practicedCount, lastPracticedAt) VALUES ('W001', 'WORD', 'U01', 'U01_S1', 2, 1700000000000)"
            )
            rawDb.execSQL(
                "INSERT INTO review_items (itemId, itemType, addedAt) VALUES ('W002', 'WORD', 1700000000000)"
            )
            rawDb.execSQL(
                "INSERT INTO achievements (achievementId, unitId, title, description, unlockedAt) VALUES ('ACH_U01', 'U01', 'وسام بطل الهمزة', 'أكملت الوحدة الأولى بنجاح', 1700000000000)"
            )
            rawDb.version = 2
            rawDb.close()

            // Open with Room v5 + full migration chain (no destructive fallback)
            val migratedDb = Room.databaseBuilder(context, SpellingDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(
                    SpellingDatabase.MIGRATION_1_2,
                    SpellingDatabase.MIGRATION_2_3,
                    SpellingDatabase.MIGRATION_3_4,
                    SpellingDatabase.MIGRATION_4_5
                )
                .build()

            val meta = migratedDb.progressDao().getJourneyMeta()
            assertNotNull(meta)
            assertEquals(JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION, meta?.schemaVersion)
            assertEquals(3, meta?.totalStars)
            assertEquals("U01_S2", meta?.lastStageId)

            val stages = migratedDb.progressDao().observeCompletedStages().first()
            assertEquals(1, stages.size)
            assertEquals("U01_S1", stages.first().stageId)

            val practiced = migratedDb.progressDao().observePracticedItems().first()
            assertEquals(1, practiced.size)
            assertEquals("W001", practiced.first().itemId)
            assertEquals(SelfAssessmentStatus.MASTERED.name, practiced.first().assessmentStatus)

            val reviews = migratedDb.progressDao().observeReviewItems().first()
            assertEquals(1, reviews.size)
            assertEquals("W002", reviews.first().itemId)

            val achievements = migratedDb.progressDao().observeAchievements().first()
            assertEquals(1, achievements.size)
            assertEquals("ACH_U01", achievements.first().achievementId)

            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun roomMigrationFromV3ToV4PreservesAllProgressAndCreatesCustomTables() {
        runBlocking {
            val dbName = "test_migration_v3_to_v4_db"
            context.deleteDatabase(dbName)
            val dbFile = context.getDatabasePath(dbName)
            dbFile.parentFile?.mkdirs()

            // Create a real SQLite v3 database matching the previous version schema
            val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `journey_meta` (
                    `id` INTEGER NOT NULL,
                    `schemaVersion` INTEGER NOT NULL,
                    `lastUnitId` TEXT NOT NULL,
                    `lastStageId` TEXT NOT NULL,
                    `totalStars` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `completed_stages` (
                    `stageId` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `completedAt` INTEGER NOT NULL,
                    `starsAwarded` INTEGER NOT NULL,
                    PRIMARY KEY(`stageId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `practiced_items` (
                    `itemId` TEXT NOT NULL,
                    `itemType` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `stageId` TEXT NOT NULL,
                    `practicedCount` INTEGER NOT NULL,
                    `lastPracticedAt` INTEGER NOT NULL,
                    `assessmentStatus` TEXT NOT NULL DEFAULT 'MASTERED',
                    PRIMARY KEY(`itemId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `review_items` (
                    `itemId` TEXT NOT NULL,
                    `itemType` TEXT NOT NULL,
                    `addedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`itemId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `achievements` (
                    `achievementId` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `unlockedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`achievementId`)
                )
                """.trimIndent()
            )

            // Seed existing child progress from v3 (schemaVersion = 2)
            rawDb.execSQL(
                "INSERT INTO journey_meta (id, schemaVersion, lastUnitId, lastStageId, totalStars, updatedAt) VALUES (1, 2, 'U02', 'U02_S1', 4, 1700000000000)"
            )
            rawDb.execSQL(
                "INSERT INTO completed_stages (stageId, unitId, completedAt, starsAwarded) VALUES ('U01_S1', 'U01', 1700000000000, 1)"
            )
            rawDb.execSQL(
                "INSERT INTO practiced_items (itemId, itemType, unitId, stageId, practicedCount, lastPracticedAt, assessmentStatus) VALUES ('W001', 'WORD', 'U01', 'U01_S1', 3, 1700000000000, 'MISTAKE')"
            )
            rawDb.execSQL(
                "INSERT INTO review_items (itemId, itemType, addedAt) VALUES ('W002', 'WORD', 1700000000000)"
            )
            rawDb.execSQL(
                "INSERT INTO achievements (achievementId, unitId, title, description, unlockedAt) VALUES ('ACH_U01', 'U01', 'وسام بطل الهمزة', 'أكملت الوحدة الأولى بنجاح', 1700000000000)"
            )
            rawDb.version = 3
            rawDb.close()

            // Open with Room v5 + full migration chain (no destructive fallback)
            val migratedDb = Room.databaseBuilder(context, SpellingDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(
                    SpellingDatabase.MIGRATION_1_2,
                    SpellingDatabase.MIGRATION_2_3,
                    SpellingDatabase.MIGRATION_3_4,
                    SpellingDatabase.MIGRATION_4_5
                )
                .build()

            val meta = migratedDb.progressDao().getJourneyMeta()
            assertNotNull(meta)
            assertEquals(JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION, meta?.schemaVersion)
            assertEquals(4, meta?.totalStars)
            assertEquals("U02_S1", meta?.lastStageId)

            val practiced = migratedDb.progressDao().observePracticedItems().first()
            assertEquals(1, practiced.size)
            assertEquals("W001", practiced.first().itemId)
            assertEquals(SelfAssessmentStatus.MISTAKE.name, practiced.first().assessmentStatus)
            assertEquals(PracticeInputMode.NOTEBOOK.name, practiced.first().lastPracticeMode)

            val reviews = migratedDb.progressDao().observeReviewItems().first()
            assertEquals(1, reviews.size)
            assertEquals("W002", reviews.first().itemId)

            // Verify newly migrated custom_units & custom_words tables work immediately
            val migratedRepo = SpellingRepository(CurriculumLoader(context), migratedDb.progressDao())
            val unitId = migratedRepo.saveCustomUnit(
                existingUnitId = null,
                title = "إملاء الأسبوع الأول",
                drafts = listOf(
                    CustomWordDraft(word = "حديقة", displayWord = "حَدِيقَة", highlightPart = "ة", ruleHint = "تاء مربوطة في آخر الاسم.")
                )
            )
            val customPair = migratedRepo.getPracticeItemsForCustomUnit(unitId)
            assertNotNull(customPair)
            assertEquals("إملاء الأسبوع الأول", customPair?.first?.title)
            assertEquals(1, customPair?.second?.size)

            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun skillMasteryCalculationTracksCountsPercentagesAndWeakSkills() = runBlocking {
        val u1Words = repository.getPracticeItemsForStage("U01", "U01_S1")
        val u2Words = repository.getPracticeItemsForStage("U02", "U02_S1")
        val allStageWords = u1Words + u2Words

        val shaddaWord = allStageWords.first { item -> item.spellingSkills.any { it.contains("الشدة") } }
        val hamzaWords = allStageWords.filter { item -> item.spellingSkills.any { it.contains("همزة") || it.contains("الهمزة") } }
        assertTrue("Need at least 2 Hamzah words in curriculum", hamzaWords.size >= 2)

        repository.recordSelfAssessment(shaddaWord, SelfAssessmentStatus.MASTERED)
        repository.recordSelfAssessment(hamzaWords[0], SelfAssessmentStatus.MASTERED)
        repository.recordSelfAssessment(hamzaWords[1], SelfAssessmentStatus.MISTAKE)

        val overview = repository.observeJourneyOverview().first()
        val latinRegex = Regex("[A-Za-z]")
        assertEquals(6, overview.skillMasteries.size)
        val titles = overview.skillMasteries.map { it.arabicTitle }
        assertTrue(titles.containsAll(listOf("الهمزة", "التاء المربوطة", "التاء المفتوحة", "الشدة", "المدود", "التنوين")))
        overview.skillMasteries.forEach { mastery ->
            assertFalse(latinRegex.containsMatchIn(mastery.arabicTitle))
            assertFalse(latinRegex.containsMatchIn(mastery.supportiveMessage))
        }

        val hamzaMastery = overview.skillMasteries.first { it.skillKey == "HAMZA" }
        assertEquals(2, hamzaMastery.practicedCount)
        assertEquals(1, hamzaMastery.masteredCount)
        assertEquals(1, hamzaMastery.needsPracticeCount)
        assertEquals(0.5f, hamzaMastery.masteryFraction, 0.01f)
        assertTrue(hamzaMastery.isWeak)
        assertEquals(hamzaWords[1].id, hamzaMastery.practiceItemIds.first())

        val shaddaMastery = overview.skillMasteries.first { it.skillKey == "SHADDA" }
        assertEquals(1, shaddaMastery.practicedCount)
        assertEquals(1, shaddaMastery.masteredCount)
        assertEquals(1.0f, shaddaMastery.masteryFraction, 0.01f)
        assertFalse(shaddaMastery.isWeak)

        val weakPracticeItems = repository.getWeakSkillsPracticeItems()
        assertTrue(weakPracticeItems.isNotEmpty())
        assertTrue(weakPracticeItems.any { it.id == hamzaWords[1].id })
    }

    @Test
    fun customWeeklyUnitCrudPracticeAndCoreUnitIsolation() = runBlocking {
        // Seed core progress to verify custom units do not overwrite core lastUnitId/lastStageId
        repository.completeStage("U01", "U01_S1")
        val beforeCustom = repository.observeJourneyOverview().first()
        assertEquals("U01", beforeCustom.lastUnitId)
        assertEquals("U01_S2", beforeCustom.lastStageId)

        val customUnitId = repository.saveCustomUnit(
            existingUnitId = null,
            title = "إملاء الأسبوع الخامس",
            drafts = listOf(
                CustomWordDraft(
                    word = "مكتبة",
                    displayWord = "مَكْتَبَة",
                    highlightPart = "ة",
                    ruleHint = "تنتهي الكلمة بتاء مربوطة."
                ),
                CustomWordDraft(
                    word = "قمر",
                    displayWord = "",
                    highlightPart = "",
                    ruleHint = ""
                )
            )
        )

        val withCustom = repository.observeJourneyOverview().first()
        assertEquals(4, withCustom.units.size)
        assertEquals(1, withCustom.customUnits.size)
        assertEquals("إملاء الأسبوع الخامس", withCustom.customUnits.first().title)
        assertEquals(2, withCustom.customUnits.first().words.size)

        val practicePair = repository.getPracticeItemsForCustomUnit(customUnitId)
        assertNotNull(practicePair)
        val customItems = practicePair!!.second
        assertEquals(2, customItems.size)
        assertEquals("وحدة مخصصة", customItems[0].category)
        assertEquals("مَكْتَبَة", customItems[0].displayText)
        assertEquals("ة", customItems[0].highlightPart)
        // Word without vocalized display falls back cleanly to plain word
        assertEquals("قمر", customItems[1].displayText)
        assertEquals("", customItems[1].audioPath)

        // Marking MISTAKE on a custom word adds it to Review without disturbing core progress pointer
        repository.recordSelfAssessment(customItems[0], SelfAssessmentStatus.MISTAKE)
        val afterPractice = repository.observeJourneyOverview().first()
        assertEquals("U01", afterPractice.lastUnitId)
        assertEquals("U01_S2", afterPractice.lastStageId)
        assertTrue(customItems[0].id in afterPractice.reviewItemIds)
        assertTrue(afterPractice.reviewEntries.any { it.item.id == customItems[0].id })

        // Deleting the custom unit cascades cleanly to words and review entries
        repository.deleteCustomUnit(customUnitId)
        val afterDelete = repository.observeJourneyOverview().first()
        assertTrue(afterDelete.customUnits.isEmpty())
        assertFalse(customItems[0].id in afterDelete.reviewItemIds)
        assertEquals(4, afterDelete.units.size)
    }

    @Test
    fun backupJsonValidationAndRoundTripOverwriteAndMerge() = runBlocking {
        // Seed stars, completed stage, MISTAKE assessment, review item, achievement, and custom unit
        val stage1Items = repository.getPracticeItemsForStage("U01", "U01_S1")
        repository.recordSelfAssessment(stage1Items[0], SelfAssessmentStatus.MASTERED)
        repository.recordSelfAssessment(stage1Items[1], SelfAssessmentStatus.MISTAKE)
        repository.completeStage("U01", "U01_S1")
        repository.saveCustomUnit(
            existingUnitId = null,
            title = "كلمات المدرسة",
            drafts = listOf(
                CustomWordDraft(word = "سماء", displayWord = "سَمَاء", highlightPart = "اء", ruleHint = "همزة متطرفة بعد ألف المد."),
                CustomWordDraft(word = "وردة", displayWord = "وَرْدَة")
            )
        )

        // Export & validate JSON
        val exportedPayload = repository.exportBackupPayload()
        val encodedJson = ProgressBackupSerializer.encode(exportedPayload)
        val validation = ProgressBackupSerializer.parseAndValidate(encodedJson)
        assertTrue(validation is BackupValidationResult.Valid)
        val valid = validation as BackupValidationResult.Valid
        assertEquals(JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION, valid.summary.schemaVersion)
        assertEquals(1, valid.summary.totalStars)
        assertEquals(1, valid.summary.completedStagesCount)
        assertEquals(1, valid.summary.reviewItemsCount)
        assertEquals(1, valid.summary.customUnitsCount)
        assertEquals(2, valid.summary.customWordsCount)

        // Corrupted / invalid JSON cases must all be rejected gracefully with pure Arabic messages
        val latinRegex = Regex("[A-Za-z]")
        val invalidInputs = listOf(
            "",
            "not valid json at all",
            "{}",
            """{"appId":"other_app","schemaVersion":3,"totalStars":1}""",
            """{"appId":"rihlat_al_imla","schemaVersion":99,"totalStars":1}""",
            """{"appId":"rihlat_al_imla","schemaVersion":3,"totalStars":-5}""",
            """{"appId":"rihlat_al_imla","schemaVersion":3,"practicedItems":[{"itemId":"W001","itemType":"WORD","unitId":"U01","stageId":"U01_S1","assessmentStatus":"INVALID"}]}"""
        )
        for (badJson in invalidInputs) {
            val res = ProgressBackupSerializer.parseAndValidate(badJson)
            assertTrue("Expected Invalid for input: $badJson", res is BackupValidationResult.Invalid)
            val msg = (res as BackupValidationResult.Invalid).arabicMessage
            assertTrue(msg.isNotBlank())
            assertFalse("Error message must be pure Arabic: $msg", latinRegex.containsMatchIn(msg))
        }

        // Reset DB and restore via OVERWRITE -> exact round-trip
        repository.resetAllProgress()
        val emptyOverview = repository.observeJourneyOverview().first()
        assertEquals(0, emptyOverview.totalStars)
        assertEquals(0, emptyOverview.completedStagesCount)

        repository.restoreBackupPayload(valid.payload, BackupRestoreMode.OVERWRITE)
        val restoredOverwrite = repository.observeJourneyOverview().first()
        assertEquals(1, restoredOverwrite.totalStars)
        assertEquals(1, restoredOverwrite.completedStagesCount)
        assertTrue(stage1Items[1].id in restoredOverwrite.reviewItemIds)
        assertEquals(1, restoredOverwrite.customUnits.size)
        assertEquals("كلمات المدرسة", restoredOverwrite.customUnits.first().title)
        assertEquals(2, restoredOverwrite.customUnits.first().words.size)

        val restoredMeta = database.progressDao().getJourneyMeta()
        assertEquals(JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION, restoredMeta?.schemaVersion)
        val practicedMap = database.progressDao().getPracticedItemsSnapshot().associateBy { it.itemId }
        assertEquals(SelfAssessmentStatus.MISTAKE.name, practicedMap[stage1Items[1].id]?.assessmentStatus)

        // Add additional progress (Stage 2) then restore earlier backup via MERGE -> keeps BOTH Stage 1 & Stage 2
        repository.completeStage("U01", "U01_S2")
        assertEquals(2, repository.observeJourneyOverview().first().completedStagesCount)

        repository.restoreBackupPayload(valid.payload, BackupRestoreMode.MERGE)
        val afterMerge = repository.observeJourneyOverview().first()
        assertEquals(2, afterMerge.completedStagesCount)
        assertEquals(2, afterMerge.totalStars)
        assertEquals(1, afterMerge.customUnits.size)
    }

    @Test
    fun mathLockChallengeParsesArabicAndWesternNumerals() {
        assertEquals(42, MathLockChallenge.parseArabicOrWesternInt("٤٢"))
        assertEquals(42, MathLockChallenge.parseArabicOrWesternInt("42"))
        assertEquals(24, MathLockChallenge.parseArabicOrWesternInt("  ٢٤  "))
        assertNull(MathLockChallenge.parseArabicOrWesternInt(""))
        assertNull(MathLockChallenge.parseArabicOrWesternInt("abc"))
        assertNull(MathLockChallenge.parseArabicOrWesternInt("4a"))
        val sample = MathLockChallenge(6, 7)
        assertEquals(42, sample.answer)
        assertEquals("٦ × ٧ = ؟", sample.formattedQuestion())
    }

    @Test
    fun roomMigrationFromV4ToV5PreservesAllProgressAndAddsLastPracticeMode() {
        runBlocking {
            val dbName = "test_migration_v4_to_v5_db"
            context.deleteDatabase(dbName)
            val dbFile = context.getDatabasePath(dbName)
            dbFile.parentFile?.mkdirs()

            val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `journey_meta` (
                    `id` INTEGER NOT NULL,
                    `schemaVersion` INTEGER NOT NULL,
                    `lastUnitId` TEXT NOT NULL,
                    `lastStageId` TEXT NOT NULL,
                    `totalStars` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `completed_stages` (
                    `stageId` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `completedAt` INTEGER NOT NULL,
                    `starsAwarded` INTEGER NOT NULL,
                    PRIMARY KEY(`stageId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `practiced_items` (
                    `itemId` TEXT NOT NULL,
                    `itemType` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `stageId` TEXT NOT NULL,
                    `practicedCount` INTEGER NOT NULL,
                    `lastPracticedAt` INTEGER NOT NULL,
                    `assessmentStatus` TEXT NOT NULL DEFAULT 'MASTERED',
                    PRIMARY KEY(`itemId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `review_items` (
                    `itemId` TEXT NOT NULL,
                    `itemType` TEXT NOT NULL,
                    `addedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`itemId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `achievements` (
                    `achievementId` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `description` TEXT NOT NULL,
                    `unlockedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`achievementId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `custom_units` (
                    `unitId` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    PRIMARY KEY(`unitId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `custom_words` (
                    `wordId` TEXT NOT NULL,
                    `unitId` TEXT NOT NULL,
                    `word` TEXT NOT NULL,
                    `displayWord` TEXT NOT NULL,
                    `ruleHint` TEXT,
                    `highlightPart` TEXT,
                    `customAudioPath` TEXT,
                    `sortOrder` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    PRIMARY KEY(`wordId`)
                )
                """.trimIndent()
            )
            rawDb.execSQL("CREATE INDEX IF NOT EXISTS `index_custom_words_unitId` ON `custom_words` (`unitId`)")

            // Seed v4 data (schemaVersion = 3)
            rawDb.execSQL(
                "INSERT INTO journey_meta (id, schemaVersion, lastUnitId, lastStageId, totalStars, updatedAt) VALUES (1, 3, 'U02', 'U02_S2', 5, 1700000000000)"
            )
            rawDb.execSQL(
                "INSERT INTO completed_stages (stageId, unitId, completedAt, starsAwarded) VALUES ('U01_S1', 'U01', 1700000000000, 1)"
            )
            rawDb.execSQL(
                "INSERT INTO practiced_items (itemId, itemType, unitId, stageId, practicedCount, lastPracticedAt, assessmentStatus) VALUES ('W001', 'WORD', 'U01', 'U01_S1', 2, 1700000000000, 'NEEDS_REVIEW')"
            )
            rawDb.execSQL(
                "INSERT INTO review_items (itemId, itemType, addedAt) VALUES ('W001', 'WORD', 1700000000000)"
            )
            rawDb.execSQL(
                "INSERT INTO custom_units (unitId, title, createdAt) VALUES ('CU_1', 'إملاء الأسبوع', 1700000000000)"
            )
            rawDb.execSQL(
                "INSERT INTO custom_words (wordId, unitId, word, displayWord, ruleHint, highlightPart, customAudioPath, sortOrder, createdAt) VALUES ('CW_1', 'CU_1', 'قمر', 'قَمَر', NULL, NULL, NULL, 0, 1700000000000)"
            )
            rawDb.version = 4
            rawDb.close()

            val migratedDb = Room.databaseBuilder(context, SpellingDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(
                    SpellingDatabase.MIGRATION_1_2,
                    SpellingDatabase.MIGRATION_2_3,
                    SpellingDatabase.MIGRATION_3_4,
                    SpellingDatabase.MIGRATION_4_5
                )
                .build()

            val meta = migratedDb.progressDao().getJourneyMeta()
            assertNotNull(meta)
            assertEquals(4, meta?.schemaVersion)
            assertEquals(JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION, meta?.schemaVersion)
            assertEquals(5, meta?.totalStars)
            assertEquals("U02_S2", meta?.lastStageId)

            val practiced = migratedDb.progressDao().observePracticedItems().first()
            assertEquals(1, practiced.size)
            assertEquals(SelfAssessmentStatus.NEEDS_REVIEW.name, practiced.first().assessmentStatus)
            assertEquals(PracticeInputMode.NOTEBOOK.name, practiced.first().lastPracticeMode)

            val customUnits = migratedDb.progressDao().getCustomUnitsSnapshot()
            assertEquals(1, customUnits.size)
            assertEquals("إملاء الأسبوع", customUnits.first().title)

            // Verify writing KEYBOARD practice mode works cleanly on migrated v5 DB
            val migratedRepo = SpellingRepository(CurriculumLoader(context), migratedDb.progressDao())
            val w2 = migratedRepo.getPracticeItemsForStage("U01", "U01_S1")[1]
            migratedRepo.recordSelfAssessment(w2, SelfAssessmentStatus.MASTERED, PracticeInputMode.KEYBOARD)
            assertEquals(
                PracticeInputMode.KEYBOARD.name,
                migratedDb.progressDao().getPracticedItem(w2.id)?.lastPracticeMode
            )

            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun keyboardModeDefaultsToNotebookHandlesEmptyGuardRetryToMasteredAndNoDuplicateStars() = runBlocking {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            val fakeAudio = FakeAudioController()
            val viewModel = SpellingViewModel(repository = repository, audioController = fakeAudio)

            // Start a fresh stage -> MUST default to Notebook Mode
            viewModel.startStagePractice("U01", "U01_S1")
            val initialSession = withTimeout(5000) {
                viewModel.practiceSession.first { it != null }!!
            }
            assertEquals(PracticeInputMode.NOTEBOOK, initialSession.inputMode)
            assertFalse(initialSession.isCurrentRevealed)

            // Switch to Keyboard Mode on current item without losing progress or revealing answer
            viewModel.switchPracticeMode(PracticeInputMode.KEYBOARD)
            val afterSwitch = viewModel.practiceSession.value!!
            assertEquals(PracticeInputMode.KEYBOARD, afterSwitch.inputMode)
            assertEquals(0, afterSwitch.currentIndex)
            assertFalse(afterSwitch.isCurrentRevealed)

            // Empty / whitespace submission -> gentle Arabic reminder, never marked wrong
            viewModel.onKeyboardInputChanged("   ")
            viewModel.checkKeyboardAnswer()
            val afterEmpty = viewModel.practiceSession.value!!
            assertEquals("اكتب الكلمة أولاً ثم اضغط للتحقق", afterEmpty.keyboardEmptyReminder)
            assertNull(afterEmpty.keyboardEvaluation)
            assertTrue(database.progressDao().getPracticedItemsSnapshot().isEmpty())

            // Wrong spelling ("مدرسه" instead of "مدرسة") -> MismatchedWord, zero stars deducted, retry available
            viewModel.onKeyboardInputChanged("مدرسه")
            viewModel.checkKeyboardAnswer()
            val afterMismatch = viewModel.practiceSession.value!!
            assertTrue(afterMismatch.keyboardEvaluation is KeyboardCheckResult.MismatchedWord)
            assertFalse(afterMismatch.hasUsedRetryForCurrentItem)
            assertEquals(0, repository.observeJourneyOverview().first().totalStars)

            // Retry once -> clears input -> type exact word "مدرسة" -> records MASTERED + KEYBOARD mode
            viewModel.retryKeyboardCurrentItem()
            val afterRetryClick = viewModel.practiceSession.value!!
            assertEquals("", afterRetryClick.keyboardInput)
            assertNull(afterRetryClick.keyboardEvaluation)
            assertTrue(afterRetryClick.hasUsedRetryForCurrentItem)

            viewModel.onKeyboardInputChanged("مدرسة")
            viewModel.checkKeyboardAnswer()
            val afterRetryMatch = viewModel.practiceSession.value!!
            assertTrue(afterRetryMatch.keyboardEvaluation is KeyboardCheckResult.MatchedWord)
            assertEquals(SelfAssessmentStatus.MASTERED, afterRetryMatch.currentAssessmentStatus)

            val persistedW1 = withTimeout(5000) {
                database.progressDao().observePracticedItems()
                    .first { list -> list.any { it.itemId == "W001" } }
                    .first { it.itemId == "W001" }
            }
            assertEquals(SelfAssessmentStatus.MASTERED.name, persistedW1.assessmentStatus)
            assertEquals(PracticeInputMode.KEYBOARD.name, persistedW1.lastPracticeMode)

            // Advance to item 2, type wrong spelling, choose "أضفها للمراجعة وتابع" -> records MISTAKE + Review + advances
            viewModel.continueAfterKeyboardMatch()
            assertEquals(1, viewModel.practiceSession.value!!.currentIndex)
            viewModel.onKeyboardInputChanged("مكتبه")
            viewModel.checkKeyboardAnswer()
            assertTrue(viewModel.practiceSession.value!!.keyboardEvaluation is KeyboardCheckResult.MismatchedWord)
            viewModel.addMistakeAndContinueFromKeyboard()
            assertEquals(2, viewModel.practiceSession.value!!.currentIndex)

            val persistedW2 = withTimeout(5000) {
                database.progressDao().observePracticedItems()
                    .first { list -> list.any { it.itemId == "W002" } }
                    .first { it.itemId == "W002" }
            }
            assertEquals(SelfAssessmentStatus.MISTAKE.name, persistedW2.assessmentStatus)
            assertEquals(PracticeInputMode.KEYBOARD.name, persistedW2.lastPracticeMode)

            // Complete remaining items to finish stage and verify non-duplicate stars on replay
            while (!viewModel.practiceSession.value!!.isCompleted) {
                val session = viewModel.practiceSession.value!!
                val currentItem = session.currentItem!!
                val wasLast = session.isLastItem
                viewModel.onKeyboardInputChanged(currentItem.plainText)
                viewModel.checkKeyboardAnswer()
                viewModel.continueAfterKeyboardMatch()
                if (wasLast) {
                    withTimeout(5000) {
                        viewModel.practiceSession.first { it?.isCompleted == true }
                    }
                }
            }
            assertEquals(1, repository.observeJourneyOverview().first().totalStars)

            // Starting a NEW session MUST default back to Notebook Mode, and replaying stage awards ZERO duplicate stars
            viewModel.closePracticeSession()
            viewModel.startStagePractice("U01", "U01_S1")
            val newSession = withTimeout(5000) {
                viewModel.practiceSession.first { it != null }!!
            }
            assertEquals(PracticeInputMode.NOTEBOOK, newSession.inputMode)
            val replayResult = repository.completeStage("U01", "U01_S1")
            assertFalse(replayResult.starAwarded)
            assertEquals(1, repository.observeJourneyOverview().first().totalStars)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun schemaVersionPersistsAcrossDatabaseReopen() {
        runBlocking {
            val dbName = "test_reopen_progress_db"
            context.deleteDatabase(dbName)

            val db1 = Room.databaseBuilder(context, SpellingDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(
                    SpellingDatabase.MIGRATION_1_2,
                    SpellingDatabase.MIGRATION_2_3,
                    SpellingDatabase.MIGRATION_3_4,
                    SpellingDatabase.MIGRATION_4_5
                )
                .build()
            val repo1 = SpellingRepository(CurriculumLoader(context), db1.progressDao())
            val items = repo1.getPracticeItemsForStage("U01", "U01_S1")
            repo1.recordSelfAssessment(items.first(), SelfAssessmentStatus.MISTAKE)
            repo1.completeStage("U01", "U01_S1")
            val metaBeforeClose = db1.progressDao().getJourneyMeta()
            assertNotNull(metaBeforeClose)
            assertEquals(JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION, metaBeforeClose?.schemaVersion)
            db1.close()

            // Reopen database to simulate closing & reopening the app
            val db2 = Room.databaseBuilder(context, SpellingDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(
                    SpellingDatabase.MIGRATION_1_2,
                    SpellingDatabase.MIGRATION_2_3,
                    SpellingDatabase.MIGRATION_3_4,
                    SpellingDatabase.MIGRATION_4_5
                )
                .build()
            val repo2 = SpellingRepository(CurriculumLoader(context), db2.progressDao())
            val metaAfterReopen = db2.progressDao().getJourneyMeta()
            assertEquals(JourneyMetaEntity.CURRENT_PROGRESS_SCHEMA_VERSION, metaAfterReopen?.schemaVersion)
            assertEquals(1, metaAfterReopen?.totalStars)
            val restored = repo2.observeJourneyOverview().first()
            assertEquals(1, restored.totalStars)
            assertEquals(1, restored.completedStagesCount)
            assertTrue(items.first().id in restored.reviewItemIds)
            db2.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun extensibleJsonSchemaAllowsOptionalFutureFields() {
        val moshi = com.squareup.moshi.Moshi.Builder()
            .addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
        val wordAdapter = moshi.adapter(com.example.data.model.WordItem::class.java)
        val extendedJson = """
            {
              "id": "W999",
              "word": "مفاجأة",
              "displayWord": "مُفَاجَأَة",
              "unitId": "U03",
              "stageId": "U03_S1",
              "difficulty": 2,
              "difficultyLabel": "الدرجة الثانية",
              "category": "الحياة اليومية",
              "spellingSkills": ["الهمزة المتوسطة على الألف"],
              "audio": "audio/words/W016.mp3",
              "ruleHint": "تُكتب الهمزة على الألف لأنها مفتوحة وما قبلها مفتوح.",
              "highlightPart": "أ",
              "futureParentNote": "حقل مستقبلي إضافي لا يكسر القراءة"
            }
        """.trimIndent()
        val parsed = wordAdapter.fromJson(extendedJson)
        assertNotNull(parsed)
        assertEquals("تُكتب الهمزة على الألف لأنها مفتوحة وما قبلها مفتوح.", parsed?.ruleHint)
        assertEquals("أ", parsed?.highlightPart)
        assertEquals(1, parsed?.schemaVersion)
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
