package com.kikni.mpremote

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    companion object { var refresh: (() -> Unit)? = null }

    private lateinit var title: TextView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        setContentView(build())
    }

    override fun onResume() {
        super.onResume()
        if (!Store.hasAccount(this)) { startActivity(Intent(this, SetupActivity::class.java)); }
        refresh = { runOnUiThread { update() } }
        update()
    }

    override fun onPause() { super.onPause(); refresh = null }

    private fun update() {
        title.text = Store.carName(this)
        status.text = Store.status(this)
    }

    private fun send(cmd: Cmd) = Runner.run(this, cmd) { update() }

    private fun build(): View {
        val c = this
        val root = Ui.vbox(c).apply { setBackgroundColor(Ui.BG); val p = Ui.dp(c, 20); setPadding(p, p, p, p) }

        val header = Ui.hbox(c)
        val names = Ui.vbox(c)
        names.addView(Ui.text(c, "내 차량", 12f, Ui.SUB))
        title = Ui.text(c, "", 22f, Ui.TEXT, true)
        names.addView(title)
        header.addView(names, LinearLayout.LayoutParams(0, -2, 1f))
        val orig = Ui.text(c, "원본 앱", 12f, Ui.GOLD).apply {
            background = Ui.round(0, Ui.GOLD, Ui.dp(c, 14).toFloat(), Ui.dp(c, 1))
            setPadding(Ui.dp(c, 12), Ui.dp(c, 5), Ui.dp(c, 12), Ui.dp(c, 5))
            setOnClickListener { openOriginal() }
        }
        header.addView(orig)
        val menu = ImageView(c).apply {
            setImageResource(R.drawable.ic_more); setColorFilter(Ui.SUB)
            val p = Ui.dp(c, 8); setPadding(p, p, p, p)
            setOnClickListener { showMenu() }
        }
        header.addView(menu, LinearLayout.LayoutParams(Ui.dp(c, 40), Ui.dp(c, 40)))
        root.addView(header)

        val card = Ui.hbox(c).apply {
            background = Ui.round(Ui.CARD, Ui.CARD, Ui.dp(c, 12).toFloat())
            setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10))
        }
        card.addView(ImageView(c).apply { setImageResource(R.drawable.ic_bell); setColorFilter(Ui.GOLD) },
            LinearLayout.LayoutParams(Ui.dp(c, 18), Ui.dp(c, 18)))
        status = Ui.text(c, "", 13f).apply { setPadding(Ui.dp(c, 8), 0, 0, 0) }
        card.addView(status)
        root.addView(card, LinearLayout.LayoutParams(-1, -2).apply { topMargin = Ui.dp(c, 14) })

        // 시동 버튼 (길게 눌러 실행)
        val engine = Ui.vbox(c).apply {
            gravity = Gravity.CENTER
            background = Ui.round(Ui.CARD, Ui.GOLD, 0f, Ui.dp(c, 3), oval = true)
            addView(ImageView(c).apply { setImageResource(R.drawable.ic_power); setColorFilter(Ui.GOLD) },
                LinearLayout.LayoutParams(Ui.dp(c, 40), Ui.dp(c, 40)))
            addView(Ui.text(c, "길게 눌러 시동", 12f).apply { setPadding(0, Ui.dp(c, 6), 0, 0) })
            setOnClickListener { Toast.makeText(c, "시동은 길게 눌러 주세요", Toast.LENGTH_SHORT).show() }
            setOnLongClickListener { send(Cmd.VEHICLE_START); true }
        }
        val engineWrap = LinearLayout(c).apply { gravity = Gravity.CENTER }
        engineWrap.addView(engine, LinearLayout.LayoutParams(Ui.dp(c, 140), Ui.dp(c, 140)))
        root.addView(engineWrap, LinearLayout.LayoutParams(-1, -2).apply { topMargin = Ui.dp(c, 24) })
        root.addView(Ui.text(c, "시동 끄기", 13f, Ui.SUB).apply {
            gravity = Gravity.CENTER; setPadding(0, Ui.dp(c, 10), 0, Ui.dp(c, 4))
            setOnClickListener { send(Cmd.VEHICLE_STOP) }
        }, LinearLayout.LayoutParams(-1, -2))

        fun b(cmd: Cmd, label: String = cmd.short) = Ui.circleButton(c, cmd.icon, label).apply { setOnClickListener { send(cmd) } }
        fun pick(label: String, icon: Int, opts: List<Cmd>) = Ui.circleButton(c, icon, label).apply {
            setOnClickListener {
                AlertDialog.Builder(c, AlertDialog.THEME_DEVICE_DEFAULT_DARK).setTitle(label)
                    .setItems(opts.map { it.label }.toTypedArray()) { _, w -> send(opts[w]) }.show()
            }
        }
        val unlock = Ui.circleButton(c, Cmd.DOOR_UNLOCK.icon, "잠금해제").apply {
            setOnClickListener { Toast.makeText(c, "잠금해제는 길게 눌러 주세요", Toast.LENGTH_SHORT).show() }
            setOnLongClickListener { send(Cmd.DOOR_UNLOCK); true }
        }
        root.addView(Ui.grid4(c, listOf(b(Cmd.DOOR_LOCK), unlock,
            pick("트렁크", R.drawable.ic_car, listOf(Cmd.TRUNK_OPEN, Cmd.TRUNK_CLOSE)), b(Cmd.PANIC))))
        root.addView(Ui.section(c, "창문 · 선루프"))
        val winOpen = Ui.circleButton(c, Cmd.WINDOW_OPEN.icon, "창문열기").apply {
            setOnClickListener { Toast.makeText(c, "창문열기는 길게 눌러 주세요", Toast.LENGTH_SHORT).show() }
            setOnLongClickListener { send(Cmd.WINDOW_OPEN); true }
        }
        root.addView(Ui.grid4(c, listOf(b(Cmd.WINDOW_CLOSE), winOpen,
            pick("선루프", R.drawable.ic_sun, listOf(Cmd.SUNROOF_OPEN, Cmd.SUNROOF_CLOSE)), b(Cmd.SUNROOF_TILT))))

        return ScrollView(c).apply { setBackgroundColor(Ui.BG); isFillViewport = true; addView(root) }
    }

    private fun openOriginal() {
        val i = packageManager.getLaunchIntentForPackage(Store.ORIGINAL_PKG)
        if (i != null) startActivity(i) else Toast.makeText(this, "멀티팩 커넥티드 앱이 설치되어 있지 않습니다", Toast.LENGTH_SHORT).show()
    }

    private fun showMenu() {
        val routine = if (Store.routineIcons(this)) "빅스비 루틴용 아이콘 숨기기" else "빅스비 루틴용 아이콘 만들기"
        val items = arrayOf("API URL 다시 등록", "차량 이름 바꾸기", "홈 화면에 위젯 추가", routine, "원본 앱 알림 연동 설정")
        AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK).setItems(items) { _, w ->
            when (w) {
                0 -> startActivity(Intent(this, SetupActivity::class.java).putExtra("force", true))
                1 -> renameCar()
                2 -> pinWidget()
                3 -> toggleAliases()
                4 -> startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }.show()
    }

    private fun renameCar() {
        val e = EditText(this).apply { setText(Store.carName(this@MainActivity)); setTextColor(Ui.TEXT) }
        AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK).setTitle("차량 이름").setView(e)
            .setPositiveButton("저장") { _, _ -> Store.setCarName(this, e.text.toString()); update(); CarWidget.updateAll(this) }
            .setNegativeButton("취소", null).show()
    }

    private fun pinWidget() {
        val m = getSystemService(AppWidgetManager::class.java)
        if (m.isRequestPinAppWidgetSupported) m.requestPinAppWidget(ComponentName(this, CarWidget::class.java), null, null)
        else Toast.makeText(this, "홈 화면을 길게 눌러 위젯에서 추가해 주세요", Toast.LENGTH_LONG).show()
    }

    private fun toggleAliases() {
        val on = !Store.routineIcons(this)
        Store.setRoutineIcons(this, on)
        val state = if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        Cmd.values().forEach {
            packageManager.setComponentEnabledSetting(ComponentName(packageName, "$packageName.r.${it.name}"), state, PackageManager.DONT_KILL_APP)
        }
        AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setMessage(if (on) "앱 목록에 'MP 시동켜기' 같은 명령별 아이콘 12개를 만들었습니다.\n\n빅스비 루틴 → 실행할 동작 추가 → 앱 → 앱 열기에서 원하는 명령 아이콘을 고르면 됩니다. 아이콘을 누르면 화면 없이 바로 명령이 실행됩니다."
                else "명령별 아이콘을 숨겼습니다. 숨기면 해당 아이콘을 쓰는 루틴은 동작하지 않습니다.")
            .setPositiveButton("확인", null).show()
    }
}
