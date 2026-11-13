package com.example.learnquiz

import android.os.Bundle
import org.json.JSONObject

class DashboardActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Dashboard")
        api("dashboard") { r ->
            val o = r as JSONObject
            list.addView(tv("Total students: ${o.getInt("students")}", 20f, true))
            list.addView(tv("Total quizzes: ${o.getInt("quizzes")}", 20f, true))
            val a = o.getJSONArray("per_quiz")
            if (a.length() > 0 && a.getJSONObject(0).getInt("attempts") > 0)
                list.addView(tv("Most attempted quiz: " + a.getJSONObject(0).getString("title"), 18f))
            list.addView(tv("Average score per quiz", 18f, true))
            for (i in 0 until a.length()) {
                val x = a.getJSONObject(i); val k = card()
                k.addView(tv(x.getString("title"), 16f, true))
                k.addView(tv("Attempts: ${x.getInt("attempts")}   Average: " + if (x.isNull("avg")) "-" else x.getString("avg") + "%", 14f))
                list.addView(k)
            }
        }
    }
}