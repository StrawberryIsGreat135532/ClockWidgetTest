package com.example.clockwidget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class TapReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val zone = intent.getStringExtra("EXTRA_ZONE") ?: return
        val prefs = context.getSharedPreferences("tap_code", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lastTap = prefs.getLong("last_tap", 0L)

        var seq = if (now - lastTap > 3500L) "" else prefs.getString("seq", "") ?: ""
        seq += zone

        val secret = "HDMH"
        if (seq == secret) {
            seq = ""
            onSecretTriggered(context)
        } else if (!secret.startsWith(seq)) {
            seq = if (secret.startsWith(zone)) zone else ""
        }

        prefs.edit()
            .putLong("last_tap", now)
            .putString("seq", seq)
            .apply()
    }

    private fun onSecretTriggered(context: Context) {
        Log.d("ClockWidget", "Secret sequence matched")
        val intent = Intent(context, SecretInputActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(intent)
    }
}
