package com.screenflashlight

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnToggle: Button
    private lateinit var radioGroupColor: RadioGroup
    private lateinit var tvStatus: TextView
    private lateinit var btnTest: Button
    private lateinit var btnEnableAccessibility: Button

    private var isFlashlightOn = false
    private var selectedColor = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnToggle = findViewById(R.id.btnToggle)
        radioGroupColor = findViewById(R.id.radioGroupColor)
        tvStatus = findViewById(R.id.tvStatus)
        btnTest = findViewById(R.id.btnTest)
        btnEnableAccessibility = findViewById(R.id.btnEnableAccessibility)

        setupListeners()
        loadState()
        updateUI()
    }

    override fun onResume() {
        super.onResume()
        loadState()
        updateUI()
    }

    private fun setupListeners() {
        btnToggle.setOnClickListener { toggleFlashlight() }

        radioGroupColor.setOnCheckedChangeListener { _, checkedId ->
            selectedColor = when (checkedId) {
                R.id.radioWhite -> Color.WHITE
                R.id.radioRed -> Color.RED
                R.id.radioGreen -> Color.GREEN
                else -> Color.WHITE
            }
            saveColor()
        }

        btnTest.setOnClickListener {
            if (isFlashlightOn) stopFlashlight() else startFlashlight()
        }

        btnEnableAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Найдите 'Экран-фонарик' в списке и включите", Toast.LENGTH_LONG).show()
        }
    }

    private fun toggleFlashlight() {
        if (isFlashlightOn) stopFlashlight() else startFlashlight()
    }

    private fun startFlashlight() {
        if (!isAccessibilityServiceEnabled()) {
            Toast.makeText(this, "Сначала включите Службу доступности!", Toast.LENGTH_LONG).show()
            btnEnableAccessibility.performClick()
            return
        }
        isFlashlightOn = true
        saveState()
        
        val intent = Intent(this, FlashlightView::class.java)
        intent.putExtra("COLOR", selectedColor)
        startActivity(intent)
        updateUI()
    }

    private fun stopFlashlight() {
        isFlashlightOn = false
        saveState()
        FlashlightService.stop(this)
        updateUI()
    }

    private fun updateUI() {
        btnToggle.text = if (isFlashlightOn) getString(R.string.btn_toggle_off) else getString(R.string.btn_toggle_on)
        tvStatus.text = if (isFlashlightOn) getString(R.string.status_on) else getString(R.string.status_off)
        
        btnEnableAccessibility.visibility = if (isAccessibilityServiceEnabled()) {
            android.view.View.GONE
        } else {
            android.view.View.VISIBLE
        }
    }

    private fun saveColor() {
        getSharedPreferences("prefs", Context.MODE_PRIVATE).edit().putInt("color", selectedColor).apply()
    }

    private fun saveState() {
        getSharedPreferences("prefs", Context.MODE_PRIVATE).edit().putBoolean("is_on", isFlashlightOn).apply()
    }

    private fun loadState() {
        val prefs = getSharedPreferences("prefs", Context.MODE_PRIVATE)
        isFlashlightOn = prefs.getBoolean("is_on", false)
        selectedColor = prefs.getInt("color", Color.WHITE)
        
        when (selectedColor) {
            Color.RED -> radioGroupColor.check(R.id.radioRed)
            Color.GREEN -> radioGroupColor.check(R.id.radioGreen)
            else -> radioGroupColor.check(R.id.radioWhite)
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC)
        return enabledServices.any { it.resolveInfo.serviceInfo.packageName == packageName }
    }
}
