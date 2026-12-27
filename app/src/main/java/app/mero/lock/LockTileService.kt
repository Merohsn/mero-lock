package app.mero.lock

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class LockTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.let { tile ->
            tile.state = Tile.STATE_INACTIVE
            tile.label = getString(R.string.tile_label)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = if (Locker.isAdminActive(this)) {
                    getString(R.string.tile_ready)
                } else {
                    getString(R.string.tile_needs_admin)
                }
            }
            tile.updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        if (!Locker.lock(this)) {
            val intent = Locker.adminIntent(this)
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivityAndCollapse(intent)
        }
    }
}
