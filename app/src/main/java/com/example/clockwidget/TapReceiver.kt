package com.example.clockwidget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class TapReceiver : BroadcastReceiver() {

    private val secretSequence = "HDMH" // Change pattern: H=hour, C=colon, M=minute, D=date

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_TAP_ZONE) return
        val zone = intent.getStringExtra(EXTRA_ZONE) ?: return

        val prefs = context.getSharedPreferences("tap_unlock", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lastTap = prefs.getLong("last_tap", 0L)

        var seq = if (now - lastTap > 3500L) "" else prefs.getString("seq", "").orEmpty()
        seq += zone

        if (seq == secretSequence) {
            prefs.edit().putLong("last_tap", 0L).putString("seq", "").apply()
            onUnlock(context)
            return
        }

        if (!secretSequence.startsWith(seq)) {
            seq = if (secretSequence.startsWith(zone)) zone else ""
        }

        prefs.edit().putLong("last_tap", now).putString("seq", seq).apply()
    }

    private fun onUnlock(context: Context) {
        val target = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(target)
    }

    companion object {
        const val ACTION_TAP_ZONE = "com.example.clockwidget.ACTION_TAP_ZONE"
        const val EXTRA_ZONE = "EXTRA_ZONE"
    }
}
