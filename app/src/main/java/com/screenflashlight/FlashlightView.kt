package com.screenflashlight

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class FlashlightView : AppCompatActivity() {

    private val clickTimestamps = mutableListOf<Long>()
    private var isFlashlightOn = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        val layoutParams = window.attributes
        layoutParams.screenBrightness = 1.0f
        window.attributes = layoutParams

        setContentView(R.layout.activity_flashlight)

        val container = findViewById<FrameLayout>(R.id.flashlightContainer)
        val color = intent.getIntExtra("COLOR", Color.WHITE)
        container.setBackgroundColor(color)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            val currentTime = System.currentTimeMillis()
            clickTimestamps.add(currentTime)

            while (clickTimestamps.isNotEmpty() && currentTime - clickTimestamps.first() > 1000) {
                clickTimestamps.removeAt(0)
            }

            if (clickTimestamps.size >= 3) {
                clickTimestamps.clear()
                stopFlashlight()
                return true
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun stopFlashlight() {
        isFlashlightOn = false
        getSharedPreferences("prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("is_on", false).apply()
        FlashlightService.stop(this)
        finish()
    }

    override fun onBackPressed() {
        // Игнорируем кнопку "Назад"
    }
}