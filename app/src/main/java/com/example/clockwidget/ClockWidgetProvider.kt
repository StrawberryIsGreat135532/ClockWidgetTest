package com.example.clockwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class ClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            bindZone(context, views, R.id.zone_hour, "H", 301)
            bindZone(context, views, R.id.zone_colon, "C", 302)
            bindZone(context, views, R.id.zone_minute, "M", 303)
            bindZone(context, views, R.id.zone_date, "D", 304)
            appWidgetManager.updateAppWidget(appWidgetId, views)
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
            action = TapReceiver.ACTION_TAP_ZONE
            putExtra(TapReceiver.EXTRA_ZONE, zone)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(viewId, pendingIntent)
    }
}
