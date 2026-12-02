package com.kikni.mpremote

import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle

/** 화면 없이 명령만 실행 (빅스비 루틴 '앱 실행', 바로가기, 루틴용 아이콘) */
class CommandActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var name = intent.getStringExtra("cmd")
        if (name == null) {
            name = try {
                packageManager.getActivityInfo(componentName, PackageManager.GET_META_DATA).metaData?.getString("cmd")
            } catch (_: Exception) { null }
        }
        val cmd = Cmd.of(name)
        if (cmd != null) Runner.run(applicationContext, cmd)
        finish()
    }
}
