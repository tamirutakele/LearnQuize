package com.example.learnquiz

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONArray

class ReviewActivity : BaseActivity() {

    private fun px(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Review answers")

        val score = intent.getIntExtra("score", 0)
        val total = intent.getIntExtra("total", 0)
        val review = JSONArray(intent.getStringExtra("review") ?: "[]")

        val head = TextView(this)
        head.text = "Score: $score / $total"
        head.textSize = 22f
        head.setTypeface(null, Typeface.BOLD)
        head.setPadding(px(8), px(8), px(8), px(12))
        top.addView(head)

        for (n in 0 until review.length()) {
            val item = review.getJSONObject(n)
            val right = item.getBoolean("right")

            val card = LinearLayout(this)
            card.orientation = LinearLayout.VERTICAL
            card.setPadding(px(14), px(12), px(14), px(12))
            val bg = GradientDrawable()
            bg.setColor(if (right) 0xFFDCFCE7.toInt() else 0xFFFEE2E2.toInt())
            bg.cornerRadius = px(14).toFloat()
            card.background = bg
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(px(8), px(6), px(8), px(6))
            card.layoutParams = lp

            val q = TextView(this)
            q.text = (if (right) "\u2705 " else "\u274C ") + (n + 1) + ". " + item.getString("question")
            q.textSize = 16f
            q.setTypeface(null, Typeface.BOLD)
            q.setTextColor(Color.BLACK)

            val mine = TextView(this)
            mine.text = "Your answer: " + item.getString("your")
            mine.textSize = 14f
            mine.setTextColor(if (right) 0xFF166534.toInt() else 0xFF991B1B.toInt())
            mine.setPadding(0, px(6), 0, 0)

            card.addView(q)
            card.addView(mine)

            if (!right) {
                val ok = TextView(this)
                ok.text = "Correct answer: " + item.getString("correct")
                ok.textSize = 14f
                ok.setTextColor(0xFF166534.toInt())
                card.addView(ok)
            }
            top.addView(card)
        }
    }
}