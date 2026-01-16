package com.example.finals

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.widget.EditText
import android.content.Intent
import android.widget.ImageButton
import android.media.MediaPlayer

class NamePage : ComponentActivity() {

    private var bgMusic: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_name)

        val editName = findViewById<EditText>(R.id.editName)
        val btnEnter = findViewById<ImageButton>(R.id.btnEnter)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        startBackgroundMusic()

        editName.setSingleLine(true)
        editName.maxLines = 1
        editName.setOnEditorActionListener { _, _, _ -> true }

        btnEnter.setOnClickListener {
            val myName = editName.text.toString().trim()

            val main = Intent(this, MainGame::class.java)
            main.putExtra("username", myName)
            stopBackgroundMusic()
            startActivity(main)
        }

        btnBack.setOnClickListener {
            stopBackgroundMusic()
            finish()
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
