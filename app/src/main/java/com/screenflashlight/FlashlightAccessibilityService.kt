package com.screenflashlight

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class FlashlightAccessibilityService : AccessibilityService() {

    private val clickTimestamps = mutableListOf<Long>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event?.action != KeyEvent.ACTION_DOWN) return false

        val keyCode = event.keyCode
        if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return false
        }

        val currentTime = System.currentTimeMillis()
        clickTimestamps.add(currentTime)

        // Удаляем нажатия старше 1 секунды
        while (clickTimestamps.isNotEmpty() && currentTime - clickTimestamps.first() > 1000) {
            clickTimestamps.removeAt(0)
        }

        // Если 3 нажатия за 1 секунду
        if (clickTimestamps.size >= 3) {
            clickTimestamps.clear()
            handler.post { toggleFlashlight() }
            return true // Поглощаем событие
        }

        return false
    }

    private fun toggleFlashlight() {
        val prefs = getSharedPreferences("prefs", Context.MODE_PRIVATE)
        val color = prefs.getInt("color", Color.WHITE)
        val wasOn = prefs.getBoolean("is_on", false)

        if (wasOn) {
            prefs.edit().putBoolean("is_on", false).apply()
            FlashlightService.stop(this)
            
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        } else {
            prefs.edit().putBoolean("is_on", true).apply()
            FlashlightService.start(this)
            
            val intent = Intent(this, FlashlightView::class.java)
            intent.putExtra("COLOR", color)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }
    }
}
