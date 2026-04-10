package com.example.mp3player

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var playStopButton: Button
    private lateinit var currentTimeText: TextView
    private lateinit var totalTimeText: TextView
    private lateinit var progressBar: SeekBar
    private lateinit var trackNameText: TextView

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var updateSeekBarRunnable: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupMediaPlayer()
        setupListeners()
        setupUpdateRunnable()
    }

    private fun initViews() {
        playStopButton = findViewById(R.id.playStopButton)
        currentTimeText = findViewById(R.id.currentTime)
        totalTimeText = findViewById(R.id.totalTime)
        progressBar = findViewById(R.id.progressBar)
        trackNameText = findViewById(R.id.trackName)
    }

    private fun setupMediaPlayer() {
        try {
            val audioFile = resources.openRawResourceFd(R.raw.adept_black_veins)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(audioFile.fileDescriptor, audioFile.startOffset, audioFile.length)
                audioFile.close()
                prepare()
            }

            val totalDuration = mediaPlayer?.duration ?: 0
            totalTimeText.text = formatTime(totalDuration)
            progressBar.max = totalDuration

        } catch (e: IOException) {
            e.printStackTrace()
            currentTimeText.text = "Файл не найден"
            totalTimeText.text = "Ошибка"
        }
    }

    private fun setupListeners() {
        playStopButton.setOnClickListener {
            if (isPlaying) {
                pauseMusic()
            } else {
                playMusic()
            }
        }

        progressBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(progress)
                    currentTimeText.text = formatTime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        mediaPlayer?.setOnCompletionListener {
            stopMusic()
            playStopButton.text = "▶"
            progressBar.progress = 0
            currentTimeText.text = "00:00"
        }
    }

    private fun setupUpdateRunnable() {
        updateSeekBarRunnable = Runnable {
            mediaPlayer?.let { mp ->
                if (isPlaying) {
                    val currentPosition = mp.currentPosition
                    progressBar.progress = currentPosition
                    currentTimeText.text = formatTime(currentPosition)
                    handler.postDelayed(updateSeekBarRunnable, 1000)
                }
            }
        }
    }

    private fun playMusic() {
        mediaPlayer?.start()
        isPlaying = true
        playStopButton.text = "⏸"
        handler.post(updateSeekBarRunnable)
    }

    private fun pauseMusic() {
        mediaPlayer?.pause()
        isPlaying = false
        playStopButton.text = "▶"
        handler.removeCallbacks(updateSeekBarRunnable)
    }

    private fun stopMusic() {
        mediaPlayer?.stop()
        isPlaying = false
        playStopButton.text = "▶"
        handler.removeCallbacks(updateSeekBarRunnable)

        try {
            mediaPlayer?.prepare()
            mediaPlayer?.seekTo(0)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun formatTime(milliseconds: Int): String {
        val seconds = (milliseconds / 1000) % 60
        val minutes = (milliseconds / (1000 * 60)) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateSeekBarRunnable)
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onPause() {
        super.onPause()
        if (isPlaying) {
            pauseMusic()
        }
    }
}