package com.kikni.mpremote

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Store {
    const val ORIGINAL_PKG = "kr.co.gmone.multipack_connected_v2"

    private var sec: SharedPreferences? = null
    private fun sec(c: Context): SharedPreferences = sec ?: synchronized(this) {
        sec ?: EncryptedSharedPreferences.create(
            "secure", MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC), c.applicationContext,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ).also { sec = it }
    }
    private fun plain(c: Context) = c.applicationContext.getSharedPreferences("state", Context.MODE_PRIVATE)

    fun id(c: Context) = sec(c).getString("id", "") ?: ""
    fun key(c: Context) = sec(c).getString("key", "") ?: ""
    fun hasAccount(c: Context) = id(c).isNotEmpty() && key(c).isNotEmpty()
    fun saveAccount(c: Context, id: String, key: String) =
        sec(c).edit().putString("id", id.trim()).putString("key", key.trim()).apply()

    fun carName(c: Context) = plain(c).getString("car", "My Car") ?: "My Car"
    fun setCarName(c: Context, n: String) = plain(c).edit().putString("car", n.ifBlank { "My Car" }).apply()

    fun status(c: Context) = plain(c).getString("status", "아직 보낸 명령이 없습니다") ?: ""
    fun setStatus(c: Context, s: String) {
        val t = SimpleDateFormat("MM.dd HH:mm", Locale.KOREA).format(Date())
        plain(c).edit().putString("status", "$s · $t").apply()
    }

    fun routineIcons(c: Context) = plain(c).getBoolean("aliases", false)
    fun setRoutineIcons(c: Context, on: Boolean) = plain(c).edit().putBoolean("aliases", on).apply()

    /** 원본 앱의 "URL 복사하기" 주소에서 id/key 추출 */
    fun parseUrl(text: String?): Pair<String, String>? {
        if (text == null) return null
        val m = Regex("""https?://mp\.gmone\.co\.kr/api\?\S+""").find(text) ?: return null
        val u = android.net.Uri.parse(m.value)
        val id = u.getQueryParameter("id") ?: return null
        val key = u.getQueryParameter("key") ?: return null
        if (id.isBlank() || key.isBlank()) return null
        return id to key
    }

    fun mask(key: String) = if (key.length <= 8) "****" else key.take(4) + "…" + key.takeLast(4)
}
