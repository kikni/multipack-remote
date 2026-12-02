package com.kikni.mpremote

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

object Ui {
    const val BG = 0xFF0E0F11.toInt()
    const val CARD = 0xFF17181B.toInt()
    const val BTN = 0xFF1C1D21.toInt()
    const val LINE = 0xFF33343A.toInt()
    const val GOLD = 0xFFD6A936.toInt()
    const val TEXT = 0xFFEDEDED.toInt()
    const val SUB = 0xFF8A8B90.toInt()

    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()

    fun round(fill: Int, stroke: Int, radius: Float, sw: Int = 2, oval: Boolean = false) = GradientDrawable().apply {
        if (oval) shape = GradientDrawable.OVAL else cornerRadius = radius
        setColor(fill); setStroke(sw, stroke)
    }

    fun text(c: Context, s: String, size: Float = 14f, color: Int = TEXT, bold: Boolean = false) = TextView(c).apply {
        text = s; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    fun vbox(c: Context) = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
    fun hbox(c: Context) = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }

    /** 원형 아이콘 버튼 + 라벨 */
    fun circleButton(c: Context, icon: Int, label: String, gold: Boolean = false, size: Int = 56): LinearLayout {
        val box = vbox(c).apply { gravity = Gravity.CENTER_HORIZONTAL; isClickable = true }
        val img = ImageView(c).apply {
            setImageResource(icon)
            setColorFilter(if (gold) GOLD else TEXT)
            background = round(BTN, if (gold) GOLD else LINE, 0f, dp(c, 1), oval = true)
            val p = dp(c, 15); setPadding(p, p, p, p)
        }
        box.addView(img, LinearLayout.LayoutParams(dp(c, size), dp(c, size)))
        box.addView(text(c, label, 12f, 0xFFBDBDBD.toInt()).apply { gravity = Gravity.CENTER; setPadding(0, dp(c, 6), 0, 0) })
        box.foreground = android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x33FFFFFF), null, null)
        return box
    }

    fun grid4(c: Context, items: List<View>): LinearLayout {
        val row = hbox(c).apply { setPadding(0, dp(c, 14), 0, 0) }
        items.forEach { row.addView(it, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)) }
        return row
    }

    fun section(c: Context, s: String) = text(c, s, 12f, SUB).apply { setPadding(0, dp(c, 22), 0, 0) }
}
