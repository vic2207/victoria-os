package org.victoriaos.pulse

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.os.BatteryManager
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var batteryValue: TextView
    private lateinit var chargeStateValue: TextView
    private lateinit var tempValue: TextView
    private lateinit var ramValue: TextView
    private lateinit var storageValue: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateMetrics()
            handler.postDelayed(this, 2000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val bgDark = Color.parseColor("#121517")
        val surfaceDark = Color.parseColor("#1C2024")
        val textPrimary = Color.parseColor("#E6EAED")
        val textMuted = Color.parseColor("#8E9AA3")
        val accent = Color.parseColor("#52829E")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgDark)
            setPadding(48, 72, 48, 48)
        }

        val title = TextView(this).apply {
            text = "VictoriaPulse"
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accent)
            setPadding(0, 0, 0, 8)
        }

        val subtitle = TextView(this).apply {
            text = "Локальний монітор системи (без інтернету)"
            textSize = 14f
            setTextColor(textMuted)
            setPadding(0, 0, 0, 48)
        }

        root.addView(title)
        root.addView(subtitle)

        batteryValue = createMetricCard(root, "Батарея", surfaceDark, textMuted, textPrimary)
        chargeStateValue = createMetricCard(root, "Стан живлення", surfaceDark, textMuted, accent)
        tempValue = createMetricCard(root, "Температура батареї", surfaceDark, textMuted, textPrimary)
        ramValue = createMetricCard(root, "Оперативна пам'ять (вільно)", surfaceDark, textMuted, textPrimary)
        storageValue = createMetricCard(root, "Сховище (вільно)", surfaceDark, textMuted, textPrimary)

        setContentView(root)
    }

    private fun createMetricCard(
        parent: LinearLayout,
        label: String,
        bgColor: Int,
        labelColor: Int,
        valueColor: Int
    ): TextView {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
            setPadding(40, 32, 40, 32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 24
            }
        }

        val labelView = TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(labelColor)
            setPadding(0, 0, 0, 8)
        }

        val valueView = TextView(this).apply {
            text = "—"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(valueColor)
        }

        card.addView(labelView)
        card.addView(valueView)
        parent.addView(card)
        return valueView
    }

    private fun updateMetrics() {
        val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = tempTenths / 10.0

        val chargeText = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Заряджається"
            BatteryManager.BATTERY_STATUS_FULL -> "Повна"
            BatteryManager.BATTERY_STATUS_DISCHARGING,
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Від батареї"
            else -> "Невідомо"
        }

        val memInfo = ActivityManager.MemoryInfo()
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        am.getMemoryInfo(memInfo)
        val ramFreeMb = memInfo.availMem / (1024 * 1024)
        val ramTotalMb = memInfo.totalMem / (1024 * 1024)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val storageFreeGb = statFs.availableBytes / (1024.0 * 1024.0 * 1024.0)

        batteryValue.text = "$level%"
        chargeStateValue.text = chargeText
        tempValue.text = "%.1f °C".format(tempC)
        ramValue.text = "$ramFreeMb / $ramTotalMb МБ"
        storageValue.text = "%.2f ГБ".format(storageFreeGb)
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }
}
