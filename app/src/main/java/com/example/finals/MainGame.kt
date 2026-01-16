package com.example.finals

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlin.random.Random

class MainGame : AppCompatActivity() {

    private lateinit var imgTrash: ImageView
    private lateinit var btnLeft: ImageButton
    private lateinit var btnRight: ImageButton
    private lateinit var btnThrow: ImageButton
    private lateinit var btnBack: ImageButton
    private lateinit var tvFeedback: TextView
    private lateinit var hearts: Array<ImageView>

    private var position = 1
    private var currentTrashIndex = 0
    private var playerName: String = "Player"
    private var hasStarted = false
    private var lives = 3

    private var canMove = true
    private val moveCooldown = 200L

    private val random = Random(System.currentTimeMillis())

    private val trashImages = intArrayOf(
        R.drawable.trash_banana,
        R.drawable.trash_plastic,
        R.drawable.trash_bottle,
        R.drawable.trash_apple,
        R.drawable.trash_battery,
        R.drawable.trash_box,
        R.drawable.trash_utensils,
        R.drawable.trash_can,
        R.drawable.trash_flower,
        R.drawable.trash_wood
    )

    private val trashTypes = arrayOf(
        "biodegradable",
        "non-biodegradable",
        "recyclable",
        "biodegradable",
        "non-biodegradable",
        "recyclable",
        "non-biodegradable",
        "recyclable",
        "biodegradable",
        "biodegradable"
    )

    private var correctSound: MediaPlayer? = null
    private var wrongSound: MediaPlayer? = null
    private var bgMusic: MediaPlayer? = null
    private var idleAnimator: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imgTrash = findViewById(R.id.imgTrash)
        btnLeft = findViewById(R.id.btnLeft)
        btnRight = findViewById(R.id.btnRight)
        btnThrow = findViewById(R.id.btnThrow)
        btnBack = findViewById(R.id.btnBack)
        tvFeedback = findViewById(R.id.tvFeedback)

        hearts = arrayOf(
            findViewById(R.id.heart1),
            findViewById(R.id.heart2),
            findViewById(R.id.heart3)
        )

        playerName = intent.getStringExtra("username") ?: "Player"
        tvFeedback.text = "Welcome, $playerName! Ready to sort some trash?"

        correctSound = MediaPlayer.create(this, R.raw.correct)
        wrongSound = MediaPlayer.create(this, R.raw.wrong)

        bgMusic = MediaPlayer.create(this, R.raw.bg_music)
        bgMusic?.isLooping = true
        bgMusic?.setVolume(0.4f, 0.4f)
        bgMusic?.start()

        loadNewTrash()
        startIdleAnimation()

        btnLeft.setOnClickListener {
            if (!hasStarted) hideWelcomeMessage()
            moveLeft()
        }

        btnRight.setOnClickListener {
            if (!hasStarted) hideWelcomeMessage()
            moveRight()
        }

        btnThrow.setOnClickListener {
            if (!hasStarted) hideWelcomeMessage()
            throwTrash()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun hideWelcomeMessage() {
        hasStarted = true
        tvFeedback.animate().alpha(0f).setDuration(500).start()
    }

    // -------- Movement Logic with Cooldown --------
    private fun moveLeft() {
        if (canMove && position > 0) {
            canMove = false
            position--
            moveToPosition(position)
            Handler(Looper.getMainLooper()).postDelayed({ canMove = true }, moveCooldown)
        }
    }

    private fun moveRight() {
        if (canMove && position < 2) {
            canMove = false
            position++
            moveToPosition(position)
            Handler(Looper.getMainLooper()).postDelayed({ canMove = true }, moveCooldown)
        }
    }

    private fun moveToPosition(pos: Int) {
        val targetX = when (pos) {
            0 -> -360f
            1 -> 0f
            2 -> 360f
            else -> 0f
        }

        imgTrash.animate().cancel()
        ObjectAnimator.ofFloat(imgTrash, "translationX", targetX).apply {
            duration = 200
            start()
        }
    }
    // ----------------------------------------------

    private fun throwTrash() {
        stopIdleAnimation()
        val originalY = imgTrash.translationY
        val fallDistance = originalY + 430f

        ObjectAnimator.ofFloat(imgTrash, "translationY", originalY, fallDistance).apply {
            duration = 1000
            interpolator = AccelerateInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    checkAnswer()
                }
            })
            start()
        }
    }

    private fun checkAnswer() {
        val correctBin = trashTypes[currentTrashIndex]
        val chosenBin = getBinName(position)

        if (correctBin == chosenBin) {
            correctSound?.start()
            showFeedback("✅ Correct, $playerName!", R.color.white, isCorrect = true)
        } else {
            wrongSound?.start()
            lives--
            updateLives()
            showFeedback("❌ Wrong! It goes to $correctBin bin.", R.color.white, isCorrect = false)
        }
    }

    private fun updateLives() {
        for (i in hearts.indices) {
            hearts[i].setImageResource(if (i < lives) R.drawable.heart_full else R.drawable.heart_empty)
        }

        if (lives <= 0) {
            showGameOverDialog()
        }
    }

    private fun showFeedback(message: String, color: Int, isCorrect: Boolean) {
        tvFeedback.text = message
        tvFeedback.setTextColor(ContextCompat.getColor(this, color))
        tvFeedback.alpha = 0f
        tvFeedback.scaleX = 0.8f
        tvFeedback.scaleY = 0.8f

        tvFeedback.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(250)
            .withEndAction {
                tvFeedback.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .setStartDelay(1000)
                    .withEndAction {
                        resetTrashPosition()
                        if (lives > 0) {
                            loadNewTrash()
                            startIdleAnimation()
                        }
                    }
                    .start()
            }
            .start()
    }

    private fun showGameOverDialog() {
        AlertDialog.Builder(this)
            .setTitle("💀 Game Over")
            .setMessage("You’ve run out of lives, $playerName!")
            .setCancelable(false)
            .setPositiveButton("Play Again") { _, _ ->
                lives = 3
                updateLives()
                resetTrashPosition()
                loadNewTrash()
                startIdleAnimation()
            }
            .setNegativeButton("Exit") { _, _ ->
                finish()
            }
            .show()
    }

    private fun loadNewTrash() {
        currentTrashIndex = random.nextInt(trashImages.size)
        imgTrash.setImageResource(trashImages[currentTrashIndex])
    }

    private fun getBinName(pos: Int): String {
        return when (pos) {
            0 -> "biodegradable"
            1 -> "non-biodegradable"
            2 -> "recyclable"
            else -> ""
        }
    }

    private fun resetTrashPosition() {
        position = 1
        imgTrash.translationX = 0f
        imgTrash.translationY = 0f
    }

    private fun startIdleAnimation() {
        idleAnimator = ObjectAnimator.ofFloat(imgTrash, "translationY", 0f, -25f, 0f).apply {
            duration = 1200
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.RESTART
            interpolator = LinearInterpolator()
            start()
        }
    }

    private fun stopIdleAnimation() {
        idleAnimator?.takeIf { it.isRunning }?.cancel()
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
        correctSound?.release()
        wrongSound?.release()
        bgMusic?.release()
        bgMusic = null
        stopIdleAnimation()
    }
}
