package com.example.clockwidget

import android.app.PendingIntent
import android.app.admin.DevicePolicyManager
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.UserManager
import android.widget.RemoteViews

class WorkClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action == ACTION_TOGGLE_WORK_APPS) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val currentlyHidden = prefs.getBoolean(KEY_HIDDEN_STATE, false)
            val nextHidden = !currentlyHidden

            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val adminComponent = ComponentName(context, WorkClockWidgetProvider::class.java)

            val appliedToSystem = try {
                // Only succeeds if this package is an active profile owner / admin in that user.
                if (dpm.isAdminActive(adminComponent)) {
                    TARGET_PACKAGES.forEach { pkg ->
                        dpm.setApplicationHidden(adminComponent, pkg, nextHidden)
                    }
                    true
                } else {
                    false
                }
            } catch (_: SecurityException) {
                false
            }

            prefs.edit()
                .putBoolean(KEY_HIDDEN_STATE, nextHidden)
                .putBoolean(KEY_LAST_APPLIED, appliedToSystem)
                .apply()

            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(adminComponent)
            onUpdate(context, manager, ids)
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        val isManaged = userManager.isManagedProfile

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hiddenState = prefs.getBoolean(KEY_HIDDEN_STATE, false)
        val lastApplied = prefs.getBoolean(KEY_LAST_APPLIED, false)

        val views = RemoteViews(context.packageName, R.layout.widget_work_clock)
        val statusText = when {
            !isManaged -> "Personal profile (no Work policy)"
            lastApplied -> if (hiddenState) "Work apps: hidden" else "Work apps: visible"
            else -> "Work profile (needs DPC/admin)"
        }

        views.setTextViewText(R.id.profile_status, statusText)
        views.setTextViewText(
            R.id.toggle_button,
            if (hiddenState) "Show Work Apps" else "Hide Work Apps"
        )

        val toggleIntent = Intent(context, WorkClockWidgetProvider::class.java).apply {
            action = ACTION_TOGGLE_WORK_APPS
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(context, 0, toggleIntent, pendingFlags)
        views.setOnClickPendingIntent(R.id.toggle_button, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        const val ACTION_TOGGLE_WORK_APPS = "com.example.workclock.ACTION_TOGGLE_WORK_APPS"
        private const val PREFS_NAME = "work_clock_prefs"
        private const val KEY_HIDDEN_STATE = "hidden_state"
        private const val KEY_LAST_APPLIED = "last_applied"

        // Replace with exact package names you intend to manage if running as a DPC.
        private val TARGET_PACKAGES = listOf(
            "com.example.targetapp"
        )
    }
}
