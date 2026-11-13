package com.example.learnquiz

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.view.WindowManager
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

class QuizTakeActivity : BaseActivity() {
    var qs: JSONArray = JSONArray()
    var i: Int = 0
    val ans: JSONObject = JSONObject()
    var quizId: Int = 0
    var warnings: Int = 0
    var finished: Boolean = false
    var started: Boolean = false
    val maxWarnings: Int = 3

    // Timer: 1 minute for every question
    var timer: CountDownTimer? = null
    var timerView: TextView? = null
    var secondsLeft: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        quizId = intent.getIntExtra("quiz_id", 0)
        page(intent.getStringExtra("title") ?: "Quiz")
        list.addView(tv("Loading quiz...", 14f))
        loadQuestions()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    private fun loadQuestions() {
        Thread {
            try {
                val r: JSONArray = Api.post("quiz_questions", JSONObject().put("quiz_id", quizId)) as JSONArray
                Offline.saveQuestions(this, quizId, r)
                runOnUiThread { startQuiz(r) }
            } catch (e: Exception) {
                val noInternet: Boolean = e is java.io.IOException
                val saved: JSONArray? = if (noInternet) Offline.loadQuestions(this, quizId) else null
                runOnUiThread {
                    if (saved != null) {
                        toast("Offline mode: using the saved quiz")
                        startQuiz(saved)
                    } else if (noInternet) {
                        toast("No internet and this quiz is not saved yet. Open it once online.")
                        finish()
                    } else {
                        toast(e.message ?: "Cannot open quiz")
                        finish()
                    }
                }
            }
        }.start()
    }

    private fun startQuiz(data: JSONArray) {
        if (isFinishing) return
        qs = data
        if (qs.length() == 0) {
            toast("This quiz has no questions")
            finish()
        } else {
            started = true
            startTimer()
            show()
        }
    }

    private fun startTimer() {
        val total: Long = qs.length() * 60L * 1000L
        secondsLeft = total / 1000
        timer = object : CountDownTimer(total, 1000) {
            override fun onTick(ms: Long) {
                secondsLeft = ms / 1000
                updateTimerText()
            }

            override fun onFinish() {
                secondsLeft = 0
                updateTimerText()
                if (!finished) {
                    toast("Time is up. Quiz submitted automatically.")
                    submit()
                }
            }
        }.start()
    }

    private fun updateTimerText() {
        val t: TextView = timerView ?: return
        val m: Long = secondsLeft / 60
        val s: Long = secondsLeft % 60
        t.text = "Time left: " + String.format("%02d:%02d", m, s)
        t.setTextColor(if (secondsLeft <= 60) Color.RED else Color.parseColor("#212121"))
    }

    // Proctoring: called when the student leaves the app during the quiz
    override fun onStop() {
        super.onStop()
        if (started && !finished && !isFinishing) {
            warnings++
            if (warnings >= maxWarnings) {
                toast("Too many warnings. Quiz submitted automatically.")
                submit()
            } else {
                toast("Warning " + warnings + " of " + maxWarnings + ": do not leave the quiz!")
            }
        }
    }

    private fun show() {
        list.removeAllViews()
        val q: JSONObject = qs.getJSONObject(i)
        val tView: TextView = tv("", 18f, true)
        timerView = tView
        list.addView(tView)
        updateTimerText()
        list.addView(tv("Question " + (i + 1) + " of " + qs.length() + "     Warnings: " + warnings + "/" + maxWarnings, 14f))
        list.addView(tv(q.getString("question"), 20f, true))
        val g = RadioGroup(this)
        for (k in listOf("a", "b", "c", "d")) {
            val r = RadioButton(this)
            r.text = q.getString(k)
            r.tag = k
            r.id = View.generateViewId()
            g.addView(r)
        }
        list.addView(g)
        val last: Boolean = i == qs.length() - 1
        list.addView(btn(if (last) "Submit" else "Next") {
            val c: Int = g.checkedRadioButtonId
            if (c == -1) {
                toast("Choose an answer")
            } else {
                ans.put(q.getInt("id").toString(), g.findViewById<View>(c).tag as String)
                if (last) submit() else { i++; show() }
            }
        })
    }

    private fun showScore(o: JSONObject) {
        list.removeAllViews()
        list.addView(tv("Quiz finished!", 24f, true))
        list.addView(tv("Your score: " + o.getInt("score") + " / " + o.getInt("total"), 22f))
        if (warnings > 0) list.addView(tv("Warnings during quiz: " + warnings, 14f))
        val review: JSONArray? = o.optJSONArray("review")
        if (review != null) {
            list.addView(btn("Review answers") {
                val reviewIntent = Intent(this, ReviewActivity::class.java)
                reviewIntent.putExtra("score", o.getInt("score"))
                reviewIntent.putExtra("total", o.getInt("total"))
                reviewIntent.putExtra("review", review.toString())
                startActivity(reviewIntent)
            })
        }
        list.addView(btn("Done") { finish() })
    }

    private fun showSaved() {
        list.removeAllViews()
        list.addView(tv("Quiz finished!", 24f, true))
        list.addView(tv("You are offline. Your answers are saved on this phone.", 16f))
        list.addView(tv("They will be sent and scored when you open the app with internet.", 14f))
        list.addView(btn("Done") { finish() })
    }

    private fun submit() {
        if (finished) return
        finished = true
        timer?.cancel()
        Thread {
            try {
                val o: JSONObject = Api.post("quiz_submit", JSONObject().put("quiz_id", quizId).put("answers", ans)) as JSONObject
                runOnUiThread { if (!isFinishing) showScore(o) }
            } catch (e: Exception) {
                if (e is java.io.IOException) {
                    Offline.addPending(this, quizId, ans)
                    runOnUiThread { if (!isFinishing) showSaved() }
                } else {
                    runOnUiThread {
                        toast(e.message ?: "Cannot submit")
                        finished = false
                    }
                }
            }
        }.start()
    }
}