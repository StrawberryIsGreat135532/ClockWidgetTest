package com.example.clockwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            bindZone(context, views, R.id.zone_hour, "H", 101)
            bindZone(context, views, R.id.zone_colon, ":", 102)
            bindZone(context, views, R.id.zone_minute, "M", 103)
            bindZone(context, views, R.id.zone_date, "D", 104)
            appWidgetManager.updateAppWidget(id, views)
        }
    }

    private fun bindZone(
        context: Context,
        views: RemoteViews,
        viewId: Int,
        zone: String,
        requestCode: Int
    ) {
        val intent = Intent(context, TapReceiver::class.java).apply {
            action = "com.example.clockwidget.ACTION_TAP_ZONE"
            putExtra("EXTRA_ZONE", zone)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(viewId, pending)
    }

    companion object {
        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val comp = ComponentName(context, ClockWidgetProvider::class.java)
            val ids = mgr.getAppWidgetIds(comp)
            ClockWidgetProvider().onUpdate(context, mgr, ids)
        }
    }
}
