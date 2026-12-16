package com.varunlegend.vplayer

import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null

    private lateinit var playerView: PlayerView
    private lateinit var videoTitle: TextView
    private lateinit var selectVideo: Button
    private lateinit var fullscreenButton: Button

    private var isFullscreen = false

    private val videoPicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            uri?.let {
                playVideo(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView = findViewById(R.id.playerView)
        videoTitle = findViewById(R.id.videoTitle)
        selectVideo = findViewById(R.id.selectVideo)
        fullscreenButton = findViewById(R.id.fullscreenButton)

        initializePlayer()

        selectVideo.setOnClickListener {
            videoPicker.launch(arrayOf("video/*"))
        }

        fullscreenButton.setOnClickListener {
            toggleFullscreen()
        }
    }

    private fun initializePlayer() {
        player = ExoPlayer.Builder(this).build()
        playerView.player = player
    }

    private fun playVideo(uri: Uri) {
        player?.apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            play()
        }

        videoTitle.text = "Video Playing"
    }

    private fun toggleFullscreen() {
        isFullscreen = !isFullscreen

        requestedOrientation = if (isFullscreen) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
