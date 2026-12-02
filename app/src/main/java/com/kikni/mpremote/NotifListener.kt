package com.kikni.mpremote

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/** 원본 앱(멀티팩 커넥티드) 알림만 읽어 상태 표시에 반영 */
class NotifListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != Store.ORIGINAL_PKG) return
        val e = sbn.notification.extras
        val title = e.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = e.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val s = listOf(title, text).filter { it.isNotBlank() }.joinToString(" ").take(60)
        if (s.isBlank()) return
        Store.setStatus(this, "원본: $s")
        CarWidget.updateAll(this)
        MainActivity.refresh?.invoke()
    }
}
