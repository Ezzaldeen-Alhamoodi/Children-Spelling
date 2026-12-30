package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

sealed class AudioPlaybackState {
    data object Idle : AudioPlaybackState()
    data class Playing(val itemId: String, val isSlowMode: Boolean, val usingLocalRecording: Boolean) : AudioPlaybackState()
    data class Error(val itemId: String, val message: String) : AudioPlaybackState()
}

interface DictationAudioController {
    val playbackState: StateFlow<AudioPlaybackState>
    fun play(itemId: String, audioAssetPath: String, spokenText: String, slowMode: Boolean)
    fun speakFeedback(phrase: String, speechRate: Float = 0.96f) {}
    fun stopFeedback() {}
    fun stop()
    fun release()
}

class AndroidDictationAudioPlayer(private val context: Context) : DictationAudioController {

    companion object {
        const val NORMAL_PLAYBACK_SPEED = 1.0f
        const val SLOW_PLAYBACK_SPEED = 0.75f

        const val BOTH_AUDIO_UNAVAILABLE_MESSAGE =
            "تعذر تشغيل الصوت حالياً لعدم توفر التسجيل المحلي أو النطق العربي على الجهاز. يمكنك تفعيل النطق العربي في إعدادات الجهاز ثم الضغط على «إعادة المحاولة»."

        fun speedForMode(slowMode: Boolean): Float =
            if (slowMode) SLOW_PLAYBACK_SPEED else NORMAL_PLAYBACK_SPEED
    }

    private val _playbackState = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
    override val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private val playbackGeneration = AtomicLong(0L)
    private val playerLock = Any()

    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var ttsUnavailable = false
    private var pendingSpeak: PendingSpeak? = null
    private var pendingFeedbackSpeak: PendingFeedbackSpeak? = null
    private var activeUtteranceId: String? = null
    private var activeFeedbackUtteranceId: String? = null

    private data class PendingSpeak(
        val generation: Long,
        val itemId: String,
        val spokenText: String,
        val slowMode: Boolean
    )

    private data class PendingFeedbackSpeak(
        val generation: Long,
        val phrase: String,
        val speechRate: Float
    )

