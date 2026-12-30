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
import java.util.Locale
import java.util.UUID

sealed class AudioPlaybackState {
    data object Idle : AudioPlaybackState()
    data class Playing(val itemId: String, val isSlowMode: Boolean, val usingLocalRecording: Boolean) : AudioPlaybackState()
    data class Error(val itemId: String, val message: String) : AudioPlaybackState()
}

interface DictationAudioController {
    val playbackState: StateFlow<AudioPlaybackState>
    fun play(itemId: String, audioAssetPath: String, spokenText: String, slowMode: Boolean)
    fun stop()
    fun release()
}

class AndroidDictationAudioPlayer(private val context: Context) : DictationAudioController {

    private val _playbackState = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
    override val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var ttsUnavailable = false
    private var pendingSpeak: PendingSpeak? = null

    private data class PendingSpeak(
        val itemId: String,
        val spokenText: String,
        val slowMode: Boolean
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
                            ttsReady = false
                            ttsUnavailable = true
                            pendingSpeak?.let { pending ->
                                _playbackState.value = AudioPlaybackState.Error(
                                    itemId = pending.itemId,
                                    message = "تعذر تشغيل الصوت لهذا العنصر حالياً. حاول الضغط على «إعادة المحاولة»."
                                )
                                pendingSpeak = null
                            }
                        } else {
                            ttsReady = true
                            ttsUnavailable = false
                            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                                override fun onStart(utteranceId: String?) = Unit

                                override fun onDone(utteranceId: String?) {
                                    _playbackState.value = AudioPlaybackState.Idle
                                }

                                @Deprecated("Deprecated in Java")
                                override fun onError(utteranceId: String?) {
                                    val currentId = (_playbackState.value as? AudioPlaybackState.Playing)?.itemId ?: ""
                                    _playbackState.value = AudioPlaybackState.Error(
                                        itemId = currentId,
                                        message = "تعذر تشغيل النطق الصوتي الآن. حاول الضغط على «إعادة المحاولة»."
                                    )
                                }

                                override fun onError(utteranceId: String?, errorCode: Int) {
                                    val currentId = (_playbackState.value as? AudioPlaybackState.Playing)?.itemId ?: ""
                                    _playbackState.value = AudioPlaybackState.Error(
                                        itemId = currentId,
                                        message = "تعذر تشغيل النطق الصوتي الآن. حاول الضغط على «إعادة المحاولة»."
                                    )
                                }
                            })
                            pendingSpeak?.let { pending ->
                                pendingSpeak = null
                                speakWithTts(pending.itemId, pending.spokenText, pending.slowMode)
                            }
                        }
                    }
                } else {
                    ttsReady = false
                    ttsUnavailable = true
                }
            }
        } catch (_: Exception) {
            ttsReady = false
            ttsUnavailable = true
        }
    }

    override fun play(itemId: String, audioAssetPath: String, spokenText: String, slowMode: Boolean) {
        stopMediaOnly()
        runCatching { tts?.stop() }

        val resolvedAsset = resolveExistingAssetPath(audioAssetPath)
        if (resolvedAsset != null) {
            val started = playLocalAsset(itemId, resolvedAsset, spokenText, slowMode)
            if (started) return
        }

        fallbackToTts(itemId, spokenText, slowMode)
    }

    private fun fallbackToTts(itemId: String, spokenText: String, slowMode: Boolean) {
        if (ttsReady) {
            speakWithTts(itemId, spokenText, slowMode)
        } else if (ttsUnavailable) {
            _playbackState.value = AudioPlaybackState.Error(
                itemId = itemId,
                message = "تعذر تشغيل التسجيل الصوتي حالياً. تأكد من رفع مستوى الصوت ثم اضغط «إعادة المحاولة»."
            )
        } else {
            pendingSpeak = PendingSpeak(itemId, spokenText, slowMode)
            _playbackState.value = AudioPlaybackState.Playing(
                itemId = itemId,
                isSlowMode = slowMode,
                usingLocalRecording = false
            )
        }
    }

    private fun resolveExistingAssetPath(primaryPath: String): String? {
        if (primaryPath.isBlank()) return null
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

    private fun playLocalAsset(
        itemId: String,
        assetPath: String,
        fallbackText: String,
        slowMode: Boolean
    ): Boolean {
        return try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                context.assets.openFd(assetPath).use { afd ->
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                setOnPreparedListener { mp ->
                    runCatching {
                        mp.playbackParams = PlaybackParams().setSpeed(if (slowMode) 0.76f else 1.0f)
                    }
                    _playbackState.value = AudioPlaybackState.Playing(
                        itemId = itemId,
                        isSlowMode = slowMode,
                        usingLocalRecording = true
                    )
                    mp.start()
                }
                setOnCompletionListener {
                    _playbackState.value = AudioPlaybackState.Idle
                    stopMediaOnly()
                }
                setOnErrorListener { _, _, _ ->
                    stopMediaOnly()
                    fallbackToTts(itemId, fallbackText, slowMode)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
            true
        } catch (_: Exception) {
            stopMediaOnly()
            false
        }
    }

    private fun speakWithTts(itemId: String, spokenText: String, slowMode: Boolean) {
        val engine = tts
        if (engine == null) {
            _playbackState.value = AudioPlaybackState.Error(
                itemId = itemId,
                message = "محرك النطق غير جاهز حالياً. يرجى إعادة المحاولة."
            )
            return
        }
        try {
            engine.setSpeechRate(if (slowMode) 0.62f else 0.84f)
            engine.setPitch(1.02f)
            _playbackState.value = AudioPlaybackState.Playing(
                itemId = itemId,
                isSlowMode = slowMode,
                usingLocalRecording = false
            )
            val result = engine.speak(
                spokenText,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "dictation_${itemId}_${UUID.randomUUID()}"
            )
            if (result == TextToSpeech.ERROR) {
                _playbackState.value = AudioPlaybackState.Error(
                    itemId = itemId,
                    message = "تعذر تشغيل النطق العربي الآن. حاول مرة أخرى."
                )
            }
        } catch (_: Exception) {
            _playbackState.value = AudioPlaybackState.Error(
                itemId = itemId,
                message = "تعذر تشغيل النطق العربي الآن. حاول مرة أخرى."
            )
        }
    }

    private fun stopMediaOnly() {
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayer = null
    }

    override fun stop() {
        pendingSpeak = null
        stopMediaOnly()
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
