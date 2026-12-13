package com.zerocade.whodunit.services

import android.content.Context
import android.media.MediaPlayer
import com.zerocade.whodunit.R

class MusicPlayerManager(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var enabled: Boolean = true
    private var inForeground: Boolean = false

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
        syncPlayback()
    }

    fun onForeground() {
        inForeground = true
        syncPlayback()
    }

    fun onBackground() {
        inForeground = false
        pauseSafely()
    }

    private fun syncPlayback() {
        if (enabled && inForeground) {
            startSafely()
        } else {
            pauseSafely()
        }
    }

    private fun startSafely() {
        runCatching {
            val mp = mediaPlayer ?: MediaPlayer.create(appContext, R.raw.bgm_detective_lounge)?.apply {
                isLooping = true
                setVolume(0.38f, 0.38f)
            }?.also { mediaPlayer = it }
            if (mp != null && !mp.isPlaying) {
                mp.start()
            }
        }
    }

    private fun pauseSafely() {
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.pause()
            }
        }
    }

    fun release() {
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
            mediaPlayer = null
        }
    }
}
