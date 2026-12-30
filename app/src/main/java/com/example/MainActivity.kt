package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AndroidDictationAudioPlayer
import com.example.audio.CustomVoiceRecorder
import com.example.data.local.CurriculumLoader
import com.example.data.local.db.SpellingDatabase
import com.example.data.repository.SpellingRepository
import com.example.ui.SpellingApp
import com.example.ui.theme.RihlatAlImlaTheme
import com.example.viewmodel.SpellingViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContext = applicationContext
        val database = SpellingDatabase.getInstance(appContext)
        val curriculumLoader = CurriculumLoader(appContext)
        val repository = SpellingRepository(
            curriculumLoader = curriculumLoader,
            progressDao = database.progressDao()
        )

        setContent {
            RihlatAlImlaTheme {
                val spellingViewModel: SpellingViewModel = viewModel(
                    factory = SpellingViewModel.Factory(
                        repository = repository,
                        audioControllerFactory = { AndroidDictationAudioPlayer(appContext) },
                        voiceRecorderFactory = { CustomVoiceRecorder(appContext) }
                    )
                )
                SpellingApp(viewModel = spellingViewModel)
            }
        }
    }
}
