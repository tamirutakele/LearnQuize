package com.example.learnquiz

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject

class CertificateActivity : BaseActivity() {
    private val gold: Int = 0xFFC9A227.toInt()
    private val navy: Int = 0xFF1A237E.toInt()
    private val paper: Int = 0xFFFFFBEF.toInt()
    private val grey: Int = 0xFF555555.toInt()
    private val dark: Int = 0xFF212121.toInt()

    private fun px(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun line(text: String, size: Float, color: Int, style: Int): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.setTextColor(color)
        t.gravity = Gravity.CENTER
        t.setTypeface(Typeface.SERIF, style)
        t.setPadding(0, px(6), 0, px(6))
        return t
    }

    private fun divider(widthDp: Int): View {
        val v = View(this)
        v.setBackgroundColor(gold)
        val lp = LinearLayout.LayoutParams(px(widthDp), px(2))
        lp.gravity = Gravity.CENTER_HORIZONTAL
        lp.setMargins(0, px(6), 0, px(6))
        v.layoutParams = lp
        return v
    }

    private fun showCertificate(o: JSONObject) {
        val studentName: String = o.getString("name")
        val courseName: String = o.getString("course")
        val avg: String = o.getString("avg")
        val date: String = o.getString("date")
        val shareText: String = "CERTIFICATE OF COMPLETION\n" + studentName + " completed " + courseName +
                " with an average score of " + avg + "% on " + date + "."

        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        val outerBg = GradientDrawable()
        outerBg.setColor(paper)
        outerBg.setStroke(px(5), gold)
        outer.background = outerBg
        outer.setPadding(px(8), px(8), px(8), px(8))
        val olp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        olp.setMargins(px(2), px(8), px(2), px(8))
        outer.layoutParams = olp

        val inner = LinearLayout(this)
        inner.orientation = LinearLayout.VERTICAL
        inner.gravity = Gravity.CENTER_HORIZONTAL
        val innerBg = GradientDrawable()
        innerBg.setColor(paper)
        innerBg.setStroke(px(1), navy)
        inner.background = innerBg
        inner.setPadding(px(14), px(24), px(14), px(24))

        val seal = TextView(this)
        seal.text = "\u2605"
        seal.textSize = 30f
        seal.setTextColor(Color.WHITE)
        seal.gravity = Gravity.CENTER
        val sealBg = GradientDrawable()
        sealBg.shape = GradientDrawable.OVAL
        sealBg.setColor(gold)
        seal.background = sealBg
        val slp = LinearLayout.LayoutParams(px(64), px(64))
        slp.gravity = Gravity.CENTER_HORIZONTAL
        slp.setMargins(0, 0, 0, px(8))
        seal.layoutParams = slp

        inner.addView(seal)
        inner.addView(line("CERTIFICATE", 28f, navy, Typeface.BOLD))
        inner.addView(line("OF COMPLETION", 16f, gold, Typeface.BOLD))
        inner.addView(divider(120))
        inner.addView(line("This is proudly presented to", 14f, grey, Typeface.ITALIC))
        inner.addView(line(studentName, 30f, navy, Typeface.BOLD_ITALIC))
        inner.addView(divider(200))
        inner.addView(line("for successfully completing the course", 14f, grey, Typeface.ITALIC))
        inner.addView(line(courseName, 22f, dark, Typeface.BOLD))
        inner.addView(line("with an average score of " + avg + "%", 15f, dark, Typeface.NORMAL))
        inner.addView(line("Date: " + date, 14f, grey, Typeface.NORMAL))
        inner.addView(line("LearnQuiz", 16f, navy, Typeface.ITALIC))

        outer.addView(inner)
        list.addView(outer)

        list.addView(btn("Share certificate") {
            val send = Intent(Intent.ACTION_SEND)
            send.type = "text/plain"
            send.putExtra(Intent.EXTRA_TEXT, shareText)
            startActivity(Intent.createChooser(send, "Share"))
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Certificate")
        api("certificate", JSONObject().put("course_id", intent.getIntExtra("course_id", 0))) { r ->
            val o = r as JSONObject
            if (o.getBoolean("eligible")) {
                showCertificate(o)
            } else {
                list.addView(tv("Not available yet.\nTake every quiz in this course and reach an average of at least 50%."))
            }
        }
    }
}