package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R

interface AudioController {
    fun playBoxOpenSfx()
    fun setBackgroundMusicPlaying(playing: Boolean)
    fun onForeground()
    fun onBackground()
    fun release()
}

class BirthdayAudioManager(context: Context) : AudioController {
    private val appContext = context.applicationContext

    private var soundPool: SoundPool? = null
    private var openSfxId: Int = 0
    private var openSfxLoaded: Boolean = false

    private var bgmPlayer: MediaPlayer? = null
    private var shouldPlayBgm: Boolean = true
    private var isInForeground: Boolean = true

    init {
        initSoundPool()
        initBackgroundPlayer()
    }

    private fun initSoundPool() {
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(attrs)
                .build()
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0 && sampleId == openSfxId) {
                    openSfxLoaded = true
                }
            }
            openSfxId = pool.load(appContext, R.raw.sfx_box_open, 1)
            soundPool = pool
        }
    }

    private fun initBackgroundPlayer() {
        runCatching {
            val player = MediaPlayer.create(appContext, R.raw.bgm_happy_birthday)
            if (player != null) {
                player.isLooping = true
                player.setVolume(0.55f, 0.55f)
                bgmPlayer = player
                if (shouldPlayBgm && isInForeground) {
                    player.start()
                }
            }
        }
    }

    override fun playBoxOpenSfx() {
        runCatching {
            val pool = soundPool ?: return
            if (openSfxLoaded && openSfxId != 0) {
                pool.play(openSfxId, 0.95f, 0.95f, 1, 0, 1.0f)
            }
        }
    }

    override fun setBackgroundMusicPlaying(playing: Boolean) {
        shouldPlayBgm = playing
        syncPlaybackState()
    }

    override fun onForeground() {
        isInForeground = true
        syncPlaybackState()
    }

    override fun onBackground() {
        isInForeground = false
        runCatching {
            if (bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
        }
    }

    private fun syncPlaybackState() {
        runCatching {
            val player = bgmPlayer ?: return
            if (shouldPlayBgm && isInForeground) {
                if (!player.isPlaying) {
                    player.start()
                }
            } else if (player.isPlaying) {
                player.pause()
            }
        }
    }

    override fun release() {
        runCatching {
            bgmPlayer?.stop()
            bgmPlayer?.release()
            bgmPlayer = null
        }
        runCatching {
            soundPool?.release()
            soundPool = null
        }
    }
}
