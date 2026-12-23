package org.victoriaos.dns

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusView: TextView

    private val modes = listOf(
        Triple("Безпечний (AdGuard DNS)", "hostname", "dns.adguard-dns.com"),
        Triple("Сімейний (AdGuard Family)", "hostname", "family.adguard-dns.com"),
        Triple("Автоматично (система)", "opportunistic", ""),
        Triple("Вимкнено", "off", "")
    )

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
            text = "VictoriaDNS"
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accent)
            setPadding(0, 0, 0, 8)
        }

        statusView = TextView(this).apply {
            textSize = 14f
            setTextColor(textMuted)
            setPadding(0, 0, 0, 48)
        }

        root.addView(title)
        root.addView(statusView)

        modes.forEach { (label, mode, host) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(surfaceDark)
                setPadding(40, 32, 40, 32)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 24
                }
                setOnClickListener {
                    applyDns(mode, host)
                }
            }

            val labelText = TextView(this).apply {
                text = label
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(textPrimary)
            }

            val subText = TextView(this).apply {
                text = if (host.isNotEmpty()) host else "Режим: $mode"
                textSize = 13f
                setTextColor(textMuted)
                setPadding(0, 6, 0, 0)
            }

            card.addView(labelText)
            card.addView(subText)
            root.addView(card)
        }

        setContentView(root)
        refreshStatus()
    }

    private fun applyDns(mode: String, host: String) {
        Settings.Global.putString(contentResolver, "private_dns_mode", mode)
        if (mode == "hostname" && host.isNotEmpty()) {
            Settings.Global.putString(contentResolver, "private_dns_specifier", host)
        }
        refreshStatus()
    }

    private fun refreshStatus() {
        val currentMode = Settings.Global.getString(contentResolver, "private_dns_mode") ?: "opportunistic"
        val currentHost = Settings.Global.getString(contentResolver, "private_dns_specifier") ?: ""
        statusView.text = if (currentMode == "hostname" && currentHost.isNotEmpty()) {
            "Активно: $currentHost"
        } else {
            "Поточний режим: $currentMode"
        }
    }
}
