package com.screenflashlight

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class FlashlightView : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Флаги для работы поверх экрана блокировки и удержания экрана включенным
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        // Максимальная яркость
        val layoutParams = window.attributes
        layoutParams.screenBrightness = 1.0f
        window.attributes = layoutParams

        setContentView(R.layout.activity_flashlight)

        val container = findViewById<FrameLayout>(R.id.flashlightContainer)
        val color = intent.getIntExtra("COLOR", Color.WHITE)
        container.setBackgroundColor(color)
    }

    override fun onBackPressed() {
        // Игнорируем кнопку "Назад", чтобы случайно не выключить
    }
}
