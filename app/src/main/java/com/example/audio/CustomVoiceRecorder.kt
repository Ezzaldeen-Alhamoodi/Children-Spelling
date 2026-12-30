package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

sealed class VoiceRecordingState {
    data object Idle : VoiceRecordingState()
    data class Recording(val wordId: String, val outputPath: String) : VoiceRecordingState()
    data class Error(val message: String) : VoiceRecordingState()
}

class CustomVoiceRecorder(private val context: Context) {

    private val _state = MutableStateFlow<VoiceRecordingState>(VoiceRecordingState.Idle)
    val state: StateFlow<VoiceRecordingState> = _state.asStateFlow()

    private var recorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    private var currentWordId: String? = null

    fun customAudioDir(): File {
        val dir = File(context.filesDir, "custom_audio")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun startRecording(wordId: String): Boolean {
        cancelRecording()
        val safeId = wordId.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val outputFile = File(customAudioDir(), "${safeId}_${System.currentTimeMillis()}.m4a")
        return try {
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context.applicationContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            currentOutputFile = outputFile
            currentWordId = wordId
            _state.value = VoiceRecordingState.Recording(wordId, outputFile.absolutePath)
            true
        } catch (_: Exception) {
            runCatching { outputFile.delete() }
            cleanupRecorder()
            _state.value = VoiceRecordingState.Error(
                "تعذر بدء التسجيل الصوتي على هذا الجهاز. سيُستخدم النطق الآلي العربي تلقائياً."
            )
            false
        }
    }

    fun stopRecording(): String? {
        val activeRecorder = recorder ?: return null
        val file = currentOutputFile
        return try {
            activeRecorder.stop()
            cleanupRecorder()
            _state.value = VoiceRecordingState.Idle
            if (file != null && file.exists() && file.length() > 0L) {
                file.absolutePath
            } else {
                runCatching { file?.delete() }
                null
            }
        } catch (_: Exception) {
            runCatching { file?.delete() }
            cleanupRecorder()
            _state.value = VoiceRecordingState.Error(
                "التسجيل قصير جداً أو تعذر حفظه. حاول التسجيل مرة أخرى."
            )
            null
        }
    }

    fun cancelRecording() {
        val activeRecorder = recorder
        val file = currentOutputFile
        if (activeRecorder != null) {
            runCatching { activeRecorder.stop() }
        }
        cleanupRecorder()
        runCatching { file?.delete() }
        _state.value = VoiceRecordingState.Idle
    }

    fun deleteAudioFile(path: String?) {
        if (path.isNullOrBlank()) return
        val file = File(path)
        val audioRoot = customAudioDir().canonicalPath
        runCatching {
            if (file.canonicalPath.startsWith(audioRoot) && file.exists()) {
                file.delete()
            }
        }
    }

    fun clearError() {
        if (_state.value is VoiceRecordingState.Error) {
            _state.value = VoiceRecordingState.Idle
        }
    }

    private fun cleanupRecorder() {
        recorder?.let { mr ->
            runCatching { mr.reset() }
            runCatching { mr.release() }
        }
        recorder = null
        currentOutputFile = null
        currentWordId = null
    }

    fun release() {
        cancelRecording()
    }
}
