package com.kikni.mpremote

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object Api {
    data class Res(val ok: Boolean, val authFail: Boolean, val msg: String)

    fun send(id: String, key: String, cmd: Cmd): Res {
        val q = "id=" + URLEncoder.encode(id, "UTF-8") + "&key=" + URLEncoder.encode(key, "UTF-8") + "&cmd=" + cmd.name
        return try {
            val c = URL("https://mp.gmone.co.kr/api?$q").openConnection() as HttpURLConnection
            c.connectTimeout = 10000
            c.readTimeout = 30000
            val code = c.responseCode
            val body = ((if (code < 400) c.inputStream else c.errorStream)?.bufferedReader()?.use { it.readText() } ?: "").trim()
            c.disconnect()
            judge(code, body)
        } catch (e: Exception) {
            Res(false, false, "네트워크 오류: " + (e.message ?: e.javaClass.simpleName))
        }
    }

    private fun judge(code: Int, body: String): Res {
        val low = body.lowercase()
        val short = body.replace(Regex("\\s+"), " ").take(80)
        val okWord = listOf("success", "성공", "\"ok\"", "true", "완료").any { low.contains(it) }
        val failWord = listOf("fail", "error", "invalid", "denied", "실패", "오류", "잘못", "불일치").any { low.contains(it) }
        val authWord = listOf("key", "auth", "인증", "권한", "token").any { low.contains(it) }
        if (code == 401 || code == 403) return Res(false, true, "인증 실패 ($code)")
        if (code !in 200..299) return Res(false, false, "서버 오류 $code $short")
        if (failWord && !okWord) return Res(false, authWord, short.ifEmpty { "실패" })
        return Res(true, false, short)
    }
}
