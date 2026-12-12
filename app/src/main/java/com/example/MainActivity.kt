package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AudioController
import com.example.audio.BirthdayAudioManager
import com.example.ui.BirthdayScreen
import com.example.ui.BirthdayViewModel
import com.example.ui.GiftStage
import com.example.ui.theme.BirthdayBoxTheme

class MainActivity : ComponentActivity() {
    private lateinit var audioController: AudioController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        audioController = BirthdayAudioManager(applicationContext)

        setContent {
            BirthdayBoxTheme {
                val viewModel: BirthdayViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                LaunchedEffect(uiState.isMusicPlaying) {
                    audioController.setBackgroundMusicPlaying(uiState.isMusicPlaying)
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> audioController.onForeground()
                            Lifecycle.Event.ON_PAUSE -> audioController.onBackground()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                BirthdayScreen(
                    uiState = uiState,
                    onBoxTapped = {
                        if (uiState.stage == GiftStage.CLOSED) {
                            audioController.playBoxOpenSfx()
                            viewModel.onBoxTapped()
                        }
                    },
                    onMoreConfetti = viewModel::onMoreConfetti,
                    onReplay = viewModel::onReplay,
                    onToggleMusic = viewModel::onToggleMusic,
                )
            }
        }
    }

    override fun onDestroy() {
        if (::audioController.isInitialized) {
            audioController.release()
        }
        super.onDestroy()
    }
}
