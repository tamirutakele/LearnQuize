package com.example.learnquiz

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class ChooseActivity : BaseActivity() {

    private fun px(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    // A round colored "profile picture" with a symbol inside
    private fun avatar(symbol: String, color: Int): TextView {
        val t = TextView(this)
        t.text = symbol
        t.textSize = 44f
        t.setTextColor(Color.WHITE)
        t.gravity = Gravity.CENTER
        val bg = GradientDrawable()
        bg.shape = GradientDrawable.OVAL
        bg.setColor(color)
        t.background = bg
        t.elevation = px(4).toFloat()
        val lp = LinearLayout.LayoutParams(px(110), px(110))
        lp.gravity = Gravity.CENTER_HORIZONTAL
        lp.setMargins(0, px(16), 0, px(8))
        t.layoutParams = lp
        return t
    }

    private fun label(text: String): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = 20f
        t.setTypeface(null, Typeface.BOLD)
        t.gravity = Gravity.CENTER
        t.setPadding(0, 0, 0, px(4))
        return t
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Learning & Quiz App")

        top.addView(tv("Who are you?", 22f, true))

        top.addView(avatar("\uD83C\uDF93", 0xFF1565C0.toInt()))
        top.addView(label("Student"))
        top.addView(btn("I am a Student") { open("student") })

        top.addView(avatar("\uD83D\uDC64", 0xFF2E7D32.toInt()))
        top.addView(label("Admin"))
        top.addView(btn("I am an Admin") { open("admin") })
    }

    private fun open(role: String) {
        val i = Intent(this, LoginActivity::class.java)
        i.putExtra("role", role)
        startActivity(i)
    }
}