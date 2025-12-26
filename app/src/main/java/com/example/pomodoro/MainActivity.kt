package com.example.pomodoro

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.media.MediaPlayer

class MainActivity : AppCompatActivity(), View.OnClickListener {

    private var timerThread: Thread? = null
    private var timeRemaining = 25 * 60
    @Volatile private var isRunning = false
    private var notificationPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val startBtn = findViewById<Button>(R.id.startBtn)
        startBtn?.setOnClickListener(this)

        val resetBtn = findViewById<Button>(R.id.resetBtn)
        resetBtn?.setOnClickListener(this)

        val stopMusicBtn = findViewById<Button>(R.id.stopMusicBtn)
        stopMusicBtn?.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.startBtn -> {
                stopMusic()
                if (!isRunning) {
                    startTimer()
                } else {
                    pauseTimer()
                }
            }
            R.id.resetBtn -> {
                resetTimer()
            }
            R.id.stopMusicBtn -> {
                stopMusic()
                val stopMusicBtn = findViewById<Button>(R.id.stopMusicBtn)
                stopMusicBtn?.visibility = View.GONE
            }
        }
    }

    private fun startTimer() {

        val minutesInput = findViewById<EditText>(R.id.minutesInput)
        val minutes = minutesInput?.text.toString().toIntOrNull() ?: 25

        if (timeRemaining == 25 * 60 || timeRemaining == 0) {
            timeRemaining = minutes * 60
        }

        isRunning = true

        val startBtn = findViewById<Button>(R.id.startBtn)
        startBtn?.text = "Pause ⏸"
        startBtn?.setBackgroundResource(R.drawable.button_pause)

        minutesInput?.isEnabled = false

        timerThread = Thread {
            while (timeRemaining > 0 && isRunning) {
                runOnUiThread {
                    updateTimerDisplay()
                }

                try {
                    Thread.sleep(1000)
                } catch (e: InterruptedException) {
                    break
                }

                if (isRunning) {
                    timeRemaining--
                }
            }

            runOnUiThread {
                if (timeRemaining == 0) {
                    val timerText = findViewById<TextView>(R.id.timerText)
                    timerText?.text = "00:00"

                    val encouragementText = findViewById<TextView>(R.id.encouragementText)
                    encouragementText?.text = getString(R.string.msg_complete)

                    playCompletionSound()
                }

                val startBtn = findViewById<Button>(R.id.startBtn)
                if (timeRemaining == 0) {
                    startBtn?.text = getString(R.string.btn_start)
                } else {
                    startBtn?.text = "Resume ▶"
                }
                startBtn?.setBackgroundResource(R.drawable.button_start)

                minutesInput?.isEnabled = true
                isRunning = false
            }

            timerThread = null
        }
        timerThread?.start()
    }

    private fun pauseTimer() {
        isRunning = false
        timerThread?.interrupt()
    }

    private fun updateTimerDisplay() {
        val hours = timeRemaining / 3600
        val minutes = (timeRemaining % 3600) / 60
        val seconds = timeRemaining % 60

        val timeString = if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }

        val timerText = findViewById<TextView>(R.id.timerText)
        timerText?.text = timeString
    }

    private fun resetTimer() {
        isRunning = false
        timerThread?.interrupt()

        Thread.sleep(100)
        timerThread = null

        val minutesInput = findViewById<EditText>(R.id.minutesInput)
        val minutes = minutesInput?.text.toString().toIntOrNull() ?: 25
        timeRemaining = minutes * 60

        updateTimerDisplay()

        val startBtn = findViewById<Button>(R.id.startBtn)
        startBtn?.text = getString(R.string.btn_start)
        startBtn?.setBackgroundResource(R.drawable.button_start)

        val encouragementText = findViewById<TextView>(R.id.encouragementText)
        encouragementText?.text = getString(R.string.msg_focus)

        minutesInput?.isEnabled = true
    }

    private fun playCompletionSound() {
        try {
            notificationPlayer?.release()

            notificationPlayer = MediaPlayer.create(this, R.raw.cute)
            notificationPlayer?.start()

            val stopMusicBtn = findViewById<Button>(R.id.stopMusicBtn)
            stopMusicBtn?.visibility = View.VISIBLE

            notificationPlayer?.setOnCompletionListener {
                it.release()
                notificationPlayer = null
                stopMusicBtn?.visibility = View.GONE
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    private fun stopMusic() {
        try {
            if (notificationPlayer?.isPlaying == true) {
                notificationPlayer?.stop()
            }
            notificationPlayer?.release()
            notificationPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}