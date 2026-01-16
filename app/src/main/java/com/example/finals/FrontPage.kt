package com.example.finals

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.content.Intent
import android.widget.ImageButton
import android.media.MediaPlayer

class FrontPage : ComponentActivity() {

    private var bgMusic: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_front)

        val btnPlay = findViewById<ImageButton>(R.id.btnPlay)
        val btnQuit = findViewById<ImageButton>(R.id.btnQuit)

        startBackgroundMusic()

        btnPlay.setOnClickListener {
            val name = Intent(this, NamePage::class.java)
            startActivity(name)
        }

        btnQuit.setOnClickListener {
            finishAffinity()
        }
    }

    private fun startBackgroundMusic() {
        bgMusic = MediaPlayer.create(this, R.raw.bg_music)
        bgMusic?.isLooping = true
        bgMusic?.setVolume(0.4f, 0.4f)
        bgMusic?.start()
    }

    private fun stopBackgroundMusic() {
        bgMusic?.stop()
        bgMusic?.release()
        bgMusic = null
    }

    override fun onPause() {
        super.onPause()
        bgMusic?.pause()
    }

    override fun onResume() {
        super.onResume()
        bgMusic?.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopBackgroundMusic()
    }
}
