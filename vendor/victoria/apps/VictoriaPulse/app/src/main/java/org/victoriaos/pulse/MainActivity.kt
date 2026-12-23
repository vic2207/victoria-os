package org.victoriaos.pulse

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = tempTenths / 10.0

        val memInfo = ActivityManager.MemoryInfo()
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        am.getMemoryInfo(memInfo)
        val ramFreeMb = memInfo.availMem / (1024 * 1024)
        val ramTotalMb = memInfo.totalMem / (1024 * 1024)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val storageFreeGb = (statFs.availableBytes / (1024.0 * 1024.0 * 1024.0))

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }

        val info = TextView(this).apply {
            textSize = 18f
            text = buildString {
                appendLine("VictoriaPulse")
                appendLine()
                appendLine("Батарея: $level%")
                appendLine("Температура: $tempC °C")
                appendLine("ОЗП вільно: $ramFreeMb / $ramTotalMb МБ")
                appendLine("Сховище вільно: %.2f ГБ".format(storageFreeGb))
            }
        }

        root.addView(info)
        setContentView(root)
    }
}
