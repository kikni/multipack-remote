package com.kikni.mpremote

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class SetupActivity : Activity() {
    private lateinit var current: TextView
    private lateinit var urlBox: EditText
    private var asked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
        setContentView(build())
    }

    override fun onResume() { super.onResume(); asked = false; showCurrent() }

    // Android 10+ 는 창에 포커스가 있을 때만 클립보드를 읽을 수 있음
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && !asked) { asked = true; checkClipboard(auto = true) }
    }

    private fun showCurrent() {
        current.text = if (Store.hasAccount(this)) "현재 등록: ${Store.id(this)} / 키 ${Store.mask(Store.key(this))}" else "아직 등록된 계정이 없습니다"
    }

    private fun clipText(): String? {
        val cm = getSystemService(ClipboardManager::class.java)
        val clip = cm.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(this)?.toString()
    }

    private fun checkClipboard(auto: Boolean) {
        val p = Store.parseUrl(clipText())
        if (p == null) {
            if (!auto) Toast.makeText(this, "클립보드에 API URL이 없습니다. 원본 앱에서 'URL 복사하기'를 눌러 주세요", Toast.LENGTH_LONG).show()
            return
        }
        if (p.first == Store.id(this) && p.second == Store.key(this)) { clearClipboard(); return }
        AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setTitle("복사한 API URL을 찾았어요")
            .setMessage("아이디: ${p.first}\n접속 키: ${Store.mask(p.second)}\n\n이 계정으로 등록할까요?")
            .setPositiveButton("등록") { _, _ -> save(p.first, p.second) }
            .setNegativeButton("취소", null).show()
    }

    private fun clearClipboard() {
        val cm = getSystemService(ClipboardManager::class.java)
        try {
            if (Build.VERSION.SDK_INT >= 28) cm.clearPrimaryClip() else cm.setPrimaryClip(ClipData.newPlainText("", ""))
        } catch (_: Exception) {}
    }

    private fun save(id: String, key: String) {
        Store.saveAccount(this, id, key)
        clearClipboard()
        showCurrent()
        CarWidget.updateAll(this)
        AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setTitle("등록 완료")
            .setMessage("보안을 위해 클립보드를 비웠습니다.\n\n연결 확인용으로 '도어잠금'을 한 번 보내 볼까요?")
            .setPositiveButton("도어잠금 보내기") { _, _ ->
                Runner.run(this, Cmd.DOOR_LOCK) { r -> resultDialog(r) }
            }
            .setNegativeButton("건너뛰기") { _, _ -> finish() }.show()
    }

    private fun resultDialog(r: Api.Res) {
        AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setTitle(if (r.ok) "연결 성공" else "연결 실패")
            .setMessage("서버 응답: ${r.msg.ifEmpty { "(내용 없음)" }}")
            .setPositiveButton("확인") { _, _ -> if (r.ok) finish() }.show()
    }

    private fun build(): ScrollView {
        val c = this
        val root = Ui.vbox(c).apply { setBackgroundColor(Ui.BG); val p = Ui.dp(c, 22); setPadding(p, p, p, p) }
        root.addView(Ui.text(c, "API 연결 설정", 22f, Ui.TEXT, true))
        current = Ui.text(c, "", 13f, Ui.GOLD).apply { setPadding(0, Ui.dp(c, 8), 0, Ui.dp(c, 16)) }
        root.addView(current)

        val steps = listOf(
            "아래 '원본 앱 열기'를 눌러 멀티팩 커넥티드를 엽니다",
            "MY → 프로필(이름) → WEB API 설정으로 들어갑니다",
            "비밀번호 확인 후 'URL 복사하기'를 누릅니다",
            "이 앱으로 돌아오면 자동으로 등록 여부를 묻습니다"
        )
        steps.forEachIndexed { n, s ->
            val row = Ui.hbox(c).apply { setPadding(0, Ui.dp(c, 6), 0, Ui.dp(c, 6)) }
            row.addView(Ui.text(c, "${n + 1}", 13f, Ui.GOLD, true).apply {
                gravity = Gravity.CENTER
                background = Ui.round(0, Ui.GOLD, 0f, Ui.dp(c, 1), oval = true)
            }, LinearLayout.LayoutParams(Ui.dp(c, 26), Ui.dp(c, 26)))
            row.addView(Ui.text(c, s, 14f).apply { setPadding(Ui.dp(c, 12), 0, 0, 0) })
            root.addView(row)
        }

        fun button(label: String, gold: Boolean, onClick: () -> Unit) = Ui.text(c, label, 15f, if (gold) 0xFF111111.toInt() else Ui.GOLD, true).apply {
            gravity = Gravity.CENTER
            background = Ui.round(if (gold) Ui.GOLD else 0, Ui.GOLD, Ui.dp(c, 24).toFloat(), Ui.dp(c, 1))
            setPadding(0, Ui.dp(c, 14), 0, Ui.dp(c, 14))
            setOnClickListener { onClick() }
        }
        val lp = { LinearLayout.LayoutParams(-1, -2).apply { topMargin = Ui.dp(c, 12) } }
        root.addView(button("원본 앱 열기", true) {
            val i = packageManager.getLaunchIntentForPackage(Store.ORIGINAL_PKG)
            if (i != null) startActivity(i) else Toast.makeText(c, "멀티팩 커넥티드 앱이 설치되어 있지 않습니다", Toast.LENGTH_SHORT).show()
        }, lp().apply { topMargin = Ui.dp(c, 20) })
        root.addView(button("클립보드에서 불러오기", false) { checkClipboard(auto = false) }, lp())

        root.addView(Ui.section(c, "직접 붙여넣기 (URL 전체 또는 아이디·키 직접 입력)"))
        urlBox = EditText(c).apply {
            hint = "https://mp.gmone.co.kr/api?id=…&key=…"
            setHintTextColor(Ui.SUB); setTextColor(Ui.TEXT); textSize = 13f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        }
        root.addView(urlBox, LinearLayout.LayoutParams(-1, -2))
        root.addView(button("이 URL로 등록", false) {
            val p = Store.parseUrl(urlBox.text.toString())
            if (p == null) Toast.makeText(c, "올바른 API URL이 아닙니다", Toast.LENGTH_SHORT).show()
            else { urlBox.setText(""); save(p.first, p.second) }
        }, lp())

        root.addView(Ui.text(c, "아이디와 접속 키는 이 휴대폰 안에만 암호화해 저장되며 mp.gmone.co.kr 외에는 전송되지 않습니다. 원본 앱에서 비밀번호를 바꾸거나 API 사용을 다시 켜면 키가 바뀌므로 이 화면에서 다시 등록해 주세요.", 12f, Ui.SUB).apply {
            setPadding(0, Ui.dp(c, 24), 0, 0)
        })
        return ScrollView(c).apply { setBackgroundColor(Ui.BG); isFillViewport = true; addView(root) }
    }
}
