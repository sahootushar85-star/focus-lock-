
package com.tushar.focuslock

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private var timer: CountDownTimer? = null
    private var selectedMinutes = 30L
    private var remainingMillis = 30L * 60 * 1000
    private lateinit var timerText: TextView
    private lateinit var statusText: TextView

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(Color.rgb(12, 18, 15))
        }

        fun addText(text: String, size: Float, color: Int) =
            TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(12), dp(8), dp(12))
                root.addView(this)
            }

        addText("FOCUS LOCK", 30f, Color.rgb(100, 230, 150))
        addText("Your study time starts now", 16f, Color.WHITE)

        timerText = addText("30:00", 54f, Color.WHITE)
        statusText = addText("Ready to focus", 16f, Color.LTGRAY)

        addText("Choose your focus duration", 17f, Color.WHITE)

        val choices = LinearLayout(this).apply {
            gravity = Gravity.CENTER
        }

        listOf(30L, 60L, 120L, 180L, 240L).forEach { minutes ->
            val button = Button(this).apply {
                text = when (minutes) {
                    30L -> "30m"
                    60L -> "1h"
                    120L -> "2h"
                    180L -> "3h"
                    else -> "4h"
                }
                setOnClickListener {
                    timer?.cancel()
                    timer = null
                    selectedMinutes = minutes
                    remainingMillis = minutes * 60 * 1000
                    updateTimer()
                    statusText.text = "Ready to focus"
                }
            }
            choices.addView(button)
        }

        root.addView(choices)

        val start = Button(this).apply {
            text = "START FOCUS"
            setOnClickListener { startTimer() }
        }

        val pause = Button(this).apply {
            text = "PAUSE"
            setOnClickListener {
                timer?.cancel()
                timer = null
                statusText.text = "Paused"
            }
        }

        val reset = Button(this).apply {
            text = "RESET"
            setOnClickListener {
                timer?.cancel()
                timer = null
                remainingMillis = selectedMinutes * 60 * 1000
                updateTimer()
                statusText.text = "Ready to focus"
            }
        }

        root.addView(start)
        root.addView(pause)
        root.addView(reset)

        addText(
            "For stronger app distraction control, " +
            "turn on Focus Mode in Android Digital Wellbeing. " +
            "Emergency calling remains available.",
            14f,
            Color.LTGRAY
        )

        setContentView(root)
    }

    private fun startTimer() {
        if (timer != null || remainingMillis <= 0) return

        statusText.text = "Focus session running"

        timer = object : CountDownTimer(remainingMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                updateTimer()
            }

            override fun onFinish() {
                timer = null
                remainingMillis = 0
                updateTimer()
                statusText.text = "Focus session completed!"
            }
        }.start()
    }

    private fun updateTimer() {
        val minutes = remainingMillis / 60000
        val seconds = (remainingMillis / 1000) % 60
        timerText.text = String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
