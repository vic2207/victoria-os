package org.victoriaos.dns

import android.content.Context
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class DnsTileService : TileService() {

    private val fallbackHost = "dns.adguard-dns.com"

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val mode = Settings.Global.getString(contentResolver, "private_dns_mode") ?: "opportunistic"
        if (mode == "hostname") {
            Settings.Global.putString(contentResolver, "private_dns_mode", "off")
        } else {
            val prefs = getSharedPreferences("victoria_dns_prefs", Context.MODE_PRIVATE)
            val savedHost = prefs.getString("last_host", null)
                ?.takeIf { it.isNotBlank() }
                ?: fallbackHost
            Settings.Global.putString(contentResolver, "private_dns_mode", "hostname")
            Settings.Global.putString(contentResolver, "private_dns_specifier", savedHost)
        }
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val mode = Settings.Global.getString(contentResolver, "private_dns_mode") ?: "opportunistic"
        if (mode == "hostname") {
            val host = Settings.Global.getString(contentResolver, "private_dns_specifier") ?: "Увімкнено"
            tile.state = Tile.STATE_ACTIVE
            tile.subtitle = host
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.subtitle = "Вимкнено"
        }
        tile.updateTile()
    }
}
