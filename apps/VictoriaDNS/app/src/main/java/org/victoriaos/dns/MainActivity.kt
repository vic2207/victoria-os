package org.victoriaos.dns

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusView: TextView
    private lateinit var customHostSubtitle: TextView

    private val prefs by lazy { getSharedPreferences("victoria_dns_prefs", Context.MODE_PRIVATE) }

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
            addCard(root, label, if (host.isNotEmpty()) host else "Режим: $mode", surfaceDark, textPrimary, textMuted) {
                applyDns(mode, host)
            }
        }

        val savedCustom = prefs.getString("custom_host", "") ?: ""
        customHostSubtitle = addCard(
            root,
            "Власний DoT-сервер",
            if (savedCustom.isNotEmpty()) savedCustom else "Натисни, щоб вказати хост",
            surfaceDark,
            accent,
            textMuted
        ) {
            showCustomHostDialog()
        }

        setContentView(root)
        refreshStatus()
    }

    private fun addCard(
        parent: LinearLayout,
        titleText: String,
        subtitleText: String,
        bgColor: Int,
        titleColor: Int,
        subColor: Int,
        onClick: () -> Unit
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
            setOnClickListener { onClick() }
        }

        val labelView = TextView(this).apply {
            text = titleText
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(titleColor)
        }

        val subView = TextView(this).apply {
            text = subtitleText
            textSize = 13f
            setTextColor(subColor)
            setPadding(0, 6, 0, 0)
        }

        card.addView(labelView)
        card.addView(subView)
        parent.addView(card)
        return subView
    }

    private fun showCustomHostDialog() {
        val input = EditText(this).apply {
            hint = "наприклад, dns.quad9.net"
            setText(prefs.getString("custom_host", "") ?: "")
            setSingleLine(true)
        }

        AlertDialog.Builder(this)
            .setTitle("Власний DoT-сервер")
            .setView(input)
            .setPositiveButton("Зберегти") { _, _ ->
                val host = input.text.toString().trim()
                if (host.isNotEmpty()) {
                    prefs.edit().putString("custom_host", host).apply()
                    customHostSubtitle.text = host
                    applyDns("hostname", host)
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun applyDns(mode: String, host: String) {
        Settings.Global.putString(contentResolver, "private_dns_mode", mode)
        if (mode == "hostname" && host.isNotEmpty()) {
            Settings.Global.putString(contentResolver, "private_dns_specifier", host)
            prefs.edit().putString("last_host", host).apply()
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
