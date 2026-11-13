package com.example.learnquiz

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : BaseActivity() {

    private fun px(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    // A tile with a big icon on top and a label below
    private fun tile(icon: String, label: String, color: Int, onClick: () -> Unit): LinearLayout {
        val t = LinearLayout(this)
        t.orientation = LinearLayout.VERTICAL
        t.gravity = Gravity.CENTER
        val bg = GradientDrawable()
        bg.setColor(color)
        bg.cornerRadius = px(20).toFloat()
        t.background = bg
        t.elevation = px(4).toFloat()
        t.setOnClickListener { onClick() }
        val lp = LinearLayout.LayoutParams(0, px(120), 1f)
        lp.setMargins(px(6), px(6), px(6), px(6))
        t.layoutParams = lp

        val i = TextView(this)
        i.text = icon
        i.textSize = 32f
        i.gravity = Gravity.CENTER

        val l = TextView(this)
        l.text = label
        l.textSize = 15f
        l.setTypeface(null, Typeface.BOLD)
        l.setTextColor(Color.WHITE)
        l.gravity = Gravity.CENTER
        l.setPadding(0, px(6), 0, 0)

        t.addView(i)
        t.addView(l)
        return t
    }

    private fun addTiles(tiles: List<LinearLayout>) {
        var n = 0
        while (n < tiles.size) {
            val r = LinearLayout(this)
            r.orientation = LinearLayout.HORIZONTAL
            r.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            r.addView(tiles[n])
            if (n + 1 < tiles.size) {
                r.addView(tiles[n + 1])
            } else {
                r.addView(tile("", "", Color.TRANSPARENT) { })
            }
            top.addView(r)
            n += 2
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Home")

        top.addView(tv("Welcome, " + Session.name, 20f, true))
        top.addView(tv("Role: " + Session.role, 14f))

        val indigo = 0xFF4F46E5.toInt()
        val violet = 0xFF7C3AED.toInt()
        val pink = 0xFFDB2777.toInt()
        val teal = 0xFF0D9488.toInt()
        val amber = 0xFFD97706.toInt()
        val red = 0xFFDC2626.toInt()

        val tiles = ArrayList<LinearLayout>()
        tiles.add(tile("\uD83D\uDCDA", "Courses", indigo) { go(CoursesActivity::class.java) })
        tiles.add(tile("\u2753", "Quizzes", violet) { go(QuizListActivity::class.java) })
        if (Session.staff) {
            tiles.add(tile("\uD83D\uDCCA", "Dashboard", pink) { go(DashboardActivity::class.java) })
        } else {
            tiles.add(tile("\uD83C\uDFC6", "My Results", pink) { go(ResultsActivity::class.java) })
        }
        if (Session.role == "admin") {
            tiles.add(tile("\uD83D\uDC65", "Manage Users", amber) { go(UsersActivity::class.java) })
        }
        tiles.add(tile("\uD83D\uDEAA", "Logout", red) {
            Thread { try { Api.post("logout", JSONObject()) } catch (e: Exception) { } }.start()
            logout()
        })
        addTiles(tiles)

        if (!Session.staff) {
            if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            syncPending()
            checkNewQuizzes()
        }
    }

    // Send quizzes that were finished offline. The server calculates the scores.
    private fun syncPending() {
        val waiting: JSONArray = Offline.pending(this)
        if (waiting.length() == 0) return
        Thread {
            val keep = JSONArray()
            var sent = 0
            var offlineAgain = false
            for (n in 0 until waiting.length()) {
                val item: JSONObject = waiting.getJSONObject(n)
                if (offlineAgain) {
                    keep.put(item)
                } else {
                    try {
                        Api.post("quiz_submit", JSONObject()
                            .put("quiz_id", item.getInt("quiz_id"))
                            .put("answers", item.getJSONObject("answers")))
                        sent++
                    } catch (e: Exception) {
                        if (e is java.io.IOException) {
                            offlineAgain = true
                            keep.put(item)
                        }
                    }
                }
            }
            Offline.clearPending(this)
            for (n in 0 until keep.length()) {
                val item: JSONObject = keep.getJSONObject(n)
                Offline.addPending(this, item.getInt("quiz_id"), item.getJSONObject("answers"))
            }
            if (sent > 0) {
                runOnUiThread { toast(sent.toString() + " saved quiz(zes) sent. See My Results.") }
            }
        }.start()
    }

    private fun checkNewQuizzes() {
        val sp = getSharedPreferences("app", MODE_PRIVATE)
        api("new_quizzes", JSONObject().put("since", sp.getInt("lastQuiz", 0))) { r ->
            val a = r as JSONArray
            if (a.length() == 0) return@api

            val nm = getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= 26)
                nm.createNotificationChannel(NotificationChannel("quiz", "Quizzes", NotificationManager.IMPORTANCE_DEFAULT))

            val n = NotificationCompat.Builder(this, "quiz")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("New quiz available")
                .setContentText("${a.length()} new quiz(zes), e.g. " + a.getJSONObject(0).getString("title"))
                .setAutoCancel(true).build()

            try { nm.notify(1, n) } catch (e: Exception) { }
            sp.edit().putInt("lastQuiz", a.getJSONObject(a.length() - 1).getInt("id")).apply()
        }
    }
}