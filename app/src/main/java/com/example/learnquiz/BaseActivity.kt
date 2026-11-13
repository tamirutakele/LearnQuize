package com.example.learnquiz

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

open class BaseActivity : AppCompatActivity() {
    lateinit var top: LinearLayout
    lateinit var list: LinearLayout
    private lateinit var titleView: TextView

    private val colorPrimary: Int = 0xFF1565C0.toInt()
    private val colorBackground: Int = 0xFFF4F6FA.toInt()
    private val colorText: Int = 0xFF212121.toInt()

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun rounded(fill: Int, radius: Int, stroke: Int? = null): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(fill)
        g.cornerRadius = dp(radius).toFloat()
        if (stroke != null) g.setStroke(dp(1), stroke)
        return g
    }

    fun page(title: String) {
        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setBackgroundColor(colorBackground)

        // Colored header bar
        titleView = TextView(this)
        titleView.text = title
        titleView.textSize = 20f
        titleView.setTypeface(null, Typeface.BOLD)
        titleView.setTextColor(Color.WHITE)
        titleView.gravity = Gravity.CENTER_VERTICAL
        titleView.setBackgroundColor(colorPrimary)
        titleView.setPadding(dp(20), dp(40), dp(20), dp(16))
        titleView.elevation = dp(4).toFloat()

        val scroll = ScrollView(this)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(16), dp(12), dp(16), dp(24))

        top = LinearLayout(this)
        top.orientation = LinearLayout.VERTICAL
        list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL

        root.addView(top)
        root.addView(list)
        scroll.addView(root)

        outer.addView(titleView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        outer.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(outer)
    }

    fun tv(text: String, size: Float = 16f, bold: Boolean = false): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.setTextColor(colorText)
        if (bold) t.setTypeface(null, Typeface.BOLD)
        t.setPadding(0, dp(4), 0, dp(4))
        return t
    }

    fun input(hint: String, password: Boolean = false): EditText {
        val e = EditText(this)
        e.hint = hint
        e.inputType = if (password)
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        else InputType.TYPE_CLASS_TEXT
        e.setPadding(dp(14), dp(12), dp(14), dp(12))
        e.background = rounded(Color.WHITE, 10, 0xFFCFD8DC.toInt())
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(0, dp(6), 0, dp(6))
        e.layoutParams = lp
        return e
    }

    fun btn(text: String, onClick: () -> Unit): Button {
        val b = Button(this)
        b.text = text
        b.isAllCaps = false
        b.setTextColor(Color.WHITE)
        b.textSize = 15f
        b.background = rounded(colorPrimary, 24)
        b.stateListAnimator = null
        b.setOnClickListener { onClick() }
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(dp(3), dp(4), dp(3), dp(4))
        b.layoutParams = lp
        return b
    }

    fun card(): LinearLayout {
        val k = LinearLayout(this)
        k.orientation = LinearLayout.VERTICAL
        k.setPadding(dp(16), dp(14), dp(16), dp(14))
        k.background = rounded(Color.WHITE, 14, 0xFFE3E8EF.toInt())
        k.elevation = dp(2).toFloat()
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(dp(2), dp(8), dp(2), dp(8))
        k.layoutParams = lp
        return k
    }

    fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    fun confirm(msg: String, onYes: () -> Unit) {
        AlertDialog.Builder(this)
            .setMessage(msg)
            .setPositiveButton("Yes") { _, _ -> onYes() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    fun form(title: String, labels: List<String>, defaults: List<String> = emptyList(), onOk: (List<String>) -> Unit) {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(dp(20), dp(8), dp(20), 0)
        val fields = ArrayList<EditText>()
        for (i in labels.indices) {
            val label = labels[i]
            val isPass = label.contains("password", ignoreCase = true)
            val e = input(label, isPass)
            if (i < defaults.size) e.setText(defaults[i])
            fields.add(e)
            box.addView(e)
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(box)
            .setPositiveButton("OK") { _, _ ->
                val values: List<String> = fields.map { it.text.toString().trim() }
                onOk(values)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    fun api(action: String, body: JSONObject = JSONObject(), cb: (Any) -> Unit) {
        Thread {
            try {
                val r: Any = Api.post(action, body)
                runOnUiThread { if (!isFinishing) cb(r) }
            } catch (e: Exception) {
                val m: String = e.message ?: ""
                runOnUiThread {
                    toast(if (m.isBlank() || e is java.io.IOException) "Cannot reach server" else m)
                }
            }
        }.start()
    }

    fun go(cls: Class<*>, vararg extras: Pair<String, Any>) {
        val i = Intent(this, cls)
        for (p in extras) {
            val v = p.second
            if (v is Int) i.putExtra(p.first, v) else i.putExtra(p.first, v.toString())
        }
        startActivity(i)
    }

    fun logout() {
        Session.token = ""
        Session.id = 0
        Session.name = ""
        Session.role = ""
        val i = Intent(this, ChooseActivity::class.java)
        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
        finish()
    }
}