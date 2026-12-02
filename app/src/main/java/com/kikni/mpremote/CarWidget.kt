package com.kikni.mpremote

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class CarWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) { updateAll(c) }

    override fun onReceive(c: Context, i: Intent) {
        if (i.action == ACTION) {
            val cmd = Cmd.of(i.getStringExtra("cmd")) ?: return
            val p = goAsync()
            Thread { try { Runner.runBlocking(c, cmd) } finally { p.finish() } }.start()
            return
        }
        super.onReceive(c, i)
    }

    companion object {
        const val ACTION = "com.kikni.mpremote.WIDGET_CMD"
        private val CELLS = intArrayOf(R.id.c0, R.id.c1, R.id.c2, R.id.c3, R.id.c4, R.id.c5, R.id.c6, R.id.c7)
        private val ICONS = intArrayOf(R.id.i0, R.id.i1, R.id.i2, R.id.i3, R.id.i4, R.id.i5, R.id.i6, R.id.i7)
        private val LABELS = intArrayOf(R.id.l0, R.id.l1, R.id.l2, R.id.l3, R.id.l4, R.id.l5, R.id.l6, R.id.l7)

        fun updateAll(c: Context) {
            val m = AppWidgetManager.getInstance(c)
            val ids = m.getAppWidgetIds(ComponentName(c, CarWidget::class.java))
            if (ids.isEmpty()) return
            val v = RemoteViews(c.packageName, R.layout.widget_car)
            v.setTextViewText(R.id.w_title, Store.carName(c))
            v.setTextViewText(R.id.w_status, Store.status(c))
            v.setOnClickPendingIntent(R.id.w_title, PendingIntent.getActivity(c, 0,
                Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
            Cmd.WIDGET.forEachIndexed { n, cmd ->
                v.setImageViewResource(ICONS[n], cmd.icon)
                v.setTextViewText(LABELS[n], cmd.short)
                val i = Intent(c, CarWidget::class.java).setAction(ACTION).putExtra("cmd", cmd.name)
                v.setOnClickPendingIntent(CELLS[n], PendingIntent.getBroadcast(c, 100 + n, i,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            }
            m.updateAppWidget(ids, v)
        }
    }
}