    init {
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts
                    if (engine != null) {
                        val candidateTags = listOf("ar-SA", "ar-EG", "ar-AE", "ar-XA", "ar")
                        var selectedOk = false
                        for (tag in candidateTags) {
                            val res = engine.setLanguage(Locale.forLanguageTag(tag))
                            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                                selectedOk = true
                                break
                            }
                        }
                        if (!selectedOk) {
                            val arabicVoice = runCatching {
                                engine.voices?.firstOrNull { it.locale?.language == "ar" }
                            }.getOrNull()
                            if (arabicVoice != null) {
                                engine.voice = arabicVoice
                                selectedOk = true
                            }
                        }

                        if (!selectedOk) {
                            markTtsUnavailableAndFailPending()
                        } else {
                            ttsReady = true
                            ttsUnavailable = false
                            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                                override fun onStart(utteranceId: String?) = Unit

                                override fun onDone(utteranceId: String?) {
                                    if (utteranceId != null && utteranceId == activeUtteranceId) {
                                        _playbackState.value = AudioPlaybackState.Idle
                                    }
                                }

                                @Deprecated("Deprecated in Java")
                                override fun onError(utteranceId: String?) {
                                    if (utteranceId != null && utteranceId == activeUtteranceId) {
                                        val currentId = (_playbackState.value as? AudioPlaybackState.Playing)?.itemId ?: ""
                                        _playbackState.value = AudioPlaybackState.Error(
                                            itemId = currentId,
                                            message = BOTH_AUDIO_UNAVAILABLE_MESSAGE
                                        )
                                    }
                                }

                                override fun onError(utteranceId: String?, errorCode: Int) {
                                    if (utteranceId != null && utteranceId == activeUtteranceId) {
                                        val currentId = (_playbackState.value as? AudioPlaybackState.Playing)?.itemId ?: ""
                                        _playbackState.value = AudioPlaybackState.Error(
                                            itemId = currentId,
                                            message = BOTH_AUDIO_UNAVAILABLE_MESSAGE
                                        )
                                    }
                                }
                            })
                            val (pending, pendingFeedback) = synchronized(playerLock) {
                                val current = pendingSpeak
                                val currentFb = pendingFeedbackSpeak
                                pendingSpeak = null
                                pendingFeedbackSpeak = null
                                current to currentFb
                            }
                            if (pending != null && pending.generation == playbackGeneration.get()) {
                                speakWithTts(pending.generation, pending.itemId, pending.spokenText, pending.slowMode)
                            } else if (pendingFeedback != null && pendingFeedback.generation == playbackGeneration.get()) {
                                speakFeedbackWithTts(pendingFeedback.generation, pendingFeedback.phrase, pendingFeedback.speechRate)
                            }
                        }
                    } else {
                        markTtsUnavailableAndFailPending()
                    }
                } else {
                    markTtsUnavailableAndFailPending()
                }
            }
        } catch (_: Exception) {
            markTtsUnavailableAndFailPending()
        }
    }

    private fun markTtsUnavailableAndFailPending() {
        ttsReady = false
        ttsUnavailable = true
        val pending = synchronized(playerLock) {
            val current = pendingSpeak
            pendingSpeak = null
            pendingFeedbackSpeak = null
            current
        }
        if (pending != null && pending.generation == playbackGeneration.get()) {
            _playbackState.value = AudioPlaybackState.Error(
                itemId = pending.itemId,
                message = BOTH_AUDIO_UNAVAILABLE_MESSAGE
            )
        }
    }

    internal fun hasLocalAudioAsset(audioAssetPath: String): Boolean {
        return resolveExistingLocalFile(audioAssetPath) != null ||
            resolveExistingAssetPath(audioAssetPath) != null
    }

    override fun play(itemId: String, audioAssetPath: String, spokenText: String, slowMode: Boolean) {
        val generation = playbackGeneration.incrementAndGet()
        synchronized(playerLock) {
            pendingSpeak = null
            pendingFeedbackSpeak = null
            activeUtteranceId = null
            activeFeedbackUtteranceId = null
            stopMediaOnlyLocked()
        }
        runCatching { tts?.stop() }

        // 1) Support private custom voice recordings stored in context.filesDir/custom_audio/
        val customFile = resolveExistingLocalFile(audioAssetPath)
        if (customFile != null) {
            val started = playLocalFile(generation, itemId, customFile, spokenText, slowMode)
            if (started) return
        }

        // 2) Support bundled core curriculum MP3 assets (Units 1–4 and any future bundled recordings)
        val resolvedAsset = resolveExistingAssetPath(audioAssetPath)
        if (resolvedAsset != null) {
            val started = playLocalAsset(generation, itemId, resolvedAsset, spokenText, slowMode)
            if (started) return
        }

        // 3) Seamless, silent fallback to on-device Arabic TextToSpeech (Units 5–8 and custom words)
        fallbackToTts(generation, itemId, spokenText, slowMode)
    }

    private fun resolveExistingLocalFile(path: String): File? {
        if (path.isBlank()) return null
        val cleaned = if (path.startsWith("file://")) path.removePrefix("file://") else path
        if (!cleaned.startsWith("/")) return null
        val file = File(cleaned)
        return if (file.exists() && file.isFile && file.length() > 0L) file else null
    }

    private fun fallbackToTts(generation: Long, itemId: String, spokenText: String, slowMode: Boolean) {
        if (generation != playbackGeneration.get()) return
        if (ttsReady) {
            speakWithTts(generation, itemId, spokenText, slowMode)
        } else if (ttsUnavailable) {
            _playbackState.value = AudioPlaybackState.Error(
                itemId = itemId,
                message = BOTH_AUDIO_UNAVAILABLE_MESSAGE
            )
        } else {
            synchronized(playerLock) {
                if (generation != playbackGeneration.get()) return
                pendingSpeak = PendingSpeak(generation, itemId, spokenText, slowMode)
            }
            _playbackState.value = AudioPlaybackState.Playing(
                itemId = itemId,
                isSlowMode = slowMode,
                usingLocalRecording = false
            )
        }
    }

    private fun resolveExistingAssetPath(primaryPath: String): String? {
        if (primaryPath.isBlank() || primaryPath.startsWith("/") || primaryPath.startsWith("file://")) {
            return null
        }
        val candidates = buildList {
            add(primaryPath)
            val dotIdx = primaryPath.lastIndexOf('.')
            if (dotIdx > 0) {
                val base = primaryPath.substring(0, dotIdx)
                add("$base.wav")
                add("$base.ogg")
                add("$base.m4a")
            }
        }
        for (candidate in candidates) {
            try {
                context.assets.openFd(candidate).close()
                return candidate
            } catch (_: Exception) {
                // Check next candidate extension
            }
        }
        return null
    }

    private fun playLocalFile(
        generation: Long,
        itemId: String,
        file: File,
        fallbackText: String,
        slowMode: Boolean
    ): Boolean {
        return prepareAndPlayMediaPlayer(
            generation = generation,
            itemId = itemId,
            fallbackText = fallbackText,
            slowMode = slowMode
        ) { mp ->
            mp.setDataSource(file.absolutePath)
        }
    }

    private fun playLocalAsset(
        generation: Long,
        itemId: String,
        assetPath: String,
        fallbackText: String,
        slowMode: Boolean
    ): Boolean {
        return prepareAndPlayMediaPlayer(
            generation = generation,
            itemId = itemId,
            fallbackText = fallbackText,
            slowMode = slowMode
        ) { mp ->
            context.assets.openFd(assetPath).use { afd ->
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
        }
    }

    private fun prepareAndPlayMediaPlayer(
        generation: Long,
        itemId: String,
        fallbackText: String,
        slowMode: Boolean,
        configureSource: (MediaPlayer) -> Unit
    ): Boolean {
        val speed = speedForMode(slowMode)
        var createdPlayer: MediaPlayer? = null
        return try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                configureSource(this)
                setOnPreparedListener { mp ->
                    if (generation != playbackGeneration.get()) {
                        releasePlayerSafely(mp)
                        return@setOnPreparedListener
                    }
                    runCatching {
                        val params = runCatching { mp.playbackParams }.getOrElse { PlaybackParams() }
                        params.speed = speed
                        mp.playbackParams = params
                    }
                    if (generation != playbackGeneration.get()) {
                        releasePlayerSafely(mp)
                        return@setOnPreparedListener
                    }
                    _playbackState.value = AudioPlaybackState.Playing(
                        itemId = itemId,
                        isSlowMode = slowMode,
                        usingLocalRecording = true
                    )
                    runCatching {
                        if (!mp.isPlaying) {
                            mp.start()
                        }
                    }.onFailure {
                        synchronized(playerLock) {
                            if (mediaPlayer === mp) {
                                stopMediaOnlyLocked()
                            } else {
                                releasePlayerSafely(mp)
                            }
                        }
                        fallbackToTts(generation, itemId, fallbackText, slowMode)
                    }
                }
                setOnCompletionListener { mp ->
                    synchronized(playerLock) {
                        if (mediaPlayer === mp) {
                            stopMediaOnlyLocked()
                        } else {
                            releasePlayerSafely(mp)
                        }
                    }
                    if (generation == playbackGeneration.get()) {
                        _playbackState.value = AudioPlaybackState.Idle
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    synchronized(playerLock) {
                        if (mediaPlayer === mp) {
                            stopMediaOnlyLocked()
                        } else {
                            releasePlayerSafely(mp)
                        }
                    }
                    if (generation == playbackGeneration.get()) {
                        fallbackToTts(generation, itemId, fallbackText, slowMode)
                    }
                    true
                }
            }
            createdPlayer = player
            synchronized(playerLock) {
                if (generation != playbackGeneration.get()) {
                    releasePlayerSafely(player)
                    return true
                }
                stopMediaOnlyLocked()
                mediaPlayer = player
            }
            player.prepareAsync()
            true
        } catch (_: Exception) {
            createdPlayer?.let { releasePlayerSafely(it) }
            synchronized(playerLock) {
                stopMediaOnlyLocked()
            }
            false
        }
    }

    private fun speakWithTts(generation: Long, itemId: String, spokenText: String, slowMode: Boolean) {
        if (generation != playbackGeneration.get()) return
        val engine = tts
        if (engine == null) {
            _playbackState.value = AudioPlaybackState.Error(
                itemId = itemId,
                message = BOTH_AUDIO_UNAVAILABLE_MESSAGE
            )
            return
        }
        try {
            val speed = speedForMode(slowMode)
            engine.setSpeechRate(speed)
            engine.setPitch(1.0f)
            val utteranceId = "dictation_${generation}_${itemId}_${UUID.randomUUID()}"
            activeUtteranceId = utteranceId
            _playbackState.value = AudioPlaybackState.Playing(
                itemId = itemId,
                isSlowMode = slowMode,
                usingLocalRecording = false
            )
            val result = engine.speak(
                spokenText,
                TextToSpeech.QUEUE_FLUSH,
                null,
                utteranceId
            )
            if (result == TextToSpeech.ERROR && generation == playbackGeneration.get()) {
                _playbackState.value = AudioPlaybackState.Error(
                    itemId = itemId,
                    message = BOTH_AUDIO_UNAVAILABLE_MESSAGE
                )
            }
        } catch (_: Exception) {
            if (generation == playbackGeneration.get()) {
                _playbackState.value = AudioPlaybackState.Error(
                    itemId = itemId,
                    message = BOTH_AUDIO_UNAVAILABLE_MESSAGE
                )
            }
        }
    }

    private fun releasePlayerSafely(mp: MediaPlayer) {
        runCatching {
            if (mp.isPlaying) mp.stop()
        }
        runCatching { mp.reset() }
        runCatching { mp.release() }
    }

    private fun stopMediaOnlyLocked() {
        mediaPlayer?.let { mp ->
            releasePlayerSafely(mp)
        }
        mediaPlayer = null
    }

    override fun speakFeedback(phrase: String, speechRate: Float) {
        val cleanPhrase = phrase.trim()
        if (cleanPhrase.isEmpty()) return
        val generation = playbackGeneration.incrementAndGet()
        synchronized(playerLock) {
            pendingSpeak = null
            pendingFeedbackSpeak = null
            activeUtteranceId = null
            activeFeedbackUtteranceId = null
            stopMediaOnlyLocked()
        }
        runCatching { tts?.stop() }
        _playbackState.value = AudioPlaybackState.Idle

        if (ttsReady) {
            speakFeedbackWithTts(generation, cleanPhrase, speechRate)
        } else if (!ttsUnavailable) {
            synchronized(playerLock) {
                if (generation == playbackGeneration.get()) {
                    pendingFeedbackSpeak = PendingFeedbackSpeak(generation, cleanPhrase, speechRate)
                }
            }
        }
    }

    private fun speakFeedbackWithTts(generation: Long, phrase: String, speechRate: Float) {
        if (generation != playbackGeneration.get()) return
        val engine = tts ?: return
        runCatching {
            engine.setSpeechRate(speechRate.coerceIn(0.75f, 1.15f))
            engine.setPitch(1.05f)
            val utteranceId = "feedback_${generation}_${UUID.randomUUID()}"
            activeFeedbackUtteranceId = utteranceId
            engine.speak(
                phrase,
                TextToSpeech.QUEUE_FLUSH,
                null,
                utteranceId
            )
        }
    }

    override fun stopFeedback() {
        val hasFeedbackActive = synchronized(playerLock) {
            val active = pendingFeedbackSpeak != null || activeFeedbackUtteranceId != null
            pendingFeedbackSpeak = null
            activeFeedbackUtteranceId = null
            active
        }
        if (hasFeedbackActive) {
            playbackGeneration.incrementAndGet()
            runCatching { tts?.stop() }
        }
    }

    override fun stop() {
        playbackGeneration.incrementAndGet()
        synchronized(playerLock) {
            pendingSpeak = null
            pendingFeedbackSpeak = null
            activeUtteranceId = null
            activeFeedbackUtteranceId = null
            stopMediaOnlyLocked()
        }
        runCatching { tts?.stop() }
        _playbackState.value = AudioPlaybackState.Idle
    }

    override fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }
}
