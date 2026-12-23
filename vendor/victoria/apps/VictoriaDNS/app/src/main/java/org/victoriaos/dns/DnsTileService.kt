package org.victoriaos.dns

import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class DnsTileService : TileService() {

    private val defaultHost = "dns.adguard-dns.com"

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
            Settings.Global.putString(contentResolver, "private_dns_mode", "hostname")
            Settings.Global.putString(contentResolver, "private_dns_specifier", defaultHost)
        }
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val mode = Settings.Global.getString(contentResolver, "private_dns_mode") ?: "opportunistic"
        if (mode == "hostname") {
            tile.state = Tile.STATE_ACTIVE
            tile.subtitle = "Увімкнено"
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.subtitle = "Вимкнено"
        }
        tile.updateTile()
    }
}
