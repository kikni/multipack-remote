package com.kikni.mpremote

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast

object Runner {
    private val main = Handler(Looper.getMainLooper())

    fun toast(c: Context, s: String) = main.post { Toast.makeText(c.applicationContext, s, Toast.LENGTH_SHORT).show() }

    /** 백그라운드 스레드에서 호출 */
    fun runBlocking(ctx: Context, cmd: Cmd): Api.Res {
        val c = ctx.applicationContext
        if (!Store.hasAccount(c)) {
            toast(c, "먼저 앱에서 API URL을 등록해 주세요")
            try { c.startActivity(Intent(c, SetupActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
            return Api.Res(false, true, "계정 미등록")
        }
        toast(c, "${cmd.label} 요청 중…")
        val r = Api.send(Store.id(c), Store.key(c), cmd)
        Store.setStatus(c, cmd.label + if (r.ok) " 성공" else " 실패")
        toast(c, if (r.ok) "${cmd.label} 완료" + (if (r.msg.isNotEmpty()) "\n${r.msg}" else "") else "${cmd.label} 실패\n${r.msg}")
        if (r.authFail) notifyKeyChanged(c)
        CarWidget.updateAll(c)
        return r
    }

    fun run(ctx: Context, cmd: Cmd, done: ((Api.Res) -> Unit)? = null) {
        Thread {
            val r = runBlocking(ctx, cmd)
            if (done != null) main.post { done(r) }
        }.start()
    }

    private fun notifyKeyChanged(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("auth", "접속 키 알림", NotificationManager.IMPORTANCE_DEFAULT))
        val pi = PendingIntent.getActivity(c, 1, Intent(c, SetupActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = android.app.Notification.Builder(c, "auth")
            .setSmallIcon(R.drawable.ic_lock)
            .setContentTitle("접속 키가 바뀐 것 같아요")
            .setContentText("원본 앱에서 URL을 다시 복사한 뒤 눌러 주세요")
            .setContentIntent(pi).setAutoCancel(true).build()
        try { nm.notify(1, n) } catch (_: SecurityException) {}
    }
}
